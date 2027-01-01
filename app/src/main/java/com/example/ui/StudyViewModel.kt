package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AdminCustomStore
import com.example.data.AdminNotice
import com.example.data.ChapterContent
import com.example.data.ChapterMeta
import com.example.data.CloudAuthState
import com.example.data.CloudSyncRepository
import com.example.data.ContinueReadingRecord
import com.example.data.CustomSubject
import com.example.data.ExamQuestion
import com.example.data.NoteSection
import com.example.data.PreferencesStore
import com.example.data.QuizQuestion
import com.example.data.StudyRepository
import com.example.data.SubjectType
import com.example.data.SubjectUiModel
import com.example.data.UserRole
import com.example.data.UserSession
import com.example.data.toUiModel
import com.example.ui.theme.AppThemeMode
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface StudyScreen {
    data object Home : StudyScreen
    data class SubjectList(val classNumber: Int) : StudyScreen
    data class AdhyayList(val classNumber: Int, val subjectKey: String) : StudyScreen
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
    val cloudAuth: CloudAuthState = CloudAuthState(),
    val isSyncingCloud: Boolean = false,
    val cleanedSyncProgress: String? = null,
    val cloudSyncError: String? = null,
    val lastSyncedAtMs: Long = 0L,
    val authBannerDismissed: Boolean = false,
    val selectedEditChapter: ChapterContent? = null,
    val isLoadingEditChapter: Boolean = false,
) {
    val currentScreen: StudyScreen
        get() = screenStack.lastOrNull() ?: StudyScreen.Home

    val allSubjects: List<SubjectUiModel>
        get() = SubjectType.entries.map { it.toUiModel() } +
            customStore.customSubjects.map { it.toUiModel() }

    fun subjectsForClass(classNumber: Int): List<SubjectUiModel> =
        allSubjects.filter { it.supportsClass(classNumber) }

    fun subjectFor(key: String): SubjectUiModel =
        allSubjects.firstOrNull { it.key == key } ?: SubjectType.HISTORY.toUiModel()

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
    private val cloudRepository = CloudSyncRepository(application)
    private val store = PreferencesStore(application)
    private val syncJobs = mutableListOf<Job>()
    private var refreshJob: Job? = null
    private var activeCloudUid: String = ""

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
        loadInstantStartupCatalog()
    }

    private fun loadInstantStartupCatalog() {
        viewModelScope.launch {
            val bundled = repository.loadBundledCatalogOnly()
            if (bundled.isNotEmpty() && _uiState.value.catalog.isEmpty()) {
                val quickScores = buildMap {
                    for (item in bundled) {
                        val s = store.getBestQuizScore(item.uniqueKey())
                        if (s >= 0) put(item.uniqueKey(), s)
                    }
                }
                _uiState.update {
                    if (it.catalog.isEmpty()) {
                        it.copy(
                            isLoadingCatalog = false,
                            catalog = bundled,
                            quizScores = quickScores,
                        )
                    } else {
                        it
                    }
                }
            }
            refreshCatalogAndCustomData()
        }
    }

    fun onCloudAuthChanged(authState: CloudAuthState) {
        val prevUid = activeCloudUid
        _uiState.update { it.copy(cloudAuth = authState, cloudSyncError = null) }

        if (!authState.isSignedIn) {
            cancelCloudListeners()
            activeCloudUid = ""
            _uiState.update { it.copy(isSyncingCloud = false) }
            return
        }

        if (prevUid != authState.uid) {
            activeCloudUid = authState.uid
            startCloudSyncListeners(authState.uid)
        }
    }

    fun cancelCloudListeners() {
        syncJobs.forEach { it.cancel() }
        syncJobs.clear()
        activeCloudUid = ""
    }

    fun dismissAuthBanner() {
        _uiState.update { it.copy(authBannerDismissed = true) }
    }

    fun clearCloudSyncError() {
        _uiState.update { it.copy(cloudSyncError = null) }
    }

    fun refreshCloudSync() {
        val auth = _uiState.value.cloudAuth
        if (!auth.isSignedIn) return
        activeCloudUid = auth.uid
        startCloudSyncListeners(auth.uid)
    }

    private fun startCloudSyncListeners(uid: String) {
        syncJobs.forEach { it.cancel() }
        syncJobs.clear()
        if (uid.isBlank()) return

        _uiState.update { it.copy(isSyncingCloud = true, cloudSyncError = null) }

        fun handleStreamError(error: Throwable, isHindi: Boolean): Boolean {
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) return true
            val msg = fsError?.message ?: error.message ?: if (isHindi) "क्लाउड सिंक विफल हुआ।" else "Cloud sync failed."
            _uiState.update { it.copy(isSyncingCloud = false, cloudSyncError = msg) }
            return false
        }

        syncJobs += viewModelScope.launch {
            cloudRepository.observeSubjects()
                .catch { e ->
                    if (handleStreamError(e, _uiState.value.isHindi)) throw e
                }
                .collect { subjects ->
                    // Save synced Admin subjects locally so they stay readable offline
                    val changed = repository.saveCloudCacheSnapshot(subjects = subjects)
                    if (changed) refreshCatalogAndCustomData()
                    _uiState.update { it.copy(isSyncingCloud = false, lastSyncedAtMs = System.currentTimeMillis()) }
                }
        }

        syncJobs += viewModelScope.launch {
            cloudRepository.observeChapters()
                .catch { e ->
                    if (handleStreamError(e, _uiState.value.isHindi)) throw e
                }
                .collect { chapters ->
                    val changed = repository.saveCloudCacheSnapshot(chapters = chapters)
                    if (changed) refreshCatalogAndCustomData()
                    _uiState.update { it.copy(isSyncingCloud = false, lastSyncedAtMs = System.currentTimeMillis()) }
                }
        }

        syncJobs += viewModelScope.launch {
            cloudRepository.observeOverlays()
                .catch { e ->
                    if (handleStreamError(e, _uiState.value.isHindi)) throw e
                }
                .collect { overlays ->
                    val changed = repository.saveCloudCacheSnapshot(overlays = overlays)
                    if (changed) refreshCatalogAndCustomData()
                    _uiState.update { it.copy(isSyncingCloud = false, lastSyncedAtMs = System.currentTimeMillis()) }
                }
        }

        syncJobs += viewModelScope.launch {
            cloudRepository.observeNotices()
                .catch { e ->
                    if (handleStreamError(e, _uiState.value.isHindi)) throw e
                }
                .collect { notices ->
                    val changed = repository.saveCloudCacheSnapshot(notices = notices)
                    if (changed) refreshCatalogAndCustomData()
                    _uiState.update { it.copy(isSyncingCloud = false, lastSyncedAtMs = System.currentTimeMillis()) }
                }
        }
    }

    override fun onCleared() {
        cancelCloudListeners()
        refreshJob?.cancel()
        super.onCleared()
    }

    private fun refreshCatalogAndCustomData() {
        refreshJob?.cancel()
        refreshJob = viewModelScope.launch {
            val snap = repository.loadCatalogSnapshot()
            val items = snap.catalog
            val scores = buildMap {
                for (item in items) {
                    val s = store.getBestQuizScore(item.uniqueKey())
                    if (s >= 0) put(item.uniqueKey(), s)
                }
            }
            val openDetailMeta = _uiState.value.screenStack
                .filterIsInstance<StudyScreen.AdhyayDetail>()
                .lastOrNull()
                ?.meta
            val refreshedActive = openDetailMeta?.let { repository.loadChapter(it) }
            _uiState.update {
                it.copy(
                    isLoadingCatalog = false,
                    catalog = items,
                    notices = snap.notices,
                    customStore = snap.customStore,
                    quizScores = scores,
                    activeChapter = refreshedActive ?: it.activeChapter,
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
        val updatedSession = store.getUserSession()
        _uiState.update {
            it.copy(
                userSession = updatedSession,
                showLoginDialog = false,
                loginError = null,
            )
        }
        if (_uiState.value.cloudAuth.isSignedIn) {
            val rec = store.getContinueReading()
            viewModelScope.launch {
                cloudRepository.upsertUserProfile(
                    displayName = updatedSession.name,
                    studentClass = updatedSession.studentClass,
                    studentRoll = updatedSession.studentId,
                    lastClass = rec?.classNumber ?: 0,
                    lastSubjectKey = rec?.subjectKey.orEmpty(),
                    lastAdhyayNumber = rec?.adhyayNumber ?: 0,
                    lastTabIndex = rec?.tabIndex ?: 0,
                )
            }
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

    fun createCustomSubject(
        titleHi: String,
        titleEn: String,
        subtitleHi: String,
        subtitleEn: String,
        classFilter: Int,
        accentKey: String,
    ) {
        if (_uiState.value.userSession.role != UserRole.ADMIN) return
        val cleanHi = titleHi.trim().ifEmpty { titleEn.trim() }
        val cleanEn = titleEn.trim().ifEmpty { titleHi.trim() }
        if (cleanHi.isEmpty()) {
            _uiState.update {
                it.copy(
                    adminFeedback = if (it.isHindi) "कृपया विषय का नाम लिखें।" else "Please enter a subject name."
                )
            }
            return
        }
        val slugBase = cleanEn.lowercase()
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('_')
            .take(20)
            .ifEmpty { "subj" }
        val key = "custom_${slugBase}_${System.currentTimeMillis() % 100000}"
        val customSubject = CustomSubject(
            key = key,
            titleHi = cleanHi,
            titleEn = cleanEn,
            subtitleHi = subtitleHi.trim(),
            subtitleEn = subtitleEn.trim().ifEmpty { subtitleHi.trim() },
            classFilter = classFilter,
            accentKey = accentKey,
            createdAtMs = System.currentTimeMillis(),
        )
        viewModelScope.launch {
            repository.addCustomSubject(customSubject)
            refreshCatalogAndCustomData()
            val cloudMsg = if (_uiState.value.cloudAuth.isVerifiedAdmin) {
                val res = cloudRepository.upsertCustomSubject(customSubject)
                if (res.isSuccess) {
                    if (_uiState.value.isHindi) " • क्लाउड पर प्रकाशित (सबको दिखेगा)!" else " • Published to cloud for all students!"
                } else {
                    if (_uiState.value.isHindi) " • फ़ोन में सेव, क्लाउड अपलोड विफल।" else " • Saved locally; cloud upload failed."
                }
            } else {
                if (_uiState.value.isHindi) " • फ़ोन में सेव (सबको भेजने हेतु Google Admin साइन-इन करें)।" else " • Saved locally (sign in with Admin Google account to publish)."
            }
            _uiState.update {
                it.copy(
                    adminFeedback = (if (it.isHindi) {
                        "नया विषय '${customSubject.titleHi}' जोड़ा गया"
                    } else {
                        "Subject '${customSubject.titleEn}' added"
                    }) + cloudMsg
                )
            }
        }
    }

    fun deleteCustomSubject(subjectKey: String) {
        if (_uiState.value.userSession.role != UserRole.ADMIN) return
        viewModelScope.launch {
            val snapshot = repository.loadCustomStoreSnapshot()
            val chapterKeysToRemove = snapshot.customChapters
                .filter { it.subjectKey == subjectKey }
                .map { "c${it.classNumber}_${it.subjectKey}_${it.adhyayNumber}" }
            repository.deleteCustomSubject(subjectKey)
            if (_uiState.value.cloudAuth.isVerifiedAdmin) {
                cloudRepository.deleteCustomSubject(subjectKey)
                chapterKeysToRemove.forEach { key ->
                    cloudRepository.deleteCustomChapter(key)
                    cloudRepository.deleteChapterOverlay(key)
                }
            }
            refreshCatalogAndCustomData()
            _uiState.update {
                it.copy(
                    adminFeedback = if (it.isHindi) "कस्टम विषय हटाया गया।" else "Custom subject deleted."
                )
            }
        }
    }

    fun createCustomChapter(
        classNumber: Int,
        subjectKey: String,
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
        val subjModel = _uiState.value.subjectFor(subjectKey)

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
            subjectKey = subjectKey,
            adhyayNumber = adhyayNumber,
            labelHi = "अध्याय $adhyayNumber",
            labelEn = "Chapter $adhyayNumber",
            bookHi = bookHi.ifBlank { subjModel.titleHi },
            bookEn = bookEn.ifBlank { subjModel.titleEn },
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
            val cloudMsg = if (_uiState.value.cloudAuth.isVerifiedAdmin) {
                val res = cloudRepository.upsertCustomChapter(chapter)
                if (res.isSuccess) {
                    if (_uiState.value.isHindi) " • क्लाउड पर प्रकाशित!" else " • Published to cloud!"
                } else {
                    if (_uiState.value.isHindi) " • फ़ोन में सेव, क्लाउड अपलोड विफल।" else " • Saved locally; cloud upload failed."
                }
            } else {
                if (_uiState.value.isHindi) " • फ़ोन में सेव (क्लाउड हेतु Admin Google लॉगिन करें)।" else " • Saved locally (sign in as Admin Google to publish)."
            }
            _uiState.update {
                it.copy(
                    adminFeedback = (if (it.isHindi) {
                        "नया अध्याय '${chapter.labelHi}: ${chapter.titleHi}' जोड़ा गया"
                    } else {
                        "Added '${chapter.labelEn}: ${chapter.titleEn}'"
                    }) + cloudMsg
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
            val key = meta.uniqueKey()
            repository.addNoteToChapter(key, note)
            refreshCatalogAndCustomData()
            val cloudMsg = if (_uiState.value.cloudAuth.isVerifiedAdmin) {
                val overlay = repository.getChapterOverlay(key)
                val res = overlay?.let { cloudRepository.upsertChapterOverlay(key, it) }
                when {
                    res?.isSuccess == true -> if (_uiState.value.isHindi) " • क्लाउड पर प्रकाशित!" else " • Published to cloud!"
                    else -> {
                        val err = res?.exceptionOrNull()?.message?.take(80).orEmpty()
                        if (_uiState.value.isHindi) " • फ़ोन में सेव, क्लाउड विफल ($err)" else " • Saved locally; cloud failed ($err)"
                    }
                }
            } else ""
            _uiState.update {
                it.copy(
                    adminFeedback = (if (it.isHindi) {
                        "${meta.labelHi} में नए नोट्स जोड़ दिए गए!"
                    } else {
                        "Added new notes to ${meta.labelEn}!"
                    }) + cloudMsg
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
            val key = meta.uniqueKey()
            repository.addQuestionToChapter(key, examQ)
            refreshCatalogAndCustomData()
            val cloudMsg = if (_uiState.value.cloudAuth.isVerifiedAdmin) {
                val overlay = repository.getChapterOverlay(key)
                val res = overlay?.let { cloudRepository.upsertChapterOverlay(key, it) }
                when {
                    res?.isSuccess == true -> if (_uiState.value.isHindi) " • क्लाउड पर प्रकाशित!" else " • Published to cloud!"
                    else -> {
                        val err = res?.exceptionOrNull()?.message?.take(80).orEmpty()
                        if (_uiState.value.isHindi) " • फ़ोन में सेव, क्लाउड विफल ($err)" else " • Saved locally; cloud failed ($err)"
                    }
                }
            } else ""
            _uiState.update {
                it.copy(
                    adminFeedback = (if (it.isHindi) {
                        "${meta.labelHi} में $marks अंक का प्रश्न जोड़ दिया गया!"
                    } else {
                        "Added $marks-mark question to ${meta.labelEn}!"
                    }) + cloudMsg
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
            val key = meta.uniqueKey()
            repository.addQuizToChapter(key, quizQ)
            refreshCatalogAndCustomData()
            val cloudMsg = if (_uiState.value.cloudAuth.isVerifiedAdmin) {
                val overlay = repository.getChapterOverlay(key)
                val res = overlay?.let { cloudRepository.upsertChapterOverlay(key, it) }
                when {
                    res?.isSuccess == true -> if (_uiState.value.isHindi) " • क्लाउड पर प्रकाशित!" else " • Published to cloud!"
                    else -> {
                        val err = res?.exceptionOrNull()?.message?.take(80).orEmpty()
                        if (_uiState.value.isHindi) " • फ़ोन में सेव, क्लाउड विफल ($err)" else " • Saved locally; cloud failed ($err)"
                    }
                }
            } else ""
            _uiState.update {
                it.copy(
                    adminFeedback = (if (it.isHindi) {
                        "${meta.labelHi} में नया MCQ जोड़ दिया गया!"
                    } else {
                        "Added new MCQ to ${meta.labelEn}!"
                    }) + cloudMsg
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
            val cloudMsg = if (_uiState.value.cloudAuth.isVerifiedAdmin) {
                val res = cloudRepository.upsertNotice(notice)
                if (res.isSuccess) {
                    if (_uiState.value.isHindi) " • क्लाउड पर प्रकाशित!" else " • Published to cloud!"
                } else {
                    val err = res.exceptionOrNull()?.message?.take(80).orEmpty()
                    if (_uiState.value.isHindi) " • फ़ोन में सेव, क्लाउड विफल ($err)" else " • Saved locally; cloud failed ($err)"
                }
            } else ""
            _uiState.update {
                it.copy(
                    adminFeedback = (if (it.isHindi) "नई सूचना प्रकाशित हो गई!" else "Notice published!") + cloudMsg
                )
            }
        }
    }

    fun loadChapterForEditing(meta: ChapterMeta) {
        if (_uiState.value.userSession.role != UserRole.ADMIN) return
        _uiState.update { it.copy(isLoadingEditChapter = true) }
        viewModelScope.launch {
            val loaded = repository.loadChapter(meta)
            _uiState.update {
                it.copy(
                    selectedEditChapter = loaded,
                    isLoadingEditChapter = false,
                )
            }
        }
    }

    fun saveEditedChapter(
        updated: ChapterContent,
        successMsgHi: String,
        successMsgEn: String,
    ) {
        if (_uiState.value.userSession.role != UserRole.ADMIN) return
        viewModelScope.launch {
            val key = "c${updated.classNumber}_${updated.subjectKey}_${updated.adhyayNumber}"
            val tracked = updated.copy(cloudFields = StudyRepository.ALL_EDITABLE_CLOUD_FIELDS)
            val hadOverlay = repository.saveEditedChapter(tracked)

            _uiState.update { state ->
                val currentActive = state.activeChapter
                val activeMatches = currentActive != null &&
                    currentActive.classNumber == tracked.classNumber &&
                    currentActive.subjectKey == tracked.subjectKey &&
                    currentActive.adhyayNumber == tracked.adhyayNumber
                state.copy(
                    selectedEditChapter = tracked,
                    activeChapter = if (activeMatches) tracked else currentActive,
                )
            }
            refreshCatalogAndCustomData()

            val cloudMsg = if (_uiState.value.cloudAuth.isVerifiedAdmin) {
                val res = cloudRepository.upsertCustomChapter(tracked)
                if (hadOverlay && res.isSuccess) {
                    cloudRepository.deleteChapterOverlay(key)
                }
                if (res.isSuccess) {
                    if (_uiState.value.isHindi) " • क्लाउड पर लाइव अपडेट हो गया!" else " • Synced live to Cloud Firestore!"
                } else {
                    val err = res.exceptionOrNull()?.message?.take(80).orEmpty()
                    if (_uiState.value.isHindi) " • फ़ोन में सेव, क्लाउड विफल ($err)" else " • Saved locally; cloud failed ($err)"
                }
            } else {
                if (_uiState.value.isHindi) " • फ़ोन में सेव (सबको भेजने हेतु Admin Google लॉगिन करें)।" else " • Saved locally (sign in with Admin Google to sync live)."
            }

            _uiState.update {
                it.copy(
                    adminFeedback = (if (it.isHindi) successMsgHi else successMsgEn) + cloudMsg
                )
            }
        }
    }

    fun deleteCustomChapter(uniqueKey: String) {
        if (_uiState.value.userSession.role != UserRole.ADMIN) return
        viewModelScope.launch {
            repository.deleteCustomChapter(uniqueKey)
            if (_uiState.value.cloudAuth.isVerifiedAdmin) {
                cloudRepository.deleteCustomChapter(uniqueKey)
                cloudRepository.deleteChapterOverlay(uniqueKey)
            }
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
            if (_uiState.value.cloudAuth.isVerifiedAdmin) {
                cloudRepository.deleteChapterOverlay(uniqueKey)
            }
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
            if (_uiState.value.cloudAuth.isVerifiedAdmin) {
                cloudRepository.deleteNotice(id)
            }
            refreshCatalogAndCustomData()
            _uiState.update {
                it.copy(adminFeedback = if (it.isHindi) "सूचना हटाई गई।" else "Notice deleted.")
            }
        }
    }

    fun pushLocalChangesToCloud() {
        if (_uiState.value.userSession.role != UserRole.ADMIN) return
        if (!_uiState.value.cloudAuth.isVerifiedAdmin) {
            _uiState.update {
                it.copy(
                    adminFeedback = if (it.isHindi) {
                        "कृपया पहले अपने Admin Google अकाउंट से साइन-इन करें।"
                    } else {
                        "Please sign in with your verified Admin Google account first."
                    }
                )
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSyncingCloud = true) }
            val snapshot = repository.loadCustomStoreSnapshot()
            val result = cloudRepository.pushLocalStoreToCloud(snapshot)
            _uiState.update {
                it.copy(
                    isSyncingCloud = false,
                    lastSyncedAtMs = if (result.isSuccess) System.currentTimeMillis() else it.lastSyncedAtMs,
                    adminFeedback = result.fold(
                        onSuccess = { count ->
                            if (it.isHindi) "सफल! $count आइटम क्लाउड पर प्रकाशित हुए—अब सभी छात्रों को मिलेंगे।"
                            else "Done! Published $count items to cloud for all students."
                        },
                        onFailure = { e ->
                            if (it.isHindi) "क्लाउड अपलोड में त्रुटि: ${e.message}"
                            else "Cloud upload error: ${e.message}"
                        }
                    )
                )
            }
        }
    }

    fun syncCleanedChaptersToCloud() {
        if (_uiState.value.userSession.role != UserRole.ADMIN) return
        if (!_uiState.value.cloudAuth.isVerifiedAdmin) {
            _uiState.update {
                it.copy(
                    adminFeedback = if (it.isHindi) {
                        "कृपया पहले अपने Admin Google अकाउंट से साइन-इन करें।"
                    } else {
                        "Please sign in with your verified Admin Google account first."
                    }
                )
            }
            return
        }
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSyncingCloud = true,
                    cloudSyncError = null,
                    cleanedSyncProgress = if (it.isHindi) "अध्याय पढ़े जा रहे हैं..." else "Loading cleaned chapters...",
                )
            }
            val chapters = repository.loadAllBundledChapters()
            val result = cloudRepository.syncBundledChaptersToCloud(chapters) { done, total ->
                _uiState.update {
                    it.copy(
                        cleanedSyncProgress = if (it.isHindi) {
                            "सिंक जारी: $done / $total अध्याय..."
                        } else {
                            "Syncing: $done / $total chapters..."
                        }
                    )
                }
            }
            _uiState.update {
                it.copy(
                    isSyncingCloud = false,
                    cleanedSyncProgress = null,
                    lastSyncedAtMs = if (result.isSuccess) System.currentTimeMillis() else it.lastSyncedAtMs,
                    cloudSyncError = result.exceptionOrNull()?.message,
                    adminFeedback = result.fold(
                        onSuccess = { count ->
                            if (it.isHindi) "सफल! सभी $count साफ़ किए गए अध्याय Firestore पर अपडेट हो गए।"
                            else "Done! Synced all $count cleaned chapters to Firestore."
                        },
                        onFailure = { e ->
                            if (it.isHindi) "क्लीन अध्याय सिंक त्रुटि: ${e.message}"
                            else "Cleaned chapters sync error: ${e.message}"
                        }
                    )
                )
            }
        }
    }

    suspend fun getExportJson(): String = repository.exportCustomStoreJson()

    fun openClass(classNumber: Int) {
        pushScreen(StudyScreen.SubjectList(classNumber))
    }

    fun openSubject(classNumber: Int, subjectKey: String) {
        pushScreen(StudyScreen.AdhyayList(classNumber, subjectKey))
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
