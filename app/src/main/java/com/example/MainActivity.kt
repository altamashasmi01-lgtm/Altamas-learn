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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.SubjectType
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

    BackHandler(enabled = state.screenStack.size > 1) {
        viewModel.navigateBack()
    }

    val (barTitle, barSubtitle) = when (current) {
        is StudyScreen.Home -> {
            if (isHindi) "अलतमश लर्न" to "NCERT कक्षा 11 एवं 12"
            else "Altamash Learn" to "NCERT Class 11 & 12"
        }
        is StudyScreen.SubjectList -> {
            if (isHindi) "कक्षा ${current.classNumber}" to "विषय सूची (4 विषय)"
            else "Class ${current.classNumber}" to "Subjects (4 Core)"
        }
        is StudyScreen.AdhyayList -> {
            val subjTitle = if (isHindi) current.subject.titleHi else current.subject.titleEn
            subjTitle to (if (isHindi) "कक्षा ${current.classNumber} • अध्याय सूची" else "Class ${current.classNumber} • Chapters")
        }
        is StudyScreen.AdhyayDetail -> {
            val subj = SubjectType.fromKey(current.meta.subjectKey)
            val label = if (isHindi) current.meta.labelHi else current.meta.labelEn
            label to "${if (isHindi) "कक्षा" else "Class"} ${current.meta.classNumber} • ${if (isHindi) subj.titleHi else subj.titleEn}"
        }
        is StudyScreen.AdminPanel -> {
            if (isHindi) "एडमिन पैनल" to "नई सामग्री जोड़ें"
            else "Admin Panel" to "Add Study Content"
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
                            onSearchChange = viewModel::updateSearch,
                            onOpenClass = viewModel::openClass,
                            onResumeChapter = viewModel::resumeLastChapter,
                            onOpenChapter = { viewModel.openChapter(it) },
                            onOpenAdminPanel = viewModel::openAdminPanel,
                            onOpenLogin = viewModel::openLoginDialog,
                        )
                        is StudyScreen.SubjectList -> SubjectListScreen(
                            classNumber = screen.classNumber,
                            catalog = state.catalog,
                            isHindi = isHindi,
                            onSelectSubject = { viewModel.openSubject(screen.classNumber, it) },
                        )
                        is StudyScreen.AdhyayList -> AdhyayListScreen(
                            classNumber = screen.classNumber,
                            subject = screen.subject,
                            catalog = state.catalog,
                            quizScores = state.quizScores,
                            isHindi = isHindi,
                            onSelectChapter = { viewModel.openChapter(it) },
                        )
                        is StudyScreen.AdhyayDetail -> AdhyayDetailScreen(
                            meta = screen.meta,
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
                            onDismissFeedback = viewModel::clearAdminFeedback,
                            onCreateChapter = viewModel::createCustomChapter,
                            onAddNote = viewModel::addNoteToExistingChapter,
                            onAddQuestion = viewModel::addQuestionToExistingChapter,
                            onAddQuiz = viewModel::addQuizToExistingChapter,
                            onAddNotice = viewModel::addAdminNotice,
                            onDeleteCustomChapter = viewModel::deleteCustomChapter,
                            onClearOverlay = viewModel::clearChapterOverlay,
                            onDeleteNotice = viewModel::deleteNotice,
                            onOpenChapter = { viewModel.openChapter(it) },
                            onExportJson = { viewModel.getExportJson() },
                        )
                    }
                }
            }

            if (state.showLoginDialog) {
                LoginDialog(
                    userSession = state.userSession,
                    isHindi = isHindi,
                    errorMessage = state.loginError,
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
