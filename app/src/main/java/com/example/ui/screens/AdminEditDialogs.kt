package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.DataTable
import com.example.data.DefinitionItem
import com.example.data.ExamQuestion
import com.example.data.QuizQuestion
import com.example.data.ShabdarthItem
import com.example.ui.components.GlassCard
import com.example.ui.theme.LocalAdhyayanTokens

@Composable
internal fun ConfirmDeleteDialog(
    title: String,
    message: String,
    isHindi: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val tokens = LocalAdhyayanTokens.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = tokens.surface,
        titleContentColor = tokens.textPrimary,
        textContentColor = tokens.textSecondary,
        title = { Text(text = title, fontWeight = FontWeight.Bold) },
        text = { Text(text = message) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = tokens.wrong),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("admin_confirm_delete_button"),
            ) {
                Text(
                    text = if (isHindi) "हटाएँ" else "Delete",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("admin_cancel_delete_button"),
            ) {
                Text(
                    text = if (isHindi) "रद्द करें" else "Cancel",
                    color = tokens.textSecondary,
                )
            }
        },
    )
}

@Composable
private fun EditModalShell(
    title: String,
    isHindi: Boolean,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit,
) {
    val tokens = LocalAdhyayanTokens.current
    Dialog(onDismissRequest = onDismiss) {
        GlassCard(
            strong = true,
            accentBorder = tokens.warmGlow,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 620.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = tokens.textPrimary,
                )
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    content()
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        border = BorderStroke(1.dp, tokens.glassBorder),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                    ) {
                        Text(
                            text = if (isHindi) "रद्द करें" else "Cancel",
                            color = tokens.textSecondary,
                        )
                    }
                    Button(
                        onClick = onSave,
                        colors = ButtonDefaults.buttonColors(containerColor = tokens.warmGlow),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("admin_edit_save_button"),
                    ) {
                        Text(
                            text = if (isHindi) "सेव करें" else "Save",
                            color = Color.Black,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun BilingualTextEditDialog(
    title: String,
    labelHi: String,
    labelEn: String,
    initialHi: String,
    initialEn: String,
    isHindi: Boolean,
    fieldColors: TextFieldColors,
    minLines: Int = 2,
    onSave: (hi: String, en: String) -> Unit,
    onDismiss: () -> Unit,
) {
    var hi by remember(initialHi) { mutableStateOf(initialHi) }
    var en by remember(initialEn) { mutableStateOf(initialEn) }

    EditModalShell(
        title = title,
        isHindi = isHindi,
        onSave = { onSave(hi.trim(), en.trim()) },
        onDismiss = onDismiss,
    ) {
        OutlinedTextField(
            value = hi,
            onValueChange = { hi = it },
            label = { Text(labelHi) },
            minLines = minLines,
            colors = fieldColors,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("admin_edit_field_hi"),
        )
        OutlinedTextField(
            value = en,
            onValueChange = { en = it },
            label = { Text(labelEn) },
            minLines = minLines,
            colors = fieldColors,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("admin_edit_field_en"),
        )
    }
}

@Composable
internal fun DefinitionEditDialog(
    initial: DefinitionItem,
    isHindi: Boolean,
    fieldColors: TextFieldColors,
    onSave: (DefinitionItem) -> Unit,
    onDismiss: () -> Unit,
) {
    var termHi by remember(initial) { mutableStateOf(initial.termHi) }
    var termEn by remember(initial) { mutableStateOf(initial.termEn) }
    var meaningHi by remember(initial) { mutableStateOf(initial.meaningHi) }
    var meaningEn by remember(initial) { mutableStateOf(initial.meaningEn) }

    EditModalShell(
        title = if (isHindi) "शब्दावली संपादित करें" else "Edit Glossary Term",
        isHindi = isHindi,
        onSave = {
            onSave(
                DefinitionItem(
                    termHi = termHi.trim().ifEmpty { termEn.trim() },
                    termEn = termEn.trim().ifEmpty { termHi.trim() },
                    meaningHi = meaningHi.trim().ifEmpty { meaningEn.trim() },
                    meaningEn = meaningEn.trim().ifEmpty { meaningHi.trim() },
                )
            )
        },
        onDismiss = onDismiss,
    ) {
        OutlinedTextField(
            value = termHi,
            onValueChange = { termHi = it },
            label = { Text(if (isHindi) "शब्द (हिंदी)" else "Term (Hindi)") },
            singleLine = true,
            colors = fieldColors,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = termEn,
            onValueChange = { termEn = it },
            label = { Text(if (isHindi) "शब्द (English)" else "Term (English)") },
            singleLine = true,
            colors = fieldColors,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = meaningHi,
            onValueChange = { meaningHi = it },
            label = { Text(if (isHindi) "अर्थ / परिभाषा (हिंदी)" else "Meaning (Hindi)") },
            minLines = 2,
            colors = fieldColors,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = meaningEn,
            onValueChange = { meaningEn = it },
            label = { Text(if (isHindi) "अर्थ / परिभाषा (English)" else "Meaning (English)") },
            minLines = 2,
            colors = fieldColors,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
internal fun ShabdarthEditDialog(
    initial: ShabdarthItem,
    isHindi: Boolean,
    fieldColors: TextFieldColors,
    onSave: (ShabdarthItem) -> Unit,
    onDismiss: () -> Unit,
) {
    var word by remember(initial) { mutableStateOf(initial.word) }
    var meaningHi by remember(initial) { mutableStateOf(initial.meaningHi) }
    var meaningEn by remember(initial) { mutableStateOf(initial.meaningEn) }

    EditModalShell(
        title = if (isHindi) "शब्दार्थ संपादित करें" else "Edit Shabdarth",
        isHindi = isHindi,
        onSave = {
            onSave(
                ShabdarthItem(
                    word = word.trim(),
                    meaningHi = meaningHi.trim(),
                    meaningEn = meaningEn.trim().ifEmpty { meaningHi.trim() },
                )
            )
        },
        onDismiss = onDismiss,
    ) {
        OutlinedTextField(
            value = word,
            onValueChange = { word = it },
            label = { Text(if (isHindi) "शब्द" else "Word") },
            singleLine = true,
            colors = fieldColors,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = meaningHi,
            onValueChange = { meaningHi = it },
            label = { Text(if (isHindi) "अर्थ (हिंदी)" else "Meaning (Hindi)") },
            minLines = 2,
            colors = fieldColors,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = meaningEn,
            onValueChange = { meaningEn = it },
            label = { Text(if (isHindi) "अर्थ (English)" else "Meaning (English)") },
            minLines = 2,
            colors = fieldColors,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
internal fun QuestionEditDialog(
    initial: ExamQuestion,
    isHindi: Boolean,
    fieldColors: TextFieldColors,
    onSave: (ExamQuestion) -> Unit,
    onDismiss: () -> Unit,
) {
    val tokens = LocalAdhyayanTokens.current
    var marks by remember(initial) { mutableIntStateOf(initial.marks) }
    var qHi by remember(initial) { mutableStateOf(initial.questionHi) }
    var qEn by remember(initial) { mutableStateOf(initial.questionEn) }
    var aHi by remember(initial) { mutableStateOf(initial.answerHi) }
    var aEn by remember(initial) { mutableStateOf(initial.answerEn) }

    EditModalShell(
        title = if (isHindi) "प्रश्न-उत्तर संपादित करें" else "Edit Q&A Item",
        isHindi = isHindi,
        onSave = {
            onSave(
                ExamQuestion(
                    marks = marks,
                    questionHi = qHi.trim().ifEmpty { qEn.trim() },
                    questionEn = qEn.trim().ifEmpty { qHi.trim() },
                    answerHi = aHi.trim().ifEmpty { aEn.trim() },
                    answerEn = aEn.trim().ifEmpty { aHi.trim() },
                )
            )
        },
        onDismiss = onDismiss,
    ) {
        Text(
            text = if (isHindi) "अंक (Marks):" else "Marks:",
            style = MaterialTheme.typography.labelMedium,
            color = tokens.textSecondary,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(1, 2, 3, 5, 6).forEach { m ->
                val active = marks == m
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (active) tokens.primaryGlow else tokens.glassCard,
                    border = BorderStroke(1.dp, if (active) tokens.primaryGlow else tokens.glassBorder),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { marks = m },
                ) {
                    Text(
                        text = "$m",
                        color = if (active) Color.White else tokens.textPrimary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    )
                }
            }
        }
        OutlinedTextField(
            value = qHi,
            onValueChange = { qHi = it },
            label = { Text(if (isHindi) "प्रश्न (हिंदी)" else "Question (Hindi)") },
            minLines = 2,
            colors = fieldColors,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = qEn,
            onValueChange = { qEn = it },
            label = { Text(if (isHindi) "प्रश्न (English)" else "Question (English)") },
            minLines = 2,
            colors = fieldColors,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = aHi,
            onValueChange = { aHi = it },
            label = { Text(if (isHindi) "उत्तर (हिंदी)" else "Answer (Hindi)") },
            minLines = 3,
            colors = fieldColors,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = aEn,
            onValueChange = { aEn = it },
            label = { Text(if (isHindi) "उत्तर (English)" else "Answer (English)") },
            minLines = 3,
            colors = fieldColors,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
internal fun QuizEditDialog(
    initial: QuizQuestion,
    isHindi: Boolean,
    fieldColors: TextFieldColors,
    onSave: (QuizQuestion) -> Unit,
    onDismiss: () -> Unit,
) {
    val tokens = LocalAdhyayanTokens.current
    var qHi by remember(initial) { mutableStateOf(initial.questionHi) }
    var qEn by remember(initial) { mutableStateOf(initial.questionEn) }
    var oHi0 by remember(initial) { mutableStateOf(initial.optionsHi.getOrElse(0) { "" }) }
    var oHi1 by remember(initial) { mutableStateOf(initial.optionsHi.getOrElse(1) { "" }) }
    var oHi2 by remember(initial) { mutableStateOf(initial.optionsHi.getOrElse(2) { "" }) }
    var oHi3 by remember(initial) { mutableStateOf(initial.optionsHi.getOrElse(3) { "" }) }
    var oEn0 by remember(initial) { mutableStateOf(initial.optionsEn.getOrElse(0) { "" }) }
    var oEn1 by remember(initial) { mutableStateOf(initial.optionsEn.getOrElse(1) { "" }) }
    var oEn2 by remember(initial) { mutableStateOf(initial.optionsEn.getOrElse(2) { "" }) }
    var oEn3 by remember(initial) { mutableStateOf(initial.optionsEn.getOrElse(3) { "" }) }
    var correctIdx by remember(initial) { mutableIntStateOf(initial.correctIndex.coerceIn(0, 3)) }
    var expHi by remember(initial) { mutableStateOf(initial.explanationHi) }
    var expEn by remember(initial) { mutableStateOf(initial.explanationEn) }

    EditModalShell(
        title = if (isHindi) "MCQ प्रश्न संपादित करें" else "Edit MCQ Question",
        isHindi = isHindi,
        onSave = {
            val hiOpts = listOf(oHi0, oHi1, oHi2, oHi3).map { it.trim() }
            val enOpts = listOf(oEn0, oEn1, oEn2, oEn3).mapIndexed { i, v -> v.trim().ifEmpty { hiOpts[i] } }
            val finalHiOpts = hiOpts.mapIndexed { i, v -> v.ifEmpty { enOpts[i] } }
            onSave(
                initial.copy(
                    questionHi = qHi.trim().ifEmpty { qEn.trim() },
                    questionEn = qEn.trim().ifEmpty { qHi.trim() },
                    optionsHi = finalHiOpts,
                    optionsEn = enOpts,
                    correctIndex = correctIdx.coerceIn(0, 3),
                    explanationHi = expHi.trim().ifEmpty { expEn.trim() },
                    explanationEn = expEn.trim().ifEmpty { expHi.trim() },
                )
            )
        },
        onDismiss = onDismiss,
    ) {
        OutlinedTextField(
            value = qHi,
            onValueChange = { qHi = it },
            label = { Text(if (isHindi) "प्रश्न (हिंदी)" else "Question (Hindi)") },
            minLines = 2,
            colors = fieldColors,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = qEn,
            onValueChange = { qEn = it },
            label = { Text(if (isHindi) "प्रश्न (English)" else "Question (English)") },
            minLines = 2,
            colors = fieldColors,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
        )

        val hiStateList = listOf(
            oHi0 to { v: String -> oHi0 = v },
            oHi1 to { v: String -> oHi1 = v },
            oHi2 to { v: String -> oHi2 = v },
            oHi3 to { v: String -> oHi3 = v },
        )
        val enStateList = listOf(
            oEn0 to { v: String -> oEn0 = v },
            oEn1 to { v: String -> oEn1 = v },
            oEn2 to { v: String -> oEn2 = v },
            oEn3 to { v: String -> oEn3 = v },
        )
        val letters = listOf("A", "B", "C", "D")
        for (i in 0..3) {
            OutlinedTextField(
                value = hiStateList[i].first,
                onValueChange = hiStateList[i].second,
                label = { Text("${if (isHindi) "विकल्प" else "Option"} ${letters[i]} (HI)") },
                singleLine = true,
                colors = fieldColors,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = enStateList[i].first,
                onValueChange = enStateList[i].second,
                label = { Text("${if (isHindi) "विकल्प" else "Option"} ${letters[i]} (EN)") },
                singleLine = true,
                colors = fieldColors,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            )
        }

        Text(
            text = if (isHindi) "सही उत्तर चुनें:" else "Correct Answer:",
            style = MaterialTheme.typography.labelMedium,
            color = tokens.textSecondary,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            letters.forEachIndexed { idx, letter ->
                val active = correctIdx == idx
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (active) tokens.correct else tokens.glassCard,
                    border = BorderStroke(1.dp, if (active) tokens.correct else tokens.glassBorder),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { correctIdx = idx },
                ) {
                    Text(
                        text = letter,
                        color = if (active) Color.Black else tokens.textPrimary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    )
                }
            }
        }

        OutlinedTextField(
            value = expHi,
            onValueChange = { expHi = it },
            label = { Text(if (isHindi) "व्याख्या (हिंदी)" else "Explanation (Hindi)") },
            minLines = 2,
            colors = fieldColors,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = expEn,
            onValueChange = { expEn = it },
            label = { Text(if (isHindi) "व्याख्या (English)" else "Explanation (English)") },
            minLines = 2,
            colors = fieldColors,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
internal fun TableHeaderEditDialog(
    initial: DataTable,
    isHindi: Boolean,
    fieldColors: TextFieldColors,
    onSave: (titleHi: String, titleEn: String, headersHi: List<String>, headersEn: List<String>) -> Unit,
    onDismiss: () -> Unit,
) {
    var titleHi by remember(initial) { mutableStateOf(initial.titleHi) }
    var titleEn by remember(initial) { mutableStateOf(initial.titleEn) }
    var headersHi by remember(initial) { mutableStateOf(initial.headersHi.joinToString(" | ")) }
    var headersEn by remember(initial) { mutableStateOf(initial.headersEn.joinToString(" | ")) }

    EditModalShell(
        title = if (isHindi) "तालिका / प्रैक्टिकल संपादित करें" else "Edit Table / Practical",
        isHindi = isHindi,
        onSave = {
            val hHi = headersHi.split("|").map { it.trim() }.filter { it.isNotEmpty() }
            val hEn = headersEn.split("|").map { it.trim() }.filter { it.isNotEmpty() }
            onSave(titleHi.trim(), titleEn.trim(), hHi, if (hEn.isNotEmpty()) hEn else hHi)
        },
        onDismiss = onDismiss,
    ) {
        OutlinedTextField(
            value = titleHi,
            onValueChange = { titleHi = it },
            label = { Text(if (isHindi) "शीर्षक (हिंदी)" else "Title (Hindi)") },
            singleLine = true,
            colors = fieldColors,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = titleEn,
            onValueChange = { titleEn = it },
            label = { Text(if (isHindi) "शीर्षक (English)" else "Title (English)") },
            singleLine = true,
            colors = fieldColors,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = headersHi,
            onValueChange = { headersHi = it },
            label = { Text(if (isHindi) "कॉलम हेडिंग (HI) — | से अलग करें" else "Headers (HI) — separate with |") },
            minLines = 2,
            colors = fieldColors,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = headersEn,
            onValueChange = { headersEn = it },
            label = { Text(if (isHindi) "कॉलम हेडिंग (EN) — | से अलग करें" else "Headers (EN) — separate with |") },
            minLines = 2,
            colors = fieldColors,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
internal fun TableRowEditDialog(
    initialHi: List<String>,
    initialEn: List<String>,
    isHindi: Boolean,
    fieldColors: TextFieldColors,
    onSave: (rowHi: List<String>, rowEn: List<String>) -> Unit,
    onDismiss: () -> Unit,
) {
    var rowHi by remember(initialHi) { mutableStateOf(initialHi.joinToString(" | ")) }
    var rowEn by remember(initialEn) { mutableStateOf(initialEn.joinToString(" | ")) }

    EditModalShell(
        title = if (isHindi) "पंक्ति संपादित करें" else "Edit Table Row",
        isHindi = isHindi,
        onSave = {
            val rHi = rowHi.split("|").map { it.trim() }
            val rEn = rowEn.split("|").map { it.trim() }
            onSave(rHi, if (rEn.isNotEmpty() && rEn.any { it.isNotEmpty() }) rEn else rHi)
        },
        onDismiss = onDismiss,
    ) {
        Text(
            text = if (isHindi) "प्रत्येक कॉलम को | चिह्न से अलग करें" else "Separate each column with |",
            style = MaterialTheme.typography.bodySmall,
            color = LocalAdhyayanTokens.current.textSecondary,
        )
        OutlinedTextField(
            value = rowHi,
            onValueChange = { rowHi = it },
            label = { Text(if (isHindi) "पंक्ति (हिंदी)" else "Row (Hindi)") },
            minLines = 2,
            colors = fieldColors,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = rowEn,
            onValueChange = { rowEn = it },
            label = { Text(if (isHindi) "पंक्ति (English)" else "Row (English)") },
            minLines = 2,
            colors = fieldColors,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
