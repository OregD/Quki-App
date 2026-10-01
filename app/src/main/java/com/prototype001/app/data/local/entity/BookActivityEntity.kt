package com.prototype001.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Entity(
    tableName = "book_activities",
    foreignKeys = [
        ForeignKey(
            entity = ChapterEntity::class,
            parentColumns = ["chapterId"],
            childColumns = ["chapterId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = BookSectionEntity::class,
            parentColumns = ["sectionId"],
            childColumns = ["sectionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("chapterId"), Index("sectionId")]
)
data class BookActivityEntity(
    @PrimaryKey val activityId: String,
    val sectionId: String,
    val chapterId: String,
    val sequence: Int = 0,
    val title: String = "Untitled Activity",
    val exactSourceTitle: String? = null,
    val activityType: String = "UNKNOWN",
    val printedPageStart: Int = 0,
    val printedPageEnd: Int = 0,
    val pdfPageStart: Int = 0,
    val pdfPageEnd: Int = 0,
    val sourceType: String = "UNKNOWN",
    val derived: Boolean = false,

    // CHANGED: Made nullable to prevent NullPointerException
    @SerializedName("sourceEvidenceData")
    val sourceEvidenceData: String? = null,

    // CHANGED: Made nullable with default value
    @SerializedName("validationStatus")
    val validationStatus: String? = "PENDING"
)