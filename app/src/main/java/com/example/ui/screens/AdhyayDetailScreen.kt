package com.example.ui.screens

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ChapterContent
import com.example.data.ChapterMeta
import com.example.data.DataTable
import com.example.data.SubjectUiModel
import com.example.ui.components.GlassCard
import com.example.ui.components.subjectAccentColor
import com.example.ui.theme.LocalAdhyayanTokens

@Composable
fun AdhyayDetailScreen(
    meta: ChapterMeta,
    subject: SubjectUiModel,
    content: ChapterContent?,
    isLoading: Boolean,
    selectedTab: Int,
    bestQuizScore: Int?,
    isHindi: Boolean,
    onSelectTab: (Int) -> Unit,
    onQuizComplete: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalAdhyayanTokens.current
    val accent = subjectAccentColor(subject)

    val quizCount = content?.quiz?.size ?: meta.quizCount
    val tabs = listOf(
        Triple(Icons.AutoMirrored.Rounded.MenuBook, "मुख्य नोट्स", "Notes"),
        Triple(Icons.Rounded.HelpOutline, "प्रश्नोत्तर", "Questions"),
        Triple(Icons.Rounded.Quiz, "क्विज़ ($quizCount)", "Quiz ($quizCount)"),
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Tab switcher strip
        Surface(
            color = tokens.surface.copy(alpha = if (tokens.isDark) 0.65f else 0.90f),
            border = BorderStroke(0.5.dp, tokens.glassBorder),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 680.dp)
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .clip(RoundedCornerShape(16.dp)),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                tabs.forEachIndexed { index, (icon, labelHi, labelEn) ->
                    val active = selectedTab == index
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (active) accent else Color.Transparent,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectTab(index) }
                            .testTag("adhyay_tab_$index"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (active) Color.White else tokens.textSecondary,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = if (isHindi) labelHi else labelEn,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (active) Color.White else tokens.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }

        if (isLoading || content == null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = accent)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = if (isHindi) "अध्याय लोड हो रहा है..." else "Loading chapter...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = tokens.textSecondary,
                    )
                }
            }
        } else {
            when (selectedTab) {
                0 -> NotesTabContent(
                    content = content,
                    isHindi = isHindi,
                    accent = accent,
                )
                1 -> QuestionsTabContent(
                    content = content,
                    isHindi = isHindi,
                    accent = accent,
                )
                else -> androidx.compose.runtime.key(meta.uniqueKey()) {
                    QuizTabContent(
                        quiz = content.quiz,
                        bestScore = bestQuizScore,
                        isHindi = isHindi,
                        accent = accent,
                        onQuizComplete = onQuizComplete,
                    )
                }
            }
        }
    }
}

@Composable
private fun NotesTabContent(
    content: ChapterContent,
    isHindi: Boolean,
    accent: Color,
) {
    val tokens = LocalAdhyayanTokens.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 680.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Chapter Header Summary Card
        item {
            GlassCard(strong = true, accentBorder = accent, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = accent.copy(alpha = 0.18f),
                        ) {
                            Text(
                                text = if (isHindi) content.labelHi else content.labelEn,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = accent,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                        Text(
                            text = if (isHindi) content.bookHi else content.bookEn,
                            style = MaterialTheme.typography.labelSmall,
                            color = tokens.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = if (isHindi) content.titleHi else content.titleEn,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = tokens.textPrimary,
                    )
                    if (content.authorHi.isNotBlank()) {
                        Text(
                            text = if (isHindi) "रचनाकार: ${content.authorHi}" else "Author / Poet: ${content.authorEn}",
                            style = MaterialTheme.typography.labelMedium,
                            color = accent,
                            modifier = Modifier.padding(top = 2.dp),
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = if (isHindi) content.summaryHi else content.summaryEn,
                        style = MaterialTheme.typography.bodyMedium,
                        color = tokens.textSecondary,
                    )
                }
            }
        }

        // Hindi Bhavarth (Special card for Hindi Elective chapters)
        if (content.bhavarthHi.isNotBlank()) {
            item {
                GlassCard(accentBorder = tokens.warmGlow, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.FormatQuote,
                                contentDescription = null,
                                tint = tokens.warmGlow,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (isHindi) "भावार्थ एवं व्याख्या" else "Literary Meaning (Bhavarth)",
                                style = MaterialTheme.typography.titleMedium,
                                color = tokens.warmGlow,
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = if (isHindi) content.bhavarthHi else content.bhavarthEn,
                            style = MaterialTheme.typography.bodyLarge,
                            color = tokens.textPrimary,
                        )
                    }
                }
            }
        }

        // Hindi Shabdarth Glossary
        if (content.shabdarth.isNotEmpty()) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.AutoStories,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (isHindi) "शब्दार्थ (कठिन शब्द)" else "Glossary (Shabdarth)",
                                style = MaterialTheme.typography.titleMedium,
                                color = tokens.textPrimary,
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        content.shabdarth.forEachIndexed { idx, item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = item.word,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = accent,
                                    modifier = Modifier.weight(0.38f),
                                )
                                Text(
                                    text = if (isHindi) item.meaningHi else "${item.meaningHi} — ${item.meaningEn}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = tokens.textPrimary,
                                    modifier = Modifier.weight(0.62f),
                                )
                            }
                            if (idx < content.shabdarth.lastIndex) {
                                HorizontalDivider(color = tokens.glassBorder.copy(alpha = 0.5f))
                            }
                        }
                    }
                }
            }
        }

        // Structured Notes Sections
        itemsIndexed(content.notes, key = { i, _ -> "note_$i" }) { _, section ->
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (isHindi) section.headingHi else section.headingEn,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = accent,
                    )
                    Spacer(Modifier.height(10.dp))
                    val pts = if (isHindi) section.pointsHi else section.pointsEn
                    pts.forEach { pt ->
                        Row(
                            modifier = Modifier.padding(bottom = 8.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 8.dp)
                                    .size(6.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(accent)
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = pt,
                                style = MaterialTheme.typography.bodyMedium,
                                color = tokens.textPrimary,
                            )
                        }
                    }
                }
            }
        }

        // Key Definitions
        if (content.keyDefinitions.isNotEmpty()) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Key,
                                contentDescription = null,
                                tint = tokens.primaryGlow,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (isHindi) "प्रमुख परिभाषाएँ एवं शब्दावली" else "Key Terms & Definitions",
                                style = MaterialTheme.typography.titleMedium,
                                color = tokens.textPrimary,
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        content.keyDefinitions.forEachIndexed { idx, def ->
                            Column(modifier = Modifier.padding(vertical = 6.dp)) {
                                Text(
                                    text = if (isHindi) def.termHi else def.termEn,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = tokens.primaryGlow,
                                )
                                Text(
                                    text = if (isHindi) def.meaningHi else def.meaningEn,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = tokens.textSecondary,
                                )
                            }
                            if (idx < content.keyDefinitions.lastIndex) {
                                HorizontalDivider(color = tokens.glassBorder.copy(alpha = 0.5f))
                            }
                        }
                    }
                }
            }
        }

        // Tables
        itemsIndexed(content.tables, key = { i, _ -> "tbl_$i" }) { _, tbl ->
            DataTableCard(table = tbl, isHindi = isHindi, accent = accent)
        }

        item { Spacer(Modifier.height(18.dp)) }
    }
}

@Composable
private fun DataTableCard(
    table: DataTable,
    isHindi: Boolean,
    accent: Color,
) {
    val tokens = LocalAdhyayanTokens.current
    val headers = if (isHindi) table.headersHi else table.headersEn
    val rows = if (isHindi) table.rowsHi else table.rowsEn

    GlassCard(accentBorder = accent, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.TableChart,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (isHindi) table.titleHi else table.titleEn,
                    style = MaterialTheme.typography.titleMedium,
                    color = tokens.textPrimary,
                )
            }
            Spacer(Modifier.height(10.dp))
            // Header row
            Surface(
                color = accent.copy(alpha = 0.16f),
                shape = RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                ) {
                    headers.forEach { h ->
                        Text(
                            text = h,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = accent,
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 6.dp),
                        )
                    }
                }
            }
            rows.forEachIndexed { rIdx, row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (rIdx % 2 == 0) Color.Transparent else tokens.textPrimary.copy(alpha = 0.03f)
                        )
                        .padding(horizontal = 10.dp, vertical = 9.dp),
                ) {
                    row.forEach { cell ->
                        Text(
                            text = cell,
                            style = MaterialTheme.typography.bodySmall,
                            color = tokens.textPrimary,
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 6.dp),
                        )
                    }
                }
                if (rIdx < rows.lastIndex) {
                    HorizontalDivider(color = tokens.glassBorder.copy(alpha = 0.45f))
                }
            }
        }
    }
}

@Composable
private fun QuestionsTabContent(
    content: ChapterContent,
    isHindi: Boolean,
    accent: Color,
) {
    val tokens = LocalAdhyayanTokens.current
    var markFilter by remember { mutableIntStateOf(0) } // 0 = All, 1, 3, 5
    val expandedMap = remember { mutableStateMapOf<String, Boolean>() }

    val filtered = remember(markFilter, content.importantQuestions) {
        if (markFilter == 0) content.importantQuestions
        else content.importantQuestions.filter { it.marks == markFilter }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 680.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val options = listOf(0, 1, 3, 5)
                items(options) { m ->
                    val active = markFilter == m
                    val label = when {
                        m == 0 && isHindi -> "सभी प्रश्न (${content.importantQuestions.size})"
                        m == 0 -> "All (${content.importantQuestions.size})"
                        isHindi -> "$m अंक"
                        else -> "$m Mark"
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (active) accent else tokens.glassCard,
                        border = BorderStroke(1.dp, if (active) accent else tokens.glassBorder),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .clickable { markFilter = m }
                            .testTag("question_filter_$m"),
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (active) Color.White else tokens.textPrimary,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                        )
                    }
                }
            }
        }

        itemsIndexed(filtered, key = { i, q -> "${q.marks}_${q.questionHi.hashCode()}_$i" }) { _, q ->
            val qKey = "${q.marks}_${q.questionHi}"
            val isExpanded = expandedMap[qKey] ?: true
            val markColor = when (q.marks) {
                1 -> tokens.primaryGlow
                3 -> tokens.warmGlow
                else -> tokens.secondaryGlow
            }
            GlassCard(
                onClick = { expandedMap[qKey] = !isExpanded },
                accentBorder = markColor,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = markColor.copy(alpha = 0.18f),
                        ) {
                            Text(
                                text = if (isHindi) "${q.marks} अंक" else "${q.marks} Mark${if (q.marks > 1) "s" else ""}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = markColor,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                        Icon(
                            imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = if (isExpanded) {
                                if (isHindi) "उत्तर छिपाएँ" else "Hide answer"
                            } else {
                                if (isHindi) "उत्तर देखें" else "Show answer"
                            },
                            tint = tokens.textSecondary,
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = if (isHindi) q.questionHi else q.questionEn,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = tokens.textPrimary,
                    )
                    AnimatedVisibility(visible = isExpanded) {
                        Column {
                            Spacer(Modifier.height(10.dp))
                            HorizontalDivider(color = tokens.glassBorder.copy(alpha = 0.5f))
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = if (isHindi) "उत्तर:" else "Answer:",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = markColor,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = if (isHindi) q.answerHi else q.answerEn,
                                style = MaterialTheme.typography.bodyMedium,
                                color = tokens.textSecondary,
                            )
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(18.dp)) }
    }
}
