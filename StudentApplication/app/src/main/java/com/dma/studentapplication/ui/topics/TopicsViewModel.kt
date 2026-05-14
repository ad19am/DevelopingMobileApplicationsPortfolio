package com.dma.studentapplication.ui.topics

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.dma.studentapplication.data.QuestionRepository
import com.dma.studentapplication.data.TopicSummary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class TopicsUiState(
    val topics: List<TopicSummary> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

class TopicsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = QuestionRepository(application)

    private val _uiState = MutableStateFlow(TopicsUiState())
    val uiState: StateFlow<TopicsUiState> = _uiState.asStateFlow()

    init {
        loadTopics()
    }

    private fun loadTopics() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val topics = repository.loadTopics()
                _uiState.value = TopicsUiState(topics = topics, isLoading = false)
            } catch (e: Exception) {
                _uiState.value = TopicsUiState(
                    isLoading = false,
                    errorMessage = "Could not load topics: ${e.message}"
                )
            }
        }
    }
}