package com.prototype001.app.data.remote.mock

import com.prototype001.app.data.remote.*
import com.prototype001.app.domain.enums.UserRole
import com.prototype001.app.domain.model.*
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MockRemoteUserDataSource @Inject constructor() : RemoteUserDataSource {
    override suspend fun authenticateParent(email: String, passwordHash: String): Result<AuthSession> {
        return if (email.isNotEmpty() && passwordHash.isNotEmpty()) {
            val session = AuthSession(
                userId = "parent_${UUID.nameUUIDFromBytes(email.toByteArray())}",
                email = email,
                token = "mock_jwt_token_${UUID.randomUUID()}",
                role = UserRole.PARENT,
                expiresAt = System.currentTimeMillis() + 86400000L * 30
            )
            Result.success(session)
        } else {
            Result.failure(IllegalArgumentException("Email dan kata sandi tidak boleh kosong"))
        }
    }

    override suspend fun restoreSession(token: String): Result<AuthSession> {
        return if (token.startsWith("mock_jwt_token_")) {
            val session = AuthSession(
                userId = "user_default_child",
                email = "orangtua@quki.id",
                token = token,
                role = UserRole.CHILD,
                expiresAt = System.currentTimeMillis() + 86400000L * 30
            )
            Result.success(session)
        } else {
            Result.failure(IllegalStateException("Sesi telah kadaluarsa"))
        }
    }

    override suspend fun syncUser(user: User): Result<Boolean> {
        return Result.success(true)
    }
}

@Singleton
class MockRemoteChildProfileDataSource @Inject constructor() : RemoteChildProfileDataSource {
    override suspend fun fetchChildProfiles(parentUserId: String): Result<List<ChildProfile>> {
        val child = ChildProfile(
            userId = "user_default_child",
            displayName = "Panca",
            avatarId = "👦",
            level = 1,
            xp = 120,
            points = 60,
            streakDays = 3
        )
        return Result.success(listOf(child))
    }

    override suspend fun syncChildProfile(profile: ChildProfile): Result<Boolean> {
        return Result.success(true)
    }
}

@Singleton
class MockRemoteQuizDataSource @Inject constructor() : RemoteQuizDataSource {
    private val syncedSessions = mutableListOf<QuizSession>()

    override suspend fun syncQuizSession(session: QuizSession, attempts: List<QuestionAttempt>): Result<Boolean> {
        syncedSessions.add(session)
        return Result.success(true)
    }

    override suspend fun fetchQuizSessions(userId: String): Result<List<QuizSession>> {
        return Result.success(syncedSessions.filter { it.userId == userId })
    }
}

@Singleton
class MockRemoteLearningProgressDataSource @Inject constructor() : RemoteLearningProgressDataSource {
    private val syncedProgress = mutableListOf<LearningProgress>()

    override suspend fun syncLearningProgress(progressList: List<LearningProgress>): Result<Boolean> {
        syncedProgress.addAll(progressList)
        return Result.success(true)
    }

    override suspend fun fetchLearningProgress(userId: String): Result<List<LearningProgress>> {
        return Result.success(syncedProgress.filter { it.userId == userId })
    }
}

@Singleton
class MockRemoteGamificationDataSource @Inject constructor() : RemoteGamificationDataSource {
    override suspend fun syncGamification(userId: String, xp: Int, points: Int, level: Int): Result<Boolean> {
        return Result.success(true)
    }
}

@Singleton
class MockRemoteContentDataSource @Inject constructor() : RemoteContentDataSource {
    override suspend fun fetchContentVersion(bookId: String): Result<Int> {
        return Result.success(1)
    }

    override suspend fun fetchQuestionsForBook(bookId: String): Result<List<Question>> {
        return Result.success(emptyList())
    }
}