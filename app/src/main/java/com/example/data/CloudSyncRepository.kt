package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.persistentCacheSettings
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

private const val COL_USERS = "users"
private const val COL_SUBJECTS = "subjects"
private const val COL_CHAPTERS = "chapters"
private const val COL_OVERLAYS = "chapter_overlays"
private const val COL_NOTICES = "notices"

class CloudSyncRepository(context: Context) {

    private val appContext = context.applicationContext

    private val db: FirebaseFirestore? by lazy {
        runCatching {
            val dbId = appContext.getString(R.string.firestore_database_id)
            FirebaseFirestore.getInstance(dbId).apply {
                firestoreSettings = FirebaseFirestoreSettings.Builder()
                    .setLocalCacheSettings(
                        persistentCacheSettings {
                            setSizeBytes(50L * 1024L * 1024L)
                        }
                    )
                    .build()
            }
        }.getOrNull()
    }

    private fun requireDb(): FirebaseFirestore =
        db ?: throw IllegalStateException("Cloud database is not configured.")

    private fun requireUserId(): String =
        Firebase.auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun sanitizeId(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120).ifEmpty { "doc_${System.currentTimeMillis()}" }

    // --- REALTIME OBSERVATION (Strictly Auth-Gated & Query-Aligned) ---

    fun observeSubjects(): Flow<List<CustomSubject>> = flow {
        val uid = requireUserId()
        val firestore = requireDb()
        emitAll(
            firestore.collection(COL_SUBJECTS)
                .whereEqualTo("published", true)
                .snapshots()
                .map { snap ->
                    snap.documents.mapNotNull { doc -> doc.toCustomSubject() }
                }
                .catch { error ->
                    val fsErr = findFirestoreError(error)
                    if (fsErr == null && error is CancellationException) throw error
                    if (Firebase.auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, COL_SUBJECTS)
                    }
                    throw error
                }
        )
    }

    fun observeChapters(): Flow<List<ChapterContent>> = flow {
        val uid = requireUserId()
        val firestore = requireDb()
        emitAll(
            firestore.collection(COL_CHAPTERS)
                .whereEqualTo("published", true)
                .snapshots()
                .map { snap ->
                    snap.documents.mapNotNull { doc -> doc.toChapterContent() }
                }
                .catch { error ->
                    val fsErr = findFirestoreError(error)
                    if (fsErr == null && error is CancellationException) throw error
                    if (Firebase.auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, COL_CHAPTERS)
                    }
                    throw error
                }
        )
    }

    fun observeOverlays(): Flow<Map<String, ChapterOverlay>> = flow {
        val uid = requireUserId()
        val firestore = requireDb()
        emitAll(
            firestore.collection(COL_OVERLAYS)
                .whereEqualTo("published", true)
                .snapshots()
                .map { snap ->
                    buildMap {
                        for (doc in snap.documents) {
                            val key = doc.getString("chapterKey").orEmpty().ifBlank { doc.id }
                            doc.toChapterOverlay()?.let { put(key, it) }
                        }
                    }
                }
                .catch { error ->
                    val fsErr = findFirestoreError(error)
                    if (fsErr == null && error is CancellationException) throw error
                    if (Firebase.auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, COL_OVERLAYS)
                    }
                    throw error
                }
        )
    }

    fun observeNotices(): Flow<List<AdminNotice>> = flow {
        val uid = requireUserId()
        val firestore = requireDb()
        emitAll(
            firestore.collection(COL_NOTICES)
                .whereEqualTo("published", true)
                .snapshots()
                .map { snap ->
                    snap.documents.mapNotNull { doc -> doc.toAdminNotice() }
                        .sortedByDescending { it.createdAtMs }
                }
                .catch { error ->
                    val fsErr = findFirestoreError(error)
                    if (fsErr == null && error is CancellationException) throw error
                    if (Firebase.auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, COL_NOTICES)
                    }
                    throw error
                }
        )
    }

    // --- USER PROFILE & PROGRESS SYNC (Owner-only /users/{uid}) ---

    suspend fun upsertUserProfile(
        displayName: String,
        studentClass: Int,
        studentRoll: String = "",
        lastClass: Int = 0,
        lastSubjectKey: String = "",
        lastAdhyayNumber: Int = 0,
        lastTabIndex: Int = 0,
    ): Result<Unit> {
        var path = "$COL_USERS/unauthenticated"
        return try {
            val uid = requireUserId()
            val firestore = requireDb()
            val docRef = firestore.collection(COL_USERS).document(uid)
            path = docRef.path
            val existing = docRef.get().await()
            val cleanName = displayName.trim().take(80).ifEmpty { "Student" }
            val cleanClass = if (studentClass == 11) 11 else 12

            if (existing.exists()) {
                val updates = mutableMapOf<String, Any>(
                    "displayName" to cleanName,
                    "studentClass" to cleanClass,
                    "studentRoll" to studentRoll.trim().take(40),
                    "lastClass" to lastClass.takeIf { it == 11 || it == 12 }.let { it ?: 0 },
                    "lastSubjectKey" to lastSubjectKey.take(64),
                    "lastAdhyayNumber" to lastAdhyayNumber.coerceIn(0, 500),
                    "lastTabIndex" to lastTabIndex.coerceIn(0, 5),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                docRef.update(updates).await()
            } else {
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to cleanName,
                    "studentClass" to cleanClass,
                    "studentRoll" to studentRoll.trim().take(40),
                    "lastClass" to lastClass.takeIf { it == 11 || it == 12 }.let { it ?: 0 },
                    "lastSubjectKey" to lastSubjectKey.take(64),
                    "lastAdhyayNumber" to lastAdhyayNumber.coerceIn(0, 500),
                    "lastTabIndex" to lastTabIndex.coerceIn(0, 5),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- ADMIN PUBLISH MUTATIONS (Result<Unit>, No @DocumentId `id` field) ---

    suspend fun upsertCustomSubject(subject: CustomSubject): Result<Unit> {
        val docId = sanitizeId(subject.key)
        val path = "$COL_SUBJECTS/$docId"
        return try {
            val uid = requireUserId()
            val docRef = requireDb().collection(COL_SUBJECTS).document(docId)
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "subjectKey" to docId.take(64),
                        "titleHi" to subject.titleHi.trim().take(120),
                        "titleEn" to subject.titleEn.trim().take(120),
                        "subtitleHi" to subject.subtitleHi.trim().take(200),
                        "subtitleEn" to subject.subtitleEn.trim().take(200),
                        "classFilter" to subject.classFilter.takeIf { it in listOf(0, 11, 12) }.let { it ?: 0 },
                        "accentKey" to subject.accentKey.trim().take(24).ifEmpty { "teal" },
                        "published" to true,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "ownerId" to uid,
                        "subjectKey" to docId.take(64),
                        "titleHi" to subject.titleHi.trim().take(120),
                        "titleEn" to subject.titleEn.trim().take(120),
                        "subtitleHi" to subject.subtitleHi.trim().take(200),
                        "subtitleEn" to subject.subtitleEn.trim().take(200),
                        "classFilter" to subject.classFilter.takeIf { it in listOf(0, 11, 12) }.let { it ?: 0 },
                        "accentKey" to subject.accentKey.trim().take(24).ifEmpty { "teal" },
                        "published" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteCustomSubject(subjectKey: String): Result<Unit> {
        val docId = sanitizeId(subjectKey)
        val path = "$COL_SUBJECTS/$docId"
        return try {
            requireUserId()
            requireDb().collection(COL_SUBJECTS).document(docId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    private fun chapterToFirestoreMap(chapter: ChapterContent, safeSubjectKey: String): MutableMap<String, Any> {
        val noteMaps = chapter.notes.take(20).map { note ->
            mapOf(
                "headingHi" to note.headingHi.take(160),
                "headingEn" to note.headingEn.take(160),
                "pointsHi" to note.pointsHi.take(40).map { it.take(500) },
                "pointsEn" to note.pointsEn.take(40).map { it.take(500) },
            )
        }
        val shabdarthMaps = chapter.shabdarth.take(60).map { s ->
            mapOf(
                "word" to s.word.take(120),
                "meaningHi" to s.meaningHi.take(400),
                "meaningEn" to s.meaningEn.take(400),
            )
        }
        val defMaps = chapter.keyDefinitions.take(60).map { d ->
            mapOf(
                "termHi" to d.termHi.take(160),
                "termEn" to d.termEn.take(160),
                "meaningHi" to d.meaningHi.take(800),
                "meaningEn" to d.meaningEn.take(800),
            )
        }
        val tableMaps = chapter.tables.take(20).map { t ->
            mapOf(
                "titleHi" to t.titleHi.take(160),
                "titleEn" to t.titleEn.take(160),
                "headersHi" to t.headersHi.take(10).map { it.take(120) },
                "headersEn" to t.headersEn.take(10).map { it.take(120) },
                // Wrap row arrays in maps because Firestore disallows nested arrays
                "rowsHi" to t.rowsHi.take(40).map { row -> mapOf("cells" to row.take(10).map { it.take(300) }) },
                "rowsEn" to t.rowsEn.take(40).map { row -> mapOf("cells" to row.take(10).map { it.take(300) }) },
            )
        }
        val iqMaps = chapter.importantQuestions.take(100).map { q ->
            mapOf(
                "marks" to q.marks.coerceIn(1, 10),
                "questionHi" to q.questionHi.take(600),
                "questionEn" to q.questionEn.take(600),
                "answerHi" to q.answerHi.take(2500),
                "answerEn" to q.answerEn.take(2500),
            )
        }
        val quizMaps = chapter.quiz.take(150).map { q ->
            mapOf(
                "id" to q.id,
                "questionHi" to q.questionHi.take(600),
                "questionEn" to q.questionEn.take(600),
                "optionsHi" to q.optionsHi.take(4).map { it.take(250) },
                "optionsEn" to q.optionsEn.take(4).map { it.take(250) },
                "correctIndex" to q.correctIndex.coerceIn(0, 3),
                "explanationHi" to q.explanationHi.take(600),
                "explanationEn" to q.explanationEn.take(600),
            )
        }
        return mutableMapOf(
            "classNumber" to if (chapter.classNumber == 11) 11 else 12,
            "subjectKey" to safeSubjectKey,
            "adhyayNumber" to chapter.adhyayNumber.coerceIn(1, 500),
            "labelHi" to chapter.labelHi.take(60),
            "labelEn" to chapter.labelEn.take(60),
            "bookHi" to chapter.bookHi.take(120),
            "bookEn" to chapter.bookEn.take(120),
            "sectionHi" to chapter.sectionHi.take(120),
            "sectionEn" to chapter.sectionEn.take(120),
            "authorHi" to chapter.authorHi.take(120),
            "authorEn" to chapter.authorEn.take(120),
            "titleHi" to chapter.titleHi.take(200),
            "titleEn" to chapter.titleEn.take(200),
            "subtitleHi" to chapter.subtitleHi.take(240),
            "subtitleEn" to chapter.subtitleEn.take(240),
            "summaryHi" to chapter.summaryHi.take(4000),
            "summaryEn" to chapter.summaryEn.take(4000),
            "bhavarthHi" to chapter.bhavarthHi.take(4000),
            "bhavarthEn" to chapter.bhavarthEn.take(4000),
            "shabdarth" to shabdarthMaps,
            "keyDefinitions" to defMaps,
            "notes" to noteMaps,
            "tables" to tableMaps,
            "importantQuestions" to iqMaps,
            "quiz" to quizMaps,
            "published" to true,
            "updatedAt" to FieldValue.serverTimestamp(),
        )
    }

    suspend fun upsertCustomChapter(chapter: ChapterContent): Result<Unit> {
        val safeSubjectKey = sanitizeId(chapter.subjectKey).take(64)
        val docId = sanitizeId("c${chapter.classNumber}_${safeSubjectKey}_${chapter.adhyayNumber}")
        val path = "$COL_CHAPTERS/$docId"
        return try {
            val uid = requireUserId()
            val docRef = requireDb().collection(COL_CHAPTERS).document(docId)
            val existing = docRef.get().await()
            val common = chapterToFirestoreMap(chapter, safeSubjectKey)
            if (existing.exists()) {
                docRef.update(common).await()
            } else {
                common["ownerId"] = uid
                common["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(common).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteCustomChapter(uniqueKey: String): Result<Unit> {
        val docId = sanitizeId(uniqueKey)
        val path = "$COL_CHAPTERS/$docId"
        return try {
            requireUserId()
            requireDb().collection(COL_CHAPTERS).document(docId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertChapterOverlay(chapterKey: String, overlay: ChapterOverlay): Result<Unit> {
        val docId = sanitizeId(chapterKey)
        val path = "$COL_OVERLAYS/$docId"
        return try {
            val uid = requireUserId()
            val docRef = requireDb().collection(COL_OVERLAYS).document(docId)
            val existing = docRef.get().await()
            val notesList = overlay.extraNotes.take(50).map { note ->
                mapOf(
                    "headingHi" to note.headingHi.take(160),
                    "headingEn" to note.headingEn.take(160),
                    "pointsHi" to note.pointsHi.take(40).map { it.take(500) },
                    "pointsEn" to note.pointsEn.take(40).map { it.take(500) },
                )
            }
            val questionsList = overlay.extraQuestions.take(100).map { q ->
                mapOf(
                    "marks" to q.marks.coerceIn(1, 10),
                    "questionHi" to q.questionHi.take(500),
                    "questionEn" to q.questionEn.take(500),
                    "answerHi" to q.answerHi.take(2000),
                    "answerEn" to q.answerEn.take(2000),
                )
            }
            val quizList = overlay.extraQuiz.take(100).map { q ->
                mapOf(
                    "id" to q.id,
                    "questionHi" to q.questionHi.take(500),
                    "questionEn" to q.questionEn.take(500),
                    "optionsHi" to q.optionsHi.take(4).map { it.take(200) },
                    "optionsEn" to q.optionsEn.take(4).map { it.take(200) },
                    "correctIndex" to q.correctIndex.coerceIn(0, 3),
                    "explanationHi" to q.explanationHi.take(500),
                    "explanationEn" to q.explanationEn.take(500),
                )
            }
            val payload = mutableMapOf<String, Any>(
                "chapterKey" to docId.take(80),
                "extraNotes" to notesList,
                "extraQuestions" to questionsList,
                "extraQuiz" to quizList,
                "published" to true,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (existing.exists()) {
                docRef.update(payload).await()
            } else {
                payload["ownerId"] = uid
                payload["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteChapterOverlay(chapterKey: String): Result<Unit> {
        val docId = sanitizeId(chapterKey)
        val path = "$COL_OVERLAYS/$docId"
        return try {
            requireUserId()
            requireDb().collection(COL_OVERLAYS).document(docId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertNotice(notice: AdminNotice): Result<Unit> {
        val docId = sanitizeId(notice.id)
        val path = "$COL_NOTICES/$docId"
        return try {
            val uid = requireUserId()
            val docRef = requireDb().collection(COL_NOTICES).document(docId)
            val existing = docRef.get().await()
            val payload = mutableMapOf<String, Any>(
                "titleHi" to notice.titleHi.trim().take(160),
                "titleEn" to notice.titleEn.trim().take(160),
                "messageHi" to notice.messageHi.trim().take(1500),
                "messageEn" to notice.messageEn.trim().take(1500),
                "classFilter" to notice.classFilter.takeIf { it in listOf(0, 11, 12) }.let { it ?: 0 },
                "published" to true,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (existing.exists()) {
                docRef.update(payload).await()
            } else {
                payload["ownerId"] = uid
                payload["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(payload, SetOptions.merge()).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteNotice(noticeId: String): Result<Unit> {
        val docId = sanitizeId(noticeId)
        val path = "$COL_NOTICES/$docId"
        return try {
            requireUserId()
            requireDb().collection(COL_NOTICES).document(docId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun pushLocalStoreToCloud(store: AdminCustomStore): Result<Int> {
        return try {
            requireUserId()
            var pushed = 0
            var failed = 0
            var firstError: Throwable? = null
            fun record(res: Result<Unit>) {
                if (res.isSuccess) {
                    pushed++
                } else {
                    failed++
                    if (firstError == null) firstError = res.exceptionOrNull()
                }
            }
            for (subj in store.customSubjects) {
                record(upsertCustomSubject(subj))
            }
            for (chapter in store.customChapters) {
                record(upsertCustomChapter(chapter))
            }
            for ((key, overlay) in store.chapterOverlays) {
                record(upsertChapterOverlay(key, overlay))
            }
            for (notice in store.notices) {
                record(upsertNotice(notice))
            }
            if (failed > 0) {
                val reason = firstError?.message ?: "Unknown upload error"
                Result.failure(IllegalStateException("$pushed uploaded, $failed failed: $reason"))
            } else {
                Result.success(pushed)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun syncBundledChaptersToCloud(
        chapters: List<ChapterContent>,
        onProgress: (done: Int, total: Int) -> Unit = { _, _ -> },
    ): Result<Int> {
        return try {
            val uid = requireUserId()
            val firestore = requireDb()
            val existingIds = firestore.collection(COL_CHAPTERS)
                .whereEqualTo("published", true)
                .get()
                .await()
                .documents
                .map { it.id }
                .toSet()

            var synced = 0
            val total = chapters.size
            for (chunk in chapters.chunked(20)) {
                val batch = firestore.batch()
                for (chapter in chunk) {
                    val safeSubjectKey = sanitizeId(chapter.subjectKey).take(64)
                    val docId = sanitizeId("c${chapter.classNumber}_${safeSubjectKey}_${chapter.adhyayNumber}")
                    val docRef = firestore.collection(COL_CHAPTERS).document(docId)
                    val common = chapterToFirestoreMap(chapter, safeSubjectKey)
                    if (docId in existingIds) {
                        batch.update(docRef, common)
                    } else {
                        common["ownerId"] = uid
                        common["createdAt"] = FieldValue.serverTimestamp()
                        batch.set(docRef, common)
                    }
                }
                batch.commit().await()
                synced += chunk.size
                onProgress(synced, total)
            }
            Result.success(synced)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, COL_CHAPTERS)
            Result.failure(e)
        }
    }

    // --- SAFE DESERIALIZATION HELPERS ---

    private fun findFirestoreError(error: Throwable): FirebaseFirestoreException? =
        generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()

    private fun DocumentSnapshot.toCustomSubject(): CustomSubject? {
        val key = getString("subjectKey").orEmpty().ifBlank { id }
        val titleHi = getString("titleHi").orEmpty()
        val titleEn = getString("titleEn").orEmpty()
        if (key.isBlank() || (titleHi.isBlank() && titleEn.isBlank())) return null
        return CustomSubject(
            key = key,
            titleHi = titleHi.ifBlank { titleEn },
            titleEn = titleEn.ifBlank { titleHi },
            subtitleHi = getString("subtitleHi").orEmpty(),
            subtitleEn = getString("subtitleEn").orEmpty(),
            classFilter = (get("classFilter") as? Number)?.toInt() ?: 0,
            accentKey = getString("accentKey").orEmpty().ifBlank { "teal" },
            createdAtMs = getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?.toDate()?.time ?: 0L,
        )
    }

    private fun DocumentSnapshot.toChapterContent(): ChapterContent? {
        val classNum = (get("classNumber") as? Number)?.toInt() ?: return null
        val subjectKey = getString("subjectKey").orEmpty()
        val adhyayNum = (get("adhyayNumber") as? Number)?.toInt() ?: return null
        val titleHi = getString("titleHi").orEmpty()
        val titleEn = getString("titleEn").orEmpty()
        if (subjectKey.isBlank() || (titleHi.isBlank() && titleEn.isBlank())) return null

        val rawNotes = (get("notes") as? List<*>).orEmpty()
        val notes = rawNotes.mapNotNull { it.toNoteSection() }

        val shabdarth = (get("shabdarth") as? List<*>).orEmpty().mapNotNull { raw ->
            val m = raw as? Map<*, *> ?: return@mapNotNull null
            val word = (m["word"] as? String).orEmpty()
            if (word.isBlank()) return@mapNotNull null
            ShabdarthItem(
                word = word,
                meaningHi = (m["meaningHi"] as? String).orEmpty(),
                meaningEn = (m["meaningEn"] as? String).orEmpty(),
            )
        }

        val keyDefs = (get("keyDefinitions") as? List<*>).orEmpty().mapNotNull { raw ->
            val m = raw as? Map<*, *> ?: return@mapNotNull null
            val tHi = (m["termHi"] as? String).orEmpty()
            val tEn = (m["termEn"] as? String).orEmpty()
            if (tHi.isBlank() && tEn.isBlank()) return@mapNotNull null
            DefinitionItem(
                termHi = tHi.ifBlank { tEn },
                termEn = tEn.ifBlank { tHi },
                meaningHi = (m["meaningHi"] as? String).orEmpty(),
                meaningEn = (m["meaningEn"] as? String).orEmpty(),
            )
        }

        val tables = (get("tables") as? List<*>).orEmpty().mapNotNull { raw ->
            val m = raw as? Map<*, *> ?: return@mapNotNull null
            val headersHi = (m["headersHi"] as? List<*>).orEmpty().mapNotNull { it as? String }
            val headersEn = (m["headersEn"] as? List<*>).orEmpty().mapNotNull { it as? String }
            val rowsHi = (m["rowsHi"] as? List<*>).orEmpty().mapNotNull { rowObj ->
                val cells = (rowObj as? Map<*, *>)?.get("cells") as? List<*> ?: rowObj as? List<*>
                cells?.map { it?.toString().orEmpty() }
            }
            val rowsEn = (m["rowsEn"] as? List<*>).orEmpty().mapNotNull { rowObj ->
                val cells = (rowObj as? Map<*, *>)?.get("cells") as? List<*> ?: rowObj as? List<*>
                cells?.map { it?.toString().orEmpty() }
            }
            DataTable(
                titleHi = (m["titleHi"] as? String).orEmpty(),
                titleEn = (m["titleEn"] as? String).orEmpty(),
                headersHi = headersHi,
                headersEn = if (headersEn.isNotEmpty()) headersEn else headersHi,
                rowsHi = rowsHi,
                rowsEn = if (rowsEn.isNotEmpty()) rowsEn else rowsHi,
            )
        }

        val importantQuestions = (get("importantQuestions") as? List<*>).orEmpty().mapNotNull { raw ->
            val m = raw as? Map<*, *> ?: return@mapNotNull null
            ExamQuestion(
                marks = (m["marks"] as? Number)?.toInt() ?: 3,
                questionHi = (m["questionHi"] as? String).orEmpty(),
                questionEn = (m["questionEn"] as? String).orEmpty(),
                answerHi = (m["answerHi"] as? String).orEmpty(),
                answerEn = (m["answerEn"] as? String).orEmpty(),
            )
        }

        val quiz = (get("quiz") as? List<*>).orEmpty().mapNotNull { raw ->
            val m = raw as? Map<*, *> ?: return@mapNotNull null
            val optsHi = (m["optionsHi"] as? List<*>).orEmpty().mapNotNull { it as? String }
            val optsEn = (m["optionsEn"] as? List<*>).orEmpty().mapNotNull { it as? String }
            if (optsHi.size < 4 && optsEn.size < 4) return@mapNotNull null
            val finalHi = if (optsHi.size >= 4) optsHi.take(4) else optsEn.take(4)
            val finalEn = if (optsEn.size >= 4) optsEn.take(4) else optsHi.take(4)
            QuizQuestion(
                id = (m["id"] as? Number)?.toInt() ?: 0,
                questionHi = (m["questionHi"] as? String).orEmpty(),
                questionEn = (m["questionEn"] as? String).orEmpty(),
                optionsHi = finalHi,
                optionsEn = finalEn,
                correctIndex = ((m["correctIndex"] as? Number)?.toInt() ?: 0).coerceIn(0, 3),
                explanationHi = (m["explanationHi"] as? String).orEmpty(),
                explanationEn = (m["explanationEn"] as? String).orEmpty(),
            )
        }

        val presentFields = buildList {
            if (contains("summaryHi")) add("summaryHi")
            if (contains("summaryEn")) add("summaryEn")
            if (contains("bhavarthHi")) add("bhavarthHi")
            if (contains("bhavarthEn")) add("bhavarthEn")
            if (contains("shabdarth")) add("shabdarth")
            if (contains("keyDefinitions")) add("keyDefinitions")
            if (contains("notes")) add("notes")
            if (contains("tables")) add("tables")
            if (contains("importantQuestions")) add("importantQuestions")
            if (contains("quiz")) add("quiz")
        }

        return ChapterContent(
            classNumber = classNum,
            subjectKey = subjectKey,
            adhyayNumber = adhyayNum,
            labelHi = getString("labelHi").orEmpty().ifBlank { "अध्याय $adhyayNum" },
            labelEn = getString("labelEn").orEmpty().ifBlank { "Chapter $adhyayNum" },
            bookHi = getString("bookHi").orEmpty(),
            bookEn = getString("bookEn").orEmpty(),
            sectionHi = getString("sectionHi").orEmpty(),
            sectionEn = getString("sectionEn").orEmpty(),
            authorHi = getString("authorHi").orEmpty(),
            authorEn = getString("authorEn").orEmpty(),
            titleHi = titleHi.ifBlank { titleEn },
            titleEn = titleEn.ifBlank { titleHi },
            subtitleHi = getString("subtitleHi").orEmpty(),
            subtitleEn = getString("subtitleEn").orEmpty(),
            summaryHi = getString("summaryHi").orEmpty(),
            summaryEn = getString("summaryEn").orEmpty(),
            bhavarthHi = getString("bhavarthHi").orEmpty(),
            bhavarthEn = getString("bhavarthEn").orEmpty(),
            shabdarth = shabdarth,
            keyDefinitions = keyDefs,
            notes = notes,
            tables = tables,
            importantQuestions = importantQuestions,
            quiz = quiz,
            cloudFields = presentFields,
        )
    }

    private fun DocumentSnapshot.toChapterOverlay(): ChapterOverlay? {
        val notes = (get("extraNotes") as? List<*>).orEmpty().mapNotNull { it.toNoteSection() }
        val questions = (get("extraQuestions") as? List<*>).orEmpty().mapNotNull { raw ->
            val m = raw as? Map<*, *> ?: return@mapNotNull null
            ExamQuestion(
                marks = (m["marks"] as? Number)?.toInt() ?: 3,
                questionHi = (m["questionHi"] as? String).orEmpty(),
                questionEn = (m["questionEn"] as? String).orEmpty(),
                answerHi = (m["answerHi"] as? String).orEmpty(),
                answerEn = (m["answerEn"] as? String).orEmpty(),
            )
        }
        val quiz = (get("extraQuiz") as? List<*>).orEmpty().mapNotNull { raw ->
            val m = raw as? Map<*, *> ?: return@mapNotNull null
            val optsHi = (m["optionsHi"] as? List<*>).orEmpty().mapNotNull { it as? String }
            val optsEn = (m["optionsEn"] as? List<*>).orEmpty().mapNotNull { it as? String }
            if (optsHi.size < 4 && optsEn.size < 4) return@mapNotNull null
            val finalHi = if (optsHi.size >= 4) optsHi.take(4) else optsEn.take(4)
            val finalEn = if (optsEn.size >= 4) optsEn.take(4) else optsHi.take(4)
            QuizQuestion(
                id = (m["id"] as? Number)?.toInt() ?: 0,
                questionHi = (m["questionHi"] as? String).orEmpty(),
                questionEn = (m["questionEn"] as? String).orEmpty(),
                optionsHi = finalHi,
                optionsEn = finalEn,
                correctIndex = ((m["correctIndex"] as? Number)?.toInt() ?: 0).coerceIn(0, 3),
                explanationHi = (m["explanationHi"] as? String).orEmpty(),
                explanationEn = (m["explanationEn"] as? String).orEmpty(),
            )
        }
        return ChapterOverlay(
            extraNotes = notes,
            extraQuestions = questions,
            extraQuiz = quiz,
        )
    }

    private fun DocumentSnapshot.toAdminNotice(): AdminNotice? {
        val titleHi = getString("titleHi").orEmpty()
        val titleEn = getString("titleEn").orEmpty()
        val msgHi = getString("messageHi").orEmpty()
        val msgEn = getString("messageEn").orEmpty()
        if (titleHi.isBlank() && titleEn.isBlank()) return null
        return AdminNotice(
            id = id,
            titleHi = titleHi.ifBlank { titleEn },
            titleEn = titleEn.ifBlank { titleHi },
            messageHi = msgHi.ifBlank { msgEn },
            messageEn = msgEn.ifBlank { msgHi },
            classFilter = (get("classFilter") as? Number)?.toInt() ?: 0,
            createdAtMs = getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?.toDate()?.time ?: 0L,
        )
    }

    private fun Any?.toNoteSection(): NoteSection? {
        val m = this as? Map<*, *> ?: return null
        val hHi = (m["headingHi"] as? String).orEmpty()
        val hEn = (m["headingEn"] as? String).orEmpty()
        val pHi = (m["pointsHi"] as? List<*>).orEmpty().mapNotNull { it as? String }
        val pEn = (m["pointsEn"] as? List<*>).orEmpty().mapNotNull { it as? String }
        if (hHi.isBlank() && hEn.isBlank() && pHi.isEmpty() && pEn.isEmpty()) return null
        return NoteSection(
            headingHi = hHi.ifBlank { hEn },
            headingEn = hEn.ifBlank { hHi },
            pointsHi = if (pHi.isNotEmpty()) pHi else pEn,
            pointsEn = if (pEn.isNotEmpty()) pEn else pHi,
        )
    }
}
