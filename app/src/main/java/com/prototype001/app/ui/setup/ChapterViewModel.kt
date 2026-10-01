package com.prototype001.app.ui.setup

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prototype001.app.data.local.dao.BookKnowledgeDao
import com.prototype001.app.data.local.entity.ChapterEntity
import com.prototype001.app.domain.knowledge.BookKnowledgeValidator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class ChapterUiState {
    object Loading : ChapterUiState()
    data class Success(val chapters: List<ChapterEntity>) : ChapterUiState()
    data class Error(val message: String) : ChapterUiState()
}

@HiltViewModel
class ChapterViewModel @Inject constructor(
    private val dao: BookKnowledgeDao,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val sourceId: String = savedStateHandle["sourceId"] ?: "BI-G1-AKUBISA-REV"

    private val _uiState = MutableStateFlow<ChapterUiState>(ChapterUiState.Loading)
    val uiState: StateFlow<ChapterUiState> = _uiState.asStateFlow()

    init {
        loadChapters()
    }

    private fun loadChapters() {
        viewModelScope.launch {
            try {
                val chapters = dao.getChaptersBySourceId(sourceId)
                _uiState.value = ChapterUiState.Success(chapters)
            } catch (e: Exception) {
                _uiState.value = ChapterUiState.Error(e.message ?: "Database error")
            }
        }
    }

    fun validateAndStartQuiz(chapter: ChapterEntity, onReadyToNavigate: (String) -> Unit) {
        viewModelScope.launch {
            try {
                val sections = dao.getSectionsForChapter(chapter.chapterId)
                val objectives = dao.getObjectivesForChapter(chapter.chapterId)

                val validator = BookKnowledgeValidator()
                val report = validator.validateChapterKnowledge(chapter, sections, objectives)

                Log.d("Validator", "--- VALIDATION REPORT: ${chapter.chapterId} ---")
                Log.d("Validator", "Valid Items: ${report.validItems}")
                if (report.errors.isEmpty() && report.warnings.isEmpty()) {
                    Log.d("Validator", "Status: PERFECT MATCH ✅")
                } else {
                    report.warnings.forEach { Log.w("Validator", "⚠️ Warning: $it") }
                    report.errors.forEach { Log.e("Validator", "❌ Error: $it") }
                }
                Log.d("Validator", "-------------------------------------")

                // Fetch the dynamic assessment ID for this specific chapter
                val dynamicId = dao.getAssessmentIdForChapter(chapter.chapterId) ?: "BP-1"
                Log.d("QuizRouting", "Launching quiz with Assessment ID: $dynamicId")

                onReadyToNavigate(dynamicId)

            } catch (e: Exception) {
                Log.e("Validator", "Crash during validation: ${e.message}")
                onReadyToNavigate("BP-1")
            }
        }
    }
}