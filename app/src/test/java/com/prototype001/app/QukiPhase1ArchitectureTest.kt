package com.prototype001.app

import com.prototype001.app.domain.enums.QuizMode
import com.prototype001.app.domain.enums.UserRole
import com.prototype001.app.domain.model.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class QukiPhase1ArchitectureTest {

    @Test
    fun testUserModelAndChildProfileCreation() {
        val user = User(
            userId = "user_child_01",
            role = UserRole.CHILD,
            displayName = "Panca"
        )

        val profile = ChildProfile(
            userId = user.userId,
            displayName = user.displayName,
            avatarId = "avatar_panca",
            level = 1,
            xp = 120,
            points = 60,
            streakDays = 3
        )

        assertEquals("user_child_01", user.userId)
        assertEquals(UserRole.CHILD, user.role)
        assertEquals("Panca", profile.displayName)
        assertEquals(1, profile.level)
        assertEquals(120, profile.xp)
        assertEquals(60, profile.points)
    }

    @Test
    fun testGamificationLevelUpLogic() {
        val initialXp = 80
        val earnedXp = 50
        val totalXp = initialXp + earnedXp
        val newLevel = (totalXp / 100) + 1

        assertEquals(130, totalXp)
        assertEquals(2, newLevel) // Level 2 achieved when XP >= 100
    }

    @Test
    fun testQuizSessionAndAttemptStructure() {
        val session = QuizSession(
            sessionId = "session_001",
            userId = "user_child_01",
            mode = QuizMode.BOOK,
            bookId = "PP-G1-BS-2023",
            chapterId = "PP-G1-BAB-01",
            blueprintId = "DAO-PP-G1-01",
            scorePercentage = 100,
            totalQuestions = 20,
            correctCount = 20,
            xpEarned = 250,
            pointsEarned = 125,
            startedAt = System.currentTimeMillis() - 60000,
            completedAt = System.currentTimeMillis(),
            status = "COMPLETED"
        )

        val attempt = QuestionAttempt(
            attemptId = "attempt_q01",
            sessionId = session.sessionId,
            questionId = "PP-G1-BAB-01-Q01",
            objectiveId = "LO-PP1-TP01",
            selectedAnswer = "opt_0",
            isCorrect = true,
            responseTimeMs = 2500L,
            answeredAt = System.currentTimeMillis()
        )

        assertEquals("session_001", session.sessionId)
        assertEquals(QuizMode.BOOK, session.mode)
        assertEquals(100, session.scorePercentage)
        assertTrue(attempt.isCorrect)
    }

    @Test
    fun testLearningProgressCalculation() {
        val attempted = 10
        val correct = 8
        val accuracy = (correct.toFloat() / attempted.toFloat()) * 100f
        val mastery = (correct.toFloat() / attempted.toFloat())

        val progress = LearningProgress(
            progressId = "user_child_01_LO-PP1-TP01",
            userId = "user_child_01",
            objectiveId = "LO-PP1-TP01",
            questionsAttempted = attempted,
            questionsCorrect = correct,
            accuracyPercentage = accuracy,
            masteryLevel = mastery,
            lastAttemptAt = System.currentTimeMillis()
        )

        assertEquals(80.0f, progress.accuracyPercentage, 0.01f)
        assertEquals(0.80f, progress.masteryLevel, 0.01f)
    }
}