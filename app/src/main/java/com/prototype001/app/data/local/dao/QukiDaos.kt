package com.prototype001.app.data.local.dao

import androidx.room.*
import com.prototype001.app.data.local.entity.*
import kotlinx.coroutines.flow.Flow

@Dao
interface QukiUserDao {
    @Query("SELECT * FROM users WHERE userId = :userId LIMIT 1")
    suspend fun getUser(userId: String): UserEntity?

    @Query("SELECT * FROM child_profiles WHERE userId = :userId LIMIT 1")
    suspend fun getChildProfile(userId: String): ChildProfileEntity?

    @Query("SELECT * FROM child_profiles WHERE userId = :userId LIMIT 1")
    fun observeChildProfile(userId: String): Flow<ChildProfileEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChildProfile(profile: ChildProfileEntity)

    @Update
    suspend fun updateChildProfile(profile: ChildProfileEntity)

    @Query("UPDATE child_profiles SET xp = xp + :xpEarned, points = points + :pointsEarned, level = :newLevel, updatedAt = :timestamp WHERE userId = :userId")
    suspend fun updateGamificationStats(userId: String, xpEarned: Int, pointsEarned: Int, newLevel: Int, timestamp: Long)
}

@Dao
interface QukiQuizSessionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizSession(session: QuizSessionEntity)

    @Update
    suspend fun updateQuizSession(session: QuizSessionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestionAttempts(attempts: List<QuestionAttemptEntity>)

    @Query("SELECT * FROM quiz_sessions WHERE userId = :userId ORDER BY startedAt DESC")
    suspend fun getQuizSessionsForUser(userId: String): List<QuizSessionEntity>

    @Query("SELECT * FROM question_attempts WHERE sessionId = :sessionId ORDER BY answeredAt ASC")
    suspend fun getQuestionAttemptsForSession(sessionId: String): List<QuestionAttemptEntity>
}

@Dao
interface QukiLearningProgressDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateProgress(progress: LearningProgressEntity)

    @Query("SELECT * FROM learning_progress WHERE userId = :userId")
    suspend fun getProgressForUser(userId: String): List<LearningProgressEntity>

    @Query("SELECT * FROM learning_progress WHERE userId = :userId AND objectiveId = :objectiveId LIMIT 1")
    suspend fun getProgressForObjective(userId: String, objectiveId: String): LearningProgressEntity?
}