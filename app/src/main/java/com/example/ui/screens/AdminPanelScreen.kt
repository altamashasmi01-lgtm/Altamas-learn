package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.FolderSpecial
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.LibraryAdd
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ChapterMeta
import com.example.data.SubjectType
import com.example.ui.StudyUiState
import com.example.ui.components.GlassCard
import com.example.ui.components.subjectAccentColor
import com.example.ui.theme.LocalAdhyayanTokens
import kotlinx.coroutines.launch

@Composable
fun AdminPanelScreen(
    state: StudyUiState,
    onDismissFeedback: () -> Unit,
    onCreateChapter: (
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
    ) -> Unit,
    onAddNote: (meta: ChapterMeta, headingHi: String, headingEn: String, pointsText: String) -> Unit,
    onAddQuestion: (meta: ChapterMeta, marks: Int, questionText: String, answerText: String) -> Unit,
    onAddQuiz: (meta: ChapterMeta, questionText: String, options: List<String>, correctIndex: Int, explanation: String) -> Unit,
    onAddNotice: (title: String, message: String, classFilter: Int) -> Unit,
    onDeleteCustomChapter: (uniqueKey: String) -> Unit,
    onClearOverlay: (uniqueKey: String) -> Unit,
    onDeleteNotice: (id: String) -> Unit,
    onOpenChapter: (ChapterMeta) -> Unit,
    onExportJson: suspend () -> String,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalAdhyayanTokens.current
    val isHindi = state.isHindi
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var activeTab by remember { mutableIntStateOf(0) } // 0=New Chapter, 1=Add to Chapter, 2=Notice, 3=Manage

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = tokens.warmGlow,
        unfocusedBorderColor = tokens.glassBorder,
        focusedContainerColor = tokens.surface.copy(alpha = 0.55f),
        unfocusedContainerColor = tokens.surface.copy(alpha = 0.35f),
        focusedTextColor = tokens.textPrimary,
        unfocusedTextColor = tokens.textPrimary,
    )

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .navigationBarsPadding()
                .imePadding(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Admin Banner
            item {
                GlassCard(
                    strong = true,
                    accentBorder = tokens.warmGlow,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(tokens.warmGlow.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AdminPanelSettings,
                                contentDescription = null,
                                tint = tokens.warmGlow,
                                modifier = Modifier.size(26.dp),
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isHindi) "एडमिन सामग्री केंद्र" else "Admin Content Studio",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = tokens.textPrimary,
                            )
                            Text(
                                text = if (isHindi) {
                                    "नए अध्याय, नोट्स, प्रश्न, MCQ क्विज़ व सूचनाएँ जोड़ें"
                                } else {
                                    "Add new chapters, notes, questions, MCQs & notices"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = tokens.textSecondary,
                            )
                        }
                    }
                }
            }

            // Feedback Confirmation Strip
            if (!state.adminFeedback.isNullOrBlank()) {
                item {
                    GlassCard(
                        strong = true,
                        accentBorder = tokens.correct,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_feedback_banner"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = tokens.correct,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = state.adminFeedback,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = tokens.textPrimary,
                                modifier = Modifier.weight(1f),
                            )
                            IconButton(onClick = onDismissFeedback) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = if (isHindi) "हटाएँ" else "Dismiss",
                                    tint = tokens.textSecondary,
                                )
                            }
                        }
                    }
                }
            }

            // Mode Tabs
            item {
                val tabList = listOf(
                    Triple(0, Icons.Rounded.LibraryAdd, if (isHindi) "नया अध्याय" else "New Chapter"),
                    Triple(1, Icons.Rounded.AddCircle, if (isHindi) "अध्याय में जोड़ें" else "Add Content"),
                    Triple(2, Icons.Rounded.Campaign, if (isHindi) "सूचना" else "Notice"),
                    Triple(3, Icons.Rounded.FolderSpecial, if (isHindi) "प्रबंधन" else "Manage"),
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(tabList) { (idx, icon, label) ->
                        val active = activeTab == idx
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (active) tokens.warmGlow else tokens.glassCard,
                            border = BorderStroke(1.dp, if (active) tokens.warmGlow else tokens.glassBorder),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(50))
                                .clickable { activeTab = idx }
                                .testTag("admin_tab_$idx"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = if (active) Color.Black else tokens.textSecondary,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (active) Color.Black else tokens.textPrimary,
                                )
                            }
                        }
                    }
                }
            }

            when (activeTab) {
                0 -> item {
                    NewChapterForm(
                        catalog = state.catalog,
                        isHindi = isHindi,
                        fieldColors = fieldColors,
                        onCreateChapter = onCreateChapter,
                    )
                }

                1 -> item {
                    AddToExistingChapterForm(
                        catalog = state.catalog,
                        isHindi = isHindi,
                        fieldColors = fieldColors,
                        onAddNote = onAddNote,
                        onAddQuestion = onAddQuestion,
                        onAddQuiz = onAddQuiz,
                    )
                }

                2 -> item {
                    AddNoticeForm(
                        isHindi = isHindi,
                        fieldColors = fieldColors,
                        onAddNotice = onAddNotice,
                    )
                }

                else -> {
                    item {
                        ManageHeaderCard(
                            customChapterCount = state.customStore.customChapters.size,
                            overlayCount = state.customStore.chapterOverlays.size,
                            noticeCount = state.notices.size,
                            isHindi = isHindi,
                            onShareExport = {
                                scope.launch {
                                    val json = onExportJson()
                                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_SUBJECT, "Altamash Learn - Custom Study Pack")
                                        putExtra(Intent.EXTRA_TEXT, json)
                                    }
                                    context.startActivity(
                                        Intent.createChooser(
                                            sendIntent,
                                            if (isHindi) "सामग्री साझा करें" else "Share Custom Content"
                                        )
                                    )
                                }
                            },
                        )
                    }

                    if (state.customStore.customChapters.isNotEmpty()) {
                        item {
                            Text(
                                text = if (isHindi) "आपके द्वारा जोड़े गए अध्याय" else "Admin Added Chapters",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = tokens.warmGlow,
                            )
                        }
                        items(
                            state.customStore.customChapters,
                            key = { "cust_${it.classNumber}_${it.subjectKey}_${it.adhyayNumber}" }
                        ) { ch ->
                            val key = "c${ch.classNumber}_${ch.subjectKey}_${ch.adhyayNumber}"
                            val meta = state.catalog.firstOrNull { it.uniqueKey() == key }
                            val subj = SubjectType.fromKey(ch.subjectKey)
                            GlassCard(
                                accentBorder = subjectAccentColor(subj),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable(enabled = meta != null) {
                                                if (meta != null) onOpenChapter(meta)
                                            }
                                    ) {
                                        Text(
                                            text = "${if (isHindi) "कक्षा" else "Class"} ${ch.classNumber} • ${if (isHindi) subj.titleHi else subj.titleEn} • ${if (isHindi) ch.labelHi else ch.labelEn}",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = subjectAccentColor(subj),
                                        )
                                        Text(
                                            text = if (isHindi) ch.titleHi else ch.titleEn,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = tokens.textPrimary,
                                        )
                                    }
                                    IconButton(onClick = { onDeleteCustomChapter(key) }) {
                                        Icon(
                                            imageVector = Icons.Rounded.Delete,
                                            contentDescription = if (isHindi) "अध्याय हटाएँ" else "Delete chapter",
                                            tint = tokens.wrong,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (state.customStore.chapterOverlays.isNotEmpty()) {
                        item {
                            Text(
                                text = if (isHindi) "अध्यायों में जोड़ी गई अतिरिक्त सामग्री" else "Additions to Existing Chapters",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = tokens.primaryGlow,
                            )
                        }
                        items(state.customStore.chapterOverlays.entries.toList(), key = { "ov_${it.key}" }) { (key, ov) ->
                            val meta = state.catalog.firstOrNull { it.uniqueKey() == key }
                            GlassCard(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable(enabled = meta != null) {
                                                if (meta != null) onOpenChapter(meta)
                                            }
                                    ) {
                                        Text(
                                            text = meta?.let {
                                                "${if (isHindi) "कक्षा" else "Class"} ${it.classNumber} • ${if (isHindi) it.labelHi else it.labelEn}: ${if (isHindi) it.titleHi else it.titleEn}"
                                            } ?: key,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = tokens.textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = if (isHindi) {
                                                "नोट्स: ${ov.extraNotes.size} • प्रश्न: ${ov.extraQuestions.size} • MCQ: ${ov.extraQuiz.size}"
                                            } else {
                                                "Notes: ${ov.extraNotes.size} • Questions: ${ov.extraQuestions.size} • MCQs: ${ov.extraQuiz.size}"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = tokens.textSecondary,
                                        )
                                    }
                                    IconButton(onClick = { onClearOverlay(key) }) {
                                        Icon(
                                            imageVector = Icons.Rounded.Delete,
                                            contentDescription = if (isHindi) "हटाएँ" else "Clear additions",
                                            tint = tokens.wrong,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (state.notices.isNotEmpty()) {
                        item {
                            Text(
                                text = if (isHindi) "प्रकाशित सूचनाएँ" else "Published Notices",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = tokens.secondaryGlow,
                            )
                        }
                        items(state.notices, key = { it.id }) { notice ->
                            GlassCard(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (isHindi) notice.titleHi else notice.titleEn,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = tokens.textPrimary,
                                        )
                                        Text(
                                            text = if (isHindi) notice.messageHi else notice.messageEn,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = tokens.textSecondary,
                                        )
                                    }
                                    IconButton(onClick = { onDeleteNotice(notice.id) }) {
                                        Icon(
                                            imageVector = Icons.Rounded.Delete,
                                            contentDescription = if (isHindi) "सूचना हटाएँ" else "Delete notice",
                                            tint = tokens.wrong,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(20.dp)) }
        }
    }
}

@Composable
private fun NewChapterForm(
    catalog: List<ChapterMeta>,
    isHindi: Boolean,
    fieldColors: androidx.compose.material3.TextFieldColors,
    onCreateChapter: (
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
    ) -> Unit,
) {
    val tokens = LocalAdhyayanTokens.current
    var classNumber by remember { mutableIntStateOf(12) }
    var subject by remember { mutableStateOf(SubjectType.HINDI) }
    var hindiBookIndex by remember { mutableIntStateOf(0) } // 0 = अंतरा, 1 = अंतराल

    val suggestedNumber = remember(catalog, classNumber, subject) {
        val maxNum = catalog
            .filter { it.classNumber == classNumber && it.subjectKey == subject.key }
            .maxOfOrNull { it.adhyayNumber } ?: 0
        maxNum + 1
    }
    var adhyayNumText by remember(suggestedNumber) { mutableStateOf(suggestedNumber.toString()) }
    var authorText by remember { mutableStateOf("") }
    var titleHi by remember { mutableStateOf("") }
    var titleEn by remember { mutableStateOf("") }
    var summaryText by remember { mutableStateOf("") }
    var noteHeading by remember { mutableStateOf("") }
    var notePoints by remember { mutableStateOf("") }

    GlassCard(strong = true, modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = if (isHindi) "नया अध्याय बनाएँ" else "Create New Chapter",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = tokens.textPrimary,
            )

            ClassAndSubjectSelector(
                classNumber = classNumber,
                subject = subject,
                isHindi = isHindi,
                onClassChange = { classNumber = it },
                onSubjectChange = { subject = it },
            )

            // For Hindi Elective, strictly allow Antra or Antral only
            if (subject == SubjectType.HINDI) {
                Text(
                    text = if (isHindi) "पुस्तक चुनें (अंतरा / अंतराल):" else "Book (Antra / Antral):",
                    style = MaterialTheme.typography.labelMedium,
                    color = tokens.textSecondary,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val partNum = if (classNumber == 11) 1 else 2
                    val books = listOf(
                        if (isHindi) "अंतरा भाग-$partNum" else "Antra Part-$partNum",
                        if (isHindi) "अंतराल भाग-$partNum" else "Antral Part-$partNum",
                    )
                    books.forEachIndexed { idx, label ->
                        val active = hindiBookIndex == idx
                        val accent = subjectAccentColor(SubjectType.HINDI)
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) accent.copy(alpha = 0.2f) else tokens.glassCard,
                            border = BorderStroke(1.dp, if (active) accent else tokens.glassBorder),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { hindiBookIndex = idx },
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (active) accent else tokens.textPrimary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            )
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = adhyayNumText,
                    onValueChange = { adhyayNumText = it.filter { ch -> ch.isDigit() } },
                    label = { Text(if (isHindi) "अध्याय क्र." else "Chapter #") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = fieldColors,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(0.36f),
                )
                OutlinedTextField(
                    value = authorText,
                    onValueChange = { authorText = it },
                    label = { Text(if (isHindi) "लेखक / कवि (वैकल्पिक)" else "Author (Optional)") },
                    singleLine = true,
                    colors = fieldColors,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(0.64f),
                )
            }

            OutlinedTextField(
                value = titleHi,
                onValueChange = { titleHi = it },
                label = { Text(if (isHindi) "अध्याय शीर्षक (हिंदी) *" else "Chapter Title (Hindi) *") },
                singleLine = true,
                colors = fieldColors,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_new_chapter_title_hi"),
            )

            OutlinedTextField(
                value = titleEn,
                onValueChange = { titleEn = it },
                label = { Text(if (isHindi) "अंग्रेज़ी शीर्षक (वैकल्पिक)" else "English Title (Optional)") },
                singleLine = true,
                colors = fieldColors,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedTextField(
                value = summaryText,
                onValueChange = { summaryText = it },
                label = { Text(if (isHindi) "अध्याय सारांश (Summary)" else "Chapter Summary") },
                minLines = 2,
                maxLines = 4,
                colors = fieldColors,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedTextField(
                value = noteHeading,
                onValueChange = { noteHeading = it },
                label = { Text(if (isHindi) "प्रथम नोट्स शीर्षक (वैकल्पिक)" else "First Note Heading (Optional)") },
                singleLine = true,
                colors = fieldColors,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedTextField(
                value = notePoints,
                onValueChange = { notePoints = it },
                label = { Text(if (isHindi) "मुख्य बिंदु (हर नई लाइन में एक बिंदु)" else "Key Points (one per line)") },
                minLines = 3,
                maxLines = 6,
                colors = fieldColors,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            Button(
                onClick = {
                    val num = adhyayNumText.toIntOrNull()?.coerceAtLeast(1) ?: suggestedNumber
                    val partNum = if (classNumber == 11) 1 else 2
                    val (bookHi, bookEn) = when (subject) {
                        SubjectType.HINDI -> {
                            if (hindiBookIndex == 0) "अंतरा भाग-$partNum" to "Antra Part-$partNum"
                            else "अंतराल भाग-$partNum" to "Antral Part-$partNum"
                        }
                        else -> subject.titleHi to subject.titleEn
                    }
                    onCreateChapter(
                        classNumber,
                        subject,
                        num,
                        bookHi,
                        bookEn,
                        authorText,
                        authorText,
                        titleHi,
                        titleEn,
                        summaryText,
                        summaryText,
                        noteHeading,
                        noteHeading,
                        notePoints,
                    )
                    titleHi = ""
                    titleEn = ""
                    authorText = ""
                    summaryText = ""
                    noteHeading = ""
                    notePoints = ""
                },
                colors = ButtonDefaults.buttonColors(containerColor = tokens.warmGlow),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("admin_save_chapter_button"),
            ) {
                Icon(Icons.Rounded.LibraryAdd, contentDescription = null, tint = Color.Black)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (isHindi) "नया अध्याय सेव करें" else "Save New Chapter",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.Black,
                )
            }
        }
    }
}

@Composable
private fun AddToExistingChapterForm(
    catalog: List<ChapterMeta>,
    isHindi: Boolean,
    fieldColors: androidx.compose.material3.TextFieldColors,
    onAddNote: (meta: ChapterMeta, headingHi: String, headingEn: String, pointsText: String) -> Unit,
    onAddQuestion: (meta: ChapterMeta, marks: Int, questionText: String, answerText: String) -> Unit,
    onAddQuiz: (meta: ChapterMeta, questionText: String, options: List<String>, correctIndex: Int, explanation: String) -> Unit,
) {
    val tokens = LocalAdhyayanTokens.current
    var classNumber by remember { mutableIntStateOf(12) }
    var subject by remember { mutableStateOf(SubjectType.HINDI) }
    var itemType by remember { mutableIntStateOf(0) } // 0=Note, 1=Question, 2=Quiz
    var chapterMenuExpanded by remember { mutableStateOf(false) }

    val matchingChapters = remember(catalog, classNumber, subject) {
        catalog
            .filter { it.classNumber == classNumber && it.subjectKey == subject.key }
            .sortedBy { it.adhyayNumber }
    }
    var selectedChapterKey by remember { mutableStateOf("") }
    LaunchedEffect(matchingChapters) {
        if (matchingChapters.none { it.uniqueKey() == selectedChapterKey }) {
            selectedChapterKey = matchingChapters.firstOrNull()?.uniqueKey().orEmpty()
        }
    }
    val selectedMeta = matchingChapters.firstOrNull { it.uniqueKey() == selectedChapterKey }

    // Form fields
    var noteHeading by remember { mutableStateOf("") }
    var notePoints by remember { mutableStateOf("") }

    var questionMarks by remember { mutableIntStateOf(3) }
    var examQuestionText by remember { mutableStateOf("") }
    var examAnswerText by remember { mutableStateOf("") }

    var quizQuestion by remember { mutableStateOf("") }
    var optA by remember { mutableStateOf("") }
    var optB by remember { mutableStateOf("") }
    var optC by remember { mutableStateOf("") }
    var optD by remember { mutableStateOf("") }
    var correctIdx by remember { mutableIntStateOf(0) }
    var quizExplanation by remember { mutableStateOf("") }

    GlassCard(strong = true, modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = if (isHindi) "अध्याय में नई सामग्री जोड़ें" else "Add Material to Chapter",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = tokens.textPrimary,
            )

            ClassAndSubjectSelector(
                classNumber = classNumber,
                subject = subject,
                isHindi = isHindi,
                onClassChange = { classNumber = it },
                onSubjectChange = { subject = it },
            )

            // Chapter Picker Dropdown
            Box(modifier = Modifier.fillMaxWidth()) {
                Surface(
                    onClick = { chapterMenuExpanded = true },
                    shape = RoundedCornerShape(12.dp),
                    color = tokens.surface.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, tokens.glassBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isHindi) "अध्याय चुनें" else "Select Chapter",
                                style = MaterialTheme.typography.labelSmall,
                                color = tokens.textSecondary,
                            )
                            Text(
                                text = selectedMeta?.let {
                                    "${if (isHindi) it.labelHi else it.labelEn}: ${if (isHindi) it.titleHi else it.titleEn}"
                                } ?: if (isHindi) "कोई अध्याय उपलब्ध नहीं" else "No chapter available",
                                style = MaterialTheme.typography.titleSmall,
                                color = tokens.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.ArrowDropDown,
                            contentDescription = null,
                            tint = tokens.warmGlow,
                        )
                    }
                }
                DropdownMenu(
                    expanded = chapterMenuExpanded,
                    onDismissRequest = { chapterMenuExpanded = false },
                    modifier = Modifier
                        .fillMaxWidth(0.85f)
                        .background(tokens.surface),
                ) {
                    matchingChapters.forEach { ch ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = "${if (isHindi) ch.labelHi else ch.labelEn}: ${if (isHindi) ch.titleHi else ch.titleEn}",
                                    color = tokens.textPrimary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            },
                            onClick = {
                                selectedChapterKey = ch.uniqueKey()
                                chapterMenuExpanded = false
                            },
                        )
                    }
                }
            }

            HorizontalDivider(color = tokens.glassBorder.copy(alpha = 0.5f))

            // Type selector: Note / Question / MCQ
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val types = listOf(
                    Triple(0, Icons.AutoMirrored.Rounded.MenuBook, if (isHindi) "नोट्स" else "Notes"),
                    Triple(1, Icons.Rounded.HelpOutline, if (isHindi) "प्रश्न" else "Question"),
                    Triple(2, Icons.Rounded.Quiz, "MCQ"),
                )
                types.forEach { (idx, icon, label) ->
                    val active = itemType == idx
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (active) tokens.primaryGlow else tokens.glassCard,
                        border = BorderStroke(1.dp, if (active) tokens.primaryGlow else tokens.glassBorder),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { itemType = idx },
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (active) Color.White else tokens.textSecondary,
                                modifier = Modifier.size(15.dp),
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (active) Color.White else tokens.textPrimary,
                            )
                        }
                    }
                }
            }

            if (selectedMeta != null) {
                when (itemType) {
                    0 -> {
                        OutlinedTextField(
                            value = noteHeading,
                            onValueChange = { noteHeading = it },
                            label = { Text(if (isHindi) "नोट्स शीर्षक *" else "Note Heading *") },
                            singleLine = true,
                            colors = fieldColors,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = notePoints,
                            onValueChange = { notePoints = it },
                            label = { Text(if (isHindi) "नोट्स बिंदु (हर लाइन में एक) *" else "Bullet Points (one per line) *") },
                            minLines = 3,
                            maxLines = 7,
                            colors = fieldColors,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Button(
                            onClick = {
                                onAddNote(selectedMeta, noteHeading, noteHeading, notePoints)
                                noteHeading = ""
                                notePoints = ""
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = tokens.primaryGlow),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                        ) {
                            Text(
                                text = if (isHindi) "नोट्स जोड़ें" else "Add Note Section",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                            )
                        }
                    }

                    1 -> {
                        Text(
                            text = if (isHindi) "अंक चुनें:" else "Marks:",
                            style = MaterialTheme.typography.labelMedium,
                            color = tokens.textSecondary,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(1, 3, 5).forEach { m ->
                                val active = questionMarks == m
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (active) tokens.warmGlow else tokens.glassCard,
                                    border = BorderStroke(1.dp, if (active) tokens.warmGlow else tokens.glassBorder),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(50))
                                        .clickable { questionMarks = m },
                                ) {
                                    Text(
                                        text = if (isHindi) "$m अंक" else "$m Mark${if (m > 1) "s" else ""}",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = if (active) Color.Black else tokens.textPrimary,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                    )
                                }
                            }
                        }
                        OutlinedTextField(
                            value = examQuestionText,
                            onValueChange = { examQuestionText = it },
                            label = { Text(if (isHindi) "महत्वपूर्ण प्रश्न *" else "Important Question *") },
                            minLines = 2,
                            colors = fieldColors,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = examAnswerText,
                            onValueChange = { examAnswerText = it },
                            label = { Text(if (isHindi) "उत्तर *" else "Answer *") },
                            minLines = 3,
                            colors = fieldColors,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Button(
                            onClick = {
                                onAddQuestion(selectedMeta, questionMarks, examQuestionText, examAnswerText)
                                examQuestionText = ""
                                examAnswerText = ""
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = tokens.primaryGlow),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                        ) {
                            Text(
                                text = if (isHindi) "प्रश्न जोड़ें" else "Add Question",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                            )
                        }
                    }

                    else -> {
                        OutlinedTextField(
                            value = quizQuestion,
                            onValueChange = { quizQuestion = it },
                            label = { Text(if (isHindi) "MCQ प्रश्न *" else "MCQ Question *") },
                            minLines = 2,
                            colors = fieldColors,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = optA,
                            onValueChange = { optA = it },
                            label = { Text(if (isHindi) "विकल्प A *" else "Option A *") },
                            singleLine = true,
                            colors = fieldColors,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = optB,
                            onValueChange = { optB = it },
                            label = { Text(if (isHindi) "विकल्प B *" else "Option B *") },
                            singleLine = true,
                            colors = fieldColors,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = optC,
                            onValueChange = { optC = it },
                            label = { Text(if (isHindi) "विकल्प C *" else "Option C *") },
                            singleLine = true,
                            colors = fieldColors,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = optD,
                            onValueChange = { optD = it },
                            label = { Text(if (isHindi) "विकल्प D *" else "Option D *") },
                            singleLine = true,
                            colors = fieldColors,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Text(
                            text = if (isHindi) "सही विकल्प चुनें:" else "Correct Option:",
                            style = MaterialTheme.typography.labelMedium,
                            color = tokens.textSecondary,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("A", "B", "C", "D").forEachIndexed { idx, letter ->
                                val active = correctIdx == idx
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (active) tokens.correct else tokens.glassCard,
                                    border = BorderStroke(1.dp, if (active) tokens.correct else tokens.glassBorder),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { correctIdx = idx },
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 10.dp)) {
                                        Text(
                                            text = letter,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = if (active) Color.White else tokens.textPrimary,
                                        )
                                    }
                                }
                            }
                        }
                        OutlinedTextField(
                            value = quizExplanation,
                            onValueChange = { quizExplanation = it },
                            label = { Text(if (isHindi) "स्पष्टीकरण (वैकल्पिक)" else "Explanation (Optional)") },
                            singleLine = true,
                            colors = fieldColors,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Button(
                            onClick = {
                                onAddQuiz(
                                    selectedMeta,
                                    quizQuestion,
                                    listOf(optA, optB, optC, optD),
                                    correctIdx,
                                    quizExplanation,
                                )
                                quizQuestion = ""
                                optA = ""
                                optB = ""
                                optC = ""
                                optD = ""
                                quizExplanation = ""
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = tokens.primaryGlow),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                        ) {
                            Text(
                                text = if (isHindi) "MCQ क्विज़ जोड़ें" else "Add MCQ",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AddNoticeForm(
    isHindi: Boolean,
    fieldColors: androidx.compose.material3.TextFieldColors,
    onAddNotice: (title: String, message: String, classFilter: Int) -> Unit,
) {
    val tokens = LocalAdhyayanTokens.current
    var title by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var classFilter by remember { mutableIntStateOf(0) } // 0 = All, 11, 12

    GlassCard(strong = true, modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = if (isHindi) "छात्रों के लिए नई सूचना / अपडेट जोड़ें" else "Publish Study Notice / Update",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = tokens.textPrimary,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val targets = listOf(
                    0 to (if (isHindi) "दोनों कक्षाएँ" else "Both"),
                    11 to (if (isHindi) "कक्षा 11" else "Class 11"),
                    12 to (if (isHindi) "कक्षा 12" else "Class 12"),
                )
                targets.forEach { (cls, label) ->
                    val active = classFilter == cls
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (active) tokens.secondaryGlow else tokens.glassCard,
                        border = BorderStroke(1.dp, if (active) tokens.secondaryGlow else tokens.glassBorder),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .clickable { classFilter = cls },
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (active) Color.White else tokens.textPrimary,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                        )
                    }
                }
            }
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text(if (isHindi) "सूचना शीर्षक *" else "Notice Title *") },
                singleLine = true,
                colors = fieldColors,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = message,
                onValueChange = { message = it },
                label = { Text(if (isHindi) "संदेश / विवरण *" else "Notice Message *") },
                minLines = 3,
                colors = fieldColors,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            Button(
                onClick = {
                    onAddNotice(title, message, classFilter)
                    title = ""
                    message = ""
                },
                colors = ButtonDefaults.buttonColors(containerColor = tokens.secondaryGlow),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
            ) {
                Icon(Icons.Rounded.Campaign, contentDescription = null, tint = Color.White)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (isHindi) "सूचना प्रकाशित करें" else "Publish Notice",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                )
            }
        }
    }
}

@Composable
private fun ManageHeaderCard(
    customChapterCount: Int,
    overlayCount: Int,
    noticeCount: Int,
    isHindi: Boolean,
    onShareExport: () -> Unit,
) {
    val tokens = LocalAdhyayanTokens.current
    GlassCard(strong = true, modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = if (isHindi) "जोड़ी गई सामग्री का सारांश" else "Added Content Summary",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = tokens.textPrimary,
            )
            Text(
                text = if (isHindi) {
                    "नए अध्याय: $customChapterCount • अपडेटेड अध्याय: $overlayCount • सूचनाएँ: $noticeCount"
                } else {
                    "New Chapters: $customChapterCount • Updated Chapters: $overlayCount • Notices: $noticeCount"
                },
                style = MaterialTheme.typography.bodySmall,
                color = tokens.textSecondary,
            )
            OutlinedButton(
                onClick = onShareExport,
                border = BorderStroke(1.dp, tokens.primaryGlow),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, tint = tokens.primaryGlow)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (isHindi) "कस्टम डेटा बैकअप साझा करें (JSON)" else "Share / Backup Custom Data (JSON)",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = tokens.primaryGlow,
                )
            }
        }
    }
}

@Composable
private fun ClassAndSubjectSelector(
    classNumber: Int,
    subject: SubjectType,
    isHindi: Boolean,
    onClassChange: (Int) -> Unit,
    onSubjectChange: (SubjectType) -> Unit,
) {
    val tokens = LocalAdhyayanTokens.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf(11, 12).forEach { cls ->
                val active = classNumber == cls
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (active) tokens.primaryGlow.copy(alpha = 0.22f) else tokens.glassCard,
                    border = BorderStroke(1.dp, if (active) tokens.primaryGlow else tokens.glassBorder),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onClassChange(cls) },
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 10.dp)) {
                        Text(
                            text = if (isHindi) "कक्षा $cls" else "Class $cls",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (active) tokens.primaryGlow else tokens.textPrimary,
                        )
                    }
                }
            }
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(SubjectType.entries) { subj ->
                val active = subject == subj
                val accent = subjectAccentColor(subj)
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (active) accent else tokens.glassCard,
                    border = BorderStroke(1.dp, if (active) accent else tokens.glassBorder),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .clickable { onSubjectChange(subj) },
                ) {
                    Text(
                        text = if (isHindi) subj.titleHi else subj.titleEn,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = if (active) Color.White else tokens.textPrimary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    )
                }
            }
        }
    }
}
