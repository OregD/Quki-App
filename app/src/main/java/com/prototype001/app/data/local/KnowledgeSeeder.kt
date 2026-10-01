package com.prototype001.app.data.local

import android.content.Context
import android.util.Log
import com.google.gson.Gson
import com.prototype001.app.data.local.dao.BookKnowledgeDao
import com.prototype001.app.data.local.entity.BookFamilyEntity
import com.prototype001.app.data.local.entity.BookSourceEntity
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
                val fileName = "book_knowledge/prototype001_book_knowledge_extraction_v1.json"
                val inputStream = context.assets.open(fileName)
                val jsonString = inputStream.bufferedReader().use { it.readText() }

                val gson = Gson()
                val parsedData = gson.fromJson(jsonString, BookKnowledgeDataWrapper::class.java)

                // 0. Seed Parents (Family & Source) FIRST to satisfy Foreign Key Constraints
                try {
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
                    Log.d("KnowledgeSeeder", "✅ Parent BookFamily & BookSource inserted successfully.")
                } catch (e: Exception) {
                    Log.d("KnowledgeSeeder", "ℹ️ Parents already exist or skipped: ${e.message}")
                }

                // 1. Test Chapters
                if (parsedData.chapters.isNotEmpty()) {
                    try {
                        dao.insertChapters(parsedData.chapters)
                        Log.d("KnowledgeSeeder", "✅ Chapters inserted successfully.")
                    } catch (e: Exception) {
                        Log.e("KnowledgeSeeder", "❌ CRASH IN CHAPTERS. Look for 'null' here: ${parsedData.chapters.firstOrNull()}")

                        // This will print the actual SQLite error preventing the save:
                        Log.e("KnowledgeSeeder", "🚨 REAL REASON: ${e.message}", e)

                        return@withContext
                    }
                }

                // 2. Test Sections
                if (parsedData.sections.isNotEmpty()) {
                    try {
                        dao.insertSections(parsedData.sections)
                        Log.d("KnowledgeSeeder", "✅ Sections inserted successfully.")
                    } catch (e: Exception) {
                        Log.e("KnowledgeSeeder", "❌ CRASH IN SECTIONS. Look for 'null' here: ${parsedData.sections.firstOrNull()}")
                        return@withContext
                    }
                }

                // 3. Test Activities
                if (parsedData.activities.isNotEmpty()) {
                    try {
                        dao.insertActivities(parsedData.activities)
                        Log.d("KnowledgeSeeder", "✅ Activities inserted successfully.")
                    } catch (e: Exception) {
                        Log.e("KnowledgeSeeder", "❌ CRASH IN ACTIVITIES. Look for 'null' here: ${parsedData.activities.firstOrNull()}")
                        return@withContext
                    }
                }

                // 4. Test Derived Assessments
                if (parsedData.derivedAssessments.isNotEmpty()) {
                    try {
                        dao.insertDerivedAssessments(parsedData.derivedAssessments)
                        Log.d("KnowledgeSeeder", "✅ Assessments inserted successfully.")
                    } catch (e: Exception) {
                        Log.e("KnowledgeSeeder", "❌ CRASH IN ASSESSMENTS. Look for 'null' here: ${parsedData.derivedAssessments.firstOrNull()}")
                        return@withContext
                    }
                }

                // 5. Test Reflection Targets
                if (parsedData.reflectionTargets.isNotEmpty()) {
                    try {
                        dao.insertReflectionTargets(parsedData.reflectionTargets)
                        Log.d("KnowledgeSeeder", "✅ Reflection Targets inserted successfully.")
                    } catch (e: Exception) {
                        Log.e("KnowledgeSeeder", "❌ CRASH IN REFLECTION TARGETS. Look for 'null' here: ${parsedData.reflectionTargets.firstOrNull()}")
                        return@withContext
                    }
                }

                Log.d("KnowledgeSeeder", "🎉 Entire database seeded successfully!")
            } catch (e: Exception) {
                Log.e("KnowledgeSeeder", "File reading or parsing error: ${e.message}", e)
            }
        }
    }
}