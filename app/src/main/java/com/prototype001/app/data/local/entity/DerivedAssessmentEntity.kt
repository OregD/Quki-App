package com.prototype001.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Entity(
    tableName = "derived_assessments",
    foreignKeys = [
        ForeignKey(
            entity = ChapterEntity::class,
            parentColumns = ["chapterId"],
            childColumns = ["chapterId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("chapterId")]
)
data class DerivedAssessmentEntity(
    @PrimaryKey val derivedOpportunityId: String,
    val chapterId: String,
    val title: String = "Untitled Assessment",
    val sourceType: String = "UNKNOWN",

    // CHANGED: Made nullable
    @SerializedName("sourceEvidenceData")
    val sourceEvidenceData: String? = null,

    // CHANGED: Made nullable
    @SerializedName("status")
    val status: String? = "PENDING"
)