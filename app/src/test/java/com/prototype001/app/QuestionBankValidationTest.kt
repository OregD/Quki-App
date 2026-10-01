package com.prototype001.app

import com.prototype001.app.data.local.entity.QuestionEntity
import com.prototype001.app.domain.engine.QuizPresentationRandomizer
import com.prototype001.app.domain.engine.ScoringEngine
import com.prototype001.app.domain.enums.Difficulty
import com.prototype001.app.domain.enums.EvaluationStatus
import com.prototype001.app.domain.enums.QuestionType
import com.prototype001.app.domain.enums.Representation
import com.prototype001.app.domain.enums.ValidationStatus
import com.prototype001.app.domain.mapper.QuestionMapper
import com.prototype001.app.domain.model.AnswerData
import com.prototype001.app.domain.model.AnswerOption
import com.prototype001.app.domain.model.DisplayContent
import com.prototype001.app.domain.model.Question
import com.prototype001.app.domain.model.SourceEvidence
import com.prototype001.app.domain.model.SourceEvidenceDetails
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class QuestionBankValidationTest {

    @Test
    fun testOptionLabelGeneration() {
        assertEquals("A", QuizPresentationRandomizer.getOptionLabel(0))
        assertEquals("B", QuizPresentationRandomizer.getOptionLabel(1))
        assertEquals("C", QuizPresentationRandomizer.getOptionLabel(2))
        assertEquals("D", QuizPresentationRandomizer.getOptionLabel(3))
        assertEquals("E", QuizPresentationRandomizer.getOptionLabel(4))
    }

    @Test
    fun testScoringEngineMultipleChoiceWithOptionId() {
        val scoringEngine = ScoringEngine()
        val ev = SourceEvidence("BI-G1-AKUBISA-REV", "BI-G1-CH01", "2-15", "Bunyi")
        val q1 = Question.MultipleChoice(
            id = "BI-G1-CH01-Q01",
            blueprintObjectiveId = "BO-1",
            objectiveId = "LO-BI1-TP01",
            content = DisplayContent("Latihan", "Suara petir terdengar sangat...", null),
            explanation = DisplayContent("Penjelasan", "Keras", null),
            sourceEvidence = ev,
            options = listOf(
                AnswerOption("opt_0", DisplayContent("opt_0", "Keras", null)),
                AnswerOption("opt_1", DisplayContent("opt_1", "Pelan", null)),
                AnswerOption("opt_2", DisplayContent("opt_2", "Sunyi", null))
            ),
            correctOptionId = "opt_0"
        )

        // Select correct option ("opt_0")
        val correctAnswers = mapOf(
            "BI-G1-CH01-Q01" to AnswerData.SelectedOption("opt_0")
        )
        val scoresCorrect = scoringEngine.evaluateAnswers(listOf(q1), correctAnswers)
        assertEquals(1, scoresCorrect.size)
        assertTrue(scoresCorrect[0].isCorrect)
        assertEquals(EvaluationStatus.EVALUATED, scoresCorrect[0].evaluationStatus)

        // Select incorrect option ("opt_1")
        val incorrectAnswers = mapOf(
            "BI-G1-CH01-Q01" to AnswerData.SelectedOption("opt_1")
        )
        val scoresIncorrect = scoringEngine.evaluateAnswers(listOf(q1), incorrectAnswers)
        assertEquals(1, scoresIncorrect.size)
        assertFalse(scoresIncorrect[0].isCorrect)
    }

    @Test
    fun testScoringEngineManualGradingForTraceLetterAndOral() {
        val scoringEngine = ScoringEngine()
        val ev = SourceEvidence("BI-G1-AKUBISA-REV", "BI-G1-CH01", "8-10", "Huruf B")
        val qTrace = Question.TraceLetter(
            id = "BI-G1-CH01-Q18",
            blueprintObjectiveId = "BO-1",
            objectiveId = "LO-BI1-TP02",
            content = DisplayContent("Latihan", "Tebalkan huruf B", null),
            explanation = DisplayContent("Penjelasan", "Latihan", null),
            sourceEvidence = ev
        )

        val scores = scoringEngine.evaluateAnswers(listOf(qTrace), emptyMap())
        assertEquals(1, scores.size)
        assertEquals(EvaluationStatus.MANUAL_GRADING_REQUIRED, scores[0].evaluationStatus)
        assertEquals(0f, scores[0].maximumPoints, 0.001f)
    }

    @Test
    fun testQuestionMapperParsing() {
        val mapper = QuestionMapper()
        val ev = SourceEvidence("BI-G1-AKUBISA-REV", "BI-G1-CH01", "2-15", "Bunyi")
        val entity = QuestionEntity(
            questionId = "BI-G1-CH01-Q01",
            blueprintObjectiveId = "BO-1",
            objectiveId = "LO-BI1-TP01",
            validationStatus = ValidationStatus.VALIDATED,
            questionType = QuestionType.MULTIPLE_CHOICE,
            representation = Representation.TEXT,
            difficulty = Difficulty.EASY,
            contentData = DisplayContent("Title", "Content Text", null),
            answerRuleData = "{\"options\": [\"Keras\", \"Pelan\"], \"correctIndex\": 0}",
            explanationData = DisplayContent("Title", "Explanation", null),
            sourceEvidence = ev
        )

        val report = mapper.mapAndValidate(listOf(entity))
        assertEquals(1, report.validQuestions.size)
        assertEquals(0, report.validationErrors.size)
        val parsed = report.validQuestions[0] as Question.MultipleChoice
        assertEquals("BI-G1-CH01-Q01", parsed.id)
        assertEquals(2, parsed.options.size)
        assertEquals("opt_0", parsed.options[0].optionId)
        assertEquals("opt_0", parsed.correctOptionId)
        assertEquals("Keras", parsed.options[0].content.localizedText)
    }

    @Test
    fun testRandomizationDeterminismForSameSeed() {
        val ev = SourceEvidence("BI-G1-AKUBISA-REV", "BI-G1-CH01", "2-15", "Bunyi")
        val questions = (1..10).map { i ->
            Question.MultipleChoice(
                id = "Q$i",
                blueprintObjectiveId = "BO-1",
                objectiveId = "LO-1",
                content = DisplayContent("Title", "Question $i", null),
                explanation = DisplayContent("Exp", "Exp $i", null),
                sourceEvidence = ev,
                options = listOf(
                    AnswerOption("opt_0", DisplayContent("opt_0", "A", null)),
                    AnswerOption("opt_1", DisplayContent("opt_1", "B", null)),
                    AnswerOption("opt_2", DisplayContent("opt_2", "C", null)),
                    AnswerOption("opt_3", DisplayContent("opt_3", "D", null))
                ),
                correctOptionId = "opt_0"
            )
        }

        val seed = "ATTEMPT_UUID_12345".hashCode()

        val randomizedAttempt1 = QuizPresentationRandomizer.randomize(questions, seed)
        val randomizedAttempt2 = QuizPresentationRandomizer.randomize(questions, seed)

        // 1. Same seed produces identical question order
        assertEquals(randomizedAttempt1.map { it.id }, randomizedAttempt2.map { it.id })

        // 2. Same seed produces identical MCQ option order
        for (i in randomizedAttempt1.indices) {
            val q1 = randomizedAttempt1[i] as Question.MultipleChoice
            val q2 = randomizedAttempt2[i] as Question.MultipleChoice
            assertEquals(q1.options.map { it.optionId }, q2.options.map { it.optionId })
        }

        // 3. Question set contains exact same elements (no duplicates, no missing)
        assertEquals(10, randomizedAttempt1.size)
        assertEquals(questions.map { it.id }.toSet(), randomizedAttempt1.map { it.id }.toSet())
    }

    @Test
    fun testRandomizationPreservesCorrectOptionId() {
        val ev = SourceEvidence("BI-G1-AKUBISA-REV", "BI-G1-CH01", "2-15", "Bunyi")
        val q1 = Question.MultipleChoice(
            id = "Q1",
            blueprintObjectiveId = "BO-1",
            objectiveId = "LO-1",
            content = DisplayContent("Title", "Question 1", null),
            explanation = DisplayContent("Exp", "Exp", null),
            sourceEvidence = ev,
            options = listOf(
                AnswerOption("opt_cat", DisplayContent("opt_cat", "Kucing", null)),
                AnswerOption("opt_dog", DisplayContent("opt_dog", "Anjing", null)),
                AnswerOption("opt_bird", DisplayContent("opt_bird", "Burung", null)),
                AnswerOption("opt_fish", DisplayContent("opt_fish", "Ikan", null))
            ),
            correctOptionId = "opt_cat"
        )

        val randomized = QuizPresentationRandomizer.randomize(listOf(q1), seed = 9999)[0] as Question.MultipleChoice

        // Correct option ID remains opt_cat regardless of option order
        assertEquals("opt_cat", randomized.correctOptionId)
        assertTrue(randomized.options.any { it.optionId == "opt_cat" })
    }

    @Test
    fun testSourceEvidenceDetailsConstruction() {
        val details = SourceEvidenceDetails(
            bookTitle = "Bahasa Indonesia: Aku Bisa! untuk SD/MI Kelas I",
            edition = "Edisi Revisi",
            chapterNumber = 6,
            chapterTitle = "Temanku Berbeda",
            pageRange = "153",
            activityReference = "Membaca dan Menulis Suku Kata"
        )

        assertEquals("Bahasa Indonesia: Aku Bisa! untuk SD/MI Kelas I", details.bookTitle)
        assertEquals("Edisi Revisi", details.edition)
        assertEquals(6, details.chapterNumber)
        assertEquals("Temanku Berbeda", details.chapterTitle)
        assertEquals("153", details.pageRange)
        assertEquals("Membaca dan Menulis Suku Kata", details.activityReference)
    }

    @Test
    fun testMissingSourceEvidencePageRangeFallback() {
        val details = SourceEvidenceDetails(
            bookTitle = "Bahasa Indonesia: Aku Bisa!",
            edition = null,
            chapterNumber = 1,
            chapterTitle = "Bunyi Apa?",
            pageRange = null,
            activityReference = null
        )

        assertEquals("Bahasa Indonesia: Aku Bisa!", details.bookTitle)
        assertNull(details.pageRange)
        assertNull(details.activityReference)
    }
}