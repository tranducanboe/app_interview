package com.example.app_test.ui.main

import com.example.app_test.ui.state.NewsFeedUiState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.app_test.data.model.FeedListItem
import com.example.app_test.data.repository.NewsRepository
import com.example.app_test.ui.common.SharedSearchManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NewsFeedViewModel @Inject constructor(
    private val repository: NewsRepository,
    private val sharedSearchManager: SharedSearchManager
) : ViewModel() {

    private val _uiState = MutableStateFlow<NewsFeedUiState>(NewsFeedUiState.Loading)
    val uiState: StateFlow<NewsFeedUiState> = _uiState.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private var allNews: List<FeedListItem> = emptyList()

    init {
        loadCachedNews()
        refreshNews()
        observeSearchQuery()
    }

    private fun loadCachedNews() {
        viewModelScope.launch {
            repository.getCachedNews().collect { news ->
                allNews = news
                filterNews(sharedSearchManager.searchQuery.value)
            }
        }
    }

    private fun observeSearchQuery() {
        viewModelScope.launch {
            sharedSearchManager.searchQuery.collect { query ->
                filterNews(query)
            }
        }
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
                newsItem.title.contains(query, ignoreCase = true)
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
                filterNews(sharedSearchManager.searchQuery.value)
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