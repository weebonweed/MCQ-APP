package com.example.mcq_app.ui

import android.annotation.SuppressLint
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.mcq_app.data.Question


// ════════════════════════════════════════════════════════════════════════════
// Root Screen  — collects state, wires callbacks
// ════════════════════════════════════════════════════════════════════════════

/**
 * Entry-point Composable wired to the ViewModel.
 * Collects [QuizUiState] and delegates rendering to stateless children.
 *
 * Rule: this function's only job is `collectAsState` + routing to sub-composables.
 */
@Composable
fun QuizScreen(viewModel: QuizViewModel,
               modifier: Modifier = Modifier) {
    val state by viewModel.uiState.collectAsState()

    QuizScreenContent(
        state = state,
        onAnswerSelected = viewModel::onAnswerSelected,
        onNextQuestion = viewModel::onNextQuestion,
        onRestartQuiz = viewModel::onRestartQuiz,
        onDismissDialog = viewModel::onDismissResultDialog,
    )
}

// ════════════════════════════════════════════════════════════════════════════
// Stateless Content  — renders from QuizUiState, no logic
// ════════════════════════════════════════════════════════════════════════════

/**
 * Stateless root of the quiz UI.
 * Routes to Loading / Error / Quiz / (overlay) Result Dialog based on state.
 */
@Composable
private fun QuizScreenContent(
    state: QuizUiState,
    onAnswerSelected: (String) -> Unit,
    onNextQuestion: () -> Unit,
    onRestartQuiz: () -> Unit,
    onDismissDialog: () -> Unit,
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            when {
                state.isLoading -> LoadingContent()
                state.error != null -> ErrorContent(message = state.error)
                else -> QuizContent(
                    state = state,
                    onAnswerSelected = onAnswerSelected,
                    onNextQuestion = onNextQuestion,
                )
            }

            if (state.showResultDialog) {
                ResultDialog(
                    score = state.score,
                    total = state.questions.size,
                    onRestart = onRestartQuiz,
                    onDismiss = onDismissDialog,
                )
            }
        }
    }
}

// ════════════════════════════════════════════════════════════════════════════
// Loading
// ════════════════════════════════════════════════════════════════════════════

@Composable
private fun LoadingContent() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
    }
}

// ════════════════════════════════════════════════════════════════════════════
// Error
// ════════════════════════════════════════════════════════════════════════════

@Composable
private fun ErrorContent(message: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center,
        )
    }
}

// ════════════════════════════════════════════════════════════════════════════
// Main Quiz Layout
// ════════════════════════════════════════════════════════════════════════════

/**
 * Renders the progress bar, question card, answer options and Next button.
 * Uses [AnimatedContent] keyed on [QuizUiState.currentQuestionIndex] so the
 * entire question area cross-fades when the index changes —
 * NOT on the Question object to avoid instability.
 */
@Composable
private fun QuizContent(
    state: QuizUiState,
    onAnswerSelected: (String) -> Unit,
    onNextQuestion: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        // ── Header ─────────────────────────────────────────────────────────
        QuizHeader(
            currentIndex = state.currentQuestionIndex,
            total = state.questions.size,
            progress = state.progress,
        )

        Spacer(modifier = Modifier.height(28.dp))

        AnimatedContent(
            targetState = state.currentQuestionIndex,
            transitionSpec = {
                (fadeIn(animationSpec = tween(300)) +
                        slideInVertically(
                            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                            initialOffsetY = { it / 6 },
                        )).togetherWith(fadeOut(animationSpec = tween(200)))
            },
            label = "QuestionTransition",
            modifier = Modifier.weight(1f),
        ) { targetIndex ->
            val question = state.questions.getOrNull(targetIndex)
            if (question != null) {
                QuestionAndOptions(
                    question = question,
                    selectedAnswer = if (targetIndex == state.currentQuestionIndex) state.selectedAnswer else null,
                    onAnswerSelected = onAnswerSelected,
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // ── Next / Finish button ────────────────────────────────────────────
        AnimatedVisibility(
            visible = state.selectedAnswer != null,
            enter = fadeIn(tween(250)) + slideInVertically(
                animationSpec = tween(300),
                initialOffsetY = { it / 2 },
            ),
        ) {
            NextButton(
                isLastQuestion = state.isLastQuestion,
                onClick = onNextQuestion,
            )
        }
    }
}

// ════════════════════════════════════════════════════════════════════════════
// Header (progress)
// ════════════════════════════════════════════════════════════════════════════

@Composable
private fun QuizHeader(
    currentIndex: Int,
    total: Int,
    progress: Float,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Question ${currentIndex + 1} of $total",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Medium,
            )
            Text(
                text = "${(progress * 100).toInt()}%",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
            )
        }
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50)),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            strokeCap = StrokeCap.Round,
        )
    }
}

// ════════════════════════════════════════════════════════════════════════════
// Question card + options list
// ════════════════════════════════════════════════════════════════════════════

@Composable
private fun QuestionAndOptions(
    question: Question,
    selectedAnswer: String?,
    onAnswerSelected: (String) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // ── Question card ──────────────────────────────────────────────────
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        ) {
            Text(
                text = question.text,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(20.dp),
                lineHeight = MaterialTheme.typography.titleMedium.lineHeight,
            )
        }

        // ── Options ────────────────────────────────────────────────────────
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 4.dp),
        ) {
            itemsIndexed(
                items = question.options,
                key = { _, option -> option },          // stable string key
            ) { _, option ->
                AnswerOptionItem(
                    text = option,
                    isSelected = option == selectedAnswer,
                    onClick = { onAnswerSelected(option) },
                )
            }
        }
    }
}

// ════════════════════════════════════════════════════════════════════════════
// Single answer option
// ════════════════════════════════════════════════════════════════════════════

/**
 * Behaves like a radio button row.
 * Uses [animateColorAsState] for smooth selection color transition.
 * No business logic — isSelected is passed down from state.
 */
@Composable
private fun AnswerOptionItem(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (isSelected)
            MaterialTheme.colorScheme.secondaryContainer
        else
            MaterialTheme.colorScheme.surface,
        animationSpec = tween(durationMillis = 220),
        label = "OptionBg",
    )
    val borderColor by animateColorAsState(
        targetValue = if (isSelected)
            MaterialTheme.colorScheme.secondary
        else
            MaterialTheme.colorScheme.outlineVariant,
        animationSpec = tween(durationMillis = 220),
        label = "OptionBorder",
    )
    val textColor by animateColorAsState(
        targetValue = if (isSelected)
            MaterialTheme.colorScheme.onSecondaryContainer
        else
            MaterialTheme.colorScheme.onSurface,
        animationSpec = tween(durationMillis = 220),
        label = "OptionText",
    )

    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = backgroundColor,
        border = BorderStroke(width = if (isSelected) 2.dp else 1.dp, color = borderColor),
        tonalElevation = if (isSelected) 4.dp else 1.dp,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            color = textColor,
            fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
        )
    }
}

// ════════════════════════════════════════════════════════════════════════════
// Next / Finish button
// ════════════════════════════════════════════════════════════════════════════

@Composable
private fun NextButton(
    isLastQuestion: Boolean,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
    ) {
        Text(
            text = if (isLastQuestion) "Finish Quiz" else "Next Question",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

// ════════════════════════════════════════════════════════════════════════════
// Result Dialog
// ════════════════════════════════════════════════════════════════════════════

@Composable
private fun ResultDialog(
    score: Int,
    total: Int,
    onRestart: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                text = "Quiz Complete! 🎉",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "Your Score",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "$score / $total",
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = scoreMessage(score = score, total = total),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onRestart,
                shape = RoundedCornerShape(12.dp),
            ) {
                Text("Try Again")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        },
    )
}

/**
 * Pure function — no state, no side-effects.
 * Placed here (not in ViewModel) because it drives display copy only,
 * with no bearing on business logic or score computation.
 */
private fun scoreMessage(score: Int, total: Int): String = when {
    score == total -> "Perfect score! Excellent work! 🌟"
    score >= total / 2 -> "Good job! Keep practicing."
    else -> "Keep studying — you'll get there!"
}
