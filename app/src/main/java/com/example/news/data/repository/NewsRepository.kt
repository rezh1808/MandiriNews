package com.example.news.data.repository

import com.example.news.data.RetrofitClient
import com.example.news.data.model.NewsArticle

class NewsRepository {

    private val apiService = RetrofitClient.instance


    suspend fun getNews(category: String = "Semua", page: Int = 1): List<NewsArticle> {
        val apiCategory = when (category) {
            "Ekonomi"   -> "business"
            "Teknologi" -> "technology"
            "Bisnis"    -> "business"
            "Dunia"     -> "general"
            else        -> "general"
        }
        val response = apiService.getTopHeadlines(
            language = "en",
            category = apiCategory,
            page = page
        )

        // Add this log
        android.util.Log.d("NewsAPI", "Status: ${response.status}")
        android.util.Log.d("NewsAPI", "Total: ${response.totalResults}")
        android.util.Log.d("NewsAPI", "Articles count: ${response.articles.size}")
        if (response.articles.isNotEmpty()) {
            android.util.Log.d("NewsAPI", "First title: ${response.articles[0].title}")
        }

        return response.articles.map { article ->
            NewsArticle(
                title       = article.title       ?: "No Title",
                description = article.description,
                author      = article.author,
                source      = article.source?.name ?: "Unknown",
                imageUrl    = article.urlToImage,
                url         = article.url         ?: "",
                publishedAt = article.publishedAt  ?: "",
                category    = category
            )
        }
    }
}