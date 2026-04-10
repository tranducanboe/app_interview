package com.example.app_test.data.model

fun NewsItem.toFeedItem(): FeedListItem? {
    return try {
        when {
            content != null && contentType == "video" -> {
                FeedListItem.VideoItem(this)
            }
            !images.isNullOrEmpty() && images.size >= 3 -> {
                FeedListItem.GalleryItem(this)
            }
            avatar != null || !images.isNullOrEmpty() -> {
                FeedListItem.ArticleItem(this)
            }
            else -> {
                FeedListItem.OverviewItem(this)
            }
        }
    } catch (e: Exception) {
        null
    }
}