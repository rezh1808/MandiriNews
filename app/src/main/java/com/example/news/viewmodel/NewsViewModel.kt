package com.example.news.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.news.data.model.NewsArticle
import com.example.news.data.repository.NewsRepository  // fixed: was wrong package
import kotlinx.coroutines.launch

class NewsViewModel(
    private val repository: NewsRepository = NewsRepository()
) : ViewModel() {

    private val _allArticles = MutableLiveData<List<NewsArticle>>()

    private val _heroArticle = MutableLiveData<NewsArticle?>()
    val heroArticle: LiveData<NewsArticle?> = _heroArticle

    private val _newsList = MutableLiveData<List<NewsArticle>>()
    val newsList: LiveData<List<NewsArticle>> = _newsList

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    fun loadNews(category: String = "Semua") {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val articles = repository.getNews(category)
                _allArticles.value = articles
                publishArticles(articles)
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to load news"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun filterByCategory(category: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val articles = if (category == "Semua") {
                    _allArticles.value ?: repository.getNews("Semua").also {
                        _allArticles.value = it
                    }
                } else {
                    repository.getNews(category)
                }
                publishArticles(articles)
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun publishArticles(articles: List<NewsArticle>) {
        _heroArticle.value = articles.firstOrNull()
        _newsList.value = if (articles.size > 1) articles.drop(1) else emptyList()
    }
}