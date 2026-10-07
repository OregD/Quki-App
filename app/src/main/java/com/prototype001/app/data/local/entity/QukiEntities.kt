package com.prototype001.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.prototype001.app.domain.enums.QuizMode
import com.prototype001.app.domain.enums.SyncStatus
import com.prototype001.app.domain.enums.UserRole

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val userId: String,
    val role: UserRole,
    val displayName: String,
    val createdAt: Long,
    val updatedAt: Long,
    val syncStatus: SyncStatus = SyncStatus.SYNCED,
    val remoteId: String? = null,
    val lastSyncedAt: Long? = null
)

@Entity(
    tableName = "child_profiles",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class ChildProfileEntity(
    @PrimaryKey val userId: String,
    val displayName: String,
    val avatarId: String,
    val level: Int,
    val xp: Int,
    val points: Int,
    val streakDays: Int,
    val createdAt: Long,
    val updatedAt: Long,
    val syncStatus: SyncStatus = SyncStatus.SYNCED,
    val remoteId: String? = null,
    val lastSyncedAt: Long? = null
)

@Entity(tableName = "quiz_sessions")
data class QuizSessionEntity(
    @PrimaryKey val sessionId: String,
    val userId: String,
    val mode: QuizMode,
    val bookId: String?,
    val chapterId: String?,
    val blueprintId: String,
    val scorePercentage: Int,
    val totalQuestions: Int,
    val correctCount: Int,
    val xpEarned: Int,
    val pointsEarned: Int,
    val startedAt: Long,
    val completedAt: Long?,
    val status: String,
    val syncStatus: SyncStatus = SyncStatus.SYNCED,
    val remoteId: String? = null,
    val lastSyncedAt: Long? = null
)

@Entity(
    tableName = "question_attempts",
    foreignKeys = [
        ForeignKey(
            entity = QuizSessionEntity::class,
            parentColumns = ["sessionId"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("sessionId")]
)
data class QuestionAttemptEntity(
    @PrimaryKey val attemptId: String,
    val sessionId: String,
    val questionId: String,
    val objectiveId: String?,
    val selectedAnswer: String,
    val isCorrect: Boolean,
    val responseTimeMs: Long,
    val answeredAt: Long,
    val syncStatus: SyncStatus = SyncStatus.SYNCED,
    val remoteId: String? = null,
    val lastSyncedAt: Long? = null
)

@Entity(tableName = "learning_progress")
data class LearningProgressEntity(
    @PrimaryKey val progressId: String,
    val userId: String,
    val objectiveId: String,
    val questionsAttempted: Int,
    val questionsCorrect: Int,
    val accuracyPercentage: Float,
    val masteryLevel: Float,
    val lastAttemptAt: Long,
    val syncStatus: SyncStatus = SyncStatus.SYNCED,
    val remoteId: String? = null,
    val lastSyncedAt: Long? = null
)

@Entity(tableName = "auth_sessions")
data class AuthSessionEntity(
    @PrimaryKey val userId: String,
    val email: String?,
    val token: String,
    val role: UserRole,
    val expiresAt: Long,
    val isOffline: Boolean,
    val lastActiveAt: Long
)

@Entity(tableName = "parent_child_relationships")
data class ParentChildRelationshipEntity(
    @PrimaryKey val relationshipId: String,
    val parentUserId: String,
    val childUserId: String,
    val createdAt: Long
)

@Entity(tableName = "content_versions")
data class ContentVersionEntity(
    @PrimaryKey val bookId: String,
    val version: Int,
    val updatedAt: Long
)