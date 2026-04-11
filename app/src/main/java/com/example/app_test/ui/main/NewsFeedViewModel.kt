package com.example.app_test.ui.main

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.app_test.data.model.FeedListItem
import com.example.app_test.data.repository.NewsRepository
import com.example.app_test.ui.common.SharedSearchManager
import com.example.app_test.ui.state.NewsFeedUiState
import com.example.app_test.util.NetworkObserver
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class NewsFeedViewModel @Inject constructor(
    private val repository: NewsRepository,
    private val sharedSearchManager: SharedSearchManager,
    application: Application
) : ViewModel() {

    private val networkObserver = NetworkObserver(application)

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _hasError = MutableStateFlow<String?>(null)
    val hasError: StateFlow<String?> = _hasError.asStateFlow()

    private val _isNetworkError = MutableStateFlow(false)
    val isNetworkError: StateFlow<Boolean> = _isNetworkError.asStateFlow()

    private val cachedNews: StateFlow<List<FeedListItem>> = repository.getCachedNews()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val uiState: StateFlow<NewsFeedUiState> = combine(
        cachedNews,
        sharedSearchManager.searchQuery,
        _hasError,
        _isNetworkError
    ) { news, query, errorMsg, isNetError ->
        val filtered = if (query.isBlank()) news else filterNews(news, query)
        val isSearching = query.isNotBlank()

        when {
            filtered.isNotEmpty() -> NewsFeedUiState.Success(filtered)
            isSearching && filtered.isEmpty() -> NewsFeedUiState.Empty
            errorMsg != null && isNetError && news.isNotEmpty() ->
                NewsFeedUiState.Error(errorMsg, isNetworkError = true, cachedNews = filtered)
            errorMsg != null && isNetError ->
                NewsFeedUiState.Error(errorMsg, isNetworkError = true)
            errorMsg != null -> NewsFeedUiState.Error(errorMsg)
            else -> NewsFeedUiState.Loading
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = NewsFeedUiState.Loading
    )

    init {
        observeNetworkAndRetry()
        refreshNews()
    }

    private fun observeNetworkAndRetry() {
        viewModelScope.launch {
            networkObserver.isConnected
                .distinctUntilChanged()
                .collect { isConnected ->
                    if (isConnected && _hasError.value != null) {
                        refreshNews()
                    }
                }
        }
    }

    private fun filterNews(news: List<FeedListItem>, query: String): List<FeedListItem> {
        return if (query.isBlank()) {
            news
        } else {
            news.filter { item ->
                val newsItem = when (item) {
                    is FeedListItem.VideoItem -> item.newsItem
                    is FeedListItem.GalleryItem -> item.newsItem
                    is FeedListItem.ArticleItem -> item.newsItem
                    is FeedListItem.OverviewItem -> item.newsItem
                }
                newsItem.title.contains(query, ignoreCase = true) ||
                newsItem.description?.contains(query, ignoreCase = true) == true
            }
        }
    }

    fun refreshNews() {
        viewModelScope.launch {
            _isRefreshing.value = true
            _hasError.value = null
            _isNetworkError.value = false

            val result = repository.refreshNews()
            result.onFailure { error ->
                val isNetError = !networkObserver.isCurrentlyConnected()
                _hasError.value = error.message ?: "Unknown error"
                _isNetworkError.value = isNetError
            }
            _isRefreshing.value = false
        }
    }
}
