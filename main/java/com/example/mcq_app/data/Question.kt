package com.example.mcq_app.data
/**
 * Immutable domain model representing a single quiz question.
 *
 * @param id          Unique identifier — used as stable key in LazyColumn.
 * @param text        The question body shown to the user.
 * @param options     Ordered list of answer choices.
 * @param correctAnswer Must exactly match one entry in [options].
 */
data class Question(
    val id: Int,
    val text: String,
    val options: List<String>,
    val correctAnswer: String,
)
