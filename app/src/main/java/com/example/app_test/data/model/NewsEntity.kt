package com.example.app_test.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "news_feed")
data class NewsEntity(
    @PrimaryKey val documentId: String,
    val title: String,
    val description: String?,
    val contentType: String,
    val publishedDate: String,
    val publisherId: String,
    val publisherName: String,
    val publisherIcon: String?,
    val originUrl: String,
    val avatarHref: String?,
    val avatarColor: String?,
    val avatarWidth: Int?,
    val avatarHeight: Int?,
    val imagesJson: String?,
    val contentJson: String?,
    val cachedAt: Long = System.currentTimeMillis()
)
