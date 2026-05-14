package com.dma.studentapplication.ui.quiz

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.dma.studentapplication.data.QuestionRepository
import com.dma.studentapplication.model.Question
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AnsweredQuestion(
    val question: Question,
    val selectedIndex: Int
) {
    val isCorrect: Boolean get() = selectedIndex == question.correctAnswerIndex
}

data class QuizUiState(
    val questions: List<Question> = emptyList(),
    val currentIndex: Int = 0,
    val answers: List<AnsweredQuestion> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val isFinished: Boolean = false
) {
    val currentQuestion: Question? get() = questions.getOrNull(currentIndex)
    val progressLabel: String get() =
        if (questions.isEmpty()) "" else "Question ${currentIndex + 1} of ${questions.size}"
}

class QuizViewModel(
    application: Application,
    private val savedStateHandle: SavedStateHandle
) : AndroidViewModel(application) {

    private val repository = QuestionRepository(application)
    private val topicFile: String = savedStateHandle["topicFile"] ?: ""

    private val _uiState = MutableStateFlow(QuizUiState())
    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()

    init {
        loadQuestions()
    }

    private fun loadQuestions() {
        viewModelScope.launch {
            try {
                val questions = repository.loadQuestionsForTopic(topicFile)
                val restoredIndex = savedStateHandle.get<Int>(KEY_INDEX) ?: 0
                _uiState.update {
                    it.copy(
                        questions = questions.take(QUIZ_LENGTH),
                        currentIndex = restoredIndex.coerceIn(0, questions.lastIndex),
                        isLoading = false,
                        errorMessage = null
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Could not load questions: ${e.message}"
                    )
                }
            }
        }
    }

    fun submitAnswer(selectedIndex: Int) {
        val current = _uiState.value
        val question = current.currentQuestion ?: return

        val updatedAnswers = current.answers + AnsweredQuestion(question, selectedIndex)
        val nextIndex = current.currentIndex + 1
        val finished = nextIndex >= current.questions.size

        savedStateHandle[KEY_INDEX] = nextIndex.coerceAtMost(current.questions.lastIndex)

        _uiState.update {
            it.copy(
                answers = updatedAnswers,
                currentIndex = if (finished) it.currentIndex else nextIndex,
                isFinished = finished
            )
        }
    }

    val score: Int get() = _uiState.value.answers.count { it.isCorrect }

    companion object {
        private const val KEY_INDEX = "currentIndex"

        const val QUIZ_LENGTH = 10
    }
}