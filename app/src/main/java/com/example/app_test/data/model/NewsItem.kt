package com.example.app_test.data.model

import com.google.gson.annotations.SerializedName

data class NewsFeedResponse(
    val items: List<NewsItem>
)

data class NewsItem(
    @SerializedName("document_id") val documentId: String,
    val title: String,
    val description: String?,
    @SerializedName("content_type") val contentType: String,
    @SerializedName("published_date") val publishedDate: String,
    val publisher: Publisher,
    @SerializedName("origin_url") val originUrl: String,
    val avatar: ImageInfo?,
    val images: List<ImageInfo>?,
    val content: VideoContent?
)

data class Publisher(
    val id: String,
    val name: String,
    val icon: String?
)

data class ImageInfo(
    val href: String,
    @SerializedName("main_color") val mainColor: String?,
    val width: Int?,
    val height: Int?
)

data class VideoContent(
    val href: String,
    @SerializedName("preview_image") val previewImage: ImageInfo?,
    val duration: Int?
)
