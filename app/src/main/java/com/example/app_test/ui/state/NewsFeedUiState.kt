package com.example.app_test.ui.state

import com.example.app_test.data.model.FeedListItem

sealed class NewsFeedUiState {
    object Loading : NewsFeedUiState()
    object Empty : NewsFeedUiState()
    data class Success(val news: List<FeedListItem>) : NewsFeedUiState()
    data class Error(
        val message: String,
        val isNetworkError: Boolean = false,
        val cachedNews: List<FeedListItem> = emptyList()
    ) : NewsFeedUiState()
}
