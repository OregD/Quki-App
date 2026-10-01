package com.prototype001.app.data.local.entity

import androidx.room.Entity
import com.google.gson.annotations.SerializedName
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.prototype001.app.domain.enums.*
import com.prototype001.app.domain.model.DisplayContent
import com.prototype001.app.domain.model.SourceEvidence

@Entity(tableName = "book_family")
data class BookFamilyEntity(
    @PrimaryKey val familyId: String,
    val internalName: String,
    val gradeLevel: String, // e.g., "SD/MI Kelas 1"
    val subject: String,
    val curriculum: String
)

@Entity(
    tableName = "book_source",
    foreignKeys = [ForeignKey(entity = BookFamilyEntity::class, parentColumns = ["familyId"], childColumns = ["familyId"])],
    indices = [Index("familyId")]
)
data class BookSourceEntity(
    @PrimaryKey val sourceId: String,
    val familyId: String,
    val sourceType: SourceType,
    val title: String,
    val author: String,
    val publisher: String?,
    val publicationYear: String?,
    val edition: String,
    val isbn: String?,
    val license: String?
)

@Entity(
    tableName = "chapter",
    foreignKeys = [ForeignKey(entity = BookSourceEntity::class, parentColumns = ["sourceId"], childColumns = ["sourceId"])],
    indices = [Index("sourceId")]
)
data class ChapterEntity(
    @PrimaryKey
    val chapterId: String,

    // Matches "sourceId" in JSON
    @SerializedName("sourceId")
    val sourceId: String,

    // Matches "chapterNumber" in JSON
    @SerializedName("chapterNumber")
    val chapterNumber: Int,

    // Maps JSON "exactTitle" to your Kotlin variable "internalTitle"
    @SerializedName("exactTitle")
    val internalTitle: String,

    @SerializedName("userFacingTitle")
    val userFacingTitle: String,

    // Does not exist in JSON, so it must remain nullable
    @SerializedName("pageRange")
    val pageRange: String? = null
)

@Entity(tableName = "skill")
data class SkillEntity(
    @PrimaryKey val skillId: String,
    val internalName: String,
    val userFacingName: String
)

@Entity(
    tableName = "learning_objective",
    foreignKeys = [
        ForeignKey(entity = ChapterEntity::class, parentColumns = ["chapterId"], childColumns = ["chapterId"]),
        ForeignKey(entity = SkillEntity::class, parentColumns = ["skillId"], childColumns = ["skillId"])
    ],
    indices = [Index("chapterId"), Index("skillId")]
)
data class LearningObjectiveEntity(
    @PrimaryKey val objectiveId: String,
    val chapterId: String,
    val skillId: String,
    val objectiveSourceType: ObjectiveSourceType,
    val internalDescription: String,
    val userFacingDescription: String,
    val sourceEvidence: SourceEvidence // JSON via TypeConverter
)

@Entity(
    tableName = "assessment_blueprint",
    foreignKeys = [ForeignKey(entity = BookSourceEntity::class, parentColumns = ["sourceId"], childColumns = ["sourceId"])],
    indices = [Index("sourceId")]
)
data class AssessmentBlueprintEntity(
    @PrimaryKey val blueprintId: String,
    val internalName: String,
    val sourceId: String
)

@Entity(
    tableName = "blueprint_objective",
    foreignKeys = [
        ForeignKey(entity = AssessmentBlueprintEntity::class, parentColumns = ["blueprintId"], childColumns = ["blueprintId"]),
        ForeignKey(entity = LearningObjectiveEntity::class, parentColumns = ["objectiveId"], childColumns = ["objectiveId"])
    ],
    indices = [Index("blueprintId"), Index("objectiveId")]
)
data class BlueprintObjectiveEntity(
    @PrimaryKey val blueprintObjectiveId: String,
    val blueprintId: String,
    val objectiveId: String,
    val targetQuestionCount: Int,
    val allowedQuestionTypes: String, // JSON List<QuestionType>
    val difficultyDistribution: String, // JSON Map<Difficulty, Int>
    val assessmentRule: String,
    val sourceEvidence: SourceEvidence // JSON
)

@Entity(
    tableName = "remediation_progression",
    foreignKeys = [ForeignKey(entity = LearningObjectiveEntity::class, parentColumns = ["objectiveId"], childColumns = ["baseObjectiveId"])],
    indices = [Index("baseObjectiveId")]
)
data class RemediationProgressionEntity(
    @PrimaryKey val progressionId: String,
    val baseObjectiveId: String
)

@Entity(
    tableName = "remediation_step",
    foreignKeys = [
        ForeignKey(entity = RemediationProgressionEntity::class, parentColumns = ["progressionId"], childColumns = ["progressionId"]),
        ForeignKey(entity = AssessmentBlueprintEntity::class, parentColumns = ["blueprintId"], childColumns = ["blueprintId"]),
        ForeignKey(entity = RemediationStepEntity::class, parentColumns = ["stepId"], childColumns = ["prerequisiteStepId"])
    ],
    // Clarification met: blueprintId is NOT constrained as unique, allowing N:1 flexible reuse.
    indices = [Index("progressionId"), Index("blueprintId"), Index("prerequisiteStepId")]
)
data class RemediationStepEntity(
    @PrimaryKey val stepId: String,
    val progressionId: String,
    val blueprintId: String,
    val prerequisiteStepId: String?,
    val stepType: StepType,
    val internalDescription: String,
    val userFacingDescription: String
)

@Entity(
    tableName = "question",
    foreignKeys = [
        ForeignKey(entity = BlueprintObjectiveEntity::class, parentColumns = ["blueprintObjectiveId"], childColumns = ["blueprintObjectiveId"]),
        ForeignKey(entity = LearningObjectiveEntity::class, parentColumns = ["objectiveId"], childColumns = ["objectiveId"])
    ],
    indices = [Index("blueprintObjectiveId"), Index("objectiveId")]
)
data class QuestionEntity(
    @PrimaryKey val questionId: String,
    val blueprintObjectiveId: String,
    val objectiveId: String,
    val validationStatus: ValidationStatus,
    val questionType: QuestionType,
    val representation: Representation,
    val difficulty: Difficulty,
    val contentData: DisplayContent,
    val answerRuleData: String, // Flexible JSON specific to the QuestionType
    val explanationData: DisplayContent,
    val sourceEvidence: SourceEvidence
)

@Entity(
    tableName = "quiz_attempt",
    foreignKeys = [ForeignKey(entity = AssessmentBlueprintEntity::class, parentColumns = ["blueprintId"], childColumns = ["blueprintId"])],
    indices = [Index("blueprintId")]
)
data class QuizAttemptEntity(
    @PrimaryKey val attemptId: String,
    val blueprintId: String,
    val timestamp: Long,
    val isRemedial: Boolean
)

@Entity(
    tableName = "answer",
    foreignKeys = [
        ForeignKey(entity = QuizAttemptEntity::class, parentColumns = ["attemptId"], childColumns = ["attemptId"]),
        ForeignKey(entity = QuestionEntity::class, parentColumns = ["questionId"], childColumns = ["questionId"])
    ],
    indices = [Index("attemptId"), Index("questionId")]
)
data class AnswerEntity(
    @PrimaryKey val answerId: String,
    val attemptId: String,
    val questionId: String,
    val submittedData: String, // JSON payload for flexibility
    val isCorrect: Boolean
)

@Entity(
    tableName = "learning_result",
    foreignKeys = [ForeignKey(entity = QuizAttemptEntity::class, parentColumns = ["attemptId"], childColumns = ["attemptId"])],
    indices = [Index("attemptId")]
)
data class LearningResultEntity(
    @PrimaryKey val resultId: String,
    val attemptId: String,
    val overallScore: Float,
    val objectiveScores: String, // JSON Map<String, Float>
    val weakObjectives: String   // JSON List<String>
)