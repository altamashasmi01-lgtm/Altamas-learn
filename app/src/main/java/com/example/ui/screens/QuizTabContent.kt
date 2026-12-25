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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.QuizQuestion
import com.example.ui.components.GlassCard
import com.example.ui.theme.LocalAdhyayanTokens

@Composable
fun QuizTabContent(
    quiz: List<QuizQuestion>,
    bestScore: Int?,
    isHindi: Boolean,
    accent: Color,
    onQuizComplete: (Int) -> Unit,
) {
    val tokens = LocalAdhyayanTokens.current
    var currentIndex by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var score by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }

    if (quiz.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = if (isHindi) "क्विज़ उपलब्ध नहीं है।" else "No quiz available.",
                color = tokens.textSecondary,
            )
        }
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 680.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (finished) {
            val pct = (score * 100) / quiz.size
            val message = when {
                pct >= 85 -> if (isHindi) "शानदार प्रदर्शन! परीक्षा की बेहतरीन तैयारी।" else "Outstanding score! You're exam-ready."
                pct >= 60 -> if (isHindi) "अच्छा प्रयास! थोड़े और अभ्यास से पूर्ण अंक मिलेंगे।" else "Great effort! One more review will lock it in."
                else -> if (isHindi) "मुख्य नोट्स दोबारा पढ़ें और फिर प्रयास करें।" else "Review the Notes tab and try again!"
            }
            item {
                GlassCard(
                    strong = true,
                    accentBorder = tokens.warmGlow,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(tokens.warmGlow.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = tokens.warmGlow,
                                modifier = Modifier.size(40.dp),
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = if (isHindi) "क्विज़ परिणाम" else "Quiz Summary",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = tokens.textPrimary,
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "$score / ${quiz.size}",
                            style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = accent,
                        )
                        Text(
                            text = if (isHindi) "सटीकता: $pct%" else "Accuracy: $pct%",
                            style = MaterialTheme.typography.titleSmall,
                            color = tokens.textSecondary,
                        )
                        if (bestScore != null) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = if (isHindi) "आपका सर्वश्रेष्ठ स्कोर: $bestScore/${quiz.size}" else "Best Saved Score: $bestScore/${quiz.size}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = tokens.correct,
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = tokens.textPrimary,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(20.dp))
                        Button(
                            onClick = {
                                currentIndex = 0
                                selectedOption = null
                                score = 0
                                finished = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = accent),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("quiz_retry_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                tint = Color.White,
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (isHindi) "पुनः प्रयास करें (Retry)" else "Retry Quiz",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                            )
                        }
                    }
                }
            }
        } else {
            val q = quiz[currentIndex]
            val progress = (currentIndex + 1).toFloat() / quiz.size.toFloat()

            // Progress bar & counters
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = if (isHindi) "प्रश्न ${currentIndex + 1} / ${quiz.size}" else "Question ${currentIndex + 1} / ${quiz.size}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = tokens.textPrimary,
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = accent.copy(alpha = 0.16f),
                            ) {
                                Text(
                                    text = if (isHindi) "स्कोर: $score" else "Score: $score",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = accent,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            color = accent,
                            trackColor = tokens.glassBorder,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50)),
                        )
                    }
                }
            }

            // Question Card
            item {
                GlassCard(strong = true, accentBorder = accent, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = if (isHindi) q.questionHi else q.questionEn,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = tokens.textPrimary,
                        )
                    }
                }
            }

            // 4 Options with instant green/red feedback
            val opts = if (isHindi) q.optionsHi else q.optionsEn
            val letters = listOf("A", "B", "C", "D")
            items(opts.size) { optIdx ->
                val picked = selectedOption
                val isAnswered = picked != null
                val isCorrect = optIdx == q.correctIndex
                val isChosen = optIdx == picked

                val borderColor = when {
                    !isAnswered -> tokens.glassBorder
                    isCorrect -> tokens.correct
                    isChosen && !isCorrect -> tokens.wrong
                    else -> tokens.glassBorder.copy(alpha = 0.45f)
                }
                val bgColor = when {
                    !isAnswered -> tokens.glassCard
                    isCorrect -> tokens.correct.copy(alpha = 0.18f)
                    isChosen && !isCorrect -> tokens.wrong.copy(alpha = 0.18f)
                    else -> tokens.glassCard.copy(alpha = 0.6f)
                }
                val badgeColor = when {
                    !isAnswered -> accent
                    isCorrect -> tokens.correct
                    isChosen && !isCorrect -> tokens.wrong
                    else -> tokens.textSecondary
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = bgColor,
                    border = BorderStroke(if (isAnswered && (isCorrect || isChosen)) 1.8.dp else 1.dp, borderColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(enabled = !isAnswered) {
                            selectedOption = optIdx
                            if (optIdx == q.correctIndex) {
                                score += 1
                            }
                        }
                        .testTag("quiz_option_$optIdx"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(badgeColor.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = letters.getOrElse(optIdx) { "${optIdx + 1}" },
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = badgeColor,
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = opts[optIdx],
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = if (isAnswered && (isCorrect || isChosen)) FontWeight.SemiBold else FontWeight.Normal
                            ),
                            color = tokens.textPrimary,
                            modifier = Modifier.weight(1f),
                        )
                        if (isAnswered && isCorrect) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = if (isHindi) "सही उत्तर" else "Correct",
                                tint = tokens.correct,
                                modifier = Modifier.size(22.dp),
                            )
                        } else if (isAnswered && isChosen) {
                            Icon(
                                imageVector = Icons.Rounded.Cancel,
                                contentDescription = if (isHindi) "गलत उत्तर" else "Incorrect",
                                tint = tokens.wrong,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }
            }

            // Explanation + Next button
            item {
                AnimatedVisibility(visible = selectedOption != null) {
                    val isRight = selectedOption == q.correctIndex
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        GlassCard(
                            accentBorder = if (isRight) tokens.correct else tokens.wrong,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Info,
                                    contentDescription = null,
                                    tint = if (isRight) tokens.correct else tokens.wrong,
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = if (isRight) {
                                            if (isHindi) "सही उत्तर!" else "Correct!"
                                        } else {
                                            if (isHindi) "गलत उत्तर — सही विकल्प हरा है" else "Not quite — see the green answer"
                                        },
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = if (isRight) tokens.correct else tokens.wrong,
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = if (isHindi) q.explanationHi else q.explanationEn,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = tokens.textPrimary,
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = {
                                if (currentIndex < quiz.lastIndex) {
                                    currentIndex += 1
                                    selectedOption = null
                                } else {
                                    onQuizComplete(score)
                                    finished = true
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = accent),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("quiz_next_button"),
                        ) {
                            Text(
                                text = if (currentIndex < quiz.lastIndex) {
                                    if (isHindi) "अगला प्रश्न" else "Next Question"
                                } else {
                                    if (isHindi) "परिणाम देखें" else "View Score Summary"
                                },
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                            )
                            Spacer(Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = Color.White,
                            )
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(20.dp)) }
    }
}
