package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.ChapterMeta
import com.example.data.SubjectUiModel
import com.example.data.UserRole
import com.example.ui.StudyUiState
import com.example.ui.components.GlassCard
import com.example.ui.components.subjectAccentColor
import com.example.ui.theme.LocalAdhyayanTokens

@Composable
fun HomeScreen(
    state: StudyUiState,
    isGoogleSigningIn: Boolean,
    googleAuthError: String?,
    onGoogleSignIn: () -> Unit,
    onDismissAuthBanner: () -> Unit,
    onSearchChange: (String) -> Unit,
    onOpenClass: (Int) -> Unit,
    onResumeChapter: () -> Unit,
    onOpenChapter: (ChapterMeta) -> Unit,
    onOpenAdminPanel: () -> Unit,
    onOpenLogin: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalAdhyayanTokens.current
    val isHindi = state.isHindi
    val query = state.searchQuery.trim()

    val searchResults = remember(query, state.catalog) {
        if (query.isEmpty()) emptyList()
        else {
            val q = query.lowercase()
            state.catalog.filter {
                it.titleHi.lowercase().contains(q) ||
                    it.titleEn.lowercase().contains(q) ||
                    it.subtitleHi.lowercase().contains(q) ||
                    it.subtitleEn.lowercase().contains(q) ||
                    it.bookHi.lowercase().contains(q) ||
                    it.bookEn.lowercase().contains(q) ||
                    it.authorHi.lowercase().contains(q) ||
                    it.authorEn.lowercase().contains(q) ||
                    it.labelHi.lowercase().contains(q) ||
                    it.labelEn.lowercase().contains(q)
            }.take(25)
        }
    }

    val c11Count = remember(state.catalog) { state.catalog.count { it.classNumber == 11 } }
    val c12Count = remember(state.catalog) { state.catalog.count { it.classNumber == 12 } }
    val totalQuiz = remember(state.catalog) { state.catalog.sumOf { it.quizCount } }
    val totalQuestions = remember(state.catalog) { state.catalog.sumOf { it.questionCount } }
    val visibleNotices = remember(state.notices, state.userSession) {
        state.notices.filter { n ->
            n.classFilter == 0 ||
                state.userSession.role != UserRole.STUDENT ||
                n.classFilter == state.userSession.studentClass
        }.take(3)
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .navigationBarsPadding(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Hero Aurora Banner
            item {
                val previewPainter = if (LocalInspectionMode.current) {
                    painterResource(R.drawable.img_aurora_hero_1798169448607)
                } else null

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(152.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(tokens.surface),
                ) {
                    AsyncImage(
                        model = R.drawable.img_aurora_hero_1798169448607,
                        contentDescription = if (isHindi) "अध्ययन बैनर" else "Study banner",
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0x66070B1A),
                                        Color(0xCC070B1A),
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
                        ) {
                            Text(
                                text = if (isHindi) "NCERT कक्षा 11 एवं 12" else "NCERT Class 11 & 12",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                        Column {
                            Text(
                                text = if (isHindi) "सटीक अध्ययन, आसान पुनरावृत्ति" else "Focused Study, Effortless Revision",
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                maxLines = 2,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = when {
                                    state.isLoadingCatalog && state.catalog.isEmpty() ->
                                        if (isHindi) "अध्ययन सामग्री लोड हो रही है..." else "Loading study catalog..."
                                    isHindi ->
                                        "${state.allSubjects.size} विषय • ${state.catalog.size} अध्याय • $totalQuestions प्रश्न • $totalQuiz MCQ"
                                    else ->
                                        "${state.allSubjects.size} Subjects • ${state.catalog.size} Chapters • $totalQuestions Q&A • $totalQuiz MCQs"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFFE2E8F0),
                            )
                        }
                    }
                }
            }

            // Search Bar
            item {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = {
                        Text(
                            text = if (isHindi) "अध्याय, लेखक या विषय खोजें..." else "Search chapter, author or subject...",
                            color = tokens.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = if (isHindi) "खोजें" else "Search",
                            tint = tokens.primaryGlow,
                        )
                    },
                    trailingIcon = {
                        if (state.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = if (isHindi) "साफ़ करें" else "Clear search",
                                    tint = tokens.textSecondary,
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = tokens.primaryGlow,
                        unfocusedBorderColor = tokens.glassBorder,
                        focusedContainerColor = tokens.glassCardStrong,
                        unfocusedContainerColor = tokens.glassCard,
                        focusedTextColor = tokens.textPrimary,
                        unfocusedTextColor = tokens.textPrimary,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_search_input"),
                )
            }

            // Search Results view
            if (query.isNotEmpty()) {
                item {
                    Text(
                        text = if (isHindi) "खोज परिणाम (${searchResults.size})" else "Search Results (${searchResults.size})",
                        style = MaterialTheme.typography.titleSmall,
                        color = tokens.textSecondary,
                    )
                }
                if (searchResults.isEmpty()) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = null,
                                    tint = tokens.textSecondary,
                                    modifier = Modifier.size(32.dp),
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = if (isHindi) "कोई अध्याय नहीं मिला" else "No matching chapter found",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = tokens.textPrimary,
                                )
                            }
                        }
                    }
                } else {
                    items(searchResults, key = { it.uniqueKey() }) { meta ->
                        SearchResultCard(
                            meta = meta,
                            subject = state.subjectFor(meta.subjectKey),
                            isHindi = isHindi,
                            onClick = { onOpenChapter(meta) },
                        )
                    }
                }
            } else {
                // Cloud Sync Google Sign-In Banner (when not signed in and not dismissed)
                if (!state.cloudAuth.isSignedIn && !state.authBannerDismissed) {
                    item {
                        GlassCard(
                            accentBorder = tokens.secondaryGlow,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("home_cloud_sync_card"),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(tokens.secondaryGlow.copy(alpha = 0.2f)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CloudSync,
                                            contentDescription = null,
                                            tint = tokens.secondaryGlow,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (isHindi) "नए नोट्स अपने-आप पाएँ (क्लाउड सिंक)" else "Get Live Notes & Updates",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = tokens.textPrimary,
                                        )
                                        Text(
                                            text = if (isHindi) "एक बार Google साइन-इन करें; डाउनलोड नोट्स ऑफ़लाइन भी चलेंगे" else "Sign in with Google once; synced notes stay saved offline",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = tokens.textSecondary,
                                        )
                                    }
                                    IconButton(
                                        onClick = onDismissAuthBanner,
                                        modifier = Modifier.testTag("dismiss_cloud_sync_banner"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = if (isHindi) "हटाएँ" else "Dismiss",
                                            tint = tokens.textSecondary,
                                        )
                                    }
                                }
                                if (!googleAuthError.isNullOrBlank()) {
                                    Text(
                                        text = googleAuthError,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = tokens.wrong,
                                    )
                                }
                                Button(
                                    onClick = onGoogleSignIn,
                                    enabled = !isGoogleSigningIn,
                                    colors = ButtonDefaults.buttonColors(containerColor = tokens.secondaryGlow),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("home_google_sign_in_button"),
                                ) {
                                    if (isGoogleSigningIn) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(20.dp),
                                            color = Color.White,
                                            strokeWidth = 2.dp,
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Rounded.CloudSync,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = if (isHindi) "Google से साइन-इन करें" else "Sign in with Google",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = Color.White,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Account / Admin Status Card
                if (state.userSession.role == UserRole.ADMIN) {
                    item {
                        GlassCard(
                            strong = true,
                            accentBorder = tokens.warmGlow,
                            onClick = onOpenAdminPanel,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("home_admin_card"),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(tokens.warmGlow.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AdminPanelSettings,
                                        contentDescription = null,
                                        tint = tokens.warmGlow,
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isHindi) "एडमिन मोड सक्रिय" else "Admin Mode Active",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = tokens.warmGlow,
                                    )
                                    Text(
                                        text = if (isHindi) "नया अध्याय, नोट्स, प्रश्न या MCQ जोड़ने के लिए टैप करें" else "Tap to add new chapters, notes, questions or MCQs",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = tokens.textSecondary,
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = if (isHindi) "एडमिन पैनल" else "Admin panel",
                                    tint = tokens.warmGlow,
                                )
                            }
                        }
                    }
                } else if (state.userSession.role == UserRole.STUDENT) {
                    item {
                        GlassCard(
                            accentBorder = tokens.primaryGlow,
                            onClick = onOpenLogin,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AccountCircle,
                                    contentDescription = null,
                                    tint = tokens.primaryGlow,
                                    modifier = Modifier.size(28.dp),
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isHindi) "स्वागत है, ${state.userSession.name}" else "Welcome, ${state.userSession.name}",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = tokens.textPrimary,
                                    )
                                    Text(
                                        text = if (isHindi) "कक्षा ${state.userSession.studentClass} • लॉगिन प्रोफ़ाइल" else "Class ${state.userSession.studentClass} • Student Profile",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = tokens.primaryGlow,
                                    )
                                }
                            }
                        }
                    }
                }

                // Admin Notices (if any)
                if (visibleNotices.isNotEmpty()) {
                    items(visibleNotices, key = { "notice_${it.id}" }) { notice ->
                        GlassCard(
                            accentBorder = tokens.secondaryGlow,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Campaign,
                                    contentDescription = null,
                                    tint = tokens.secondaryGlow,
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isHindi) notice.titleHi else notice.titleEn,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = tokens.textPrimary,
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = if (isHindi) notice.messageHi else notice.messageEn,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = tokens.textSecondary,
                                    )
                                }
                            }
                        }
                    }
                }

                // Continue Reading Card
                val lastMeta = state.continueChapterMeta
                if (lastMeta != null) {
                    item {
                        val subject = state.subjectFor(lastMeta.subjectKey)
                        val accent = subjectAccentColor(subject)
                        val tabLabel = when (state.continueReading?.tabIndex ?: 0) {
                            1 -> if (isHindi) "महत्वपूर्ण प्रश्न" else "Important Questions"
                            2 -> if (isHindi) "क्विज़" else "Quiz"
                            else -> if (isHindi) "मुख्य नोट्स" else "Notes"
                        }
                        GlassCard(
                            strong = true,
                            accentBorder = accent,
                            onClick = onResumeChapter,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("continue_reading_card"),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(accent.copy(alpha = 0.18f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Bookmark,
                                        contentDescription = null,
                                        tint = accent,
                                        modifier = Modifier.size(24.dp),
                                    )
                                }
                                Spacer(Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isHindi) "जारी रखें • कक्षा ${lastMeta.classNumber}" else "Continue Reading • Class ${lastMeta.classNumber}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = accent,
                                    )
                                    Text(
                                        text = "${if (isHindi) lastMeta.labelHi else lastMeta.labelEn}: ${if (isHindi) lastMeta.titleHi else lastMeta.titleEn}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = tokens.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "${if (isHindi) subject.titleHi else subject.titleEn} • $tabLabel",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = tokens.textSecondary,
                                        maxLines = 1,
                                    )
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = accent,
                                    modifier = Modifier.size(40.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.PlayArrow,
                                            contentDescription = if (isHindi) "जारी रखें" else "Resume",
                                            tint = Color.White,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Section Heading
                item {
                    Text(
                        text = if (isHindi) "अपनी कक्षा चुनें" else "Choose Your Class",
                        style = MaterialTheme.typography.titleMedium,
                        color = tokens.textPrimary,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }

                // Class 11 Card
                item {
                    val c11Subjects = state.subjectsForClass(11)
                    val isCatalogPending = state.isLoadingCatalog && state.catalog.isEmpty()
                    ClassHeroCard(
                        classNumber = 11,
                        chapterCount = c11Count,
                        isLoadingCount = isCatalogPending,
                        subjectNames = c11Subjects.joinToString(" • ") { if (isHindi) it.titleHi else it.titleEn },
                        subjectCount = c11Subjects.size,
                        isHindi = isHindi,
                        accent = tokens.primaryGlow,
                        onClick = { onOpenClass(11) },
                        testTag = "class_11_card",
                    )
                }

                // Class 12 Card
                item {
                    val c12Subjects = state.subjectsForClass(12)
                    val isCatalogPending = state.isLoadingCatalog && state.catalog.isEmpty()
                    ClassHeroCard(
                        classNumber = 12,
                        chapterCount = c12Count,
                        isLoadingCount = isCatalogPending,
                        subjectNames = c12Subjects.joinToString(" • ") { if (isHindi) it.titleHi else it.titleEn },
                        subjectCount = c12Subjects.size,
                        isHindi = isHindi,
                        accent = tokens.secondaryGlow,
                        onClick = { onOpenClass(12) },
                        testTag = "class_12_card",
                    )
                }

                // Included subjects & offline note strip
                item {
                    val subjNamesList = state.allSubjects.joinToString(" • ") {
                        if (isHindi) it.titleHi else it.titleEn
                    }
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                    contentDescription = null,
                                    tint = tokens.warmGlow,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (isHindi) "शामिल ${state.allSubjects.size} विषय (पूर्ण ऑफ़लाइन)" else "${state.allSubjects.size} Core Subjects (100% Offline)",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = tokens.textPrimary,
                                )
                            }
                            Text(
                                text = if (isHindi) {
                                    "$subjNamesList — हर अध्याय में मुख्य नोट्स, 1/3/5 अंक के प्रश्न, प्रैक्टिकल/प्रोजेक्ट एवं MCQ क्विज़।"
                                } else {
                                    "$subjNamesList — each chapter packed with structured notes, 1/3/5-mark answers, practicals & MCQs."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = tokens.textSecondary,
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                val isCatalogPending = state.isLoadingCatalog && state.catalog.isEmpty()
                                StatPill(
                                    icon = Icons.Rounded.Quiz,
                                    label = when {
                                        isCatalogPending -> if (isHindi) "लोड..." else "Loading..."
                                        isHindi -> "$totalQuiz MCQ"
                                        else -> "$totalQuiz MCQs"
                                    },
                                    accent = tokens.primaryGlow,
                                )
                                StatPill(
                                    icon = Icons.AutoMirrored.Rounded.MenuBook,
                                    label = when {
                                        isCatalogPending -> if (isHindi) "लोड..." else "Loading..."
                                        isHindi -> "${state.catalog.size} अध्याय"
                                        else -> "${state.catalog.size} Chapters"
                                    },
                                    accent = tokens.warmGlow,
                                )
                                if (state.cloudAuth.isSignedIn) {
                                    StatPill(
                                        icon = Icons.Rounded.CloudDone,
                                        label = if (isHindi) "सिंक चालू" else "Cloud On",
                                        accent = tokens.correct,
                                    )
                                }
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(12.dp)) }
            }
        }
    }
}

@Composable
private fun ClassHeroCard(
    classNumber: Int,
    chapterCount: Int,
    isLoadingCount: Boolean = false,
    subjectNames: String,
    subjectCount: Int,
    isHindi: Boolean,
    accent: Color,
    onClick: () -> Unit,
    testTag: String,
) {
    val tokens = LocalAdhyayanTokens.current
    GlassCard(
        strong = true,
        accentBorder = accent,
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 22.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(62.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(accent.copy(alpha = 0.88f), accent.copy(alpha = 0.45f))
                        )
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "$classNumber",
                    style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = Color.White,
                )
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isHindi) "कक्षा $classNumber" else "Class $classNumber",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = tokens.textPrimary,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subjectNames,
                    style = MaterialTheme.typography.bodySmall,
                    color = tokens.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = accent.copy(alpha = 0.16f),
                    ) {
                        Text(
                            text = when {
                                isLoadingCount -> if (isHindi) "लोड..." else "Loading..."
                                isHindi -> "$chapterCount अध्याय"
                                else -> "$chapterCount Chapters"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = accent,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.School,
                            contentDescription = null,
                            tint = tokens.textSecondary,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (isHindi) "$subjectCount विषय" else "$subjectCount Subjects",
                            style = MaterialTheme.typography.labelSmall,
                            color = tokens.textSecondary,
                        )
                    }
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = if (isHindi) "खोलें" else "Open",
                tint = accent,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}

@Composable
private fun SearchResultCard(
    meta: ChapterMeta,
    subject: SubjectUiModel,
    isHindi: Boolean,
    onClick: () -> Unit,
) {
    val tokens = LocalAdhyayanTokens.current
    val accent = subjectAccentColor(subject)

    GlassCard(
        onClick = onClick,
        accentBorder = accent,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = accent.copy(alpha = 0.18f),
            ) {
                Text(
                    text = "${meta.classNumber}",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = accent,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${if (isHindi) subject.titleHi else subject.titleEn} • ${if (isHindi) meta.labelHi else meta.labelEn}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = accent,
                )
                Text(
                    text = if (isHindi) meta.titleHi else meta.titleEn,
                    style = MaterialTheme.typography.titleSmall,
                    color = tokens.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (isHindi) meta.bookHi else meta.bookEn,
                    style = MaterialTheme.typography.bodySmall,
                    color = tokens.textSecondary,
                    maxLines = 1,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = tokens.textSecondary,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun StatPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    accent: Color,
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = accent.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = accent,
            )
        }
    }
}
