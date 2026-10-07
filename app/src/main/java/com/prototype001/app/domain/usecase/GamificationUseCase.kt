package com.prototype001.app.domain.usecase

import com.prototype001.app.domain.enums.QuizMode
import com.prototype001.app.domain.model.*
import com.prototype001.app.domain.repository.*
import java.util.UUID
import javax.inject.Inject

class GamificationUseCase @Inject constructor(
    private val childProfileRepo: ChildProfileRepository,
    private val quizRepo: QuizRepository,
    private val progressRepo: LearningProgressRepository
) {
    suspend fun processQuizCompletion(
        userId: String,
        blueprintId: String,
        mode: QuizMode,
        bookId: String?,
        chapterId: String?,
        totalQuestions: Int,
        correctCount: Int,
        answers: Map<String, AnswerData>,
        questions: List<Question>
    ): GamificationReward {
        val scorePercentage = if (totalQuestions > 0) ((correctCount.toFloat() / totalQuestions) * 100).toInt() else 0
        
        // Calculate Rewards
        val xpEarned = (correctCount * 10) + if (scorePercentage >= 80) 50 else 20
        val pointsEarned = (correctCount * 5) + if (scorePercentage == 100) 25 else 5

        // 1. Award Gamification Rewards to Child Profile
        val reward = childProfileRepo.updateGamification(userId, xpEarned, pointsEarned)

        // 2. Persist Quiz Session
        val sessionId = UUID.randomUUID().toString()
        val session = QuizSession(
            sessionId = sessionId,
            userId = userId,
            mode = mode,
            bookId = bookId,
            chapterId = chapterId,
            blueprintId = blueprintId,
            scorePercentage = scorePercentage,
            totalQuestions = totalQuestions,
            correctCount = correctCount,
            xpEarned = xpEarned,
            pointsEarned = pointsEarned,
            startedAt = System.currentTimeMillis() - 60000,
            completedAt = System.currentTimeMillis(),
            status = "COMPLETED"
        )

        // 3. Persist Question Attempts
        val questionAttempts = questions.map { question ->
            val answerData = answers[question.id]
            val isCorrect = when (question) {
                is Question.MultipleChoice -> (answerData as? AnswerData.SelectedOption)?.optionId == question.correctOptionId
                is Question.ShortAnswer -> {
                    val userText = (answerData as? AnswerData.TextResponse)?.text?.trim() ?: ""
                    question.acceptedAnswers.any { it.equals(userText, ignoreCase = true) }
                }
                else -> false
            }

            val selectedAnswerText = when (answerData) {
                is AnswerData.SelectedOption -> answerData.optionId
                is AnswerData.TextResponse -> answerData.text
                null -> ""
            }

            QuestionAttempt(
                attemptId = UUID.randomUUID().toString(),
                sessionId = sessionId,
                questionId = question.id,
                objectiveId = question.objectiveId,
                selectedAnswer = selectedAnswerText,
                isCorrect = isCorrect,
                responseTimeMs = 3000L,
                answeredAt = System.currentTimeMillis()
            )
        }

        quizRepo.saveQuizSession(session, questionAttempts)

        // 4. Update Learning Progress per Objective
        questions.forEach { question ->
            val isCorrect = when (question) {
                is Question.MultipleChoice -> (answers[question.id] as? AnswerData.SelectedOption)?.optionId == question.correctOptionId
                is Question.ShortAnswer -> {
                    val userText = (answers[question.id] as? AnswerData.TextResponse)?.text?.trim() ?: ""
                    question.acceptedAnswers.any { it.equals(userText, ignoreCase = true) }
                }
                else -> false
            }
            progressRepo.updateProgress(userId, question.objectiveId, isCorrect)
        }

        return reward
    }
}