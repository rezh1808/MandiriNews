package com.example.news.util

import android.content.Context
import com.example.news.data.model.NewsArticle
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object BookmarkManager {
    private const val PREF_NAME  = "bookmarks"
    private const val KEY_SAVED  = "saved_articles"
    private val gson = Gson()

    fun getAll(context: Context): List<NewsArticle> {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val json  = prefs.getString(KEY_SAVED, null) ?: return emptyList()
        val type  = object : TypeToken<List<NewsArticle>>() {}.type
        return gson.fromJson(json, type) ?: emptyList()
    }

    fun save(context: Context, article: NewsArticle) {
        val current = getAll(context).toMutableList()
        if (current.none { it.url == article.url }) {
            current.add(0, article)
            persist(context, current)
        }
    }

    fun remove(context: Context, article: NewsArticle) {
        val current = getAll(context).toMutableList()
        current.removeAll { it.url == article.url }
        persist(context, current)
    }

    fun isSaved(context: Context, url: String): Boolean =
        getAll(context).any { it.url == url }

    fun clearAll(context: Context) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit().remove(KEY_SAVED).apply()
    }

    private fun persist(context: Context, list: List<NewsArticle>) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit().putString(KEY_SAVED, gson.toJson(list)).apply()
    }
}