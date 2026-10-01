package com.prototype001.app.domain.model

import com.prototype001.app.domain.enums.EvaluationStatus
import com.prototype001.app.domain.enums.QuestionType

// --- Answer Option Model ---
data class AnswerOption(
    val optionId: String,
    val content: DisplayContent
)

// --- Polymorphic Question Model ---
sealed class Question {
    abstract val id: String
    abstract val blueprintObjectiveId: String
    abstract val objectiveId: String
    abstract val type: QuestionType
    abstract val content: DisplayContent
    abstract val explanation: DisplayContent
    abstract val sourceEvidence: SourceEvidence

    data class MultipleChoice(
        override val id: String,
        override val blueprintObjectiveId: String,
        override val objectiveId: String,
        override val type: QuestionType = QuestionType.MULTIPLE_CHOICE,
        override val content: DisplayContent,
        override val explanation: DisplayContent,
        override val sourceEvidence: SourceEvidence,
        val options: List<AnswerOption>,
        val correctOptionId: String
    ) : Question()

    data class ShortAnswer(
        override val id: String,
        override val blueprintObjectiveId: String,
        override val objectiveId: String,
        override val type: QuestionType = QuestionType.SHORT_ANSWER,
        override val content: DisplayContent,
        override val explanation: DisplayContent,
        override val sourceEvidence: SourceEvidence,
        val acceptedAnswers: List<String>
    ) : Question()

    data class TraceLetter(
        override val id: String,
        override val blueprintObjectiveId: String,
        override val objectiveId: String,
        override val type: QuestionType = QuestionType.TRACE_LETTER,
        override val content: DisplayContent,
        override val explanation: DisplayContent,
        override val sourceEvidence: SourceEvidence
    ) : Question()

    data class OralResponse(
        override val id: String,
        override val blueprintObjectiveId: String,
        override val objectiveId: String,
        override val type: QuestionType = QuestionType.ORAL_RESPONSE,
        override val content: DisplayContent,
        override val explanation: DisplayContent,
        override val sourceEvidence: SourceEvidence
    ) : Question()
}

// --- Polymorphic Answer Model ---
sealed class AnswerData {
    data class SelectedOption(val optionId: String) : AnswerData()
    data class TextResponse(val text: String) : AnswerData()
}

// --- Scoring & Result Models ---
data class QuestionScore(
    val questionId: String,
    val objectiveId: String,
    val isCorrect: Boolean,
    val earnedPoints: Float,
    val maximumPoints: Float,
    val evaluationStatus: EvaluationStatus
)

data class LearningResult(
    val attemptId: String,
    val overallScorePercentage: Int,
    val objectiveScores: Map<String, Int>,
    val weakObjectives: List<String>
)

data class SourceEvidenceDetails(
    val bookTitle: String,
    val edition: String?,
    val chapterNumber: Int?,
    val chapterTitle: String?,
    val pageRange: String?,
    val activityReference: String?
)