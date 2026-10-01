package com.prototype001.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Entity(
    tableName = "book_sections",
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
data class BookSectionEntity(
    @PrimaryKey
    val sectionId: String,

    val chapterId: String,

    val parentSectionId: String? = null,

    val sequence: Int = 0,

    val sectionType: String = "UNKNOWN",

    val exactSourceTitle: String? = null,

    val normalizedTitle: String = "Untitled Section",

    val printedPageStart: Int = 0,

    val printedPageEnd: Int = 0,

    val pdfPageStart: Int = 0,

    val pdfPageEnd: Int = 0,

    // CHANGED: Made nullable so Gson and Room don't crash if the JSON omits this
    @SerializedName("sourceEvidenceData")
    val sourceEvidenceData: String? = null,

    // CHANGED: Made nullable with a default value
    @SerializedName("validationStatus")
    val validationStatus: String? = "PENDING"
)