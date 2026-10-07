package com.prototype001.app.ui.quiz

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prototype001.app.data.local.entity.BookSourceEntity
import com.prototype001.app.data.local.entity.ChapterEntity
import com.prototype001.app.data.repository.OfflinePrototypeRepository
import com.prototype001.app.domain.engine.QuizPresentationRandomizer
import com.prototype001.app.domain.engine.ScoringEngine
import com.prototype001.app.domain.enums.QuizMode
import com.prototype001.app.domain.model.AnswerData
import com.prototype001.app.domain.model.Question
import com.prototype001.app.domain.model.SourceEvidence
import com.prototype001.app.domain.model.SourceEvidenceDetails
import com.prototype001.app.domain.usecase.GamificationUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

sealed interface QuizUiState {
    object Loading : QuizUiState
    data class Active(
        val currentIndex: Int,
        val totalCount: Int,
        val question: Question,
        val currentInput: AnswerData?,
        val canContinue: Boolean
    ) : QuizUiState

    data class Finished(
        val attemptId: String,
        val autoScore: Int,
        val autoCorrect: Int,
        val autoTotal: Int,
        val manualCount: Int
    ) : QuizUiState

    data class Error(val message: String) : QuizUiState
}

@HiltViewModel
class QuizViewModel @Inject constructor(
    private val repository: OfflinePrototypeRepository,
    private val scoringEngine: ScoringEngine,
    private val gamificationUseCase: GamificationUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val blueprintId: String = checkNotNull(savedStateHandle["blueprintId"])

    private val _uiState = MutableStateFlow<QuizUiState>(QuizUiState.Loading)
    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()

    private val _sourceDetails = MutableStateFlow<SourceEvidenceDetails?>(null)
    val sourceDetails: StateFlow<SourceEvidenceDetails?> = _sourceDetails.asStateFlow()

    private var currentAttemptId: String = UUID.randomUUID().toString()
    private var questions: List<Question> = emptyList()
    private val answers = mutableMapOf<String, AnswerData>()

    private val bookSourceCache = mutableMapOf<String, BookSourceEntity>()
    private val chapterCache = mutableMapOf<String, ChapterEntity>()

    init {
        loadQuestions()
    }

    private fun loadQuestions() {
        viewModelScope.launch {
            try {
                val canonicalQuestions = repository.getQuestionsForBlueprint(blueprintId)
                if (canonicalQuestions.isEmpty()) {
                    _uiState.value = QuizUiState.Error("Tidak ada soal yang tersedia.")
                } else {
                    // Randomize question presentation order and option order deterministically for currentAttemptId
                    questions = QuizPresentationRandomizer.randomize(canonicalQuestions, currentAttemptId.hashCode())
                    showQuestion(0)
                }
            } catch (e: Exception) {
                _uiState.value = QuizUiState.Error("Terjadi kesalahan: ${e.message}")
            }
        }
    }

    fun onAnswerSelected(answer: AnswerData) {
        _uiState.update { currentState ->
            if (currentState is QuizUiState.Active) {
                currentState.copy(currentInput = answer, canContinue = true)
            } else {
                currentState
            }
        }
    }

    fun onSourceIconClicked(evidence: SourceEvidence?) {
        if (evidence == null) {
            println("QuizViewModel: Missing source evidence for question")
            return
        }
        viewModelScope.launch {
            try {
                val details = resolveSourceEvidenceDetails(evidence)
                if (details == null) {
                    println("QuizViewModel: Could not resolve source details for $evidence")
                } else {
                    _sourceDetails.value = details
                }
            } catch (e: Exception) {
                println("QuizViewModel: Error resolving source details: ${e.message}")
            }
        }
    }

    fun dismissSourceDialog() {
        _sourceDetails.value = null
    }

    private suspend fun resolveSourceEvidenceDetails(evidence: SourceEvidence): SourceEvidenceDetails? {
        val bookSource = bookSourceCache.getOrPut(evidence.sourceId) {
            repository.getBookSource(evidence.sourceId) ?: return null
        }

        val chapter = chapterCache.getOrPut(evidence.chapterId) {
            repository.getChapterById(evidence.chapterId) ?: return null
        }

        val chapterTitleText = chapter.userFacingTitle.ifEmpty { chapter.internalTitle }

        return SourceEvidenceDetails(
            bookTitle = bookSource.title,
            edition = bookSource.edition,
            chapterNumber = chapter.chapterNumber,
            chapterTitle = chapterTitleText,
            pageRange = evidence.pageRange,
            activityReference = evidence.activityReference
        )
    }

    fun retryQuiz() {
        answers.clear()
        _sourceDetails.value = null
        currentAttemptId = UUID.randomUUID().toString() // New attemptId -> new randomized seed
        _uiState.value = QuizUiState.Loading
        loadQuestions()
    }

    fun onNextClicked() {
        val currentState = _uiState.value as? QuizUiState.Active ?: return
        val input = currentState.currentInput ?: return

        answers[currentState.question.id] = input

        val nextIndex = currentState.currentIndex + 1
        if (nextIndex < questions.size) {
            showQuestion(nextIndex)
        } else {
            finishQuiz()
        }
    }

    private fun showQuestion(index: Int) {
        _sourceDetails.value = null
        _uiState.value = QuizUiState.Active(
            currentIndex = index,
            totalCount = questions.size,
            question = questions[index],
            currentInput = answers[questions[index].id],
            canContinue = answers.containsKey(questions[index].id)
        )
    }

    private fun finishQuiz() {
        viewModelScope.launch {
            _uiState.value = QuizUiState.Loading
            _sourceDetails.value = null

            val scores = scoringEngine.evaluateAnswers(questions, answers)
            val result = scoringEngine.calculateLearningResult(currentAttemptId, scores)

            repository.saveQuizAttemptAndResult(blueprintId, currentAttemptId, answers, result)

            val manualQuestions =
                questions.count { it is Question.TraceLetter || it is Question.OralResponse }
            val autoQuestions = questions.size - manualQuestions

            val correctAnswers = (result.overallScorePercentage * autoQuestions) / 100

            // Invoke GamificationUseCase for Quki Phase 1 Gamification, Session & Attempt Persistence
            gamificationUseCase.processQuizCompletion(
                userId = "user_default_child",
                blueprintId = blueprintId,
                mode = QuizMode.BOOK,
                bookId = questions.firstOrNull()?.sourceEvidence?.sourceId,
                chapterId = questions.firstOrNull()?.sourceEvidence?.chapterId,
                totalQuestions = questions.size,
                correctCount = correctAnswers,
                answers = answers,
                questions = questions
            )

            _uiState.value = QuizUiState.Finished(
                attemptId = currentAttemptId,
                autoScore = result.overallScorePercentage,
                autoCorrect = correctAnswers,
                autoTotal = autoQuestions,
                manualCount = manualQuestions
            )
        }
    }
}