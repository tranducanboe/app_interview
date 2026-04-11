package com.example.app_test.data.model

import com.google.gson.Gson

private val gson = Gson()

fun NewsItem.toEntity(): NewsEntity {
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

fun NewsEntity.toNewsItem(): NewsItem {
    return NewsItem(
        documentId = documentId,
        title = title,
        description = description,
        contentType = contentType,
        publishedDate = publishedDate,
        publisher = Publisher(
            id = publisherId,
            name = publisherName,
            icon = publisherIcon
        ),
        originUrl = originUrl,
        avatar = if (avatarHref != null) ImageInfo(
            href = avatarHref,
            mainColor = avatarColor,
            width = avatarWidth,
            height = avatarHeight
        ) else null,
        images = imagesJson?.let {
            gson.fromJson(it, Array<ImageInfo>::class.java).toList()
        },
        content = contentJson?.let {
            gson.fromJson(it, VideoContent::class.java)
        }
    )
}

fun NewsEntity.toFeedItem(): FeedListItem? {
    return try {
        when {
            contentJson != null && contentType == "video" -> {
                FeedListItem.VideoItem(toNewsItem())
            }
            !imagesJson.isNullOrEmpty() && (imagesJson?.contains("[") == true) -> {
                val images = gson.fromJson(imagesJson, Array<ImageInfo>::class.java)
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