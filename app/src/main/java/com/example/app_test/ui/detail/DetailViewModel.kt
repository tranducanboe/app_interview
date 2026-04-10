package com.example.app_test.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.app_test.R
import com.example.app_test.data.model.DetailResponse
import com.example.app_test.data.repository.NewsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DetailViewModel @Inject constructor(
    private val repository: NewsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<DetailUiState>(DetailUiState.Loading)
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    fun loadDetail(documentId: String) {
        viewModelScope.launch {
            _uiState.value = DetailUiState.Loading
            val result = repository.getDetail(documentId)
            result.onSuccess { detail ->
                _uiState.value = DetailUiState.Success(detail)
            }.onFailure { error ->
                _uiState.value = DetailUiState.Error(error.message ?: "Failed to load detail")
            }
        }
    }
}

sealed class DetailUiState {
    object Loading : DetailUiState()
    data class Success(val detail: DetailResponse) : DetailUiState()
    data class Error(val message: String) : DetailUiState()
}
