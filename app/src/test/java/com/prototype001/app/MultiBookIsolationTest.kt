package com.prototype001.app

import com.prototype001.app.data.local.entity.AssessmentBlueprintEntity
import com.prototype001.app.data.local.entity.BlueprintObjectiveEntity
import com.prototype001.app.data.local.entity.BookFamilyEntity
import com.prototype001.app.data.local.entity.BookSourceEntity
import com.prototype001.app.data.local.entity.ChapterEntity
import com.prototype001.app.data.local.entity.LearningObjectiveEntity
import com.prototype001.app.data.local.entity.QuestionEntity
import com.prototype001.app.domain.enums.Difficulty
import com.prototype001.app.domain.enums.ObjectiveSourceType
import com.prototype001.app.domain.enums.QuestionType
import com.prototype001.app.domain.enums.Representation
import com.prototype001.app.domain.enums.SourceType
import com.prototype001.app.domain.enums.ValidationStatus
import com.prototype001.app.domain.mapper.QuestionMapper
import com.prototype001.app.domain.model.DisplayContent
import com.prototype001.app.domain.model.Question
import com.prototype001.app.domain.model.SourceEvidence
import com.prototype001.app.domain.model.SourceEvidenceDetails
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MultiBookIsolationTest {

    @Test
    fun testMultiBookChapterIsolation() {
        // Book A: Bahasa Indonesia (8 chapters)
        val bookA = BookSourceEntity("BI-G1-AKUBISA-REV", "BI-G1-AKUBISA", SourceType.STUDENT_BOOK, "Bahasa Indonesia", "Author A", "Pub A", "2023", "Revisi", "123", "CC")
        val chaptersBookA = (1..8).map { num ->
            ChapterEntity("BI-G1-CH0$num", bookA.sourceId, num, "Bab $num", "Bab $num: Title", "1-20")
        }

        // Book B: Test Mathematics Book (2 chapters)
        val bookB = BookSourceEntity("MAT-G1-TEST", "MAT-G1", SourceType.STUDENT_BOOK, "Matematika Kelas 1", "Author B", "Pub B", "2024", "Edisi 1", "456", "CC")
        val chaptersBookB = (1..2).map { num ->
            ChapterEntity("MAT-G1-CH0$num", bookB.sourceId, num, "Bab $num Matematika", "Bab $num: Bilangan", "1-30")
        }

        val allChapters = chaptersBookA + chaptersBookB

        // Filter by sourceId
        val filteredA = allChapters.filter { it.sourceId == "BI-G1-AKUBISA-REV" }
        val filteredB = allChapters.filter { it.sourceId == "MAT-G1-TEST" }

        assertEquals(8, filteredA.size)
        assertEquals(2, filteredB.size)
        assertTrue(filteredA.all { it.sourceId == "BI-G1-AKUBISA-REV" })
        assertTrue(filteredB.all { it.sourceId == "MAT-G1-TEST" })
    }

    @Test
    fun testMultiBookObjectiveAndQuestionIsolation() {
        val evA = SourceEvidence("BI-G1-AKUBISA-REV", "BI-G1-CH01", "1-10", "Aktivitas BI")
        val evB = SourceEvidence("MAT-G1-TEST", "MAT-G1-CH01", "1-15", "Aktivitas MAT")

        // Book A Question
        val qA = QuestionEntity(
            questionId = "BI-G1-CH01-Q01",
            blueprintObjectiveId = "BO-1",
            objectiveId = "LO-BI1-TP01",
            validationStatus = ValidationStatus.VALIDATED,
            questionType = QuestionType.MULTIPLE_CHOICE,
            representation = Representation.TEXT,
            difficulty = Difficulty.EASY,
            contentData = DisplayContent("Title", "Soal Bahasa Indonesia", null),
            answerRuleData = "{\"options\": [\"Opsi 1\", \"Opsi 2\"], \"correctIndex\": 0}",
            explanationData = DisplayContent("Exp", "Penjelasan BI", null),
            sourceEvidence = evA
        )

        // Book B Question
        val qB = QuestionEntity(
            questionId = "MAT-G1-CH01-Q01",
            blueprintObjectiveId = "BO-MAT-1",
            objectiveId = "LO-MAT1-TP01",
            validationStatus = ValidationStatus.VALIDATED,
            questionType = QuestionType.MULTIPLE_CHOICE,
            representation = Representation.TEXT,
            difficulty = Difficulty.EASY,
            contentData = DisplayContent("Title", "1 + 1 = ...", null),
            answerRuleData = "{\"options\": [\"2\", \"3\"], \"correctIndex\": 0}",
            explanationData = DisplayContent("Exp", "Penjelasan MAT", null),
            sourceEvidence = evB
        )

        val mapper = QuestionMapper()

        val parsedA = mapper.mapAndValidate(listOf(qA)).validQuestions[0] as Question.MultipleChoice
        val parsedB = mapper.mapAndValidate(listOf(qB)).validQuestions[0] as Question.MultipleChoice

        assertEquals("BI-G1-CH01-Q01", parsedA.id)
        assertEquals("BI-G1-AKUBISA-REV", parsedA.sourceEvidence.sourceId)

        assertEquals("MAT-G1-CH01-Q01", parsedB.id)
        assertEquals("MAT-G1-TEST", parsedB.sourceEvidence.sourceId)

        assertNotEquals(parsedA.sourceEvidence.sourceId, parsedB.sourceEvidence.sourceId)
    }

    @Test
    fun testSourceEvidenceDetailsMultiBookResolution() {
        val detailsA = SourceEvidenceDetails(
            bookTitle = "Bahasa Indonesia: Aku Bisa!",
            edition = "Edisi Revisi",
            chapterNumber = 1,
            chapterTitle = "Bunyi Apa?",
            pageRange = "2-15",
            activityReference = "Bunyi keras dan pelan"
        )

        val detailsB = SourceEvidenceDetails(
            bookTitle = "Matematika SD Kelas 1",
            edition = "Edisi 2024",
            chapterNumber = 1,
            chapterTitle = "Ayo Berhitung",
            pageRange = "10-25",
            activityReference = "Penjumlahan 1-10"
        )

        assertEquals("Bahasa Indonesia: Aku Bisa!", detailsA.bookTitle)
        assertEquals("Matematika SD Kelas 1", detailsB.bookTitle)
        assertNotEquals(detailsA.bookTitle, detailsB.bookTitle)
    }
}