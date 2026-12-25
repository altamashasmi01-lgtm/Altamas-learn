package com.example.data

import android.content.Context
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class StudyRepository(private val context: Context) {

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val catalogAdapter = moshi.adapter(CatalogWrapper::class.java)
    private val chapterAdapter = moshi.adapter(ChapterContent::class.java)

    private var cachedCatalog: List<ChapterMeta>? = null
    private val chapterCache = mutableMapOf<String, ChapterContent>()

    suspend fun loadCatalog(): List<ChapterMeta> = withContext(Dispatchers.IO) {
        cachedCatalog?.let { return@withContext it }
        val json = context.assets.open("src/data/catalog.json").bufferedReader().use { it.readText() }
        val parsed = catalogAdapter.fromJson(json)?.chapters.orEmpty()
        cachedCatalog = parsed
        parsed
    }

    suspend fun loadChapter(meta: ChapterMeta): ChapterContent? = withContext(Dispatchers.IO) {
        chapterCache[meta.assetPath]?.let { return@withContext it }
        val json = runCatching {
            context.assets.open(meta.assetPath).bufferedReader().use { it.readText() }
        }.getOrNull() ?: return@withContext null
        val content = chapterAdapter.fromJson(json)
        if (content != null) {
            chapterCache[meta.assetPath] = content
        }
        content
    }
}
