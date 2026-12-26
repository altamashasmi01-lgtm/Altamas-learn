package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ChapterContent
import com.example.data.ChapterMeta
import com.example.data.SubjectType
import com.example.data.SubjectUiModel
import com.example.ui.components.GlassCard
import com.example.ui.theme.LocalAdhyayanTokens

private sealed interface PendingEditTarget {
    data object Summary : PendingEditTarget
    data object Bhavarth : PendingEditTarget
    data class NoteHeading(val secIndex: Int) : PendingEditTarget
    data class NoteBullet(val secIndex: Int, val bulletIndex: Int) : PendingEditTarget
    data class Definition(val index: Int) : PendingEditTarget
    data class Shabdarth(val index: Int) : PendingEditTarget
    data class Question(val index: Int) : PendingEditTarget
    data class Quiz(val index: Int) : PendingEditTarget
    data class TableHeader(val tableIndex: Int) : PendingEditTarget
    data class TableRow(val tableIndex: Int, val rowIndex: Int) : PendingEditTarget
}

private data class PendingDeleteAction(
    val title: String,
    val message: String,
    val onConfirm: () -> Unit,
)

@Composable
internal fun AdminEditExistingTab(
    catalog: List<ChapterMeta>,
    allSubjects: List<SubjectUiModel>,
    selectedChapter: ChapterContent?,
    isLoadingChapter: Boolean,
    isHindi: Boolean,
    fieldColors: TextFieldColors,
    onLoadChapter: (ChapterMeta) -> Unit,
    onSaveChapter: (updated: ChapterContent, msgHi: String, msgEn: String) -> Unit,
) {
    val tokens = LocalAdhyayanTokens.current
    var classNumber by remember { mutableIntStateOf(12) }
    val availableSubjects = remember(allSubjects, classNumber) {
        allSubjects.filter { it.supportsClass(classNumber) }
    }
    var subjectKey by remember { mutableStateOf(SubjectType.HISTORY.key) }
    LaunchedEffect(availableSubjects) {
        if (availableSubjects.none { it.key == subjectKey }) {
            subjectKey = availableSubjects.firstOrNull()?.key ?: SubjectType.HISTORY.key
        }
    }

    val chaptersForSubject = remember(catalog, classNumber, subjectKey) {
        catalog.filter { it.classNumber == classNumber && it.subjectKey == subjectKey }
    }
    var selectedChapterKey by remember { mutableStateOf("") }
    var chapterMenuExpanded by remember { mutableStateOf(false) }

    val selectedMeta = chaptersForSubject.firstOrNull { it.uniqueKey() == selectedChapterKey }
        ?: chaptersForSubject.firstOrNull()

    LaunchedEffect(selectedMeta?.uniqueKey()) {
        selectedMeta?.let {
            selectedChapterKey = it.uniqueKey()
            onLoadChapter(it)
        }
    }

    // 0=Summary, 1=Notes, 2=Glossary, 3=Q&A, 4=MCQ, 5=Tables/Practical
    var sectionTab by remember { mutableIntStateOf(0) }
    var editTarget by remember { mutableStateOf<PendingEditTarget?>(null) }
    var deleteAction by remember { mutableStateOf<PendingDeleteAction?>(null) }

    val activeChapter = selectedChapter?.takeIf {
        selectedMeta != null &&
            it.classNumber == selectedMeta.classNumber &&
            it.subjectKey == selectedMeta.subjectKey &&
            it.adhyayNumber == selectedMeta.adhyayNumber
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Chapter picker card
        GlassCard(strong = true, modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = if (isHindi) "मौजूदा सामग्री संपादित करें या हटाएँ" else "Edit or Delete Existing Content",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = tokens.textPrimary,
                )
                Text(
                    text = if (isHindi) {
                        "कक्षा, विषय और अध्याय चुनें। हर बदलाव सीधे Cloud Firestore व ऑफलाइन कैश में सेव होता है।"
                    } else {
                        "Pick class, subject & chapter. Every edit or deletion saves to Cloud Firestore and local cache immediately."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = tokens.textSecondary,
                )

                ClassAndSubjectSelector(
                    classNumber = classNumber,
                    subjects = availableSubjects,
                    selectedSubjectKey = subjectKey,
                    isHindi = isHindi,
                    onClassChange = { classNumber = it },
                    onSubjectChange = { subjectKey = it },
                )

                if (chaptersForSubject.isNotEmpty() && selectedMeta != null) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = tokens.surface.copy(alpha = 0.55f),
                            border = BorderStroke(1.dp, tokens.glassBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { chapterMenuExpanded = true }
                                .testTag("admin_edit_chapter_dropdown"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "${if (isHindi) selectedMeta.labelHi else selectedMeta.labelEn}: ${if (isHindi) selectedMeta.titleHi else selectedMeta.titleEn}",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = tokens.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                Icon(
                                    imageVector = Icons.Rounded.ArrowDropDown,
                                    contentDescription = if (isHindi) "अध्याय चुनें" else "Choose chapter",
                                    tint = tokens.textSecondary,
                                )
                            }
                        }
                        DropdownMenu(
                            expanded = chapterMenuExpanded,
                            onDismissRequest = { chapterMenuExpanded = false },
                        ) {
                            chaptersForSubject.forEach { ch ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = "${if (isHindi) ch.labelHi else ch.labelEn}: ${if (isHindi) ch.titleHi else ch.titleEn}",
                                            maxLines = 1,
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
                }
            }
        }

        // Section Filter Chips
        if (activeChapter != null) {
            val sectionTabs = listOf(
                0 to if (isHindi) "सारांश" else "Summary",
                1 to if (isHindi) "नोट्स (${activeChapter.notes.size})" else "Notes (${activeChapter.notes.size})",
                2 to if (isHindi) "शब्दावली (${activeChapter.keyDefinitions.size + activeChapter.shabdarth.size})" else "Glossary (${activeChapter.keyDefinitions.size + activeChapter.shabdarth.size})",
                3 to if (isHindi) "प्रश्न-उत्तर (${activeChapter.importantQuestions.size})" else "Q&A (${activeChapter.importantQuestions.size})",
                4 to if (isHindi) "MCQ (${activeChapter.quiz.size})" else "MCQ (${activeChapter.quiz.size})",
                5 to if (isHindi) "तालिका / प्रैक्टिकल (${activeChapter.tables.size})" else "Tables (${activeChapter.tables.size})",
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(sectionTabs, key = { it.first }) { (idx, label) ->
                    val active = sectionTab == idx
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (active) tokens.primaryGlow else tokens.glassCard,
                        border = BorderStroke(1.dp, if (active) tokens.primaryGlow else tokens.glassBorder),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .clickable { sectionTab = idx }
                            .testTag("admin_edit_section_$idx"),
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (active) Color.White else tokens.textPrimary,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        )
                    }
                }
            }
        }

        // Content List
        when {
            isLoadingChapter || activeChapter == null -> {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (isLoadingChapter) {
                            CircularProgressIndicator(color = tokens.warmGlow)
                        } else {
                            Text(
                                text = if (isHindi) "संपादन हेतु अध्याय उपलब्ध नहीं है।" else "No chapter available to edit.",
                                color = tokens.textSecondary,
                            )
                        }
                    }
                }
            }

            sectionTab == 0 -> SummaryEditSection(
                chapter = activeChapter,
                isHindi = isHindi,
                onEditSummary = { editTarget = PendingEditTarget.Summary },
                onDeleteSummary = {
                    deleteAction = PendingDeleteAction(
                        title = if (isHindi) "सारांश हटाएँ?" else "Delete Summary?",
                        message = if (isHindi) "क्या आप इस अध्याय का सारांश हटाना चाहते हैं?" else "Remove the summary text from this chapter?",
                        onConfirm = {
                            onSaveChapter(
                                activeChapter.copy(summaryHi = "", summaryEn = ""),
                                "सारांश हटाया गया",
                                "Summary cleared",
                            )
                        },
                    )
                },
                onEditBhavarth = { editTarget = PendingEditTarget.Bhavarth },
                onDeleteBhavarth = {
                    deleteAction = PendingDeleteAction(
                        title = if (isHindi) "भावार्थ हटाएँ?" else "Delete Bhavarth?",
                        message = if (isHindi) "क्या आप इस अध्याय का भावार्थ हटाना चाहते हैं?" else "Remove the bhavarth text from this chapter?",
                        onConfirm = {
                            onSaveChapter(
                                activeChapter.copy(bhavarthHi = "", bhavarthEn = ""),
                                "भावार्थ हटाया गया",
                                "Bhavarth cleared",
                            )
                        },
                    )
                },
            )

            sectionTab == 1 -> NotesEditSection(
                chapter = activeChapter,
                isHindi = isHindi,
                onEditHeading = { secIdx -> editTarget = PendingEditTarget.NoteHeading(secIdx) },
                onDeleteSection = { secIdx ->
                    val heading = if (isHindi) activeChapter.notes[secIdx].headingHi else activeChapter.notes[secIdx].headingEn
                    deleteAction = PendingDeleteAction(
                        title = if (isHindi) "नोट्स खंड हटाएँ?" else "Delete Note Section?",
                        message = if (isHindi) "'$heading' और इसके सभी बिंदु हट जाएंगे।" else "Delete '$heading' and all its bullets?",
                        onConfirm = {
                            val updated = activeChapter.notes.filterIndexed { i, _ -> i != secIdx }
                            onSaveChapter(activeChapter.copy(notes = updated), "नोट्स खंड हटाया गया", "Note section deleted")
                        },
                    )
                },
                onEditBullet = { secIdx, bIdx -> editTarget = PendingEditTarget.NoteBullet(secIdx, bIdx) },
                onDeleteBullet = { secIdx, bIdx ->
                    deleteAction = PendingDeleteAction(
                        title = if (isHindi) "बिंदु हटाएँ?" else "Delete Bullet?",
                        message = if (isHindi) "क्या आप यह नोट्स बिंदु हटाना चाहते हैं?" else "Delete this note bullet?",
                        onConfirm = {
                            val updatedNotes = activeChapter.notes.mapIndexed { s, sec ->
                                if (s != secIdx) sec
                                else sec.copy(
                                    pointsHi = sec.pointsHi.filterIndexed { i, _ -> i != bIdx },
                                    pointsEn = sec.pointsEn.filterIndexed { i, _ -> i != bIdx },
                                )
                            }
                            onSaveChapter(activeChapter.copy(notes = updatedNotes), "नोट्स बिंदु हटाया गया", "Note bullet deleted")
                        },
                    )
                },
            )

            sectionTab == 2 -> GlossaryEditSection(
                chapter = activeChapter,
                isHindi = isHindi,
                onEditDef = { idx -> editTarget = PendingEditTarget.Definition(idx) },
                onDeleteDef = { idx ->
                    val term = if (isHindi) activeChapter.keyDefinitions[idx].termHi else activeChapter.keyDefinitions[idx].termEn
                    deleteAction = PendingDeleteAction(
                        title = if (isHindi) "शब्दावली हटाएँ?" else "Delete Key Term?",
                        message = if (isHindi) "'$term' को हटाएँ?" else "Delete '$term'?",
                        onConfirm = {
                            val updated = activeChapter.keyDefinitions.filterIndexed { i, _ -> i != idx }
                            onSaveChapter(activeChapter.copy(keyDefinitions = updated), "शब्दावली शब्द हटाया गया", "Glossary term deleted")
                        },
                    )
                },
                onEditShabdarth = { idx -> editTarget = PendingEditTarget.Shabdarth(idx) },
                onDeleteShabdarth = { idx ->
                    val word = activeChapter.shabdarth[idx].word
                    deleteAction = PendingDeleteAction(
                        title = if (isHindi) "शब्दार्थ हटाएँ?" else "Delete Shabdarth?",
                        message = if (isHindi) "'$word' को हटाएँ?" else "Delete '$word'?",
                        onConfirm = {
                            val updated = activeChapter.shabdarth.filterIndexed { i, _ -> i != idx }
                            onSaveChapter(activeChapter.copy(shabdarth = updated), "शब्दार्थ हटाया गया", "Shabdarth deleted")
                        },
                    )
                },
            )

            sectionTab == 3 -> QuestionsEditSection(
                chapter = activeChapter,
                isHindi = isHindi,
                onEdit = { idx -> editTarget = PendingEditTarget.Question(idx) },
                onDelete = { idx ->
                    deleteAction = PendingDeleteAction(
                        title = if (isHindi) "प्रश्न-उत्तर हटाएँ?" else "Delete Q&A Item?",
                        message = if (isHindi) "प्रश्न #${idx + 1} को स्थायी रूप से हटाएँ?" else "Delete Q&A #${idx + 1}?",
                        onConfirm = {
                            val updated = activeChapter.importantQuestions.filterIndexed { i, _ -> i != idx }
                            onSaveChapter(activeChapter.copy(importantQuestions = updated), "प्रश्न-उत्तर हटाया गया", "Q&A item deleted")
                        },
                    )
                },
            )

            sectionTab == 4 -> QuizEditSection(
                chapter = activeChapter,
                isHindi = isHindi,
                onEdit = { idx -> editTarget = PendingEditTarget.Quiz(idx) },
                onDelete = { idx ->
                    deleteAction = PendingDeleteAction(
                        title = if (isHindi) "MCQ हटाएँ?" else "Delete MCQ?",
                        message = if (isHindi) "MCQ #${idx + 1} को स्थायी रूप से हटाएँ?" else "Delete MCQ #${idx + 1}?",
                        onConfirm = {
                            val updated = activeChapter.quiz.filterIndexed { i, _ -> i != idx }
                            onSaveChapter(activeChapter.copy(quiz = updated), "MCQ प्रश्न हटाया गया", "MCQ deleted")
                        },
                    )
                },
            )

            else -> TablesEditSection(
                chapter = activeChapter,
                isHindi = isHindi,
                onEditTableHeader = { tIdx -> editTarget = PendingEditTarget.TableHeader(tIdx) },
                onDeleteTable = { tIdx ->
                    val title = if (isHindi) activeChapter.tables[tIdx].titleHi else activeChapter.tables[tIdx].titleEn
                    deleteAction = PendingDeleteAction(
                        title = if (isHindi) "तालिका हटाएँ?" else "Delete Table?",
                        message = if (isHindi) "'$title' को हटाएँ?" else "Delete '$title'?",
                        onConfirm = {
                            val updated = activeChapter.tables.filterIndexed { i, _ -> i != tIdx }
                            onSaveChapter(activeChapter.copy(tables = updated), "तालिका हटाई गई", "Table deleted")
                        },
                    )
                },
                onEditRow = { tIdx, rIdx -> editTarget = PendingEditTarget.TableRow(tIdx, rIdx) },
                onDeleteRow = { tIdx, rIdx ->
                    deleteAction = PendingDeleteAction(
                        title = if (isHindi) "पंक्ति हटाएँ?" else "Delete Row?",
                        message = if (isHindi) "पंक्ति #${rIdx + 1} हटाएँ?" else "Delete row #${rIdx + 1}?",
                        onConfirm = {
                            val updatedTables = activeChapter.tables.mapIndexed { t, table ->
                                if (t != tIdx) table
                                else table.copy(
                                    rowsHi = table.rowsHi.filterIndexed { i, _ -> i != rIdx },
                                    rowsEn = table.rowsEn.filterIndexed { i, _ -> i != rIdx },
                                )
                            }
                            onSaveChapter(activeChapter.copy(tables = updatedTables), "तालिका पंक्ति हटाई गई", "Table row deleted")
                        },
                    )
                },
            )
        }
    }

    // Active Edit Dialogs
    if (activeChapter != null) {
        when (val target = editTarget) {
            is PendingEditTarget.Summary -> BilingualTextEditDialog(
                title = if (isHindi) "अध्याय सारांश संपादित करें" else "Edit Chapter Summary",
                labelHi = if (isHindi) "सारांश (हिंदी)" else "Summary (Hindi)",
                labelEn = if (isHindi) "सारांश (English)" else "Summary (English)",
                initialHi = activeChapter.summaryHi,
                initialEn = activeChapter.summaryEn,
                isHindi = isHindi,
                fieldColors = fieldColors,
                minLines = 4,
                onSave = { hi, en ->
                    editTarget = null
                    onSaveChapter(
                        activeChapter.copy(summaryHi = hi, summaryEn = en),
                        "सारांश अपडेट किया गया",
                        "Summary updated",
                    )
                },
                onDismiss = { editTarget = null },
            )

            is PendingEditTarget.Bhavarth -> BilingualTextEditDialog(
                title = if (isHindi) "भावार्थ संपादित करें" else "Edit Bhavarth",
                labelHi = if (isHindi) "भावार्थ (हिंदी)" else "Bhavarth (Hindi)",
                labelEn = if (isHindi) "भावार्थ (English)" else "Bhavarth (English)",
                initialHi = activeChapter.bhavarthHi,
                initialEn = activeChapter.bhavarthEn,
                isHindi = isHindi,
                fieldColors = fieldColors,
                minLines = 4,
                onSave = { hi, en ->
                    editTarget = null
                    onSaveChapter(
                        activeChapter.copy(bhavarthHi = hi, bhavarthEn = en),
                        "भावार्थ अपडेट किया गया",
                        "Bhavarth updated",
                    )
                },
                onDismiss = { editTarget = null },
            )

            is PendingEditTarget.NoteHeading -> {
                val sec = activeChapter.notes.getOrNull(target.secIndex)
                if (sec != null) {
                    BilingualTextEditDialog(
                        title = if (isHindi) "नोट्स शीर्षक संपादित करें" else "Edit Note Heading",
                        labelHi = if (isHindi) "शीर्षक (हिंदी)" else "Heading (Hindi)",
                        labelEn = if (isHindi) "शीर्षक (English)" else "Heading (English)",
                        initialHi = sec.headingHi,
                        initialEn = sec.headingEn,
                        isHindi = isHindi,
                        fieldColors = fieldColors,
                        minLines = 1,
                        onSave = { hi, en ->
                            editTarget = null
                            val updated = activeChapter.notes.mapIndexed { i, n ->
                                if (i == target.secIndex) n.copy(headingHi = hi.ifEmpty { en }, headingEn = en.ifEmpty { hi }) else n
                            }
                            onSaveChapter(activeChapter.copy(notes = updated), "नोट्स शीर्षक अपडेट हुआ", "Note heading updated")
                        },
                        onDismiss = { editTarget = null },
                    )
                }
            }

            is PendingEditTarget.NoteBullet -> {
                val sec = activeChapter.notes.getOrNull(target.secIndex)
                if (sec != null && target.bulletIndex < maxOf(sec.pointsHi.size, sec.pointsEn.size)) {
                    BilingualTextEditDialog(
                        title = if (isHindi) "नोट्स बिंदु संपादित करें" else "Edit Note Bullet",
                        labelHi = if (isHindi) "बिंदु (हिंदी)" else "Bullet (Hindi)",
                        labelEn = if (isHindi) "बिंदु (English)" else "Bullet (English)",
                        initialHi = sec.pointsHi.getOrElse(target.bulletIndex) { "" },
                        initialEn = sec.pointsEn.getOrElse(target.bulletIndex) { "" },
                        isHindi = isHindi,
                        fieldColors = fieldColors,
                        minLines = 3,
                        onSave = { hi, en ->
                            editTarget = null
                            val updated = activeChapter.notes.mapIndexed { s, n ->
                                if (s != target.secIndex) n
                                else {
                                    val newHi = n.pointsHi.toMutableList().apply {
                                        if (target.bulletIndex < size) this[target.bulletIndex] = hi.ifEmpty { en }
                                    }
                                    val newEn = n.pointsEn.toMutableList().apply {
                                        if (target.bulletIndex < size) this[target.bulletIndex] = en.ifEmpty { hi }
                                    }
                                    n.copy(pointsHi = newHi, pointsEn = newEn)
                                }
                            }
                            onSaveChapter(activeChapter.copy(notes = updated), "नोट्स बिंदु अपडेट हुआ", "Note bullet updated")
                        },
                        onDismiss = { editTarget = null },
                    )
                }
            }

            is PendingEditTarget.Definition -> {
                val def = activeChapter.keyDefinitions.getOrNull(target.index)
                if (def != null) {
                    DefinitionEditDialog(
                        initial = def,
                        isHindi = isHindi,
                        fieldColors = fieldColors,
                        onSave = { saved ->
                            editTarget = null
                            val updated = activeChapter.keyDefinitions.mapIndexed { i, item ->
                                if (i == target.index) saved else item
                            }
                            onSaveChapter(activeChapter.copy(keyDefinitions = updated), "शब्दावली अपडेट हुई", "Glossary term updated")
                        },
                        onDismiss = { editTarget = null },
                    )
                }
            }

            is PendingEditTarget.Shabdarth -> {
                val sh = activeChapter.shabdarth.getOrNull(target.index)
                if (sh != null) {
                    ShabdarthEditDialog(
                        initial = sh,
                        isHindi = isHindi,
                        fieldColors = fieldColors,
                        onSave = { saved ->
                            editTarget = null
                            val updated = activeChapter.shabdarth.mapIndexed { i, item ->
                                if (i == target.index) saved else item
                            }
                            onSaveChapter(activeChapter.copy(shabdarth = updated), "शब्दार्थ अपडेट हुआ", "Shabdarth updated")
                        },
                        onDismiss = { editTarget = null },
                    )
                }
            }

            is PendingEditTarget.Question -> {
                val q = activeChapter.importantQuestions.getOrNull(target.index)
                if (q != null) {
                    QuestionEditDialog(
                        initial = q,
                        isHindi = isHindi,
                        fieldColors = fieldColors,
                        onSave = { saved ->
                            editTarget = null
                            val updated = activeChapter.importantQuestions.mapIndexed { i, item ->
                                if (i == target.index) saved else item
                            }
                            onSaveChapter(activeChapter.copy(importantQuestions = updated), "प्रश्न-उत्तर अपडेट हुआ", "Q&A item updated")
                        },
                        onDismiss = { editTarget = null },
                    )
                }
            }

            is PendingEditTarget.Quiz -> {
                val q = activeChapter.quiz.getOrNull(target.index)
                if (q != null) {
                    QuizEditDialog(
                        initial = q,
                        isHindi = isHindi,
                        fieldColors = fieldColors,
                        onSave = { saved ->
                            editTarget = null
                            val updated = activeChapter.quiz.mapIndexed { i, item ->
                                if (i == target.index) saved else item
                            }
                            onSaveChapter(activeChapter.copy(quiz = updated), "MCQ प्रश्न अपडेट हुआ", "MCQ updated")
                        },
                        onDismiss = { editTarget = null },
                    )
                }
            }

            is PendingEditTarget.TableHeader -> {
                val t = activeChapter.tables.getOrNull(target.tableIndex)
                if (t != null) {
                    TableHeaderEditDialog(
                        initial = t,
                        isHindi = isHindi,
                        fieldColors = fieldColors,
                        onSave = { tHi, tEn, hHi, hEn ->
                            editTarget = null
                            val updated = activeChapter.tables.mapIndexed { i, item ->
                                if (i == target.tableIndex) item.copy(titleHi = tHi, titleEn = tEn, headersHi = hHi, headersEn = hEn)
                                else item
                            }
                            onSaveChapter(activeChapter.copy(tables = updated), "तालिका अपडेट हुई", "Table updated")
                        },
                        onDismiss = { editTarget = null },
                    )
                }
            }

            is PendingEditTarget.TableRow -> {
                val t = activeChapter.tables.getOrNull(target.tableIndex)
                if (t != null && target.rowIndex < maxOf(t.rowsHi.size, t.rowsEn.size)) {
                    TableRowEditDialog(
                        initialHi = t.rowsHi.getOrElse(target.rowIndex) { emptyList() },
                        initialEn = t.rowsEn.getOrElse(target.rowIndex) { emptyList() },
                        isHindi = isHindi,
                        fieldColors = fieldColors,
                        onSave = { rHi, rEn ->
                            editTarget = null
                            val updated = activeChapter.tables.mapIndexed { i, item ->
                                if (i != target.tableIndex) item
                                else item.copy(
                                    rowsHi = item.rowsHi.toMutableList().apply {
                                        if (target.rowIndex < size) this[target.rowIndex] = rHi
                                    },
                                    rowsEn = item.rowsEn.toMutableList().apply {
                                        if (target.rowIndex < size) this[target.rowIndex] = rEn
                                    },
                                )
                            }
                            onSaveChapter(activeChapter.copy(tables = updated), "तालिका पंक्ति अपडेट हुई", "Table row updated")
                        },
                        onDismiss = { editTarget = null },
                    )
                }
            }

            null -> Unit
        }
    }

    deleteAction?.let { action ->
        ConfirmDeleteDialog(
            title = action.title,
            message = action.message,
            isHindi = isHindi,
            onConfirm = {
                deleteAction = null
                action.onConfirm()
            },
            onDismiss = { deleteAction = null },
        )
    }
}

@Composable
private fun ItemActionButtons(
    isHindi: Boolean,
    editTag: String,
    deleteTag: String,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val tokens = LocalAdhyayanTokens.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onEdit, modifier = Modifier.testTag(editTag)) {
            Icon(
                imageVector = Icons.Rounded.Edit,
                contentDescription = if (isHindi) "संपादित करें" else "Edit",
                tint = tokens.warmGlow,
                modifier = Modifier.size(20.dp),
            )
        }
        IconButton(onClick = onDelete, modifier = Modifier.testTag(deleteTag)) {
            Icon(
                imageVector = Icons.Rounded.Delete,
                contentDescription = if (isHindi) "हटाएँ" else "Delete",
                tint = tokens.wrong,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun SummaryEditSection(
    chapter: ChapterContent,
    isHindi: Boolean,
    onEditSummary: () -> Unit,
    onDeleteSummary: () -> Unit,
    onEditBhavarth: () -> Unit,
    onDeleteBhavarth: () -> Unit,
) {
    val tokens = LocalAdhyayanTokens.current
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (isHindi) "अध्याय सारांश" else "Chapter Summary",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = tokens.primaryGlow,
                        modifier = Modifier.weight(1f),
                    )
                    ItemActionButtons(
                        isHindi = isHindi,
                        editTag = "admin_edit_summary_button",
                        deleteTag = "admin_delete_summary_button",
                        onEdit = onEditSummary,
                        onDelete = onDeleteSummary,
                    )
                }
                Text(
                    text = (if (isHindi) chapter.summaryHi else chapter.summaryEn)
                        .ifBlank { if (isHindi) "(खाली)" else "(Empty)" },
                    style = MaterialTheme.typography.bodySmall,
                    color = tokens.textPrimary,
                )
            }
        }
        if (chapter.bhavarthHi.isNotBlank() || chapter.bhavarthEn.isNotBlank() || chapter.subjectKey == SubjectType.HINDI.key) {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (isHindi) "भावार्थ" else "Bhavarth",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = tokens.secondaryGlow,
                            modifier = Modifier.weight(1f),
                        )
                        ItemActionButtons(
                            isHindi = isHindi,
                            editTag = "admin_edit_bhavarth_button",
                            deleteTag = "admin_delete_bhavarth_button",
                            onEdit = onEditBhavarth,
                            onDelete = onDeleteBhavarth,
                        )
                    }
                    Text(
                        text = (if (isHindi) chapter.bhavarthHi else chapter.bhavarthEn)
                            .ifBlank { if (isHindi) "(खाली)" else "(Empty)" },
                        style = MaterialTheme.typography.bodySmall,
                        color = tokens.textPrimary,
                    )
                }
            }
        }
    }
}

@Composable
private fun NotesEditSection(
    chapter: ChapterContent,
    isHindi: Boolean,
    onEditHeading: (Int) -> Unit,
    onDeleteSection: (Int) -> Unit,
    onEditBullet: (Int, Int) -> Unit,
    onDeleteBullet: (Int, Int) -> Unit,
) {
    val tokens = LocalAdhyayanTokens.current
    if (chapter.notes.isEmpty()) {
        EmptySectionNote(if (isHindi) "कोई नोट्स खंड उपलब्ध नहीं है।" else "No note sections found.")
        return
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        chapter.notes.forEachIndexed { sIdx, sec ->
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (isHindi) sec.headingHi else sec.headingEn,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = tokens.warmGlow,
                            modifier = Modifier.weight(1f),
                        )
                        ItemActionButtons(
                            isHindi = isHindi,
                            editTag = "admin_edit_note_sec_$sIdx",
                            deleteTag = "admin_delete_note_sec_$sIdx",
                            onEdit = { onEditHeading(sIdx) },
                            onDelete = { onDeleteSection(sIdx) },
                        )
                    }
                    val points = if (isHindi) sec.pointsHi else sec.pointsEn
                    points.forEachIndexed { bIdx, pt ->
                        HorizontalDivider(color = tokens.glassBorder.copy(alpha = 0.5f))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "• $pt",
                                style = MaterialTheme.typography.bodySmall,
                                color = tokens.textPrimary,
                                modifier = Modifier.weight(1f),
                            )
                            ItemActionButtons(
                                isHindi = isHindi,
                                editTag = "admin_edit_bullet_${sIdx}_$bIdx",
                                deleteTag = "admin_delete_bullet_${sIdx}_$bIdx",
                                onEdit = { onEditBullet(sIdx, bIdx) },
                                onDelete = { onDeleteBullet(sIdx, bIdx) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GlossaryEditSection(
    chapter: ChapterContent,
    isHindi: Boolean,
    onEditDef: (Int) -> Unit,
    onDeleteDef: (Int) -> Unit,
    onEditShabdarth: (Int) -> Unit,
    onDeleteShabdarth: (Int) -> Unit,
) {
    val tokens = LocalAdhyayanTokens.current
    if (chapter.keyDefinitions.isEmpty() && chapter.shabdarth.isEmpty()) {
        EmptySectionNote(if (isHindi) "कोई शब्दावली उपलब्ध नहीं है।" else "No glossary items found.")
        return
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        chapter.keyDefinitions.forEachIndexed { idx, def ->
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isHindi) def.termHi else def.termEn,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = tokens.secondaryGlow,
                        )
                        Text(
                            text = if (isHindi) def.meaningHi else def.meaningEn,
                            style = MaterialTheme.typography.bodySmall,
                            color = tokens.textPrimary,
                        )
                    }
                    ItemActionButtons(
                        isHindi = isHindi,
                        editTag = "admin_edit_def_$idx",
                        deleteTag = "admin_delete_def_$idx",
                        onEdit = { onEditDef(idx) },
                        onDelete = { onDeleteDef(idx) },
                    )
                }
            }
        }
        chapter.shabdarth.forEachIndexed { idx, sh ->
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = sh.word,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = tokens.primaryGlow,
                        )
                        Text(
                            text = if (isHindi) sh.meaningHi else sh.meaningEn,
                            style = MaterialTheme.typography.bodySmall,
                            color = tokens.textPrimary,
                        )
                    }
                    ItemActionButtons(
                        isHindi = isHindi,
                        editTag = "admin_edit_shabdarth_$idx",
                        deleteTag = "admin_delete_shabdarth_$idx",
                        onEdit = { onEditShabdarth(idx) },
                        onDelete = { onDeleteShabdarth(idx) },
                    )
                }
            }
        }
    }
}

@Composable
private fun QuestionsEditSection(
    chapter: ChapterContent,
    isHindi: Boolean,
    onEdit: (Int) -> Unit,
    onDelete: (Int) -> Unit,
) {
    val tokens = LocalAdhyayanTokens.current
    if (chapter.importantQuestions.isEmpty()) {
        EmptySectionNote(if (isHindi) "कोई प्रश्न-उत्तर उपलब्ध नहीं है।" else "No Q&A items found.")
        return
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        chapter.importantQuestions.forEachIndexed { idx, q ->
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "#${idx + 1} • ${q.marks} ${if (isHindi) "अंक" else "Marks"}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = tokens.warmGlow,
                        )
                        Text(
                            text = if (isHindi) q.questionHi else q.questionEn,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = tokens.textPrimary,
                        )
                        Text(
                            text = if (isHindi) q.answerHi else q.answerEn,
                            style = MaterialTheme.typography.bodySmall,
                            color = tokens.textSecondary,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    ItemActionButtons(
                        isHindi = isHindi,
                        editTag = "admin_edit_qa_$idx",
                        deleteTag = "admin_delete_qa_$idx",
                        onEdit = { onEdit(idx) },
                        onDelete = { onDelete(idx) },
                    )
                }
            }
        }
    }
}

@Composable
private fun QuizEditSection(
    chapter: ChapterContent,
    isHindi: Boolean,
    onEdit: (Int) -> Unit,
    onDelete: (Int) -> Unit,
) {
    val tokens = LocalAdhyayanTokens.current
    if (chapter.quiz.isEmpty()) {
        EmptySectionNote(if (isHindi) "कोई MCQ प्रश्न उपलब्ध नहीं है।" else "No MCQ questions found.")
        return
    }
    val letters = listOf("A", "B", "C", "D")
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        chapter.quiz.forEachIndexed { idx, q ->
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "MCQ #${idx + 1} • ${if (isHindi) "उत्तर" else "Ans"}: ${letters.getOrElse(q.correctIndex) { "A" }}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = tokens.correct,
                        )
                        Text(
                            text = if (isHindi) q.questionHi else q.questionEn,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = tokens.textPrimary,
                        )
                        val opts = if (isHindi) q.optionsHi else q.optionsEn
                        Text(
                            text = opts.mapIndexed { i, o -> "${letters.getOrElse(i) { "?" }}) $o" }.joinToString(" • "),
                            style = MaterialTheme.typography.labelSmall,
                            color = tokens.textSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    ItemActionButtons(
                        isHindi = isHindi,
                        editTag = "admin_edit_mcq_$idx",
                        deleteTag = "admin_delete_mcq_$idx",
                        onEdit = { onEdit(idx) },
                        onDelete = { onDelete(idx) },
                    )
                }
            }
        }
    }
}

@Composable
private fun TablesEditSection(
    chapter: ChapterContent,
    isHindi: Boolean,
    onEditTableHeader: (Int) -> Unit,
    onDeleteTable: (Int) -> Unit,
    onEditRow: (Int, Int) -> Unit,
    onDeleteRow: (Int, Int) -> Unit,
) {
    val tokens = LocalAdhyayanTokens.current
    if (chapter.tables.isEmpty()) {
        EmptySectionNote(if (isHindi) "इस अध्याय में कोई तालिका / प्रैक्टिकल नहीं है।" else "No tables or practical entries in this chapter.")
        return
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        chapter.tables.forEachIndexed { tIdx, table ->
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (isHindi) table.titleHi else table.titleEn,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = tokens.primaryGlow,
                            modifier = Modifier.weight(1f),
                        )
                        ItemActionButtons(
                            isHindi = isHindi,
                            editTag = "admin_edit_table_$tIdx",
                            deleteTag = "admin_delete_table_$tIdx",
                            onEdit = { onEditTableHeader(tIdx) },
                            onDelete = { onDeleteTable(tIdx) },
                        )
                    }
                    val headers = if (isHindi) table.headersHi else table.headersEn
                    Text(
                        text = headers.joinToString(" | "),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = tokens.textSecondary,
                    )
                    val rows = if (isHindi) table.rowsHi else table.rowsEn
                    rows.forEachIndexed { rIdx, row ->
                        HorizontalDivider(color = tokens.glassBorder.copy(alpha = 0.5f))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = row.joinToString(" | "),
                                style = MaterialTheme.typography.bodySmall,
                                color = tokens.textPrimary,
                                modifier = Modifier.weight(1f),
                            )
                            ItemActionButtons(
                                isHindi = isHindi,
                                editTag = "admin_edit_row_${tIdx}_$rIdx",
                                deleteTag = "admin_delete_row_${tIdx}_$rIdx",
                                onEdit = { onEditRow(tIdx, rIdx) },
                                onDelete = { onDeleteRow(tIdx, rIdx) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptySectionNote(text: String) {
    val tokens = LocalAdhyayanTokens.current
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = tokens.textSecondary,
            )
        }
    }
}
