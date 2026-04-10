package com.example.app_test.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.app_test.R
import com.example.app_test.data.model.FeedListItem
import com.example.app_test.data.repository.NewsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NewsFeedViewModel @Inject constructor(
    private val repository: NewsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<NewsFeedUiState>(NewsFeedUiState.Loading)
    val uiState: StateFlow<NewsFeedUiState> = _uiState.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private var allNews: List<FeedListItem> = emptyList()

    init {
        loadCachedNews()
        refreshNews()
    }

    private fun loadCachedNews() {
        viewModelScope.launch {
            repository.getCachedNews().collect { news ->
                allNews = news
                filterNews(_searchQuery.value)
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
        filterNews(query)
    }

    private fun filterNews(query: String) {
        val filtered = if (query.isBlank()) {
            allNews
        } else {
            allNews.filter { item ->
                val newsItem = when (item) {
                    is FeedListItem.VideoItem -> item.newsItem
                    is FeedListItem.GalleryItem -> item.newsItem
                    is FeedListItem.ArticleItem -> item.newsItem
                    is FeedListItem.OverviewItem -> item.newsItem
                }
                newsItem.title.contains(query, ignoreCase = true) ||
                (newsItem.description?.contains(query, ignoreCase = true) == true)
            }
        }

        _uiState.value = if (filtered.isEmpty()) {
            NewsFeedUiState.Empty
        } else {
            NewsFeedUiState.Success(filtered)
        }
    }

    fun refreshNews() {
        viewModelScope.launch {
            _isRefreshing.value = true
            val result = repository.refreshNews()
            result.onSuccess { news ->
                allNews = news
                filterNews(_searchQuery.value)
            }.onFailure { error ->
                val currentState = _uiState.value
                if (currentState !is NewsFeedUiState.Success && allNews.isEmpty()) {
                    _uiState.value = NewsFeedUiState.Error(error.message ?: "Unknown error")
                }
            }
            _isRefreshing.value = false
        }
    }
}

sealed class NewsFeedUiState {
    object Loading : NewsFeedUiState()
    object Empty : NewsFeedUiState()
    data class Success(val news: List<FeedListItem>) : NewsFeedUiState()
    data class Error(val message: String) : NewsFeedUiState()
}
