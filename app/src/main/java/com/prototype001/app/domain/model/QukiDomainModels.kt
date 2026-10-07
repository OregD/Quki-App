package com.prototype001.app.domain.model

import com.prototype001.app.domain.enums.QuizMode
import com.prototype001.app.domain.enums.UserRole

data class User(
    val userId: String,
    val role: UserRole,
    val displayName: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

data class ChildProfile(
    val userId: String,
    val displayName: String,
    val avatarId: String,
    val level: Int,
    val xp: Int,
    val points: Int,
    val streakDays: Int,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

data class QuizSession(
    val sessionId: String,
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
    val status: String // "IN_PROGRESS", "COMPLETED", "ABANDONED"
)

data class QuestionAttempt(
    val attemptId: String,
    val sessionId: String,
    val questionId: String,
    val objectiveId: String?,
    val selectedAnswer: String,
    val isCorrect: Boolean,
    val responseTimeMs: Long,
    val answeredAt: Long
)

data class LearningProgress(
    val progressId: String,
    val userId: String,
    val objectiveId: String,
    val questionsAttempted: Int,
    val questionsCorrect: Int,
    val accuracyPercentage: Float,
    val masteryLevel: Float, // 0.0f to 1.0f
    val lastAttemptAt: Long
)

data class GamificationReward(
    val xpEarned: Int,
    val pointsEarned: Int,
    val isLevelUp: Boolean,
    val newLevel: Int
)

data class Grade(
    val id: String,
    val name: String,
    val levelNumber: Int
)

data class Subject(
    val id: String,
    val name: String,
    val gradeId: String
)

data class Book(
    val id: String,
    val title: String,
    val publisher: String?,
    val author: String,
    val isbn: String?,
    val curriculum: String,
    val gradeId: String,
    val subjectId: String,
    val edition: String,
    val sourceReference: String?
)