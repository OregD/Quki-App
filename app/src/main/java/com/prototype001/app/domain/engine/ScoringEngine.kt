package com.prototype001.app.domain.engine

import com.prototype001.app.domain.enums.EvaluationStatus
import com.prototype001.app.domain.model.*
import com.prototype001.app.domain.policy.AssessmentPolicy
import javax.inject.Inject
import kotlin.math.roundToInt

class ScoringEngine @Inject constructor() {
    private val policy: AssessmentPolicy = AssessmentPolicy()

    fun evaluateAnswers(questions: List<Question>, answers: Map<String, AnswerData>): List<QuestionScore> {
        return questions.map { question ->
            val answer = answers[question.id]

            when (question) {
                is Question.MultipleChoice -> {
                    val selectedOptionId = (answer as? AnswerData.SelectedOption)?.optionId
                    val isCorrect = answer != null && selectedOptionId == question.correctOptionId
                    QuestionScore(
                        questionId = question.id,
                        objectiveId = question.objectiveId,
                        isCorrect = isCorrect,
                        earnedPoints = if (isCorrect) policy.correctPoints else policy.incorrectPoints,
                        maximumPoints = policy.correctPoints,
                        evaluationStatus = EvaluationStatus.EVALUATED
                    )
                }
                is Question.ShortAnswer -> {
                    val textResponse = (answer as? AnswerData.TextResponse)?.text?.trim() ?: ""
                    val isCorrect = answer != null && question.acceptedAnswers.any { it.equals(textResponse, ignoreCase = true) }
                    QuestionScore(
                        questionId = question.id,
                        objectiveId = question.objectiveId,
                        isCorrect = isCorrect,
                        earnedPoints = if (isCorrect) policy.correctPoints else policy.incorrectPoints,
                        maximumPoints = policy.correctPoints,
                        evaluationStatus = EvaluationStatus.EVALUATED
                    )
                }
                is Question.TraceLetter,
                is Question.OralResponse -> {
                    // Manual grading required. Yields 0 points and sets max points to 0
                    // so it does NOT ruin the child's automatic percentage score.
                    QuestionScore(
                        questionId = question.id,
                        objectiveId = question.objectiveId,
                        isCorrect = false,
                        earnedPoints = 0f,
                        maximumPoints = 0f,
                        evaluationStatus = EvaluationStatus.MANUAL_GRADING_REQUIRED
                    )
                }
            }
        }
    }

    fun calculateLearningResult(attemptId: String, scores: List<QuestionScore>): LearningResult {
        var totalEarned = 0f
        var totalMax = 0f
        val objectiveMap = mutableMapOf<String, MutableList<QuestionScore>>()

        scores.forEach { score ->
            totalEarned += score.earnedPoints
            totalMax += score.maximumPoints
            objectiveMap.getOrPut(score.objectiveId) { mutableListOf() }.add(score)
        }

        val overallScore = if (totalMax > 0) ((totalEarned / totalMax) * 100).roundToInt() else 0

        val objectiveScores = mutableMapOf<String, Int>()
        val weakObjectives = mutableListOf<String>()

        // Objective-level performance calculation
        objectiveMap.forEach { (objId, objScores) ->
            val objEarned = objScores.sumOf { it.earnedPoints.toDouble() }.toFloat()
            val objMax = objScores.sumOf { it.maximumPoints.toDouble() }.toFloat()

            if (objMax > 0) {
                val objPercentage = ((objEarned / objMax) * 100).roundToInt()
                objectiveScores[objId] = objPercentage

                if (objPercentage < policy.masteryThreshold) {
                    weakObjectives.add(objId)
                }
            } else {
                // Occurs if the objective was ONLY manual-grading questions
                objectiveScores[objId] = 0
            }
        }

        return LearningResult(
            attemptId = attemptId,
            overallScorePercentage = overallScore,
            objectiveScores = objectiveScores,
            weakObjectives = weakObjectives
        )
    }
}