package com.prototype001.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.prototype001.app.data.local.dao.*
import com.prototype001.app.data.local.entity.*

val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS `users` (
                `userId` TEXT NOT NULL,
                `role` TEXT NOT NULL,
                `displayName` TEXT NOT NULL,
                `createdAt` INTEGER NOT NULL,
                `updatedAt` INTEGER NOT NULL,
                `syncStatus` TEXT NOT NULL,
                PRIMARY KEY(`userId`)
            )
        """)
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS `child_profiles` (
                `userId` TEXT NOT NULL,
                `displayName` TEXT NOT NULL,
                `avatarId` TEXT NOT NULL,
                `level` INTEGER NOT NULL,
                `xp` INTEGER NOT NULL,
                `points` INTEGER NOT NULL,
                `streakDays` INTEGER NOT NULL,
                `createdAt` INTEGER NOT NULL,
                `updatedAt` INTEGER NOT NULL,
                `syncStatus` TEXT NOT NULL,
                PRIMARY KEY(`userId`),
                FOREIGN KEY(`userId`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE CASCADE
            )
        """)
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS `quiz_sessions` (
                `sessionId` TEXT NOT NULL,
                `userId` TEXT NOT NULL,
                `mode` TEXT NOT NULL,
                `bookId` TEXT,
                `chapterId` TEXT,
                `blueprintId` TEXT NOT NULL,
                `scorePercentage` INTEGER NOT NULL,
                `totalQuestions` INTEGER NOT NULL,
                `correctCount` INTEGER NOT NULL,
                `xpEarned` INTEGER NOT NULL,
                `pointsEarned` INTEGER NOT NULL,
                `startedAt` INTEGER NOT NULL,
                `completedAt` INTEGER,
                `status` TEXT NOT NULL,
                `syncStatus` TEXT NOT NULL,
                PRIMARY KEY(`sessionId`)
            )
        """)
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS `question_attempts` (
                `attemptId` TEXT NOT NULL,
                `sessionId` TEXT NOT NULL,
                `questionId` TEXT NOT NULL,
                `objectiveId` TEXT,
                `selectedAnswer` TEXT NOT NULL,
                `isCorrect` INTEGER NOT NULL,
                `responseTimeMs` INTEGER NOT NULL,
                `answeredAt` INTEGER NOT NULL,
                `syncStatus` TEXT NOT NULL,
                PRIMARY KEY(`attemptId`),
                FOREIGN KEY(`sessionId`) REFERENCES `quiz_sessions`(`sessionId`) ON UPDATE NO ACTION ON DELETE CASCADE
            )
        """)
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_question_attempts_sessionId` ON `question_attempts` (`sessionId`)")
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS `learning_progress` (
                `progressId` TEXT NOT NULL,
                `userId` TEXT NOT NULL,
                `objectiveId` TEXT NOT NULL,
                `questionsAttempted` INTEGER NOT NULL,
                `questionsCorrect` INTEGER NOT NULL,
                `accuracyPercentage` REAL NOT NULL,
                `masteryLevel` REAL NOT NULL,
                `lastAttemptAt` INTEGER NOT NULL,
                `syncStatus` TEXT NOT NULL,
                PRIMARY KEY(`progressId`)
            )
        """)
    }
}

val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS `auth_sessions` (
                `userId` TEXT NOT NULL,
                `email` TEXT,
                `token` TEXT NOT NULL,
                `role` TEXT NOT NULL,
                `expiresAt` INTEGER NOT NULL,
                `isOffline` INTEGER NOT NULL,
                `lastActiveAt` INTEGER NOT NULL,
                PRIMARY KEY(`userId`)
            )
        """)
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS `parent_child_relationships` (
                `relationshipId` TEXT NOT NULL,
                `parentUserId` TEXT NOT NULL,
                `childUserId` TEXT NOT NULL,
                `createdAt` INTEGER NOT NULL,
                PRIMARY KEY(`relationshipId`)
            )
        """)
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS `content_versions` (
                `bookId` TEXT NOT NULL,
                `version` INTEGER NOT NULL,
                `updatedAt` INTEGER NOT NULL,
                PRIMARY KEY(`bookId`)
            )
        """)
        db.execSQL("ALTER TABLE `users` ADD COLUMN `remoteId` TEXT DEFAULT NULL")
        db.execSQL("ALTER TABLE `users` ADD COLUMN `lastSyncedAt` INTEGER DEFAULT NULL")

        db.execSQL("ALTER TABLE `child_profiles` ADD COLUMN `remoteId` TEXT DEFAULT NULL")
        db.execSQL("ALTER TABLE `child_profiles` ADD COLUMN `lastSyncedAt` INTEGER DEFAULT NULL")

        db.execSQL("ALTER TABLE `quiz_sessions` ADD COLUMN `remoteId` TEXT DEFAULT NULL")
        db.execSQL("ALTER TABLE `quiz_sessions` ADD COLUMN `lastSyncedAt` INTEGER DEFAULT NULL")

        db.execSQL("ALTER TABLE `question_attempts` ADD COLUMN `remoteId` TEXT DEFAULT NULL")
        db.execSQL("ALTER TABLE `question_attempts` ADD COLUMN `lastSyncedAt` INTEGER DEFAULT NULL")

        db.execSQL("ALTER TABLE `learning_progress` ADD COLUMN `remoteId` TEXT DEFAULT NULL")
        db.execSQL("ALTER TABLE `learning_progress` ADD COLUMN `lastSyncedAt` INTEGER DEFAULT NULL")
    }
}

@Database(
    entities = [
        BookFamilyEntity::class, BookSourceEntity::class, ChapterEntity::class,
        SkillEntity::class, LearningObjectiveEntity::class, AssessmentBlueprintEntity::class,
        BlueprintObjectiveEntity::class, RemediationProgressionEntity::class,
        RemediationStepEntity::class, QuestionEntity::class, QuizAttemptEntity::class,
        AnswerEntity::class, LearningResultEntity::class, BookSectionEntity::class,
        BookActivityEntity::class, DerivedAssessmentEntity::class, ReflectionTargetEntity::class,
        // Quki Phase 1 Entities
        UserEntity::class, ChildProfileEntity::class, QuizSessionEntity::class,
        QuestionAttemptEntity::class, LearningProgressEntity::class,
        // Quki Phase 2 Entities
        AuthSessionEntity::class, ParentChildRelationshipEntity::class, ContentVersionEntity::class
    ],
    version = 4,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun bookKnowledgeDao(): BookKnowledgeDao
    abstract fun prototypeDao(): PrototypeDao
    abstract fun qukiUserDao(): QukiUserDao
    abstract fun qukiQuizSessionDao(): QukiQuizSessionDao
    abstract fun qukiLearningProgressDao(): QukiLearningProgressDao
    abstract fun qukiAuthDao(): QukiAuthDao
}