package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ChapterContent
import com.example.data.ChapterMeta
import com.example.data.ContinueReadingRecord
import com.example.data.PreferencesStore
import com.example.data.StudyRepository
import com.example.data.SubjectType
import com.example.ui.theme.AppThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface StudyScreen {
    data object Home : StudyScreen
    data class SubjectList(val classNumber: Int) : StudyScreen
    data class AdhyayList(val classNumber: Int, val subject: SubjectType) : StudyScreen
    data class AdhyayDetail(
        val meta: ChapterMeta,
        val initialTab: Int = 0,
    ) : StudyScreen
}

data class StudyUiState(
    val isLoadingCatalog: Boolean = true,
    val isHindi: Boolean = true,
    val themeMode: AppThemeMode = AppThemeMode.AURORA_DARK,
    val searchQuery: String = "",
    val catalog: List<ChapterMeta> = emptyList(),
    val screenStack: List<StudyScreen> = listOf(StudyScreen.Home),
    val continueReading: ContinueReadingRecord? = null,
    val activeChapter: ChapterContent? = null,
    val isLoadingChapter: Boolean = false,
    val selectedTab: Int = 0,
    val quizScores: Map<String, Int> = emptyMap(),
) {
    val currentScreen: StudyScreen
        get() = screenStack.lastOrNull() ?: StudyScreen.Home

    val continueChapterMeta: ChapterMeta?
        get() {
            val rec = continueReading ?: return null
            return catalog.firstOrNull {
                it.classNumber == rec.classNumber &&
                    it.subjectKey == rec.subjectKey &&
                    it.adhyayNumber == rec.adhyayNumber
            }
        }
}

class StudyViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = StudyRepository(application)
    private val store = PreferencesStore(application)

    private val _uiState = MutableStateFlow(
        StudyUiState(
            isHindi = store.isHindi(),
            themeMode = store.getThemeMode(),
            continueReading = store.getContinueReading(),
        )
    )
    val uiState: StateFlow<StudyUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val items = repository.loadCatalog()
            val scores = buildMap {
                for (item in items) {
                    val s = store.getBestQuizScore(item.uniqueKey())
                    if (s >= 0) put(item.uniqueKey(), s)
                }
            }
            _uiState.update {
                it.copy(
                    isLoadingCatalog = false,
                    catalog = items,
                    quizScores = scores,
                )
            }
        }
    }

    fun toggleLanguage() {
        val next = !_uiState.value.isHindi
        store.setHindi(next)
        _uiState.update { it.copy(isHindi = next) }
    }

    fun setThemeMode(mode: AppThemeMode) {
        store.setThemeMode(mode)
        _uiState.update { it.copy(themeMode = mode) }
    }

    fun cycleTheme() {
        val all = AppThemeMode.entries
        val next = all[(all.indexOf(_uiState.value.themeMode) + 1) % all.size]
        setThemeMode(next)
    }

    fun updateSearch(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun openClass(classNumber: Int) {
        pushScreen(StudyScreen.SubjectList(classNumber))
    }

    fun openSubject(classNumber: Int, subject: SubjectType) {
        pushScreen(StudyScreen.AdhyayList(classNumber, subject))
    }

    fun openChapter(meta: ChapterMeta, initialTab: Int = 0) {
        store.saveContinueReading(meta.classNumber, meta.subjectKey, meta.adhyayNumber, initialTab)
        val record = store.getContinueReading()
        _uiState.update {
            it.copy(
                screenStack = it.screenStack + StudyScreen.AdhyayDetail(meta, initialTab),
                continueReading = record,
                selectedTab = initialTab,
                activeChapter = null,
                isLoadingChapter = true,
            )
        }
        viewModelScope.launch {
            val loaded = repository.loadChapter(meta)
            _uiState.update {
                it.copy(activeChapter = loaded, isLoadingChapter = false)
            }
        }
    }

    fun resumeLastChapter() {
        val meta = _uiState.value.continueChapterMeta ?: return
        val tab = _uiState.value.continueReading?.tabIndex ?: 0
        openChapter(meta, tab)
    }

    fun selectTab(tabIndex: Int) {
        val current = _uiState.value.currentScreen
        if (current is StudyScreen.AdhyayDetail) {
            store.saveContinueReading(
                current.meta.classNumber,
                current.meta.subjectKey,
                current.meta.adhyayNumber,
                tabIndex,
            )
        }
        _uiState.update {
            it.copy(
                selectedTab = tabIndex,
                continueReading = store.getContinueReading(),
            )
        }
    }

    fun recordQuizScore(meta: ChapterMeta, score: Int) {
        val key = meta.uniqueKey()
        store.saveQuizScore(key, score)
        val best = store.getBestQuizScore(key)
        _uiState.update {
            it.copy(quizScores = it.quizScores + (key to best))
        }
    }

    fun navigateBack(): Boolean {
        val stack = _uiState.value.screenStack
        if (stack.size <= 1) return false
        _uiState.update {
            it.copy(screenStack = stack.dropLast(1))
        }
        return true
    }

    fun goHome() {
        _uiState.update {
            it.copy(screenStack = listOf(StudyScreen.Home), searchQuery = "")
        }
    }

    private fun pushScreen(screen: StudyScreen) {
        _uiState.update { it.copy(screenStack = it.screenStack + screen) }
    }
}
