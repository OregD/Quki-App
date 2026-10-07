package com.prototype001.app.data.sync

import com.prototype001.app.data.local.dao.*
import com.prototype001.app.data.remote.*
import com.prototype001.app.domain.enums.SyncStatus
import com.prototype001.app.domain.model.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SyncEngine @Inject constructor(
    private val userDao: QukiUserDao,
    private val quizDao: QukiQuizSessionDao,
    private val progressDao: QukiLearningProgressDao,
    private val remoteUserDs: RemoteUserDataSource,
    private val remoteChildProfileDs: RemoteChildProfileDataSource,
    private val remoteQuizDs: RemoteQuizDataSource,
    private val remoteProgressDs: RemoteLearningProgressDataSource
) {
    suspend fun syncAllPending(userId: String): Result<Boolean> {
        return try {
            // 1. Sync Child Profile
            val profile = userDao.getChildProfile(userId)
            if (profile != null && profile.syncStatus != SyncStatus.SYNCED) {
                val domainProfile = ChildProfile(
                    userId = profile.userId,
                    displayName = profile.displayName,
                    avatarId = profile.avatarId,
                    level = profile.level,
                    xp = profile.xp,
                    points = profile.points,
                    streakDays = profile.streakDays
                )
                val res = remoteChildProfileDs.syncChildProfile(domainProfile)
                if (res.isSuccess) {
                    userDao.updateChildProfile(profile.copy(syncStatus = SyncStatus.SYNCED, lastSyncedAt = System.currentTimeMillis()))
                }
            }

            // 2. Sync Quiz Sessions & Attempts
            val sessions = quizDao.getQuizSessionsForUser(userId).filter { it.syncStatus != SyncStatus.SYNCED }
            for (sessionEntity in sessions) {
                val attempts = quizDao.getQuestionAttemptsForSession(sessionEntity.sessionId).map {
                    QuestionAttempt(
                        attemptId = it.attemptId,
                        sessionId = it.sessionId,
                        questionId = it.questionId,
                        objectiveId = it.objectiveId,
                        selectedAnswer = it.selectedAnswer,
                        isCorrect = it.isCorrect,
                        responseTimeMs = it.responseTimeMs,
                        answeredAt = it.answeredAt
                    )
                }

                val domainSession = QuizSession(
                    sessionId = sessionEntity.sessionId,
                    userId = sessionEntity.userId,
                    mode = sessionEntity.mode,
                    bookId = sessionEntity.bookId,
                    chapterId = sessionEntity.chapterId,
                    blueprintId = sessionEntity.blueprintId,
                    scorePercentage = sessionEntity.scorePercentage,
                    totalQuestions = sessionEntity.totalQuestions,
                    correctCount = sessionEntity.correctCount,
                    xpEarned = sessionEntity.xpEarned,
                    pointsEarned = sessionEntity.pointsEarned,
                    startedAt = sessionEntity.startedAt,
                    completedAt = sessionEntity.completedAt,
                    status = sessionEntity.status
                )

                val res = remoteQuizDs.syncQuizSession(domainSession, attempts)
                if (res.isSuccess) {
                    quizDao.updateQuizSession(sessionEntity.copy(syncStatus = SyncStatus.SYNCED, lastSyncedAt = System.currentTimeMillis()))
                }
            }

            // 3. Sync Learning Progress
            val progressList = progressDao.getProgressForUser(userId).filter { it.syncStatus != SyncStatus.SYNCED }
            if (progressList.isNotEmpty()) {
                val domainProgress = progressList.map {
                    LearningProgress(
                        progressId = it.progressId,
                        userId = it.userId,
                        objectiveId = it.objectiveId,
                        questionsAttempted = it.questionsAttempted,
                        questionsCorrect = it.questionsCorrect,
                        accuracyPercentage = it.accuracyPercentage,
                        masteryLevel = it.masteryLevel,
                        lastAttemptAt = it.lastAttemptAt
                    )
                }
                val res = remoteProgressDs.syncLearningProgress(domainProgress)
                if (res.isSuccess) {
                    for (p in progressList) {
                        progressDao.insertOrUpdateProgress(p.copy(syncStatus = SyncStatus.SYNCED, lastSyncedAt = System.currentTimeMillis()))
                    }
                }
            }

            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}