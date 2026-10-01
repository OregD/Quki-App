package com.prototype001.app.domain.policy

/**
 * Note: masteryThreshold of 70 is a prototype configuration for routing logic.
 * It is NOT an official national educational standard for Kurikulum Merdeka.
 */
data class AssessmentPolicy(
    val masteryThreshold: Int = 70,
    val maxQuestionsPerQuiz: Int = 20,
    val correctPoints: Float = 1.0f,
    val incorrectPoints: Float = 0.0f
)