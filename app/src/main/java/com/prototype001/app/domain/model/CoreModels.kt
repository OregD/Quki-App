package com.prototype001.app.domain.model

data class DisplayContent(
    val internalLabel: String,
    val localizedText: String?,
    val mediaReference: String?
)

data class SourceEvidence(
    val sourceId: String,
    val chapterId: String,
    val pageRange: String?,
    val activityReference: String?
)