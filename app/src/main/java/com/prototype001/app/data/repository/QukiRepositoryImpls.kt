package com.prototype001.app.data.repository

import com.prototype001.app.data.local.dao.*
import com.prototype001.app.data.local.entity.*
import com.prototype001.app.domain.enums.SyncStatus
import com.prototype001.app.domain.enums.UserRole
import com.prototype001.app.domain.mapper.QuestionMapper
import com.prototype001.app.domain.model.*
import com.prototype001.app.domain.repository.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class LocalUserRepository @Inject constructor(
    private val userDao: QukiUserDao
) : UserRepository {
    override suspend fun getUser(userId: String): User? {
        val entity = userDao.getUser(userId) ?: return null
        return User(
            userId = entity.userId,
            role = entity.role,
            displayName = entity.displayName,
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt
        )
    }

    override suspend fun saveUser(user: User) {
        val entity = UserEntity(
            userId = user.userId,
            role = user.role,
            displayName = user.displayName,
            createdAt = user.createdAt,
            updatedAt = user.updatedAt,
            syncStatus = SyncStatus.SYNCED
        )
        userDao.insertUser(entity)
    }
}

class LocalChildProfileRepository @Inject constructor(
    private val userDao: QukiUserDao
) : ChildProfileRepository {
    override suspend fun getChildProfile(userId: String): ChildProfile? {
        val entity = userDao.getChildProfile(userId) ?: return null
        return mapToDomain(entity)
    }

    override fun observeChildProfile(userId: String): Flow<ChildProfile?> {
        return userDao.observeChildProfile(userId).map { entity ->
            entity?.let { mapToDomain(it) }
        }
    }

    override suspend fun saveChildProfile(profile: ChildProfile) {
        val entity = ChildProfileEntity(
            userId = profile.userId,
            displayName = profile.displayName,
            avatarId = profile.avatarId,
            level = profile.level,
            xp = profile.xp,
            points = profile.points,
            streakDays = profile.streakDays,
            createdAt = profile.createdAt,
            updatedAt = profile.updatedAt,
            syncStatus = SyncStatus.SYNCED
        )
        userDao.insertChildProfile(entity)
    }

    override suspend fun updateGamification(
        userId: String,
        xpEarned: Int,
        pointsEarned: Int
    ): GamificationReward {
        val profile = userDao.getChildProfile(userId) ?: run {
            // Create default profile if not found
            val newProfile = ChildProfileEntity(
                userId = userId,
                displayName = "Panca",
                avatarId = "avatar_panca",
                level = 1,
                xp = 0,
                points = 0,
                streakDays = 1,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
            userDao.insertChildProfile(newProfile)
            newProfile
        }

        val totalXp = profile.xp + xpEarned
        val totalPoints = profile.points + pointsEarned
        val newLevel = (totalXp / 100) + 1
        val isLevelUp = newLevel > profile.level

        userDao.updateGamificationStats(
            userId = userId,
            xpEarned = xpEarned,
            pointsEarned = pointsEarned,
            newLevel = newLevel,
            timestamp = System.currentTimeMillis()
        )

        return GamificationReward(
            xpEarned = xpEarned,
            pointsEarned = pointsEarned,
            isLevelUp = isLevelUp,
            newLevel = newLevel
        )
    }

    private fun mapToDomain(entity: ChildProfileEntity): ChildProfile {
        return ChildProfile(
            userId = entity.userId,
            displayName = entity.displayName,
            avatarId = entity.avatarId,
            level = entity.level,
            xp = entity.xp,
            points = entity.points,
            streakDays = entity.streakDays,
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt
        )
    }
}

class LocalQuizRepository @Inject constructor(
    private val quizDao: QukiQuizSessionDao,
    private val prototypeDao: PrototypeDao
) : QuizRepository {
    override suspend fun saveQuizSession(
        session: QuizSession,
        attempts: List<QuestionAttempt>
    ) {
        val sessionEntity = QuizSessionEntity(
            sessionId = session.sessionId,
            userId = session.userId,
            mode = session.mode,
            bookId = session.bookId,
            chapterId = session.chapterId,
            blueprintId = session.blueprintId,
            scorePercentage = session.scorePercentage,
            totalQuestions = session.totalQuestions,
            correctCount = session.correctCount,
            xpEarned = session.xpEarned,
            pointsEarned = session.pointsEarned,
            startedAt = session.startedAt,
            completedAt = session.completedAt,
            status = session.status,
            syncStatus = SyncStatus.SYNCED
        )
        quizDao.insertQuizSession(sessionEntity)

        val attemptEntities = attempts.map {
            QuestionAttemptEntity(
                attemptId = it.attemptId,
                sessionId = it.sessionId,
                questionId = it.questionId,
                objectiveId = it.objectiveId,
                selectedAnswer = it.selectedAnswer,
                isCorrect = it.isCorrect,
                responseTimeMs = it.responseTimeMs,
                answeredAt = it.answeredAt,
                syncStatus = SyncStatus.SYNCED
            )
        }
        quizDao.insertQuestionAttempts(attemptEntities)
    }

    override suspend fun getQuizSessions(userId: String): List<QuizSession> {
        return quizDao.getQuizSessionsForUser(userId).map { entity ->
            QuizSession(
                sessionId = entity.sessionId,
                userId = entity.userId,
                mode = entity.mode,
                bookId = entity.bookId,
                chapterId = entity.chapterId,
                blueprintId = entity.blueprintId,
                scorePercentage = entity.scorePercentage,
                totalQuestions = entity.totalQuestions,
                correctCount = entity.correctCount,
                xpEarned = entity.xpEarned,
                pointsEarned = entity.pointsEarned,
                startedAt = entity.startedAt,
                completedAt = entity.completedAt,
                status = entity.status
            )
        }
    }
}

class LocalLearningProgressRepository @Inject constructor(
    private val progressDao: QukiLearningProgressDao
) : LearningProgressRepository {
    override suspend fun updateProgress(
        userId: String,
        objectiveId: String,
        isCorrect: Boolean
    ) {
        val existing = progressDao.getProgressForObjective(userId, objectiveId)
        val attempted = (existing?.questionsAttempted ?: 0) + 1
        val correct = (existing?.questionsCorrect ?: 0) + (if (isCorrect) 1 else 0)
        val accuracy = (correct.toFloat() / attempted.toFloat()) * 100f
        val mastery = (correct.toFloat() / attempted.toFloat()).coerceIn(0.0f, 1.0f)

        val progressEntity = LearningProgressEntity(
            progressId = "${userId}_${objectiveId}",
            userId = userId,
            objectiveId = objectiveId,
            questionsAttempted = attempted,
            questionsCorrect = correct,
            accuracyPercentage = accuracy,
            masteryLevel = mastery,
            lastAttemptAt = System.currentTimeMillis(),
            syncStatus = SyncStatus.SYNCED
        )
        progressDao.insertOrUpdateProgress(progressEntity)
    }

    override suspend fun getProgressForUser(userId: String): List<LearningProgress> {
        return progressDao.getProgressForUser(userId).map { entity ->
            LearningProgress(
                progressId = entity.progressId,
                userId = entity.userId,
                objectiveId = entity.objectiveId,
                questionsAttempted = entity.questionsAttempted,
                questionsCorrect = entity.questionsCorrect,
                accuracyPercentage = entity.accuracyPercentage,
                masteryLevel = entity.masteryLevel,
                lastAttemptAt = entity.lastAttemptAt
            )
        }
    }
}

class LocalGamificationRepository @Inject constructor(
    private val childProfileRepo: ChildProfileRepository
) : GamificationRepository {
    override suspend fun getGamificationStats(userId: String): ChildProfile? {
        return childProfileRepo.getChildProfile(userId)
    }

    override suspend fun processReward(
        userId: String,
        xpEarned: Int,
        pointsEarned: Int
    ): GamificationReward {
        return childProfileRepo.updateGamification(userId, xpEarned, pointsEarned)
    }
}

class LocalQuestionRepository @Inject constructor(
    private val prototypeDao: PrototypeDao
) : QuestionRepository {
    override suspend fun getQuestionsForBlueprint(blueprintId: String): List<Question> {
        val questionEntities = prototypeDao.getQuestionsForBlueprint(blueprintId)
        return QuestionMapper().mapAndValidate(questionEntities).validQuestions
    }

    override suspend fun getQuestionsForChapter(chapterId: String): List<Question> {
        // Query questions for all blueprints linked to chapter
        val blueprintId = "DAO-$chapterId"
        return getQuestionsForBlueprint(blueprintId)
    }
}