package com.example.news.data

import retrofit2.http.GET
import retrofit2.http.Query

interface ApiService {

    @GET("v2/top-headlines")
    suspend fun getTopHeadlines(
        @Query("language") language: String = "en",
        @Query("category") category: String = "general",
        @Query("page")     page: Int     = 1,
        @Query("pageSize") pageSize: Int = 20
    ): NewsResponse

    @GET("v2/everything")
    suspend fun searchNews(
        @Query("q")        query: String,
        @Query("language") language: String = "en",
        @Query("sortBy")   sortBy: String   = "publishedAt",
        @Query("page")     page: Int        = 1,
        @Query("pageSize") pageSize: Int    = 20
    ): NewsResponse
}