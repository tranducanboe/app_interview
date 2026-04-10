package com.example.app_test.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.app_test.data.model.NewsEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface NewsDao {
    @Query("SELECT * FROM news_feed ORDER BY publishedDate DESC")
    fun getAllNews(): Flow<List<NewsEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(news: List<NewsEntity>)

    @Query("DELETE FROM news_feed")
    suspend fun deleteAll()

    @Query("SELECT * FROM news_feed WHERE documentId = :id")
    suspend fun getNewsById(id: String): NewsEntity?
}
