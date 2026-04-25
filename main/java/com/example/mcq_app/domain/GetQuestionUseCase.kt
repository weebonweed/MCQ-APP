package com.example.mcq_app.domain

import com.example.mcq_app.data.Question
import com.example.mcq_app.data.QuizRepository

/**
 * Single-responsibility use case that retrieves the question list.
 *
 * Keeps the ViewModel free from knowing *how* data is fetched and
 * allows independent testing of the retrieval logic.
 *
 * @param repository The data source injected via constructor (DI-friendly).
 */
class GetQuestionsUseCase(private val repository: QuizRepository) {

    /**
     * Fetches and returns the ordered list of quiz questions.
     * Throws on network / DB errors — callers should handle via try/catch.
     */
    suspend operator fun invoke(): List<Question> = repository.getQuestions()
}
