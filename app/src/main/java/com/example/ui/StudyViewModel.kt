package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AdminCustomStore
import com.example.data.AdminNotice
import com.example.data.ChapterContent
import com.example.data.ChapterMeta
import com.example.data.ContinueReadingRecord
import com.example.data.ExamQuestion
import com.example.data.NoteSection
import com.example.data.PreferencesStore
import com.example.data.QuizQuestion
import com.example.data.StudyRepository
import com.example.data.SubjectType
import com.example.data.UserRole
import com.example.data.UserSession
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
    data object AdminPanel : StudyScreen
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
    val userSession: UserSession = UserSession(),
    val notices: List<AdminNotice> = emptyList(),
    val customStore: AdminCustomStore = AdminCustomStore(),
    val showLoginDialog: Boolean = false,
    val loginError: String? = null,
    val adminFeedback: String? = null,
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
            userSession = store.getUserSession(),
        )
    )
    val uiState: StateFlow<StudyUiState> = _uiState.asStateFlow()

    init {
        refreshCatalogAndCustomData()
    }

    private fun refreshCatalogAndCustomData() {
        viewModelScope.launch {
            val items = repository.loadCatalog()
            val notices = repository.loadNotices()
            val snapshot = repository.loadCustomStoreSnapshot()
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
                    notices = notices,
                    customStore = snapshot,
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

    fun openLoginDialog() {
        _uiState.update { it.copy(showLoginDialog = true, loginError = null) }
    }

    fun dismissLoginDialog() {
        _uiState.update { it.copy(showLoginDialog = false, loginError = null) }
    }

    fun clearLoginError() {
        _uiState.update { it.copy(loginError = null) }
    }

    fun loginAsStudent(name: String, studentClass: Int, studentId: String) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) {
            _uiState.update {
                it.copy(
                    loginError = if (it.isHindi) {
                        "कृपया अपना नाम दर्ज करें।"
                    } else {
                        "Please enter your name."
                    }
                )
            }
            return
        }
        store.saveStudentSession(cleanName, studentClass, studentId)
        _uiState.update {
            it.copy(
                userSession = store.getUserSession(),
                showLoginDialog = false,
                loginError = null,
            )
        }
    }

    fun loginAsAdmin(password: String, openPanelImmediately: Boolean = true) {
        if (!store.verifyAdminPassword(password)) {
            _uiState.update {
                it.copy(
                    loginError = if (it.isHindi) {
                        "गलत एडमिन पासवर्ड! कृपया सही पासवर्ड दर्ज करें।"
                    } else {
                        "Incorrect admin password! Please try again."
                    }
                )
            }
            return
        }
        store.saveAdminSession("Admin")
        _uiState.update { state ->
            val nextStack = if (openPanelImmediately && state.currentScreen !is StudyScreen.AdminPanel) {
                state.screenStack + StudyScreen.AdminPanel
            } else {
                state.screenStack
            }
            state.copy(
                userSession = store.getUserSession(),
                showLoginDialog = false,
                loginError = null,
                screenStack = nextStack,
            )
        }
    }

    fun logout() {
        store.logoutSession()
        _uiState.update { state ->
            val cleanedStack = state.screenStack.filterNot { it is StudyScreen.AdminPanel }
                .ifEmpty { listOf(StudyScreen.Home) }
            state.copy(
                userSession = UserSession(),
                showLoginDialog = false,
                loginError = null,
                screenStack = cleanedStack,
            )
        }
    }

    fun openAdminPanel() {
        if (_uiState.value.userSession.role != UserRole.ADMIN) {
            openLoginDialog()
            return
        }
        _uiState.update { state ->
            val stack = if (state.currentScreen is StudyScreen.AdminPanel) {
                state.screenStack
            } else {
                state.screenStack + StudyScreen.AdminPanel
            }
            state.copy(
                showLoginDialog = false,
                adminFeedback = null,
                screenStack = stack,
            )
        }
    }

    fun clearAdminFeedback() {
        _uiState.update { it.copy(adminFeedback = null) }
    }

    fun createCustomChapter(
        classNumber: Int,
        subject: SubjectType,
        adhyayNumber: Int,
        bookHi: String,
        bookEn: String,
        authorHi: String,
        authorEn: String,
        titleHi: String,
        titleEn: String,
        summaryHi: String,
        summaryEn: String,
        noteHeadingHi: String,
        noteHeadingEn: String,
        notePointsText: String,
    ) {
        if (_uiState.value.userSession.role != UserRole.ADMIN) return
        val cleanTitleHi = titleHi.trim().ifEmpty { titleEn.trim() }
        val cleanTitleEn = titleEn.trim().ifEmpty { titleHi.trim() }
        if (cleanTitleHi.isEmpty()) {
            _uiState.update {
                it.copy(
                    adminFeedback = if (it.isHindi) "कृपया अध्याय का शीर्षक लिखें।" else "Please enter a chapter title."
                )
            }
            return
        }
        val cleanSummaryHi = summaryHi.trim().ifEmpty { summaryEn.trim() }.ifEmpty { cleanTitleHi }
        val cleanSummaryEn = summaryEn.trim().ifEmpty { summaryHi.trim() }.ifEmpty { cleanTitleEn }

        val points = notePointsText
            .lines()
            .map { it.trim().removePrefix("•").removePrefix("-").trim() }
            .filter { it.isNotEmpty() }

        val notes = if (points.isNotEmpty() || noteHeadingHi.isNotBlank() || noteHeadingEn.isNotBlank()) {
            val hHi = noteHeadingHi.trim().ifEmpty { noteHeadingEn.trim() }.ifEmpty { "मुख्य बिंदु" }
            val hEn = noteHeadingEn.trim().ifEmpty { noteHeadingHi.trim() }.ifEmpty { "Key Points" }
            val finalPts = if (points.isNotEmpty()) points else listOf(cleanSummaryHi)
            listOf(
                NoteSection(
                    headingHi = hHi,
                    headingEn = hEn,
                    pointsHi = finalPts,
                    pointsEn = finalPts,
                )
            )
        } else {
            emptyList()
        }

        val chapter = ChapterContent(
            classNumber = classNumber,
            subjectKey = subject.key,
            adhyayNumber = adhyayNumber,
            labelHi = "अध्याय $adhyayNumber",
            labelEn = "Chapter $adhyayNumber",
            bookHi = bookHi.ifBlank { subject.titleHi },
            bookEn = bookEn.ifBlank { subject.titleEn },
            sectionHi = "एडमिन सामग्री",
            sectionEn = "Admin Addition",
            authorHi = authorHi.trim(),
            authorEn = authorEn.trim().ifEmpty { authorHi.trim() },
            titleHi = cleanTitleHi,
            titleEn = cleanTitleEn,
            subtitleHi = cleanSummaryHi.take(70),
            subtitleEn = cleanSummaryEn.take(70),
            summaryHi = cleanSummaryHi,
            summaryEn = cleanSummaryEn,
            notes = notes,
        )

        viewModelScope.launch {
            repository.addCustomChapter(chapter)
            refreshCatalogAndCustomData()
            _uiState.update {
                it.copy(
                    adminFeedback = if (it.isHindi) {
                        "नया अध्याय '${chapter.labelHi}: ${chapter.titleHi}' सफलतापूर्वक जोड़ दिया गया!"
                    } else {
                        "Added '${chapter.labelEn}: ${chapter.titleEn}' successfully!"
                    }
                )
            }
        }
    }

    fun addNoteToExistingChapter(
        meta: ChapterMeta,
        headingHi: String,
        headingEn: String,
        pointsText: String,
    ) {
        if (_uiState.value.userSession.role != UserRole.ADMIN) return
        val points = pointsText
            .lines()
            .map { it.trim().removePrefix("•").removePrefix("-").trim() }
            .filter { it.isNotEmpty() }
        if (points.isEmpty()) {
            _uiState.update {
                it.copy(
                    adminFeedback = if (it.isHindi) "कृपया कम से कम एक नोट्स बिंदु लिखें।" else "Please enter at least one note point."
                )
            }
            return
        }
        val hHi = headingHi.trim().ifEmpty { headingEn.trim() }.ifEmpty { "अतिरिक्त नोट्स" }
        val hEn = headingEn.trim().ifEmpty { headingHi.trim() }.ifEmpty { "Additional Notes" }
        val note = NoteSection(
            headingHi = hHi,
            headingEn = hEn,
            pointsHi = points,
            pointsEn = points,
        )
        viewModelScope.launch {
            repository.addNoteToChapter(meta.uniqueKey(), note)
            refreshCatalogAndCustomData()
            _uiState.update {
                it.copy(
                    adminFeedback = if (it.isHindi) {
                        "${meta.labelHi} में नए नोट्स जोड़ दिए गए!"
                    } else {
                        "Added new notes to ${meta.labelEn}!"
                    }
                )
            }
        }
    }

    fun addQuestionToExistingChapter(
        meta: ChapterMeta,
        marks: Int,
        questionText: String,
        answerText: String,
    ) {
        if (_uiState.value.userSession.role != UserRole.ADMIN) return
        val q = questionText.trim()
        val a = answerText.trim()
        if (q.isEmpty() || a.isEmpty()) {
            _uiState.update {
                it.copy(
                    adminFeedback = if (it.isHindi) "कृपया प्रश्न और उत्तर दोनों लिखें।" else "Please enter both question and answer."
                )
            }
            return
        }
        val examQ = ExamQuestion(
            marks = marks,
            questionHi = q,
            questionEn = q,
            answerHi = a,
            answerEn = a,
        )
        viewModelScope.launch {
            repository.addQuestionToChapter(meta.uniqueKey(), examQ)
            refreshCatalogAndCustomData()
            _uiState.update {
                it.copy(
                    adminFeedback = if (it.isHindi) {
                        "${meta.labelHi} में $marks अंक का प्रश्न जोड़ दिया गया!"
                    } else {
                        "Added $marks-mark question to ${meta.labelEn}!"
                    }
                )
            }
        }
    }

    fun addQuizToExistingChapter(
        meta: ChapterMeta,
        questionText: String,
        options: List<String>,
        correctIndex: Int,
        explanationText: String,
    ) {
        if (_uiState.value.userSession.role != UserRole.ADMIN) return
        val q = questionText.trim()
        val cleanOpts = options.map { it.trim() }
        if (q.isEmpty() || cleanOpts.size != 4 || cleanOpts.any { it.isEmpty() }) {
            _uiState.update {
                it.copy(
                    adminFeedback = if (it.isHindi) "कृपया प्रश्न और चारों विकल्प भरें।" else "Please fill in the question and all 4 options."
                )
            }
            return
        }
        val exp = explanationText.trim().ifEmpty { "सही उत्तर: ${cleanOpts[correctIndex]}" }
        val quizQ = QuizQuestion(
            id = (System.currentTimeMillis() % Int.MAX_VALUE).toInt(),
            questionHi = q,
            questionEn = q,
            optionsHi = cleanOpts,
            optionsEn = cleanOpts,
            correctIndex = correctIndex.coerceIn(0, 3),
            explanationHi = exp,
            explanationEn = exp,
        )
        viewModelScope.launch {
            repository.addQuizToChapter(meta.uniqueKey(), quizQ)
            refreshCatalogAndCustomData()
            _uiState.update {
                it.copy(
                    adminFeedback = if (it.isHindi) {
                        "${meta.labelHi} में नया MCQ जोड़ दिया गया!"
                    } else {
                        "Added new MCQ to ${meta.labelEn}!"
                    }
                )
            }
        }
    }

    fun addAdminNotice(title: String, message: String, classFilter: Int) {
        if (_uiState.value.userSession.role != UserRole.ADMIN) return
        val t = title.trim()
        val m = message.trim()
        if (t.isEmpty() || m.isEmpty()) {
            _uiState.update {
                it.copy(
                    adminFeedback = if (it.isHindi) "कृपया शीर्षक और संदेश दोनों लिखें।" else "Please enter both title and message."
                )
            }
            return
        }
        val notice = AdminNotice(
            id = "notice_${System.currentTimeMillis()}",
            titleHi = t,
            titleEn = t,
            messageHi = m,
            messageEn = m,
            classFilter = classFilter,
            createdAtMs = System.currentTimeMillis(),
        )
        viewModelScope.launch {
            repository.addNotice(notice)
            refreshCatalogAndCustomData()
            _uiState.update {
                it.copy(
                    adminFeedback = if (it.isHindi) "नई सूचना प्रकाशित हो गई!" else "Notice published!"
                )
            }
        }
    }

    fun deleteCustomChapter(uniqueKey: String) {
        if (_uiState.value.userSession.role != UserRole.ADMIN) return
        viewModelScope.launch {
            repository.deleteCustomChapter(uniqueKey)
            refreshCatalogAndCustomData()
            _uiState.update {
                it.copy(adminFeedback = if (it.isHindi) "अध्याय हटाया गया।" else "Custom chapter deleted.")
            }
        }
    }

    fun clearChapterOverlay(uniqueKey: String) {
        if (_uiState.value.userSession.role != UserRole.ADMIN) return
        viewModelScope.launch {
            repository.clearChapterOverlay(uniqueKey)
            refreshCatalogAndCustomData()
            _uiState.update {
                it.copy(adminFeedback = if (it.isHindi) "अतिरिक्त सामग्री हटाई गई।" else "Custom additions cleared.")
            }
        }
    }

    fun deleteNotice(id: String) {
        if (_uiState.value.userSession.role != UserRole.ADMIN) return
        viewModelScope.launch {
            repository.deleteNotice(id)
            refreshCatalogAndCustomData()
            _uiState.update {
                it.copy(adminFeedback = if (it.isHindi) "सूचना हटाई गई।" else "Notice deleted.")
            }
        }
    }

    suspend fun getExportJson(): String = repository.exportCustomStoreJson()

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
