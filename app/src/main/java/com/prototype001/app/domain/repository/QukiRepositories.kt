package com.prototype001.app.domain.repository

import com.prototype001.app.domain.model.*
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    suspend fun getUser(userId: String): User?
    suspend fun saveUser(user: User)
}

interface ChildProfileRepository {
    suspend fun getChildProfile(userId: String): ChildProfile?
    fun observeChildProfile(userId: String): Flow<ChildProfile?>
    suspend fun saveChildProfile(profile: ChildProfile)
    suspend fun updateGamification(userId: String, xpEarned: Int, pointsEarned: Int): GamificationReward
}

interface QuizRepository {
    suspend fun saveQuizSession(session: QuizSession, attempts: List<QuestionAttempt>)
    suspend fun getQuizSessions(userId: String): List<QuizSession>
}

interface LearningProgressRepository {
    suspend fun updateProgress(userId: String, objectiveId: String, isCorrect: Boolean)
    suspend fun getProgressForUser(userId: String): List<LearningProgress>
}

interface GamificationRepository {
    suspend fun getGamificationStats(userId: String): ChildProfile?
    suspend fun processReward(userId: String, xpEarned: Int, pointsEarned: Int): GamificationReward
}

interface QuestionRepository {
    suspend fun getQuestionsForBlueprint(blueprintId: String): List<Question>
    suspend fun getQuestionsForChapter(chapterId: String): List<Question>
}