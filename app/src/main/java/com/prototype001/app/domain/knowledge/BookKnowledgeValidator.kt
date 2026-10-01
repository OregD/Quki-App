package com.prototype001.app.domain.knowledge

import com.prototype001.app.data.local.entity.BookSectionEntity
import com.prototype001.app.data.local.entity.ChapterEntity
import com.prototype001.app.data.local.entity.LearningObjectiveEntity
import com.prototype001.app.domain.enums.ObjectiveSourceType

data class BookKnowledgeValidationReport(
    val validItems: Int,
    val warnings: List<String>,
    val errors: List<String>
)

class BookKnowledgeValidator {
    fun validateChapterKnowledge(
        chapter: ChapterEntity,
        sections: List<BookSectionEntity>,
        objectives: List<LearningObjectiveEntity>
    ): BookKnowledgeValidationReport {
        val errors = mutableListOf<String>()
        val warnings = mutableListOf<String>()
        var validCount = 0

        if (chapter.sourceId.isEmpty()) errors.add("Chapter ${chapter.chapterId} missing source ID")

        sections.forEach { section ->
            // CHANGED: pageStart and pageEnd to printedPageStart and printedPageEnd
            if (section.printedPageStart > section.printedPageEnd) {
                errors.add("Section ${section.sectionId} has invalid page range.")
            }

            // CHANGED: userFacingTitle to normalizedTitle
            if (section.normalizedTitle.isEmpty()) {
                warnings.add("Section ${section.sectionId} missing user-facing title.")
            }

            if (section.validationStatus == "VERIFIED") validCount++
        }

        objectives.forEach { obj ->
            if (obj.chapterId != chapter.chapterId) errors.add("Objective ${obj.objectiveId} linked to wrong chapter.")
            if (obj.objectiveSourceType == ObjectiveSourceType.OFFICIAL_EXPLICIT && obj.sourceEvidence == null) {
                warnings.add("Official Objective ${obj.objectiveId} lacks specific source evidence.")
            }
            validCount++
        }

        return BookKnowledgeValidationReport(validCount, warnings, errors)
    }
}