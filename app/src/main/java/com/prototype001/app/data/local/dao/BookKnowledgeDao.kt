package com.prototype001.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.prototype001.app.data.local.entity.BookActivityEntity
import com.prototype001.app.data.local.entity.BookSectionEntity
import com.prototype001.app.data.local.entity.ChapterEntity
import com.prototype001.app.data.local.entity.DerivedAssessmentEntity
import com.prototype001.app.data.local.entity.LearningObjectiveEntity
import com.prototype001.app.data.local.entity.ReflectionTargetEntity
import kotlinx.coroutines.flow.Flow
import com.prototype001.app.data.local.entity.BookFamilyEntity
import com.prototype001.app.data.local.entity.BookSourceEntity

@Dao
interface BookKnowledgeDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSections(sections: List<BookSectionEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertActivities(activities: List<BookActivityEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertReflectionTargets(targets: List<ReflectionTargetEntity>)

    @Query("SELECT * FROM book_sections WHERE chapterId = :chapterId")
    suspend fun getSectionsForChapter(chapterId: String): List<BookSectionEntity>

    @Query("SELECT * FROM book_activities WHERE chapterId = :chapterId ORDER BY sequence ASC")
    fun getActivitiesForChapter(chapterId: String): Flow<List<BookActivityEntity>>

    @Query("SELECT * FROM book_activities WHERE sectionId = :sectionId ORDER BY sequence ASC")
    fun getActivitiesForSection(sectionId: String): Flow<List<BookActivityEntity>>

    @Query("SELECT * FROM reflection_targets WHERE chapterId = :chapterId")
    fun getReflectionTargetsForChapter(chapterId: String): Flow<List<ReflectionTargetEntity>>

    @Query("SELECT * FROM chapter WHERE sourceId = :bookId")
    suspend fun getChapters(bookId: String): List<ChapterEntity>

    @Query("SELECT * FROM book_sections WHERE chapterId = :chapterId")
    suspend fun getSections(chapterId: String): List<BookSectionEntity>

    @Query("SELECT * FROM book_activities WHERE chapterId = :chapterId")
    suspend fun getActivities(chapterId: String): List<BookActivityEntity>

    @Query("SELECT * FROM derived_assessments WHERE chapterId = :chapterId")
    suspend fun getDerivedAssessments(chapterId: String): List<DerivedAssessmentEntity>

    @Query("SELECT * FROM reflection_targets WHERE chapterId = :chapterId")
    suspend fun getReflectionTargets(chapterId: String): List<ReflectionTargetEntity>

    @Query("SELECT * FROM chapter WHERE sourceId = :sourceId")
    suspend fun getChaptersBySourceId(sourceId: String): List<ChapterEntity>

    @Query("SELECT * FROM learning_objective WHERE chapterId = :chapterId")
    suspend fun getObjectivesForChapter(chapterId: String): List<LearningObjectiveEntity>

    @Query("""
        SELECT derivedOpportunityId FROM derived_assessments WHERE chapterId = :chapterId
        UNION
        SELECT bo.blueprintId FROM blueprint_objective bo 
        INNER JOIN learning_objective lo ON bo.objectiveId = lo.objectiveId 
        WHERE lo.chapterId = :chapterId
        LIMIT 1
    """)
    suspend fun getFirstAssessmentIdForChapter(chapterId: String): String?

    @Query("""
        SELECT derivedOpportunityId FROM derived_assessments WHERE chapterId = :chapterId
        UNION
        SELECT bo.blueprintId FROM blueprint_objective bo 
        INNER JOIN learning_objective lo ON bo.objectiveId = lo.objectiveId 
        WHERE lo.chapterId = :chapterId
        LIMIT 1
    """)
    suspend fun getAssessmentIdForChapter(chapterId: String): String?

    @Query("SELECT * FROM derived_assessments WHERE derivedOpportunityId = :assessmentId")
    suspend fun getAssessmentById(assessmentId: String): DerivedAssessmentEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertChapters(chapters: List<ChapterEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookFamily(family: BookFamilyEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookSource(source: BookSourceEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertDerivedAssessments(assessments: List<DerivedAssessmentEntity>)



}