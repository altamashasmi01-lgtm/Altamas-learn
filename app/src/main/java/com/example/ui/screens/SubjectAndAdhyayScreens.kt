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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.QueryStats
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ChapterMeta
import com.example.data.SubjectType
import com.example.data.SubjectUiModel
import com.example.ui.components.GlassCard
import com.example.ui.components.subjectAccentColor
import com.example.ui.theme.LocalAdhyayanTokens

private fun subjectIcon(subjectKey: String): ImageVector = when (subjectKey) {
    SubjectType.HISTORY.key -> Icons.Rounded.HistoryEdu
    SubjectType.HINDI.key -> Icons.Rounded.AutoStories
    SubjectType.PE.key -> Icons.Rounded.FitnessCenter
    SubjectType.POLSCI.key -> Icons.Rounded.Gavel
    SubjectType.SOCIOLOGY.key -> Icons.Rounded.Groups
    SubjectType.PSYCHOLOGY.key -> Icons.Rounded.Psychology
    SubjectType.GEOGRAPHY.key -> Icons.Rounded.Public
    SubjectType.ECONOMICS.key -> Icons.Rounded.QueryStats
    else -> Icons.Rounded.Category
}

@Composable
fun SubjectListScreen(
    classNumber: Int,
    subjects: List<SubjectUiModel>,
    catalog: List<ChapterMeta>,
    isHindi: Boolean,
    onSelectSubject: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalAdhyayanTokens.current

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .navigationBarsPadding(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Column(modifier = Modifier.padding(bottom = 2.dp)) {
                    Text(
                        text = if (isHindi) "कक्षा $classNumber — विषय चुनें" else "Class $classNumber — Choose Subject",
                        style = MaterialTheme.typography.headlineSmall,
                        color = tokens.textPrimary,
                    )
                    Text(
                        text = if (isHindi) {
                            "सभी ${subjects.size} विषयों की पूर्ण अध्याय सूची"
                        } else {
                            "Complete chapter lists for all ${subjects.size} subjects"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = tokens.textSecondary,
                    )
                }
            }

            items(subjects, key = { it.key }) { subject ->
                val accent = subjectAccentColor(subject)
                val chapters = remember(catalog, classNumber, subject.key) {
                    catalog.filter { it.classNumber == classNumber && it.subjectKey == subject.key }
                }
                val booksSummary = remember(chapters, isHindi) {
                    chapters.map { if (isHindi) it.bookHi else it.bookEn }.distinct().joinToString(" • ")
                }
                GlassCard(
                    strong = true,
                    accentBorder = accent,
                    onClick = { onSelectSubject(subject.key) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("subject_card_${subject.key}"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(accent.copy(alpha = 0.85f), accent.copy(alpha = 0.42f))
                                    )
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = subjectIcon(subject.key),
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                        Spacer(Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isHindi) subject.titleHi else subject.titleEn,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = tokens.textPrimary,
                            )
                            Text(
                                text = if (isHindi) subject.subtitleHi else subject.subtitleEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = accent,
                                fontWeight = FontWeight.Medium,
                            )
                            if (booksSummary.isNotBlank()) {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = booksSummary,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = tokens.textSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = accent.copy(alpha = 0.16f),
                                ) {
                                    Text(
                                        text = if (isHindi) "${chapters.size} अध्याय" else "${chapters.size} Chapters",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = accent,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = tokens.warmGlow.copy(alpha = 0.14f),
                                ) {
                                    Text(
                                        text = "${chapters.sumOf { it.quizCount }} MCQ",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = tokens.warmGlow,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = if (isHindi) "खोलें" else "Open",
                            tint = accent,
                        )
                    }
                }
            }
            item { Spacer(Modifier.height(12.dp)) }
        }
    }
}

@Composable
fun AdhyayListScreen(
    classNumber: Int,
    subject: SubjectUiModel,
    catalog: List<ChapterMeta>,
    quizScores: Map<String, Int>,
    isHindi: Boolean,
    onSelectChapter: (ChapterMeta) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalAdhyayanTokens.current
    val accent = subjectAccentColor(subject)

    val chapters = remember(catalog, classNumber, subject.key) {
        catalog
            .filter { it.classNumber == classNumber && it.subjectKey == subject.key }
            .sortedBy { it.adhyayNumber }
    }

    val grouped = remember(chapters, isHindi, subject.key, classNumber) {
        chapters.groupBy { meta ->
            val bk = if (isHindi) meta.bookHi else meta.bookEn
            val sec = if (isHindi) meta.sectionHi else meta.sectionEn
            if (subject.key == SubjectType.HINDI.key || (subject.key == SubjectType.HISTORY.key && classNumber == 12)) {
                "$bk — $sec"
            } else {
                bk
            }
        }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .navigationBarsPadding(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                GlassCard(
                    accentBorder = accent,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(accent.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AccountBalance,
                                contentDescription = null,
                                tint = accent,
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isHindi) "अध्याय सूची (${chapters.size} अध्याय)" else "Chapter List (${chapters.size} Chapters)",
                                style = MaterialTheme.typography.titleMedium,
                                color = tokens.textPrimary,
                            )
                            Text(
                                text = if (isHindi) {
                                    "प्रत्येक अध्याय में मुख्य नोट्स, 1/3/5 अंक प्रश्न एवं 15 MCQ"
                                } else {
                                    "Each chapter includes Notes, 1/3/5-mark Q&A & 15 MCQs"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = tokens.textSecondary,
                            )
                        }
                    }
                }
            }

            if (chapters.isEmpty()) {
                item {
                    GlassCard(accentBorder = accent, modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = subjectIcon(subject.key),
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(36.dp),
                            )
                            Text(
                                text = if (isHindi) "अभी कोई अध्याय नहीं जोड़ा गया है" else "No chapters added yet",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = tokens.textPrimary,
                            )
                            Text(
                                text = if (isHindi) {
                                    "एडमिन लॉगिन के माध्यम से इस विषय में नए अध्याय, नोट्स, प्रश्न और MCQ जोड़े जा सकते हैं।"
                                } else {
                                    "Use Admin Login to add new chapters, notes, questions & MCQs to this subject."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = tokens.textSecondary,
                            )
                        }
                    }
                }
            }

            grouped.forEach { (groupHeader, groupChapters) ->
                item(key = "hdr_$groupHeader") {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 6.dp, bottom = 2.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .height(18.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(accent)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = groupHeader,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = accent,
                        )
                    }
                }

                items(groupChapters, key = { it.uniqueKey() }) { meta ->
                    val bestScore = quizScores[meta.uniqueKey()]
                    GlassCard(
                        onClick = { onSelectChapter(meta) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("adhyay_card_${meta.adhyayNumber}"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(15.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = accent.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
                            ) {
                                Text(
                                    text = "${meta.adhyayNumber}",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = accent,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                )
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(
                                        text = if (isHindi) meta.labelHi else meta.labelEn,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = accent,
                                    )
                                    if (meta.isCustom) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = tokens.warmGlow.copy(alpha = 0.2f),
                                        ) {
                                            Text(
                                                text = if (isHindi) "नया / एडमिन" else "Admin",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = tokens.warmGlow,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                            )
                                        }
                                    }
                                    if (meta.authorHi.isNotBlank()) {
                                        Text(
                                            text = "• ${if (isHindi) meta.authorHi else meta.authorEn}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = tokens.textSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = if (isHindi) meta.titleHi else meta.titleEn,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = tokens.textPrimary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = if (isHindi) meta.subtitleHi else meta.subtitleEn,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = tokens.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Spacer(Modifier.height(6.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Rounded.Quiz,
                                            contentDescription = null,
                                            tint = tokens.textSecondary,
                                            modifier = Modifier.size(13.dp),
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = "${meta.quizCount} MCQ",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = tokens.textSecondary,
                                        )
                                    }
                                    if (bestScore != null) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = null,
                                                tint = tokens.correct,
                                                modifier = Modifier.size(13.dp),
                                            )
                                            Spacer(Modifier.width(3.dp))
                                            Text(
                                                text = if (isHindi) "सर्वश्रेष्ठ: $bestScore/${meta.quizCount}" else "Best: $bestScore/${meta.quizCount}",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                                color = tokens.correct,
                                            )
                                        }
                                    }
                                }
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = if (isHindi) "अध्याय खोलें" else "Open chapter",
                                tint = tokens.textSecondary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(14.dp)) }
        }
    }
}
