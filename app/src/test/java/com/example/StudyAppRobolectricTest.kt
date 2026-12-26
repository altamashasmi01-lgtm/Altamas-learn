package com.example

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.ChapterContent
import com.example.data.CustomSubject
import com.example.data.ExamQuestion
import com.example.data.NoteSection
import com.example.data.PreferencesStore
import com.example.data.QuizQuestion
import com.example.data.StudyRepository
import com.example.data.SubjectType
import com.example.data.UserRole
import com.example.ui.StudyViewModel
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class StudyAppRobolectricTest {

    @Test
    fun `catalog has 229 chapters across all 8 NCERT subjects and all chapters deserialize cleanly`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = StudyRepository(context)
        val catalog = repo.loadCatalog()

        assertEquals(229, catalog.size)

        val expectedCounts = mapOf(
            (11 to "history") to 7,
            (12 to "history") to 12,
            (11 to "hindi") to 18,
            (12 to "hindi") to 20,
            (11 to "pe") to 10,
            (12 to "pe") to 10,
            (11 to "polsci") to 18,
            (12 to "polsci") to 15,
            (11 to "geography") to 26,
            (12 to "geography") to 21,
            (11 to "economics") to 14,
            (12 to "economics") to 15,
            (11 to "sociology") to 10,
            (12 to "sociology") to 15,
            (11 to "psychology") to 10,
            (12 to "psychology") to 8,
        )

        for ((key, expected) in expectedCounts) {
            val actual = catalog.count { it.classNumber == key.first && it.subjectKey == key.second }
            assertEquals("Count mismatch for class ${key.first} ${key.second}", expected, actual)
        }

        val newKeys = setOf("geography", "economics", "sociology", "psychology")
        for (meta in catalog) {
            val chapter = repo.loadChapter(meta)
            assertNotNull("Failed to deserialize ${meta.assetPath}", chapter)
            chapter!!
            assertTrue("Blank titleHi in ${meta.assetPath}", chapter.titleHi.isNotBlank())
            assertTrue("Blank summaryHi in ${meta.assetPath}", chapter.summaryHi.isNotBlank())
            assertTrue("Missing notes in ${meta.assetPath}", chapter.notes.isNotEmpty())
            assertTrue("Missing questions in ${meta.assetPath}", chapter.importantQuestions.isNotEmpty())
            assertTrue("Missing quiz in ${meta.assetPath}", chapter.quiz.isNotEmpty())
            chapter.quiz.forEach { q ->
                assertTrue(
                    "Invalid quiz correctIndex in ${meta.assetPath}",
                    q.correctIndex in 0 until q.optionsHi.size
                )
            }
            if (meta.subjectKey in newKeys) {
                assertTrue("Expected >= 6 definitions in ${meta.assetPath}", chapter.keyDefinitions.size >= 6)
                assertTrue("Expected >= 5 note sections in ${meta.assetPath}", chapter.notes.size >= 5)
                assertTrue("Expected >= 1 table in ${meta.assetPath}", chapter.tables.isNotEmpty())
                assertTrue("Expected >= 12 questions in ${meta.assetPath}", chapter.importantQuestions.size >= 12)
                assertTrue("Expected >= 15 MCQs in ${meta.assetPath}", chapter.quiz.size >= 15)
            }
        }
    }

    @Test
    fun `student login and admin password normalization work as expected`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val store = PreferencesStore(context)
        store.logoutSession()

        store.saveStudentSession("Altamash", 11, "R-11")
        val studentSession = store.getUserSession()
        assertEquals(UserRole.STUDENT, studentSession.role)
        assertEquals("Altamash", studentSession.name)
        assertEquals(11, studentSession.studentClass)
        assertEquals("R-11", studentSession.studentId)

        assertTrue(store.verifyAdminPassword("Allah ta'ala"))
        assertTrue(store.verifyAdminPassword("  Allah ta\u2019ala  "))
        assertFalse(store.verifyAdminPassword("wrongpass"))

        store.saveAdminSession("Admin")
        assertEquals(UserRole.ADMIN, store.getUserSession().role)
    }

    @Test
    fun `admin can add custom subject, add chapter and overlays, and delete custom subject`() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val repo = StudyRepository(app)

        val customSubject = CustomSubject(
            key = "custom_home_science",
            titleHi = "गृह विज्ञान",
            titleEn = "Home Science",
            subtitleHi = "पोषण एवं परिवार प्रबंधन",
            subtitleEn = "Nutrition & Family Management",
            classFilter = 12,
            accentKey = "rose",
            createdAtMs = 1000L,
        )
        repo.addCustomSubject(customSubject)

        val customChapter = ChapterContent(
            classNumber = 12,
            subjectKey = customSubject.key,
            adhyayNumber = 1,
            labelHi = "अध्याय 1",
            labelEn = "Chapter 1",
            bookHi = "गृह विज्ञान",
            bookEn = "Home Science",
            sectionHi = "एडमिन सामग्री",
            sectionEn = "Admin Addition",
            titleHi = "कार्य, आजीविका तथा जीविका",
            titleEn = "Work, Livelihood and Career",
            subtitleHi = "करियर एवं जीवन कौशल",
            subtitleEn = "Career & Life Skills",
            summaryHi = "यह अध्याय सार्थक कार्य और आजीविका के अवसरों को समझाता है।",
            summaryEn = "This chapter explains meaningful work and livelihood avenues.",
            notes = listOf(
                NoteSection(
                    headingHi = "मुख्य बिंदु",
                    headingEn = "Key Points",
                    pointsHi = listOf("कार्य और करियर में अंतर", "कौशल विकास का महत्व"),
                    pointsEn = listOf("Difference between work and career", "Importance of skill development"),
                )
            ),
        )
        repo.addCustomChapter(customChapter)

        // Add content to newly added NCERT subject (Geography Class 11 Ch 1)
        val geoKey = "c11_geography_1"
        repo.addNoteToChapter(
            geoKey,
            NoteSection("अतिरिक्त नोट्स", "Extra Notes", listOf("क्रमबद्ध व प्रादेशिक उपागम"), listOf("Systematic vs Regional approach")),
        )
        repo.addQuestionToChapter(
            geoKey,
            ExamQuestion(3, "भूगोल की दो शाखाएँ लिखें।", "Name two branches of geography.", "भौतिक और मानव भूगोल।", "Physical and Human Geography."),
        )
        repo.addQuizToChapter(
            geoKey,
            QuizQuestion(999, "भूगोल शब्द किसने गढ़ा?", "Who coined Geography?", listOf("इरेटोस्थनीज", "प्लेटो", "अरस्तू", "हेरोडोटस"), listOf("Eratosthenes", "Plato", "Aristotle", "Herodotus"), 0, "इरेटोस्थनीज", "Eratosthenes"),
        )

        val catalog = repo.loadCatalog()
        assertEquals(230, catalog.size)
        val geoMeta = catalog.first { it.uniqueKey() == geoKey }
        val loadedGeo = repo.loadChapter(geoMeta)!!
        assertEquals(6, loadedGeo.notes.size)
        assertEquals(13, loadedGeo.importantQuestions.size)
        assertEquals(16, loadedGeo.quiz.size)

        val storeBeforeDelete = repo.loadCustomStoreSnapshot()
        assertEquals(1, storeBeforeDelete.customSubjects.size)
        assertEquals(1, storeBeforeDelete.customChapters.size)

        // Delete custom subject should remove its custom chapters as well
        repo.deleteCustomSubject(customSubject.key)
        val storeAfterDelete = repo.loadCustomStoreSnapshot()
        assertTrue(storeAfterDelete.customSubjects.isEmpty())
        assertTrue(storeAfterDelete.customChapters.isEmpty())

        // Verify ViewModel exposes all 8 built-in subjects cleanly
        val vm = StudyViewModel(app)
        assertEquals(8, SubjectType.entries.size)
        assertTrue(vm.uiState.value.allSubjects.size >= 8)
    }
}
