package com.prototype001.app.domain.repository

import com.prototype001.app.domain.model.AnswerData
import com.prototype001.app.domain.model.LearningResult
import com.prototype001.app.domain.model.Question

interface PrototypeRepository {
    suspend fun seedInitialData()
    suspend fun getQuestionsForBlueprint(blueprintId: String): List<Question>
    suspend fun saveQuizAttemptAndResult(
        blueprintId: String,
        attemptId: String,
        answers: Map<String, AnswerData>,
        result: LearningResult
    )
}