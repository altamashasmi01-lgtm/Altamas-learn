package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.attemptAutoGoogleSignIn
import com.example.data.onGoogleSignInClicked
import com.example.data.signOutGoogleAccount
import com.example.data.toCloudAuthState
import com.example.ui.StudyScreen
import com.example.ui.StudyViewModel
import com.example.ui.components.AdhyayanTopBar
import com.example.ui.components.AuroraBackground
import com.example.ui.screens.AdhyayDetailScreen
import com.example.ui.screens.AdhyayListScreen
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LoginDialog
import com.example.ui.screens.SubjectListScreen
import com.example.ui.theme.AdhyayanTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: StudyViewModel = viewModel()
            AdhyayanApp(viewModel = viewModel)
        }
    }
}

@Composable
fun AdhyayanApp(viewModel: StudyViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val current = state.currentScreen
    val isHindi = state.isHindi
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var isGoogleSigningIn by remember { mutableStateOf(false) }
    var googleAuthError by remember { mutableStateOf<String?>(null) }

    // Observe Firebase Auth state safely and attach/detach Firestore listeners cleanly
    DisposableEffect(Unit) {
        val auth = runCatching { Firebase.auth }.getOrNull()
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            viewModel.onCloudAuthChanged(firebaseAuth.currentUser.toCloudAuthState())
        }
        if (auth != null) {
            viewModel.onCloudAuthChanged(auth.currentUser.toCloudAuthState())
            auth.addAuthStateListener(listener)
        }
        onDispose {
            auth?.removeAuthStateListener(listener)
        }
    }

    // Attempt silent Google sign-in once on startup for returning users
    LaunchedEffect(Unit) {
        attemptAutoGoogleSignIn(
            context = context,
            credentialManager = credentialManager,
            scope = scope,
            onAuthSuccess = { user ->
                viewModel.onCloudAuthChanged(user.toCloudAuthState())
            },
            onUnauthenticated = { /* Stay in offline-ready mode until user signs in */ },
        )
    }

    val startInteractiveGoogleSignIn: () -> Unit = {
        googleAuthError = null
        isGoogleSigningIn = true
        onGoogleSignInClicked(
            context = context,
            credentialManager = credentialManager,
            scope = scope,
            onAuthSuccess = { user ->
                isGoogleSigningIn = false
                googleAuthError = null
                viewModel.onCloudAuthChanged(user.toCloudAuthState())
            },
            onAuthError = { msg ->
                isGoogleSigningIn = false
                googleAuthError = msg
            },
            onAuthCancelled = {
                isGoogleSigningIn = false
            },
        )
    }

    val performGoogleSignOut: () -> Unit = {
        signOutGoogleAccount(
            credentialManager = credentialManager,
            scope = scope,
            onBeforeSignOut = { viewModel.cancelCloudListeners() },
            onComplete = {
                googleAuthError = null
                viewModel.onCloudAuthChanged(com.example.data.CloudAuthState())
            },
        )
    }

    BackHandler(enabled = state.screenStack.size > 1) {
        viewModel.navigateBack()
    }

    val (barTitle, barSubtitle) = when (current) {
        is StudyScreen.Home -> {
            if (isHindi) "CBSE HUB 11th 12th ONLY" to "NCERT कक्षा 11 एवं 12"
            else "CBSE HUB 11th 12th ONLY" to "NCERT Class 11 & 12"
        }
        is StudyScreen.SubjectList -> {
            val count = state.subjectsForClass(current.classNumber).size
            if (isHindi) "कक्षा ${current.classNumber}" to "विषय सूची ($count विषय)"
            else "Class ${current.classNumber}" to "Subjects ($count Subjects)"
        }
        is StudyScreen.AdhyayList -> {
            val subj = state.subjectFor(current.subjectKey)
            val subjTitle = if (isHindi) subj.titleHi else subj.titleEn
            subjTitle to (if (isHindi) "कक्षा ${current.classNumber} • अध्याय सूची" else "Class ${current.classNumber} • Chapters")
        }
        is StudyScreen.AdhyayDetail -> {
            val subj = state.subjectFor(current.meta.subjectKey)
            val label = if (isHindi) current.meta.labelHi else current.meta.labelEn
            label to "${if (isHindi) "कक्षा" else "Class"} ${current.meta.classNumber} • ${if (isHindi) subj.titleHi else subj.titleEn}"
        }
        is StudyScreen.AdminPanel -> {
            if (isHindi) "एडमिन पैनल" to "नए विषय व सामग्री जोड़ें"
            else "Admin Panel" to "Add Subjects & Study Content"
        }
    }

    AdhyayanTheme(
        themeMode = state.themeMode,
        isHindi = isHindi,
    ) {
        AuroraBackground {
            Column(modifier = Modifier.fillMaxSize()) {
                AdhyayanTopBar(
                    title = barTitle,
                    subtitle = barSubtitle,
                    isHindi = isHindi,
                    themeMode = state.themeMode,
                    userSession = state.userSession,
                    showBack = current !is StudyScreen.Home,
                    onBack = { viewModel.navigateBack() },
                    onToggleLanguage = { viewModel.toggleLanguage() },
                    onSelectTheme = { viewModel.setThemeMode(it) },
                    onOpenLogin = { viewModel.openLoginDialog() },
                )

                AnimatedContent(
                    targetState = current,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "screen_transition",
                    modifier = Modifier.weight(1f),
                ) { screen ->
                    when (screen) {
                        is StudyScreen.Home -> HomeScreen(
                            state = state,
                            isGoogleSigningIn = isGoogleSigningIn,
                            googleAuthError = googleAuthError,
                            onGoogleSignIn = startInteractiveGoogleSignIn,
                            onDismissAuthBanner = viewModel::dismissAuthBanner,
                            onSearchChange = viewModel::updateSearch,
                            onOpenClass = viewModel::openClass,
                            onResumeChapter = viewModel::resumeLastChapter,
                            onOpenChapter = { viewModel.openChapter(it) },
                            onOpenAdminPanel = viewModel::openAdminPanel,
                            onOpenLogin = viewModel::openLoginDialog,
                        )
                        is StudyScreen.SubjectList -> SubjectListScreen(
                            classNumber = screen.classNumber,
                            subjects = state.subjectsForClass(screen.classNumber),
                            catalog = state.catalog,
                            isHindi = isHindi,
                            onSelectSubject = { viewModel.openSubject(screen.classNumber, it) },
                        )
                        is StudyScreen.AdhyayList -> AdhyayListScreen(
                            classNumber = screen.classNumber,
                            subject = state.subjectFor(screen.subjectKey),
                            catalog = state.catalog,
                            quizScores = state.quizScores,
                            isHindi = isHindi,
                            onSelectChapter = { viewModel.openChapter(it) },
                        )
                        is StudyScreen.AdhyayDetail -> AdhyayDetailScreen(
                            meta = screen.meta,
                            subject = state.subjectFor(screen.meta.subjectKey),
                            content = state.activeChapter,
                            isLoading = state.isLoadingChapter,
                            selectedTab = state.selectedTab,
                            bestQuizScore = state.quizScores[screen.meta.uniqueKey()],
                            isHindi = isHindi,
                            onSelectTab = viewModel::selectTab,
                            onQuizComplete = { score -> viewModel.recordQuizScore(screen.meta, score) },
                        )
                        is StudyScreen.AdminPanel -> AdminPanelScreen(
                            state = state,
                            isGoogleSigningIn = isGoogleSigningIn,
                            googleAuthError = googleAuthError,
                            onGoogleSignIn = startInteractiveGoogleSignIn,
                            onPushLocalToCloud = viewModel::pushLocalChangesToCloud,
                            onSyncCleanedChapters = viewModel::syncCleanedChaptersToCloud,
                            onRefreshCloudSync = viewModel::refreshCloudSync,
                            onDismissFeedback = viewModel::clearAdminFeedback,
                            onCreateSubject = viewModel::createCustomSubject,
                            onDeleteCustomSubject = viewModel::deleteCustomSubject,
                            onCreateChapter = viewModel::createCustomChapter,
                            onAddNote = viewModel::addNoteToExistingChapter,
                            onAddQuestion = viewModel::addQuestionToExistingChapter,
                            onAddQuiz = viewModel::addQuizToExistingChapter,
                            onAddNotice = viewModel::addAdminNotice,
                            onDeleteCustomChapter = viewModel::deleteCustomChapter,
                            onClearOverlay = viewModel::clearChapterOverlay,
                            onDeleteNotice = viewModel::deleteNotice,
                            onOpenChapter = { viewModel.openChapter(it) },
                            onLoadEditChapter = viewModel::loadChapterForEditing,
                            onSaveEditedChapter = viewModel::saveEditedChapter,
                            onExportJson = { viewModel.getExportJson() },
                        )
                    }
                }
            }

            if (state.showLoginDialog) {
                LoginDialog(
                    userSession = state.userSession,
                    cloudAuth = state.cloudAuth,
                    isGoogleSigningIn = isGoogleSigningIn,
                    googleAuthError = googleAuthError,
                    isHindi = isHindi,
                    errorMessage = state.loginError,
                    onGoogleSignIn = startInteractiveGoogleSignIn,
                    onGoogleSignOut = performGoogleSignOut,
                    onDismiss = viewModel::dismissLoginDialog,
                    onClearError = viewModel::clearLoginError,
                    onStudentLogin = viewModel::loginAsStudent,
                    onAdminLogin = { pwd -> viewModel.loginAsAdmin(pwd, openPanelImmediately = true) },
                    onOpenAdminPanel = viewModel::openAdminPanel,
                    onLogout = viewModel::logout,
                )
            }
        }
    }
}
