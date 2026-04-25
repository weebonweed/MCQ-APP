package com.example.mcq_app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mcq_app.domain.GetQuestionsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.example.mcq_app.data.Question

/**
 * Owns all quiz business logic and exposes a single [StateFlow] of [QuizUiState].
 *
 * Rules enforced here so the UI never needs to:
 *  - Derive currentQuestion from the list
 *  - Compute progress fraction
 *  - Decide isLastQuestion
 *  - Track score
 *
 * @param getQuestionsUseCase Domain use case injected by DI (Hilt / manual).
 */
class QuizViewModel(
    private val getQuestionsUseCase: GetQuestionsUseCase,
) : ViewModel() {

    // ── Internal mutable state ────────────────────────────────────────────────

    private val _uiState = MutableStateFlow(QuizUiState(isLoading = true))

    // ── Public immutable state ────────────────────────────────────────────────

    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()

    // ── Init ──────────────────────────────────────────────────────────────────

    init {
        loadQuestions()
    }

    // ── Public events (called by UI) ──────────────────────────────────────────

    /** User tapped an answer option. */
    fun onAnswerSelected(answer: String) {
        _uiState.update { it.copy(selectedAnswer = answer) }
    }

    /**
     * User tapped "Next" or "Finish".
     * Guards against double-tap with a null-check on selectedAnswer.
     */
    fun onNextQuestion() {
        _uiState.update { state ->
            val selected = state.selectedAnswer ?: return@update state

            val isCorrect = selected == state.currentQuestion?.correctAnswer
            val newScore = if (isCorrect) state.score + 1 else state.score

            if (state.isLastQuestion) {
                state.copy(
                    score = newScore,
                    isQuizFinished = true,
                    showResultDialog = true,
                )
            } else {
                buildProgressState(
                    questions = state.questions,
                    index = state.currentQuestionIndex + 1,
                    score = newScore,
                )
            }
        }
    }

    /** User chose to restart from the result dialog. */
    fun onRestartQuiz() {
        // Fully restart the quiz by reloading the questions.
        // This ensures the state is completely reset and any potential question shuffling takes effect.
        _uiState.update { it.copy(isLoading = true, showResultDialog = false, error = null) }
        loadQuestions()
    }

    /** User dismissed the dialog without restarting. */
    fun onDismissResultDialog() {
        _uiState.update { it.copy(showResultDialog = false) }
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    private fun loadQuestions() {
        viewModelScope.launch {
            try {
                val questions = getQuestionsUseCase()
                _uiState.value = buildProgressState(
                    questions = questions,
                    index = 0,
                    score = 0,
                )
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Failed to load questions.",
                    )
                }
            }
        }
    }

    /**
     * Derives ALL fields that the UI would otherwise have to compute itself.
     * Called every time the active question changes.
     */
    private fun buildProgressState(
        questions: List<Question>,
        index: Int,
        score: Int,
    ): QuizUiState = QuizUiState(
        questions = questions,
        currentQuestionIndex = index,
        currentQuestion = questions.getOrNull(index),
        selectedAnswer = null,
        score = score,
        progress = if (questions.isEmpty()) 0f else (index + 1).toFloat() / questions.size.toFloat(),
        isLastQuestion = index == questions.lastIndex,
        isQuizFinished = false,
        showResultDialog = false,
        isLoading = false,
        error = null,
    )
}
