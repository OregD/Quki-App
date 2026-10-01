// File: data/repository/BookRepositoryImpl.kt
package com.prototype001.app.data.repository

import com.prototype001.app.data.local.dao.BookKnowledgeDao
import com.prototype001.app.data.local.entity.ChapterEntity
import com.prototype001.app.data.local.entity.BookSectionEntity
import com.prototype001.app.data.local.entity.BookActivityEntity
import com.prototype001.app.data.local.entity.DerivedAssessmentEntity
import com.prototype001.app.data.local.entity.ReflectionTargetEntity
import com.prototype001.app.domain.repository.BookRepository

class BookRepositoryImpl(
    private val dao: BookKnowledgeDao
) : BookRepository {

    override suspend fun getChapters(bookId: String): List<ChapterEntity> {
        return dao.getChapters(bookId)
    }

    override suspend fun getSections(chapterId: String): List<BookSectionEntity> {
        return dao.getSections(chapterId)
    }

    override suspend fun getActivities(chapterId: String): List<BookActivityEntity> {
        return dao.getActivities(chapterId)
    }

    override suspend fun getDerivedAssessments(chapterId: String): List<DerivedAssessmentEntity> {
        return dao.getDerivedAssessments(chapterId)
    }

    override suspend fun getReflectionTargets(chapterId: String): List<ReflectionTargetEntity> {
        return dao.getReflectionTargets(chapterId)
    }
}