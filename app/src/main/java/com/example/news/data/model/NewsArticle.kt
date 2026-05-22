package com.example.news.data.model

data class NewsArticle(
    val title: String,
    val description: String?,
    val author: String?,
    val source: String,
    val imageUrl: String?,
    val url: String,
    val publishedAt: String,
    val category: String = "Semua"
)