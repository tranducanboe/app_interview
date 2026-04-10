package com.example.app_test.data.api

import com.example.app_test.data.model.DetailResponse
import com.example.app_test.data.model.NewsFeedResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface NewsApiService {
    @GET("Akaizz/static/master/newsfeed.json")
    suspend fun getNewsFeed(): NewsFeedResponse

    @GET("Akaizz/static/master/newsfeed.json")
    suspend fun searchNews(@Query("q") query: String): NewsFeedResponse

    @GET("Akaizz/static/master/detail.json")
    suspend fun getDetail(): DetailResponse
}
