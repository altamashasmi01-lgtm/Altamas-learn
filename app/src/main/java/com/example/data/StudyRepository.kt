package com.example.data

import android.content.Context
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class StudyRepository(private val context: Context) {

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val catalogAdapter = moshi.adapter(CatalogWrapper::class.java)
    private val chapterAdapter = moshi.adapter(ChapterContent::class.java)
    private val adminStoreAdapter = moshi.adapter(AdminCustomStore::class.java).indent("  ")

    private var cachedBundledCatalog: List<ChapterMeta>? = null
    private val chapterCache = mutableMapOf<String, ChapterContent>()

    private val customFile: File
        get() = File(context.filesDir, CUSTOM_STORE_FILENAME)

    private fun readCustomStore(): AdminCustomStore {
        if (!customFile.exists()) return AdminCustomStore()
        return runCatching {
            val raw = customFile.readText()
            adminStoreAdapter.fromJson(raw) ?: AdminCustomStore()
        }.getOrDefault(AdminCustomStore())
    }

    private fun writeCustomStore(store: AdminCustomStore) {
        runCatching {
            customFile.writeText(adminStoreAdapter.toJson(store))
        }
        chapterCache.clear()
    }

    private fun loadBundledCatalog(): List<ChapterMeta> {
        cachedBundledCatalog?.let { return it }
        val json = context.assets.open("src/data/catalog.json").bufferedReader().use { it.readText() }
        val parsed = catalogAdapter.fromJson(json)?.chapters.orEmpty()
        cachedBundledCatalog = parsed
        return parsed
    }

    suspend fun loadCatalog(): List<ChapterMeta> = withContext(Dispatchers.IO) {
        val bundled = loadBundledCatalog()
        val store = readCustomStore()

        val updatedBundled = bundled.map { meta ->
            val overlay = store.chapterOverlays[meta.uniqueKey()]
            if (overlay == null) meta
            else meta.copy(
                quizCount = meta.quizCount + overlay.extraQuiz.size,
                questionCount = meta.questionCount + overlay.extraQuestions.size,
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

        // Merge: if a custom chapter shares the same uniqueKey, custom overrides or appends cleanly
        val merged = (updatedBundled + customMetas)
            .distinctBy { it.uniqueKey() }
            .sortedWith(compareBy<ChapterMeta> { it.classNumber }.thenBy { it.subjectKey }.thenBy { it.adhyayNumber })

        merged
    }

    suspend fun loadChapter(meta: ChapterMeta): ChapterContent? = withContext(Dispatchers.IO) {
        val cacheKey = meta.uniqueKey()
        chapterCache[cacheKey]?.let { return@withContext it }

        val store = readCustomStore()
        val base: ChapterContent? = if (meta.assetPath.startsWith("custom://")) {
            store.customChapters.firstOrNull {
                "c${it.classNumber}_${it.subjectKey}_${it.adhyayNumber}" == cacheKey
            }
        } else {
            val json = runCatching {
                context.assets.open(meta.assetPath).bufferedReader().use { it.readText() }
            }.getOrNull()
            json?.let { chapterAdapter.fromJson(it) }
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
            chapterCache[cacheKey] = finalContent
        }
        finalContent
    }

    suspend fun loadNotices(): List<AdminNotice> = withContext(Dispatchers.IO) {
        readCustomStore().notices.sortedByDescending { it.createdAtMs }
    }

    suspend fun loadCustomStoreSnapshot(): AdminCustomStore = withContext(Dispatchers.IO) {
        readCustomStore()
    }

    suspend fun getChapterOverlay(uniqueKey: String): ChapterOverlay? = withContext(Dispatchers.IO) {
        readCustomStore().chapterOverlays[uniqueKey]
    }

    suspend fun saveCloudCacheSnapshot(
        subjects: List<CustomSubject>? = null,
        chapters: List<ChapterContent>? = null,
        overlays: Map<String, ChapterOverlay>? = null,
        notices: List<AdminNotice>? = null,
    ) = withContext(Dispatchers.IO) {
        val current = readCustomStore()
        val updated = current.copy(
            customSubjects = subjects ?: current.customSubjects,
            customChapters = chapters ?: current.customChapters,
            chapterOverlays = overlays ?: current.chapterOverlays,
            notices = notices ?: current.notices,
        )
        writeCustomStore(updated)
    }

    suspend fun addCustomSubject(subject: CustomSubject) = withContext(Dispatchers.IO) {
        val store = readCustomStore()
        val filtered = store.customSubjects.filterNot { it.key == subject.key }
        writeCustomStore(store.copy(customSubjects = filtered + subject))
    }

    suspend fun deleteCustomSubject(subjectKey: String) = withContext(Dispatchers.IO) {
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

    suspend fun addCustomChapter(chapter: ChapterContent) = withContext(Dispatchers.IO) {
        val store = readCustomStore()
        val targetKey = "c${chapter.classNumber}_${chapter.subjectKey}_${chapter.adhyayNumber}"
        val filtered = store.customChapters.filterNot {
            "c${it.classNumber}_${it.subjectKey}_${it.adhyayNumber}" == targetKey
        }
        writeCustomStore(store.copy(customChapters = filtered + chapter))
    }

    suspend fun deleteCustomChapter(uniqueKey: String) = withContext(Dispatchers.IO) {
        val store = readCustomStore()
        val filtered = store.customChapters.filterNot {
            "c${it.classNumber}_${it.subjectKey}_${it.adhyayNumber}" == uniqueKey
        }
        val updatedOverlays = store.chapterOverlays.toMutableMap().apply { remove(uniqueKey) }
        writeCustomStore(store.copy(customChapters = filtered, chapterOverlays = updatedOverlays))
    }

    suspend fun addNoteToChapter(uniqueKey: String, note: NoteSection) = withContext(Dispatchers.IO) {
        val store = readCustomStore()
        val existing = store.chapterOverlays[uniqueKey] ?: ChapterOverlay()
        val updated = existing.copy(extraNotes = existing.extraNotes + note)
        val map = store.chapterOverlays.toMutableMap().apply { put(uniqueKey, updated) }
        writeCustomStore(store.copy(chapterOverlays = map))
    }

    suspend fun addQuestionToChapter(uniqueKey: String, question: ExamQuestion) = withContext(Dispatchers.IO) {
        val store = readCustomStore()
        val existing = store.chapterOverlays[uniqueKey] ?: ChapterOverlay()
        val updated = existing.copy(extraQuestions = existing.extraQuestions + question)
        val map = store.chapterOverlays.toMutableMap().apply { put(uniqueKey, updated) }
        writeCustomStore(store.copy(chapterOverlays = map))
    }

    suspend fun addQuizToChapter(uniqueKey: String, quiz: QuizQuestion) = withContext(Dispatchers.IO) {
        val store = readCustomStore()
        val existing = store.chapterOverlays[uniqueKey] ?: ChapterOverlay()
        val updated = existing.copy(extraQuiz = existing.extraQuiz + quiz)
        val map = store.chapterOverlays.toMutableMap().apply { put(uniqueKey, updated) }
        writeCustomStore(store.copy(chapterOverlays = map))
    }

    suspend fun clearChapterOverlay(uniqueKey: String) = withContext(Dispatchers.IO) {
        val store = readCustomStore()
        val map = store.chapterOverlays.toMutableMap().apply { remove(uniqueKey) }
        writeCustomStore(store.copy(chapterOverlays = map))
    }

    suspend fun addNotice(notice: AdminNotice) = withContext(Dispatchers.IO) {
        val store = readCustomStore()
        writeCustomStore(store.copy(notices = listOf(notice) + store.notices))
    }

    suspend fun deleteNotice(id: String) = withContext(Dispatchers.IO) {
        val store = readCustomStore()
        writeCustomStore(store.copy(notices = store.notices.filterNot { it.id == id }))
    }

    suspend fun exportCustomStoreJson(): String = withContext(Dispatchers.IO) {
        adminStoreAdapter.toJson(readCustomStore())
    }

    companion object {
        private const val CUSTOM_STORE_FILENAME = "admin_custom_content.json"
    }
}
