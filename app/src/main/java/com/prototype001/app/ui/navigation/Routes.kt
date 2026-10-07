package com.prototype001.app.ui.navigation

object Routes {
    const val HOME = "home"
    const val BOOK_SELECTION = "book_selection"
    const val BOOK = "book"
    const val CHAPTER = "chapter/{sourceId}"
    const val QUIZ_INTRO = "quiz_intro/{blueprintId}"
    const val QUIZ_ACTIVE = "quiz_active/{blueprintId}"
    const val RESULT = "result/{attemptId}"
    const val LEARNING_PROFILE = "learning_profile/{attemptId}"
    const val PROFILE = "profile/{attemptId}"

    fun createProfileRoute(attemptId: String) = "profile/$attemptId"
    fun createChapterRoute(sourceId: String) = "chapter/$sourceId"
    fun createQuizIntroRoute(blueprintId: String) = "quiz_intro/$blueprintId"
    fun createQuizActiveRoute(blueprintId: String) = "quiz_active/$blueprintId"
    fun createResultRoute(attemptId: String) = "result/$attemptId"
    fun createLearningProfileRoute(attemptId: String) = "learning_profile/$attemptId"
}