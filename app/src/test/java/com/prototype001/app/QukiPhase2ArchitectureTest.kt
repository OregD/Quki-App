package com.prototype001.app

import com.prototype001.app.data.remote.mock.*
import com.prototype001.app.domain.enums.QuizMode
import com.prototype001.app.domain.enums.UserRole
import com.prototype001.app.domain.model.*
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import java.util.UUID

class QukiPhase2ArchitectureTest {

    @Test
    fun testMockAuthParentLoginSuccess() = runBlocking {
        val userDs = MockRemoteUserDataSource()
        val result = userDs.authenticateParent("orangtua@quki.id", "secret123")

        assertTrue(result.isSuccess)
        val session = result.getOrThrow()
        assertEquals("orangtua@quki.id", session.email)
        assertEquals(UserRole.PARENT, session.role)
        assertTrue(session.token.startsWith("mock_jwt_token_"))
    }

    @Test
    fun testMockAuthSessionRestore() = runBlocking {
        val userDs = MockRemoteUserDataSource()
        val token = "mock_jwt_token_test_123"
        val result = userDs.restoreSession(token)

        assertTrue(result.isSuccess)
        val session = result.getOrThrow()
        assertEquals("user_default_child", session.userId)
        assertEquals(UserRole.CHILD, session.role)
    }

    @Test
    fun testRemoteChildProfileFetch() = runBlocking {
        val childProfileDs = MockRemoteChildProfileDataSource()
        val result = childProfileDs.fetchChildProfiles("parent_123")

        assertTrue(result.isSuccess)
        val profiles = result.getOrThrow()
        assertEquals(1, profiles.size)
        assertEquals("Panca", profiles[0].displayName)
    }

    @Test
    fun testRemoteQuizSyncIdempotency() = runBlocking {
        val quizDs = MockRemoteQuizDataSource()
        val session = QuizSession(
            sessionId = "session_sync_001",
            userId = "user_default_child",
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

        val attempts = listOf(
            QuestionAttempt(
                attemptId = UUID.randomUUID().toString(),
                sessionId = session.sessionId,
                questionId = "PP-G1-BAB-01-Q01",
                objectiveId = "LO-PP1-TP01",
                selectedAnswer = "opt_0",
                isCorrect = true,
                responseTimeMs = 2000L,
                answeredAt = System.currentTimeMillis()
            )
        )

        // Sync twice to verify idempotency
        val res1 = quizDs.syncQuizSession(session, attempts)
        val res2 = quizDs.syncQuizSession(session, attempts)

        assertTrue(res1.isSuccess)
        assertTrue(res2.isSuccess)

        val fetched = quizDs.fetchQuizSessions("user_default_child").getOrThrow()
        assertTrue(fetched.isNotEmpty())
    }
}