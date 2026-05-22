package com.example.news.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.news.NewsDetailActivity
import com.example.news.R
import com.example.news.adapter.NewsAdapter
import com.example.news.data.RetrofitClient
import com.example.news.data.model.NewsArticle
import com.example.news.databinding.FragmentSearchBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SearchFragment : Fragment() {

    private var _binding: FragmentSearchBinding? = null
    private val binding get() = _binding!!
    private lateinit var searchAdapter: NewsAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSearchBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        searchAdapter = NewsAdapter { article ->
            startActivity(NewsDetailActivity.newIntent(requireContext(), article.url))
        }

        binding.rvSearchResults.apply {
            adapter = searchAdapter
            layoutManager = LinearLayoutManager(requireContext())
        }

        // Search on keyboard "Search" button press
        binding.etSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                performSearch(binding.etSearch.text.toString().trim())
                true
            } else false
        }

        binding.btnSearch.setOnClickListener {
            performSearch(binding.etSearch.text.toString().trim())
        }
    }

    private fun performSearch(query: String) {
        if (query.isEmpty()) return

        // Hide keyboard
        val imm = ContextCompat.getSystemService(requireContext(), InputMethodManager::class.java)
        imm?.hideSoftInputFromWindow(binding.etSearch.windowToken, 0)

        binding.progressBar.visibility = View.VISIBLE
        binding.tvEmpty.visibility = View.GONE
        searchAdapter.submitList(emptyList())

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = RetrofitClient.instance.searchNews(query = query)
                val articles = response.articles.map { article ->
                    NewsArticle(
                        title       = article.title       ?: "No Title",
                        description = article.description,
                        author      = article.author,
                        source      = article.source?.name ?: "Unknown",
                        imageUrl    = article.urlToImage,
                        url         = article.url         ?: "",
                        publishedAt = article.publishedAt  ?: ""
                    )
                }
                withContext(Dispatchers.Main) {
                    binding.progressBar.visibility = View.GONE
                    if (articles.isEmpty()) {
                        binding.tvEmpty.visibility = View.VISIBLE
                        binding.tvEmpty.text = getString(R.string.search_no_results, query)
                    } else {
                        searchAdapter.submitList(articles)
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    binding.progressBar.visibility = View.GONE
                    binding.tvEmpty.visibility = View.VISIBLE
                    binding.tvEmpty.text = getString(R.string.search_error)
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}