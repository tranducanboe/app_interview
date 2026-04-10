package com.example.app_test.data.repository

import com.example.app_test.data.api.RetrofitClient
import com.example.app_test.data.local.NewsDao
import com.example.app_test.data.model.DetailResponse
import com.example.app_test.data.model.FeedListItem
import com.example.app_test.data.model.NewsEntity
import com.example.app_test.data.model.NewsItem
import com.example.app_test.data.model.toFeedItem
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class NewsRepository(private val newsDao: NewsDao) {

    private val apiService = RetrofitClient.newsApiService
    private val gson = Gson()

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
            val response = apiService.getNewsFeed()
            val entities = response.items.map { it.toEntity() }
            newsDao.deleteAll()
            newsDao.insertAll(entities)
            Result.success(response.items.mapNotNull { it.toFeedItem() })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getNewsFromCache(): List<FeedListItem> {
        val entities = newsDao.getAllNews().let { flow ->
            var result = emptyList<NewsEntity>()
            flow.collect { result = it }
            result
        }
        return entities.mapNotNull { it.toFeedItem() }
    }

    suspend fun getDetail(documentId: String): Result<DetailResponse> {
        return try {
            val response = apiService.getDetail()
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun NewsItem.toEntity(): NewsEntity {
        return NewsEntity(
            documentId = documentId,
            title = title,
            description = description,
            contentType = contentType,
            publishedDate = publishedDate,
            publisherId = publisher.id,
            publisherName = publisher.name,
            publisherIcon = publisher.icon,
            originUrl = originUrl,
            avatarHref = avatar?.href,
            avatarColor = avatar?.mainColor,
            avatarWidth = avatar?.width,
            avatarHeight = avatar?.height,
            imagesJson = images?.let { gson.toJson(it) },
            contentJson = content?.let { gson.toJson(it) }
        )
    }

    private fun NewsEntity.toFeedItem(): FeedListItem? {
        return try {
            when {
                contentJson != null && contentType == "video" -> {
                    FeedListItem.VideoItem(toNewsItem())
                }
                !imagesJson.isNullOrEmpty() && (imagesJson?.contains("[") == true) -> {
                    val images = gson.fromJson(imagesJson, Array<com.example.app_test.data.model.ImageInfo>::class.java)
                    if (images.size >= 3 || contentType == "gallery") {
                        FeedListItem.GalleryItem(toNewsItem())
                    } else {
                        FeedListItem.ArticleItem(toNewsItem())
                    }
                }
                contentType == "overview" || (avatarHref == null && imagesJson.isNullOrEmpty()) -> {
                    FeedListItem.OverviewItem(toNewsItem())
                }
                else -> {
                    FeedListItem.ArticleItem(toNewsItem())
                }
            }
        } catch (e: Exception) {
            null
        }
    }

    private fun NewsEntity.toNewsItem(): NewsItem {
        return NewsItem(
            documentId = documentId,
            title = title,
            description = description,
            contentType = contentType,
            publishedDate = publishedDate,
            publisher = com.example.app_test.data.model.Publisher(
                id = publisherId,
                name = publisherName,
                icon = publisherIcon
            ),
            originUrl = originUrl,
            avatar = if (avatarHref != null) com.example.app_test.data.model.ImageInfo(
                avatarHref, avatarColor, avatarWidth, avatarHeight
            ) else null,
            images = imagesJson?.let {
                gson.fromJson(it, Array<com.example.app_test.data.model.ImageInfo>::class.java).toList()
            },
            content = contentJson?.let {
                gson.fromJson(it, com.example.app_test.data.model.VideoContent::class.java)
            }
        )
    }
}
