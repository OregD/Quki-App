package com.prototype001.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.prototype001.app.data.local.entity.AssessmentBlueprintEntity
import com.prototype001.app.data.local.entity.BlueprintObjectiveEntity
import com.prototype001.app.data.local.entity.BookFamilyEntity
import com.prototype001.app.data.local.entity.BookSectionEntity
import com.prototype001.app.data.local.entity.BookSourceEntity
import com.prototype001.app.data.local.entity.ChapterEntity
import com.prototype001.app.data.local.entity.DerivedAssessmentEntity
import com.prototype001.app.data.local.entity.LearningObjectiveEntity
import com.prototype001.app.data.local.entity.QuestionEntity
import com.prototype001.app.data.local.entity.SkillEntity

@Dao
interface PrototypeDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertBookFamily(bookFamily: BookFamilyEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertBookSource(bookSource: BookSourceEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertChapter(chapter: ChapterEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSkills(skills: List<SkillEntity>): List<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChapters(chapters: List<ChapterEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookSections(sections: List<BookSectionEntity>)

    // FIXED: Changed "chapters" to "chapter" to match your schema's singular naming convention
    @Query("SELECT * FROM chapter WHERE sourceId = :sourceId ORDER BY chapterId ASC")
    suspend fun getChaptersForSource(sourceId: String): List<ChapterEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertObjectives(objectives: List<LearningObjectiveEntity>): List<Long>

    @Query("SELECT COUNT(*) FROM book_family")
    suspend fun getBookFamilyCount(): Int

    @Query("""
    SELECT q.* FROM question q
    INNER JOIN blueprint_objective bo ON q.blueprintObjectiveId = bo.blueprintObjectiveId
    WHERE bo.blueprintId = :blueprintId
""")
    suspend fun getQuestionsForBlueprint(blueprintId: String): List<QuestionEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertQuestions(questions: List<QuestionEntity>): List<Long>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAssessmentBlueprint(blueprint: AssessmentBlueprintEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertBlueprintObjective(objective: BlueprintObjectiveEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertDerivedAssessments(assessments: List<DerivedAssessmentEntity>): List<Long>

    @Query("SELECT * FROM book_source WHERE sourceId = :sourceId")
    suspend fun getBookSource(sourceId: String): BookSourceEntity?

    @Query("SELECT * FROM chapter WHERE chapterId = :chapterId")
    suspend fun getChapterById(chapterId: String): ChapterEntity?
}