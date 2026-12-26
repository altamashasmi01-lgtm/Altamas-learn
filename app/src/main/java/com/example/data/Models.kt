package com.example.data

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class CatalogWrapper(
    val chapters: List<ChapterMeta>
)

@JsonClass(generateAdapter = true)
data class ChapterMeta(
    val classNumber: Int,
    val subjectKey: String,
    val adhyayNumber: Int,
    val labelHi: String,
    val labelEn: String,
    val bookHi: String,
    val bookEn: String,
    val sectionHi: String,
    val sectionEn: String,
    val authorHi: String = "",
    val authorEn: String = "",
    val titleHi: String,
    val titleEn: String,
    val subtitleHi: String,
    val subtitleEn: String,
    val assetPath: String,
    val quizCount: Int,
    val questionCount: Int,
    val isCustom: Boolean = false,
) {
    fun uniqueKey(): String = "c${classNumber}_${subjectKey}_${adhyayNumber}"
}

@JsonClass(generateAdapter = true)
data class ChapterContent(
    val classNumber: Int,
    val subjectKey: String,
    val adhyayNumber: Int,
    val labelHi: String,
    val labelEn: String,
    val bookHi: String,
    val bookEn: String,
    val sectionHi: String,
    val sectionEn: String,
    val authorHi: String = "",
    val authorEn: String = "",
    val titleHi: String,
    val titleEn: String,
    val subtitleHi: String,
    val subtitleEn: String,
    val summaryHi: String,
    val summaryEn: String,
    val bhavarthHi: String = "",
    val bhavarthEn: String = "",
    val shabdarth: List<ShabdarthItem> = emptyList(),
    val keyDefinitions: List<DefinitionItem> = emptyList(),
    val notes: List<NoteSection> = emptyList(),
    val tables: List<DataTable> = emptyList(),
    val importantQuestions: List<ExamQuestion> = emptyList(),
    val quiz: List<QuizQuestion> = emptyList(),
    val cloudFields: List<String> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class ShabdarthItem(
    val word: String,
    val meaningHi: String,
    val meaningEn: String,
)

@JsonClass(generateAdapter = true)
data class DefinitionItem(
    val termHi: String,
    val termEn: String,
    val meaningHi: String,
    val meaningEn: String,
)

@JsonClass(generateAdapter = true)
data class NoteSection(
    val headingHi: String,
    val headingEn: String,
    val pointsHi: List<String>,
    val pointsEn: List<String>,
)

@JsonClass(generateAdapter = true)
data class DataTable(
    val titleHi: String,
    val titleEn: String,
    val headersHi: List<String>,
    val headersEn: List<String>,
    val rowsHi: List<List<String>>,
    val rowsEn: List<List<String>>,
)

@JsonClass(generateAdapter = true)
data class ExamQuestion(
    val marks: Int,
    val questionHi: String,
    val questionEn: String,
    val answerHi: String,
    val answerEn: String,
)

@JsonClass(generateAdapter = true)
data class QuizQuestion(
    val id: Int,
    val questionHi: String,
    val questionEn: String,
    val optionsHi: List<String>,
    val optionsEn: List<String>,
    val correctIndex: Int,
    val explanationHi: String,
    val explanationEn: String,
)

enum class SubjectType(
    val key: String,
    val titleHi: String,
    val titleEn: String,
    val subtitleHi: String,
    val subtitleEn: String,
) {
    HISTORY(
        key = "history",
        titleHi = "इतिहास",
        titleEn = "History",
        subtitleHi = "विश्व एवं भारतीय इतिहास",
        subtitleEn = "World & Indian History",
    ),
    HINDI(
        key = "hindi",
        titleHi = "हिंदी ऐच्छिक",
        titleEn = "Hindi Elective",
        subtitleHi = "अंतरा एवं अंतराल",
        subtitleEn = "Antra & Antral",
    ),
    PE(
        key = "pe",
        titleHi = "शारीरिक शिक्षा",
        titleEn = "Physical Education",
        subtitleHi = "कोड 048 पाठ्यक्रम",
        subtitleEn = "Code 048 Syllabus",
    ),
    POLSCI(
        key = "polsci",
        titleHi = "राजनीति विज्ञान",
        titleEn = "Political Science",
        subtitleHi = "संविधान एवं समकालीन राजनीति",
        subtitleEn = "Constitution & World Politics",
    ),
    SOCIOLOGY(
        key = "sociology",
        titleHi = "समाजशास्त्र",
        titleEn = "Sociology",
        subtitleHi = "समाज, संस्थाएँ एवं परिवर्तन",
        subtitleEn = "Society, Institutions & Social Change",
    ),
    PSYCHOLOGY(
        key = "psychology",
        titleHi = "मनोविज्ञान",
        titleEn = "Psychology",
        subtitleHi = "मानव व्यवहार, संज्ञान एवं व्यक्तित्व",
        subtitleEn = "Human Behaviour, Cognition & Personality",
    ),
    GEOGRAPHY(
        key = "geography",
        titleHi = "भूगोल",
        titleEn = "Geography",
        subtitleHi = "भौतिक, मानव एवं भारत का भूगोल",
        subtitleEn = "Physical, Human & Indian Geography",
    ),
    ECONOMICS(
        key = "economics",
        titleHi = "अर्थशास्त्र",
        titleEn = "Economics",
        subtitleHi = "सांख्यिकी, व्यष्टि एवं समष्टि अर्थशास्त्र",
        subtitleEn = "Statistics, Micro, Macro & Indian Economy",
    );

    companion object {
        fun fromKey(key: String): SubjectType =
            entries.firstOrNull { it.key == key } ?: HISTORY

        fun findOrNull(key: String): SubjectType? =
            entries.firstOrNull { it.key == key }
    }
}

@JsonClass(generateAdapter = true)
data class CustomSubject(
    val key: String,
    val titleHi: String,
    val titleEn: String,
    val subtitleHi: String = "",
    val subtitleEn: String = "",
    val classFilter: Int = 0, // 0 = Both 11 & 12, 11 = Class 11 only, 12 = Class 12 only
    val accentKey: String = "teal",
    val createdAtMs: Long = 0L,
)

data class SubjectUiModel(
    val key: String,
    val titleHi: String,
    val titleEn: String,
    val subtitleHi: String,
    val subtitleEn: String,
    val accentKey: String,
    val classFilter: Int = 0,
    val builtInType: SubjectType? = null,
    val isCustom: Boolean = false,
) {
    fun supportsClass(classNumber: Int): Boolean =
        classFilter == 0 || classFilter == classNumber
}

fun SubjectType.toUiModel(): SubjectUiModel = SubjectUiModel(
    key = key,
    titleHi = titleHi,
    titleEn = titleEn,
    subtitleHi = subtitleHi,
    subtitleEn = subtitleEn,
    accentKey = key,
    classFilter = 0,
    builtInType = this,
    isCustom = false,
)

fun CustomSubject.toUiModel(): SubjectUiModel = SubjectUiModel(
    key = key,
    titleHi = titleHi,
    titleEn = titleEn,
    subtitleHi = subtitleHi.ifBlank { "कस्टम विषय • एडमिन सामग्री" },
    subtitleEn = subtitleEn.ifBlank { "Custom Subject • Admin Content" },
    accentKey = accentKey,
    classFilter = classFilter,
    builtInType = null,
    isCustom = true,
)

data class ContinueReadingRecord(
    val classNumber: Int,
    val subjectKey: String,
    val adhyayNumber: Int,
    val tabIndex: Int,
    val timestampMs: Long,
)

enum class UserRole {
    GUEST,
    STUDENT,
    ADMIN;

    companion object {
        fun fromKey(key: String?): UserRole =
            entries.firstOrNull { it.name == key } ?: GUEST
    }
}

data class UserSession(
    val role: UserRole = UserRole.GUEST,
    val name: String = "",
    val studentClass: Int = 12,
    val studentId: String = "",
)

@JsonClass(generateAdapter = true)
data class AdminNotice(
    val id: String,
    val titleHi: String,
    val titleEn: String,
    val messageHi: String,
    val messageEn: String,
    val classFilter: Int = 0, // 0 = All, 11 = Class 11, 12 = Class 12
    val createdAtMs: Long = 0L,
)

@JsonClass(generateAdapter = true)
data class ChapterOverlay(
    val extraNotes: List<NoteSection> = emptyList(),
    val extraQuestions: List<ExamQuestion> = emptyList(),
    val extraQuiz: List<QuizQuestion> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class AdminCustomStore(
    val customSubjects: List<CustomSubject> = emptyList(),
    val customChapters: List<ChapterContent> = emptyList(),
    val chapterOverlays: Map<String, ChapterOverlay> = emptyMap(),
    val notices: List<AdminNotice> = emptyList(),
)

