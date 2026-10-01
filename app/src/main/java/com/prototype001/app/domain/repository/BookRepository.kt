// File: domain/repository/BookRepository.kt
package com.prototype001.app.domain.repository

import com.prototype001.app.data.local.entity.ChapterEntity
import com.prototype001.app.data.local.entity.BookSectionEntity
import com.prototype001.app.data.local.entity.BookActivityEntity
import com.prototype001.app.data.local.entity.DerivedAssessmentEntity
import com.prototype001.app.data.local.entity.ReflectionTargetEntity

interface BookRepository {
    suspend fun getChapters(bookId: String): List<ChapterEntity>
    suspend fun getSections(chapterId: String): List<BookSectionEntity>
    suspend fun getActivities(chapterId: String): List<BookActivityEntity>
    suspend fun getDerivedAssessments(chapterId: String): List<DerivedAssessmentEntity>
    suspend fun getReflectionTargets(chapterId: String): List<ReflectionTargetEntity>
}