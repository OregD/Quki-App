package com.prototype001.app.data.local

import android.content.Context
import android.util.Log
import com.google.gson.Gson
import com.prototype001.app.data.local.dao.BookKnowledgeDao
import com.prototype001.app.data.local.entity.BookFamilyEntity
import com.prototype001.app.data.local.entity.BookSourceEntity
import com.prototype001.app.data.local.entity.ChapterEntity
import com.prototype001.app.data.local.entity.DerivedAssessmentEntity
import com.prototype001.app.domain.enums.SourceType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class KnowledgeSeeder(
    private val context: Context,
    private val dao: BookKnowledgeDao
) {
    suspend fun seedDatabase() {
        withContext(Dispatchers.IO) {
            try {
                // Seed Book #1 (Bahasa Indonesia)
                seedBahasaIndonesia()

                // Seed Book #2 (Mathematics)
                seedMathematics()

                // Seed Book #3 (Pendidikan Pancasila)
                seedPancasila()

                // Seed Book #4 (Bahasa Inggris)
                seedEnglish()

                Log.d("KnowledgeSeeder", "🎉 Entire 4-book database seeded successfully!")
            } catch (e: Exception) {
                Log.e("KnowledgeSeeder", "File reading or parsing error: ${e.message}", e)
            }
        }
    }

    private suspend fun seedBahasaIndonesia() {
        try {
            val fileName = "book_knowledge/prototype001_book_knowledge_extraction_v1.json"
            val inputStream = context.assets.open(fileName)
            val jsonString = inputStream.bufferedReader().use { it.readText() }

            val gson = Gson()
            val parsedData = gson.fromJson(jsonString, BookKnowledgeDataWrapper::class.java)

            val familyId = "BI-G1-AKUBISA"
            val sourceId = "BI-G1-AKUBISA-REV"

            dao.insertBookFamily(
                BookFamilyEntity(
                    familyId,
                    "Bahasa Indonesia Grade 1",
                    "SD/MI Kelas 1",
                    "Bahasa Indonesia",
                    "Kurikulum Merdeka"
                )
            )
            dao.insertBookSource(
                BookSourceEntity(
                    sourceId,
                    familyId,
                    SourceType.STUDENT_BOOK,
                    "Bahasa Indonesia: Aku Bisa! untuk SD/MI Kelas I",
                    "Sofie Dewayani",
                    "Kementerian Pendidikan",
                    "2023",
                    "Revisi",
                    "978-623-118-362-0",
                    "Creative Commons"
                )
            )

            if (parsedData.chapters.isNotEmpty()) dao.insertChapters(parsedData.chapters)
            if (parsedData.sections.isNotEmpty()) dao.insertSections(parsedData.sections)
            if (parsedData.activities.isNotEmpty()) dao.insertActivities(parsedData.activities)
            if (parsedData.derivedAssessments.isNotEmpty()) dao.insertDerivedAssessments(parsedData.derivedAssessments)
            if (parsedData.reflectionTargets.isNotEmpty()) dao.insertReflectionTargets(parsedData.reflectionTargets)

            Log.d("KnowledgeSeeder", "✅ Bahasa Indonesia Book seeded successfully.")
        } catch (e: Exception) {
            Log.e("KnowledgeSeeder", "Error seeding Bahasa Indonesia: ${e.message}", e)
        }
    }

    private suspend fun seedMathematics() {
        try {
            val familyId = "MAT-G1"
            val sourceId = "MATH-G1-BELAJAR-BERSAMA-2021"

            dao.insertBookFamily(
                BookFamilyEntity(
                    familyId,
                    "Matematika Grade 1",
                    "Sekolah Dasar Kelas 1",
                    "Matematika",
                    "Kurikulum Merdeka"
                )
            )
            dao.insertBookSource(
                BookSourceEntity(
                    sourceId,
                    familyId,
                    SourceType.STUDENT_BOOK,
                    "Belajar Bersama Temanmu Matematika untuk Sekolah Dasar Kelas I",
                    "Tim Gakko Tosho",
                    "Kementerian Pendidikan, Kebudayaan, Riset, dan Teknologi",
                    "2021",
                    "Cetakan Kedua, 2021",
                    "978-602-244-534-0",
                    "Creative Commons"
                )
            )

            Log.d("KnowledgeSeeder", "✅ Mathematics Book seeded successfully.")
        } catch (e: Exception) {
            Log.e("KnowledgeSeeder", "Error seeding Mathematics: ${e.message}", e)
        }
    }

    private suspend fun seedPancasila() {
        try {
            val familyId = "PP-G1"
            val sourceId = "PP-G1-BS-2023"

            dao.insertBookFamily(
                BookFamilyEntity(
                    familyId,
                    "Pendidikan Pancasila Grade 1",
                    "SD/MI Kelas 1",
                    "Pendidikan Pancasila",
                    "Kurikulum Merdeka"
                )
            )
            dao.insertBookSource(
                BookSourceEntity(
                    sourceId,
                    familyId,
                    SourceType.STUDENT_BOOK,
                    "Pendidikan Pancasila untuk SD/MI Kelas I",
                    "Canny Ilmiati, Etika Indah Febriani, Elisa Seftriyana",
                    "Kementerian Pendidikan, Kebudayaan, Riset, dan Teknologi",
                    "2023",
                    "Edisi 1 (2023)",
                    "978-623-194-615-7",
                    "Creative Commons"
                )
            )

            val chaptersPP = listOf(
                ChapterEntity("PP-G1-BAB-01", sourceId, 1, "Bab 1 - Aku dan Teman-Temanku", "Bab 1: Aku dan Teman-Temanku", "1-36"),
                ChapterEntity("PP-G1-BAB-02", sourceId, 2, "Bab 2 - Aku Patuh pada Aturan", "Bab 2: Aku Patuh pada Aturan", "37-74"),
                ChapterEntity("PP-G1-BAB-03", sourceId, 3, "Bab 3 - Aku Mengenal Indonesia", "Bab 3: Aku Mengenal Indonesia", "75-118"),
                ChapterEntity("PP-G1-BAB-04", sourceId, 4, "Bab 4 - Aku dan Lingkunganku", "Bab 4: Aku dan Lingkunganku", "119-168")
            )
            dao.insertChapters(chaptersPP)

            val derivedAssessmentsPP = (1..4).map { babNum ->
                val id = String.format("DAO-PP-G1-%02d", babNum)
                val chId = String.format("PP-G1-BAB-%02d", babNum)
                DerivedAssessmentEntity(id, chId, "Latihan Pendidikan Pancasila Bab $babNum", "DERIVED_ASSESSMENT")
            }
            dao.insertDerivedAssessments(derivedAssessmentsPP)

            Log.d("KnowledgeSeeder", "✅ Pendidikan Pancasila Book seeded successfully.")
        } catch (e: Exception) {
            Log.e("KnowledgeSeeder", "Error seeding Pendidikan Pancasila: ${e.message}", e)
        }
    }

    private suspend fun seedEnglish() {
        try {
            val familyId = "ENG-G1"
            val sourceId = "ENG-G1-MYNEXTWORDS-2021"

            dao.insertBookFamily(
                BookFamilyEntity(
                    familyId,
                    "Bahasa Inggris Grade 1",
                    "SD/MI Kelas 1",
                    "Bahasa Inggris",
                    "Kurikulum Merdeka"
                )
            )
            dao.insertBookSource(
                BookSourceEntity(
                    sourceId,
                    familyId,
                    SourceType.STUDENT_BOOK,
                    "My Next Words Grade 1 - Student's Book for Elementary School",
                    "Lala Intan Gemala, dkk",
                    "Kementerian Pendidikan, Kebudayaan, Riset, dan Teknologi",
                    "2021",
                    "Edisi 1 (2021)",
                    "978-602-244-512-8",
                    "Creative Commons"
                )
            )

            val engUnitTitles = listOf(
                1 to "How are you?",
                2 to "Hi, I am KIMI. Meow.",
                3 to "My name is Joshua",
                4 to "My number is ten",
                5 to "I have four books",
                6 to "My garden is colorfull",
                7 to "It is a big circle",
                8 to "I have pencils",
                9 to "At Cici's farm",
                10 to "She is Cici and he is Made",
                11 to "Aisyah's family",
                12 to "She has some fruits",
                13 to "I like fruits"
            )

            val chaptersENG = engUnitTitles.map { (uNum, uTitle) ->
                val uId = String.format("ENG-G1-UNIT-%02d", uNum)
                ChapterEntity(uId, sourceId, uNum, "Unit $uNum - $uTitle", "Unit $uNum: $uTitle", "1-134")
            }
            dao.insertChapters(chaptersENG)

            val derivedAssessmentsENG = (1..13).map { uNum ->
                val id = String.format("DAO-ENG-G1-%02d", uNum)
                val unitId = String.format("ENG-G1-UNIT-%02d", uNum)
                DerivedAssessmentEntity(id, unitId, "Latihan Bahasa Inggris Unit $uNum", "DERIVED_ASSESSMENT")
            }
            dao.insertDerivedAssessments(derivedAssessmentsENG)

            Log.d("KnowledgeSeeder", "✅ Bahasa Inggris Book seeded successfully.")
        } catch (e: Exception) {
            Log.e("KnowledgeSeeder", "Error seeding Bahasa Inggris: ${e.message}", e)
        }
    }
}
