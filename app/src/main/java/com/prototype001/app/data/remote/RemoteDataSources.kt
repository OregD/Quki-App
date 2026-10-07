package com.prototype001.app.data.remote

import com.prototype001.app.domain.model.*

interface RemoteUserDataSource {
    suspend fun authenticateParent(email: String, passwordHash: String): Result<AuthSession>
    suspend fun restoreSession(token: String): Result<AuthSession>
    suspend fun syncUser(user: User): Result<Boolean>
}

interface RemoteChildProfileDataSource {
    suspend fun fetchChildProfiles(parentUserId: String): Result<List<ChildProfile>>
    suspend fun syncChildProfile(profile: ChildProfile): Result<Boolean>
}

interface RemoteQuizDataSource {
    suspend fun syncQuizSession(session: QuizSession, attempts: List<QuestionAttempt>): Result<Boolean>
    suspend fun fetchQuizSessions(userId: String): Result<List<QuizSession>>
}

interface RemoteLearningProgressDataSource {
    suspend fun syncLearningProgress(progressList: List<LearningProgress>): Result<Boolean>
    suspend fun fetchLearningProgress(userId: String): Result<List<LearningProgress>>
}

interface RemoteGamificationDataSource {
    suspend fun syncGamification(userId: String, xp: Int, points: Int, level: Int): Result<Boolean>
}

interface RemoteContentDataSource {
    suspend fun fetchContentVersion(bookId: String): Result<Int>
    suspend fun fetchQuestionsForBook(bookId: String): Result<List<Question>>
}