package com.example.news.data

import com.google.gson.annotations.SerializedName

data class NewsResponse(
    @SerializedName("status")       val status: String,
    @SerializedName("totalResults") val totalResults: Int,
    @SerializedName("articles")     val articles: List<Article>
)

data class Article(
    @SerializedName("title")       val title: String?,
    @SerializedName("description") val description: String?,
    @SerializedName("urlToImage")  val urlToImage: String?,
    @SerializedName("url")         val url: String?,
    @SerializedName("author")      val author: String?,
    @SerializedName("publishedAt") val publishedAt: String?,
    @SerializedName("source")      val source: ArticleSource?
)

data class ArticleSource(
    @SerializedName("id")   val id: String?,
    @SerializedName("name") val name: String?
)