package com.example.mcq_app.data

/**
 * Contract for fetching quiz questions.
 * Abstraction layer — UI / ViewModel never depend on a concrete data source.
 */
interface QuizRepository {
    suspend fun getQuestions(): List<Question>
}
