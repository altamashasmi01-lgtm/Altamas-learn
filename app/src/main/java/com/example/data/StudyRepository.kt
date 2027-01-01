package com.example.data

import android.content.Context
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File

class StudyRepository(private val context: Context) {

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val catalogAdapter = moshi.adapter(CatalogWrapper::class.java)
    private val chapterAdapter = moshi.adapter(ChapterContent::class.java)
    private val adminStoreAdapter = moshi.adapter(AdminCustomStore::class.java)
    private val exportStoreAdapter = moshi.adapter(AdminCustomStore::class.java).indent("  ")

    private var cachedBundledCatalog: List<ChapterMeta>? = null
    private var cachedCustomStore: AdminCustomStore? = null
    private val chapterCache = mutableMapOf<String, ChapterContent>()
    private val storeMutex = Mutex()

    data class CatalogSnapshot(
        val catalog: List<ChapterMeta>,
        val notices: List<AdminNotice>,
        val customStore: AdminCustomStore,
    )

    private val customFile: File
        get() = File(context.filesDir, CUSTOM_STORE_FILENAME)

    private fun readCustomStore(): AdminCustomStore {
        cachedCustomStore?.let { return it }
        val loaded = if (!customFile.exists()) {
            AdminCustomStore()
        } else {
            runCatching {
                val raw = customFile.readText()
                adminStoreAdapter.fromJson(raw) ?: AdminCustomStore()
            }.getOrDefault(AdminCustomStore())
        }
        cachedCustomStore = loaded
        return loaded
    }

    private fun writeCustomStore(store: AdminCustomStore, invalidateChapterCache: Boolean = true) {
        cachedCustomStore = store
        runCatching {
            val json = adminStoreAdapter.toJson(store)
            val tmpFile = File(context.filesDir, "$CUSTOM_STORE_FILENAME.tmp")
            tmpFile.writeText(json)
            if (!tmpFile.renameTo(customFile)) {
                customFile.writeText(json)
                tmpFile.delete()
            }
        }
        if (invalidateChapterCache) {
            chapterCache.clear()
        }
    }

    private fun loadBundledCatalog(): List<ChapterMeta> {
        cachedBundledCatalog?.let { return it }
        val json = context.assets.open("src/data/catalog.json").bufferedReader().use { it.readText() }
        val parsed = catalogAdapter.fromJson(json)?.chapters.orEmpty()
        cachedBundledCatalog = parsed
        return parsed
    }

    suspend fun loadBundledCatalogOnly(): List<ChapterMeta> = withContext(Dispatchers.IO) {
        loadBundledCatalog()
    }

    suspend fun loadCatalogSnapshot(): CatalogSnapshot = withContext(Dispatchers.IO) {
        val bundled = loadBundledCatalog()
        val store = storeMutex.withLock { readCustomStore() }
        val merged = buildMergedCatalog(bundled, store)
        val sortedNotices = store.notices.sortedByDescending { it.createdAtMs }
        CatalogSnapshot(catalog = merged, notices = sortedNotices, customStore = store)
    }

    suspend fun loadCatalog(): List<ChapterMeta> = withContext(Dispatchers.IO) {
        val bundled = loadBundledCatalog()
        val store = storeMutex.withLock { readCustomStore() }
        buildMergedCatalog(bundled, store)
    }

    private fun buildMergedCatalog(bundled: List<ChapterMeta>, store: AdminCustomStore): List<ChapterMeta> {
        val cloudByKey = store.customChapters.associateBy {
            "c${it.classNumber}_${it.subjectKey}_${it.adhyayNumber}"
        }

        val updatedBundled = bundled.map { meta ->
            val key = meta.uniqueKey()
            val cloud = cloudByKey[key]
            val overlay = store.chapterOverlays[key]
            val withCloud = if (cloud != null) {
                val fields = cloud.cloudFields.toSet()
                meta.copy(
                    labelHi = cloud.labelHi.ifBlank { meta.labelHi },
                    labelEn = cloud.labelEn.ifBlank { meta.labelEn },
                    bookHi = cloud.bookHi.ifBlank { meta.bookHi },
                    bookEn = cloud.bookEn.ifBlank { meta.bookEn },
                    sectionHi = cloud.sectionHi.ifBlank { meta.sectionHi },
                    sectionEn = cloud.sectionEn.ifBlank { meta.sectionEn },
                    authorHi = cloud.authorHi.ifBlank { meta.authorHi },
                    authorEn = cloud.authorEn.ifBlank { meta.authorEn },
                    titleHi = cloud.titleHi.ifBlank { meta.titleHi },
                    titleEn = cloud.titleEn.ifBlank { meta.titleEn },
                    subtitleHi = cloud.subtitleHi.ifBlank { meta.subtitleHi },
                    subtitleEn = cloud.subtitleEn.ifBlank { meta.subtitleEn },
                    quizCount = if ("quiz" in fields) cloud.quiz.size else meta.quizCount,
                    questionCount = if ("importantQuestions" in fields) cloud.importantQuestions.size else meta.questionCount,
                )
            } else {
                meta
            }
            if (overlay == null) withCloud
            else withCloud.copy(
                quizCount = withCloud.quizCount + overlay.extraQuiz.size,
                questionCount = withCloud.questionCount + overlay.extraQuestions.size,
                isCustom = true,
            )
        }

        val customMetas = store.customChapters.map { ch ->
            val key = "c${ch.classNumber}_${ch.subjectKey}_${ch.adhyayNumber}"
            val overlay = store.chapterOverlays[key]
            ChapterMeta(
                classNumber = ch.classNumber,
                subjectKey = ch.subjectKey,
                adhyayNumber = ch.adhyayNumber,
                labelHi = ch.labelHi,
                labelEn = ch.labelEn,
                bookHi = ch.bookHi,
                bookEn = ch.bookEn,
                sectionHi = ch.sectionHi,
                sectionEn = ch.sectionEn,
                authorHi = ch.authorHi,
                authorEn = ch.authorEn,
                titleHi = ch.titleHi,
                titleEn = ch.titleEn,
                subtitleHi = ch.subtitleHi,
                subtitleEn = ch.subtitleEn,
                assetPath = "custom://$key",
                quizCount = ch.quiz.size + (overlay?.extraQuiz?.size ?: 0),
                questionCount = ch.importantQuestions.size + (overlay?.extraQuestions?.size ?: 0),
                isCustom = true,
            )
        }

        // Merge: keep bundled assetPath/counts first (with cloud text merged above), then append truly new custom chapters
        val merged = (updatedBundled + customMetas)
            .distinctBy { it.uniqueKey() }
            .sortedWith(compareBy<ChapterMeta> { it.classNumber }.thenBy { it.subjectKey }.thenBy { it.adhyayNumber })

        return merged
    }

    suspend fun loadChapter(meta: ChapterMeta): ChapterContent? = withContext(Dispatchers.IO) {
        val cacheKey = meta.uniqueKey()
        val (cached, store) = storeMutex.withLock {
            chapterCache[cacheKey] to readCustomStore()
        }
        cached?.let { return@withContext it }

        val cloudChapter = store.customChapters.firstOrNull {
            "c${it.classNumber}_${it.subjectKey}_${it.adhyayNumber}" == cacheKey
        }
        val base: ChapterContent? = if (meta.assetPath.startsWith("custom://")) {
            cloudChapter
        } else {
            val json = runCatching {
                context.assets.open(meta.assetPath).bufferedReader().use { it.readText() }
            }.getOrNull()
            val bundled = json?.let { chapterAdapter.fromJson(it) }
            if (bundled != null && cloudChapter != null) {
                val fields = cloudChapter.cloudFields.toSet()
                val hasFullFieldTracking = fields.isNotEmpty()
                bundled.copy(
                    labelHi = cloudChapter.labelHi.ifBlank { bundled.labelHi },
                    labelEn = cloudChapter.labelEn.ifBlank { bundled.labelEn },
                    bookHi = cloudChapter.bookHi.ifBlank { bundled.bookHi },
                    bookEn = cloudChapter.bookEn.ifBlank { bundled.bookEn },
                    sectionHi = cloudChapter.sectionHi.ifBlank { bundled.sectionHi },
                    sectionEn = cloudChapter.sectionEn.ifBlank { bundled.sectionEn },
                    authorHi = cloudChapter.authorHi.ifBlank { bundled.authorHi },
                    authorEn = cloudChapter.authorEn.ifBlank { bundled.authorEn },
                    titleHi = cloudChapter.titleHi.ifBlank { bundled.titleHi },
                    titleEn = cloudChapter.titleEn.ifBlank { bundled.titleEn },
                    subtitleHi = cloudChapter.subtitleHi.ifBlank { bundled.subtitleHi },
                    subtitleEn = cloudChapter.subtitleEn.ifBlank { bundled.subtitleEn },
                    summaryHi = if (hasFullFieldTracking && "summaryHi" in fields) cloudChapter.summaryHi else cloudChapter.summaryHi.ifBlank { bundled.summaryHi },
                    summaryEn = if (hasFullFieldTracking && "summaryEn" in fields) cloudChapter.summaryEn else cloudChapter.summaryEn.ifBlank { bundled.summaryEn },
                    bhavarthHi = if (hasFullFieldTracking && "bhavarthHi" in fields) cloudChapter.bhavarthHi else cloudChapter.bhavarthHi.ifBlank { bundled.bhavarthHi },
                    bhavarthEn = if (hasFullFieldTracking && "bhavarthEn" in fields) cloudChapter.bhavarthEn else cloudChapter.bhavarthEn.ifBlank { bundled.bhavarthEn },
                    shabdarth = if (hasFullFieldTracking && "shabdarth" in fields) cloudChapter.shabdarth else bundled.shabdarth,
                    keyDefinitions = if (hasFullFieldTracking && "keyDefinitions" in fields) cloudChapter.keyDefinitions else bundled.keyDefinitions,
                    notes = if (hasFullFieldTracking && "notes" in fields) cloudChapter.notes else if (cloudChapter.notes.isNotEmpty()) cloudChapter.notes else bundled.notes,
                    tables = if (hasFullFieldTracking && "tables" in fields) cloudChapter.tables else bundled.tables,
                    importantQuestions = if (hasFullFieldTracking && "importantQuestions" in fields) cloudChapter.importantQuestions else bundled.importantQuestions,
                    quiz = if (hasFullFieldTracking && "quiz" in fields) cloudChapter.quiz else bundled.quiz,
                    cloudFields = cloudChapter.cloudFields,
                )
            } else {
                bundled
            }
        }

        val overlay = store.chapterOverlays[cacheKey]
        val finalContent = if (base != null && overlay != null) {
            base.copy(
                notes = base.notes + overlay.extraNotes,
                importantQuestions = base.importantQuestions + overlay.extraQuestions,
                quiz = base.quiz + overlay.extraQuiz,
            )
        } else {
            base
        }

        if (finalContent != null) {
            storeMutex.withLock {
                chapterCache[cacheKey] = finalContent
            }
        }
        finalContent
    }

    suspend fun loadAllBundledChapters(): List<ChapterContent> = withContext(Dispatchers.IO) {
        loadBundledCatalog().mapNotNull { meta ->
            val json = runCatching {
                context.assets.open(meta.assetPath).bufferedReader().use { it.readText() }
            }.getOrNull()
            json?.let { runCatching { chapterAdapter.fromJson(it) }.getOrNull() }
        }
    }

    suspend fun loadNotices(): List<AdminNotice> = withContext(Dispatchers.IO) {
        storeMutex.withLock { readCustomStore().notices.sortedByDescending { it.createdAtMs } }
    }

    suspend fun loadCustomStoreSnapshot(): AdminCustomStore = withContext(Dispatchers.IO) {
        storeMutex.withLock { readCustomStore() }
    }

    suspend fun getChapterOverlay(uniqueKey: String): ChapterOverlay? = withContext(Dispatchers.IO) {
        storeMutex.withLock { readCustomStore().chapterOverlays[uniqueKey] }
    }

    suspend fun saveCloudCacheSnapshot(
        subjects: List<CustomSubject>? = null,
        chapters: List<ChapterContent>? = null,
        overlays: Map<String, ChapterOverlay>? = null,
        notices: List<AdminNotice>? = null,
    ): Boolean = withContext(Dispatchers.IO) {
        storeMutex.withLock {
            val current = readCustomStore()
            val updated = current.copy(
                customSubjects = subjects ?: current.customSubjects,
                customChapters = chapters ?: current.customChapters,
                chapterOverlays = overlays ?: current.chapterOverlays,
                notices = notices ?: current.notices,
            )
            if (updated == current) return@withLock false
            val chapterDataChanged =
                updated.customChapters != current.customChapters ||
                    updated.chapterOverlays != current.chapterOverlays
            writeCustomStore(updated, invalidateChapterCache = chapterDataChanged)
            true
        }
    }

    suspend fun addCustomSubject(subject: CustomSubject) = withContext(Dispatchers.IO) {
        storeMutex.withLock {
            val store = readCustomStore()
            val filtered = store.customSubjects.filterNot { it.key == subject.key }
            writeCustomStore(store.copy(customSubjects = filtered + subject))
        }
    }

    suspend fun deleteCustomSubject(subjectKey: String) = withContext(Dispatchers.IO) {
        storeMutex.withLock {
            val store = readCustomStore()
            val filteredSubjects = store.customSubjects.filterNot { it.key == subjectKey }
            val removedChapterKeys = store.customChapters
                .filter { it.subjectKey == subjectKey }
                .map { "c${it.classNumber}_${it.subjectKey}_${it.adhyayNumber}" }
                .toSet()
            val filteredChapters = store.customChapters.filterNot { it.subjectKey == subjectKey }
            val filteredOverlays = store.chapterOverlays.filterKeys { it !in removedChapterKeys }
            writeCustomStore(
                store.copy(
                    customSubjects = filteredSubjects,
                    customChapters = filteredChapters,
                    chapterOverlays = filteredOverlays,
                )
            )
        }
    }

    suspend fun addCustomChapter(chapter: ChapterContent) = withContext(Dispatchers.IO) {
        storeMutex.withLock {
            val store = readCustomStore()
            val targetKey = "c${chapter.classNumber}_${chapter.subjectKey}_${chapter.adhyayNumber}"
            val filtered = store.customChapters.filterNot {
                "c${it.classNumber}_${it.subjectKey}_${it.adhyayNumber}" == targetKey
            }
            writeCustomStore(store.copy(customChapters = filtered + chapter))
        }
    }

    /**
     * Saves a fully edited chapter into the local custom cache with all editable field flags set,
     * and clears any merged overlay for that chapter so edited items are not duplicated.
     * Returns true if an overlay existed and was folded into the saved chapter.
     */
    suspend fun saveEditedChapter(chapter: ChapterContent): Boolean = withContext(Dispatchers.IO) {
        storeMutex.withLock {
            val store = readCustomStore()
            val targetKey = "c${chapter.classNumber}_${chapter.subjectKey}_${chapter.adhyayNumber}"
            val tracked = chapter.copy(cloudFields = ALL_EDITABLE_CLOUD_FIELDS)
            val filtered = store.customChapters.filterNot {
                "c${it.classNumber}_${it.subjectKey}_${it.adhyayNumber}" == targetKey
            }
            val hadOverlay = store.chapterOverlays.containsKey(targetKey)
            val updatedOverlays = if (hadOverlay) {
                store.chapterOverlays.toMutableMap().apply { remove(targetKey) }
            } else {
                store.chapterOverlays
            }
            writeCustomStore(
                store.copy(
                    customChapters = filtered + tracked,
                    chapterOverlays = updatedOverlays,
                )
            )
            hadOverlay
        }
    }

    suspend fun deleteCustomChapter(uniqueKey: String) = withContext(Dispatchers.IO) {
        storeMutex.withLock {
            val store = readCustomStore()
            val filtered = store.customChapters.filterNot {
                "c${it.classNumber}_${it.subjectKey}_${it.adhyayNumber}" == uniqueKey
            }
            val updatedOverlays = store.chapterOverlays.toMutableMap().apply { remove(uniqueKey) }
            writeCustomStore(store.copy(customChapters = filtered, chapterOverlays = updatedOverlays))
        }
    }

    suspend fun addNoteToChapter(uniqueKey: String, note: NoteSection) = withContext(Dispatchers.IO) {
        storeMutex.withLock {
            val store = readCustomStore()
            val existing = store.chapterOverlays[uniqueKey] ?: ChapterOverlay()
            val updated = existing.copy(extraNotes = existing.extraNotes + note)
            val map = store.chapterOverlays.toMutableMap().apply { put(uniqueKey, updated) }
            writeCustomStore(store.copy(chapterOverlays = map))
        }
    }

    suspend fun addQuestionToChapter(uniqueKey: String, question: ExamQuestion) = withContext(Dispatchers.IO) {
        storeMutex.withLock {
            val store = readCustomStore()
            val existing = store.chapterOverlays[uniqueKey] ?: ChapterOverlay()
            val updated = existing.copy(extraQuestions = existing.extraQuestions + question)
            val map = store.chapterOverlays.toMutableMap().apply { put(uniqueKey, updated) }
            writeCustomStore(store.copy(chapterOverlays = map))
        }
    }

    suspend fun addQuizToChapter(uniqueKey: String, quiz: QuizQuestion) = withContext(Dispatchers.IO) {
        storeMutex.withLock {
            val store = readCustomStore()
            val existing = store.chapterOverlays[uniqueKey] ?: ChapterOverlay()
            val updated = existing.copy(extraQuiz = existing.extraQuiz + quiz)
            val map = store.chapterOverlays.toMutableMap().apply { put(uniqueKey, updated) }
            writeCustomStore(store.copy(chapterOverlays = map))
        }
    }

    suspend fun clearChapterOverlay(uniqueKey: String) = withContext(Dispatchers.IO) {
        storeMutex.withLock {
            val store = readCustomStore()
            val map = store.chapterOverlays.toMutableMap().apply { remove(uniqueKey) }
            writeCustomStore(store.copy(chapterOverlays = map))
        }
    }

    suspend fun addNotice(notice: AdminNotice) = withContext(Dispatchers.IO) {
        storeMutex.withLock {
            val store = readCustomStore()
            writeCustomStore(store.copy(notices = listOf(notice) + store.notices))
        }
    }

    suspend fun deleteNotice(id: String) = withContext(Dispatchers.IO) {
        storeMutex.withLock {
            val store = readCustomStore()
            writeCustomStore(store.copy(notices = store.notices.filterNot { it.id == id }))
        }
    }

    suspend fun exportCustomStoreJson(): String = withContext(Dispatchers.IO) {
        storeMutex.withLock { exportStoreAdapter.toJson(readCustomStore()) }
    }

    companion object {
        private const val CUSTOM_STORE_FILENAME = "admin_custom_content.json"
        val ALL_EDITABLE_CLOUD_FIELDS = listOf(
            "summaryHi",
            "summaryEn",
            "bhavarthHi",
            "bhavarthEn",
            "shabdarth",
            "keyDefinitions",
            "notes",
            "tables",
            "importantQuestions",
            "quiz",
        )
    }
}
