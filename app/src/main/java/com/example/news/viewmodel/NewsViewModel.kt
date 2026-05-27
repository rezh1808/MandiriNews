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

    private val _allArticles = mutableListOf<NewsArticle>()

    private val _heroArticle = MutableLiveData<NewsArticle?>()
    val heroArticle: LiveData<NewsArticle?> = _heroArticle

    private val _newsList = MutableLiveData<List<NewsArticle>>()
    val newsList: LiveData<List<NewsArticle>> = _newsList

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _isLoadMore = MutableLiveData<Boolean>()
    val isLoadMore: LiveData<Boolean> = _isLoadMore

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private var currentPage = 1
    private var isLastPage = false
    private var currentCategory = "Semua"

    fun loadNews(category: String = "Semua", reset: Boolean = true) {
        if (reset) {
            currentPage = 1
            isLastPage = false
            _allArticles.clear()
            currentCategory = category
        }

        if (isLastPage) return

        viewModelScope.launch {
            if (currentPage == 1) {
                _isLoading.value = true
            } else {
                _isLoadMore.value = true
            }
            _error.value = null

            try {
                val newArticles = repository.getNews(currentCategory, currentPage)
                if (newArticles.isEmpty()) {
                    isLastPage = true
                } else {
                    _allArticles.addAll(newArticles)
                    publishArticles(_allArticles)
                    currentPage++
                }
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to load news"
            } finally {
                _isLoading.value = false
                _isLoadMore.value = false
            }
        }
    }

    fun loadMore() {
        if (_isLoading.value == true || _isLoadMore.value == true || isLastPage) return
        loadNews(currentCategory, reset = false)
    }

    fun filterByCategory(category: String) {
        loadNews(category, reset = true)
    }

    private fun publishArticles(articles: List<NewsArticle>) {
        _heroArticle.value = articles.firstOrNull()
        _newsList.value = if (articles.size > 1) articles.drop(1) else emptyList()
    }
}