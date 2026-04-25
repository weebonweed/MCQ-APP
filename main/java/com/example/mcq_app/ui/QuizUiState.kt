package com.example.mcq_app.ui

import com.example.mcq_app.data.Question


/**
 * Complete, UI-ready snapshot of the quiz screen.
 *
 * The ViewModel derives EVERY field so the Composable never computes anything.
 * All fields are either raw display values or already-derived booleans/floats.
 */
data class QuizUiState(
    /** Full ordered list loaded once at start. */
    val questions: List<Question> = emptyList(),

    /** 0-based index of the question currently shown. */
    val currentQuestionIndex: Int = 0,

    /** Pre-resolved from questions[currentQuestionIndex]. Null only during loading. */
    val currentQuestion: Question? = null,

    /** The option the user tapped, or null if none yet. */
    val selectedAnswer: String? = null,

    /** Cumulative correct answers so far. */
    val score: Int = 0,

    /** Fraction in [0f, 1f] for the progress bar — ViewModel-computed. */
    val progress: Float = 0f,

    /** True when the user is on the last question. Drives button label. */
    val isLastQuestion: Boolean = false,

    /** True when the quiz is over and [showResultDialog] should be shown. */
    val isQuizFinished: Boolean = false,

    /** Controls AlertDialog visibility — decoupled from [isQuizFinished] for
     *  cases where the dialog is dismissed but results remain. */
    val showResultDialog: Boolean = false,

    /** True while the repository call is in flight. */
    val isLoading: Boolean = false,

    /** Non-null when an error occurred loading questions. */
    val error: String? = null,
)
