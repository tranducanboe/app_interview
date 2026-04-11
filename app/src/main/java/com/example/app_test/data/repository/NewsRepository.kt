package com.example.app_test.data.repository

import com.example.app_test.data.api.RetrofitClient
import com.example.app_test.data.local.NewsDao
import com.example.app_test.data.model.DetailResponse
import com.example.app_test.data.model.FeedListItem
import com.example.app_test.data.model.toEntity
import com.example.app_test.data.model.toFeedItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class NewsRepository(private val newsDao: NewsDao) {

    private val apiService = RetrofitClient.newsApiService

    private fun getCachedNewsFlow(): Flow<List<FeedListItem>> {
        return newsDao.getAllNews().map { entities ->
            entities.mapNotNull { it.toFeedItem() }
        }
    }

    fun getCachedNews(): Flow<List<FeedListItem>> = getCachedNewsFlow()

    suspend fun refreshNews(): Result<List<FeedListItem>> {
        return try {
            val response = apiService.getNewsFeed()
            val entities = response.items.map { it.toEntity() }
            newsDao.deleteAll()
            newsDao.insertAll(entities)
            Result.success(response.items.mapNotNull { it.toFeedItem() })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun searchNews(query: String): Result<List<FeedListItem>> {
        return try {
            val response = apiService.searchNews(query)
            Result.success(response.items.mapNotNull { it.toFeedItem() })
        } catch (e: Exception) {
            val allNews = newsDao.getAllNews().first()
            val filteredNews = allNews
                .mapNotNull { it.toFeedItem() }
                .filter { item ->
                    val newsItem = when (item) {
                        is FeedListItem.VideoItem -> item.newsItem
                        is FeedListItem.GalleryItem -> item.newsItem
                        is FeedListItem.ArticleItem -> item.newsItem
                        is FeedListItem.OverviewItem -> item.newsItem
                    }
                    newsItem.title.contains(query, ignoreCase = true) ||
                    newsItem.description?.contains(query, ignoreCase = true) == true
                }
            Result.success(filteredNews)
        }
    }

    suspend fun getNewsFromCache(): List<FeedListItem> {
        return newsDao.getAllNews().first().mapNotNull { it.toFeedItem() }
    }

    suspend fun getDetail(documentId: String): Result<DetailResponse> {
        return try {
            val response = apiService.getDetail()
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
