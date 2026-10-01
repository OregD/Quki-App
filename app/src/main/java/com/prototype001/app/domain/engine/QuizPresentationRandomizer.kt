package com.prototype001.app.domain.engine

import com.prototype001.app.domain.model.Question
import kotlin.random.Random

object QuizPresentationRandomizer {

    /**
     * Randomizes presentation order of questions and MCQ options for a quiz attempt using a seed.
     * Given the same seed (e.g., attemptId.hashCode()), this function is 100% deterministic and idempotent,
     * ensuring that an active attempt retains its exact presentation order across recompositions,
     * screen rotations, and app process restarts.
     */
    fun randomize(questions: List<Question>, seed: Int): List<Question> {
        if (questions.isEmpty()) return emptyList()

        val random = Random(seed)

        // 1. Shuffle question presentation order
        val shuffledQuestions = questions.shuffled(random)

        // 2. Shuffle MCQ answer options per question
        return shuffledQuestions.map { question ->
            if (question is Question.MultipleChoice) {
                val shuffledOptions = question.options.shuffled(random)
                question.copy(options = shuffledOptions)
            } else {
                question
            }
        }
    }

    /**
     * Generates a student-facing label (A, B, C, D, E...) based on presentation position index.
     */
    fun getOptionLabel(index: Int): String {
        return if (index in 0..25) {
            ('A' + index).toString()
        } else {
            (index + 1).toString()
        }
    }
}