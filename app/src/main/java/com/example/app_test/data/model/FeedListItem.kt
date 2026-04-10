package com.example.app_test.data.model

sealed class FeedListItem {
    abstract val id: String
    abstract val viewType: Int

    data class VideoItem(
        val newsItem: NewsItem,
        override val id: String = newsItem.documentId
    ) : FeedListItem() {
        override val viewType = VIEW_TYPE_VIDEO
    }

    data class GalleryItem(
        val newsItem: NewsItem,
        override val id: String = newsItem.documentId
    ) : FeedListItem() {
        override val viewType = VIEW_TYPE_GALLERY
    }

    data class ArticleItem(
        val newsItem: NewsItem,
        override val id: String = newsItem.documentId
    ) : FeedListItem() {
        override val viewType = VIEW_TYPE_ARTICLE
    }

    data class OverviewItem(
        val newsItem: NewsItem,
        override val id: String = newsItem.documentId
    ) : FeedListItem() {
        override val viewType = VIEW_TYPE_OVERVIEW
    }

    companion object {
        const val VIEW_TYPE_VIDEO = 0
        const val VIEW_TYPE_GALLERY = 1
        const val VIEW_TYPE_ARTICLE = 2
        const val VIEW_TYPE_OVERVIEW = 3
    }
}
