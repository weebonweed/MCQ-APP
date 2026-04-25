package com.example.mcq_app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mcq_app.data.QuizRepositoryImpl
import com.example.mcq_app.domain.GetQuestionsUseCase
import com.example.mcq_app.ui.QuizScreen
import com.example.mcq_app.ui.QuizViewModel
import com.example.mcq_app.ui.theme.MCQAPPTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MCQAPPTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    val quizViewModel: QuizViewModel = viewModel(
                        factory = object : ViewModelProvider.Factory {
                            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                val repository = QuizRepositoryImpl()
                                val useCase = GetQuestionsUseCase(repository)
                                @Suppress("UNCHECKED_CAST")
                                return QuizViewModel(useCase) as T
                            }
                        }
                    )

                    QuizScreen(
                        viewModel = quizViewModel,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}