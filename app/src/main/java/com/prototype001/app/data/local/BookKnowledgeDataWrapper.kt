package com.prototype001.app.data.local

import com.google.gson.annotations.SerializedName
import com.prototype001.app.data.local.entity.BookActivityEntity
import com.prototype001.app.data.local.entity.BookSectionEntity
import com.prototype001.app.data.local.entity.ChapterEntity
import com.prototype001.app.data.local.entity.DerivedAssessmentEntity
import com.prototype001.app.data.local.entity.ReflectionTargetEntity

data class BookKnowledgeDataWrapper(
    @SerializedName("chapters")
    val chapters: List<ChapterEntity> = emptyList(),

    @SerializedName("sections")
    val sections: List<BookSectionEntity> = emptyList(),

    @SerializedName("activities")
    val activities: List<BookActivityEntity> = emptyList(),

    // THIS IS THE CRITICAL FIX: Maps the JSON array name to your Kotlin variable
    @SerializedName("derivedAssessmentOpportunities")
    val derivedAssessments: List<DerivedAssessmentEntity> = emptyList(),

    @SerializedName("reflectionTargets")
    val reflectionTargets: List<ReflectionTargetEntity> = emptyList()
)