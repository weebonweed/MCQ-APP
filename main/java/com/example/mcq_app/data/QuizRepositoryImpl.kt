package com.example.mcq_app.data
/**
 * In-memory mock implementation of [QuizRepository].
 *
 * In production this would be replaced by a Room / Retrofit / Firebase source.
 * The suspend modifier keeps the contract consistent for async sources.
 */
class QuizRepositoryImpl : QuizRepository {

    override suspend fun getQuestions(): List<Question> = listOf(
        Question(
            id = 1,
            text = "Choose the grammatically correct sentence.",
            options = listOf(
                "She don't know the answer.",
                "She doesn't know the answer.",
                "She not knowing the answer.",
                "She not know the answer.",
            ),
            correctAnswer = "She doesn't know the answer.",
        ),
        Question(
            id = 2,
            text = "Select the sentence written in the correct past perfect tense.",
            options = listOf(
                "They have finished dinner before he arrived.",
                "They had finished dinner before he arrived.",
                "They finished dinner before he had arrived.",
                "They did finish dinner before he arrived.",
            ),
            correctAnswer = "They had finished dinner before he arrived.",
        ),
        Question(
            id = 3,
            text = "Fill in the blank: \"Neither the manager nor the employees _____ aware of the change.\"",
            options = listOf(
                "was",
                "were",
                "is",
                "are being",
            ),
            correctAnswer = "were",
        ),
        Question(
            id = 4,
            text = "Identify the sentence that uses the subjunctive mood correctly.",
            options = listOf(
                "I wish I was taller.",
                "I wish I were taller.",
                "I wish I am taller.",
                "I wish I will be taller.",
            ),
            correctAnswer = "I wish I were taller.",
        ),
        Question(
            id = 5,
            text = "Which sentence correctly uses a relative clause?",
            options = listOf(
                "The book, who I borrowed, was fascinating.",
                "The book, whom I borrowed, was fascinating.",
                "The book, which I borrowed, was fascinating.",
                "The book, that which I borrowed, was fascinating.",
            ),
            correctAnswer = "The book, which I borrowed, was fascinating.",
        ),
    )
}
