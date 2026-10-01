package com.prototype001.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.prototype001.app.data.local.dao.BookKnowledgeDao
import com.prototype001.app.data.local.dao.PrototypeDao
import com.prototype001.app.data.local.entity.AnswerEntity
import com.prototype001.app.data.local.entity.AssessmentBlueprintEntity
import com.prototype001.app.data.local.entity.BlueprintObjectiveEntity
import com.prototype001.app.data.local.entity.BookFamilyEntity
import com.prototype001.app.data.local.entity.BookSectionEntity
import com.prototype001.app.data.local.entity.BookSourceEntity
import com.prototype001.app.data.local.entity.ChapterEntity
import com.prototype001.app.data.local.entity.LearningObjectiveEntity
import com.prototype001.app.data.local.entity.LearningResultEntity
import com.prototype001.app.data.local.entity.QuestionEntity
import com.prototype001.app.data.local.entity.QuizAttemptEntity
import com.prototype001.app.data.local.entity.RemediationProgressionEntity
import com.prototype001.app.data.local.entity.RemediationStepEntity
import com.prototype001.app.data.local.entity.SkillEntity
import com.prototype001.app.data.local.entity.*

@Database(
    entities = [
        BookFamilyEntity::class, BookSourceEntity::class, ChapterEntity::class,
        SkillEntity::class, LearningObjectiveEntity::class, AssessmentBlueprintEntity::class,
        BlueprintObjectiveEntity::class, RemediationProgressionEntity::class,
        RemediationStepEntity::class, QuestionEntity::class, QuizAttemptEntity::class,
        AnswerEntity::class, LearningResultEntity::class,
        BookSectionEntity::class, // <-- NEW ENTITY ADDED HEREChapterEntity::class,
        BookActivityEntity::class,
        DerivedAssessmentEntity::class,
        ReflectionTargetEntity::class
    ],
    version = 2, // If you already ran the app with version 1, increase this number
    exportSchema = false
)
@TypeConverters(Converters::class) // <-- ADD THIS LINE
abstract class AppDatabase : RoomDatabase() {

    // Expose the DAO to the rest of the app
    abstract fun bookKnowledgeDao(): BookKnowledgeDao

    abstract fun prototypeDao(): PrototypeDao

    // ... existing database builder code
}