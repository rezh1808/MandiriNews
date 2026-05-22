package com.example.news.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.news.NewsDetailActivity
import com.example.news.R
import com.example.news.adapter.NewsAdapter
import com.example.news.data.model.NewsArticle
import com.example.news.databinding.FragmentSavedBinding
import com.example.news.util.BookmarkManager

class SavedFragment : Fragment() {

    private var _binding: FragmentSavedBinding? = null
    private val binding get() = _binding!!
    private lateinit var savedAdapter: NewsAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSavedBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        savedAdapter = NewsAdapter { article ->
            startActivity(NewsDetailActivity.newIntent(requireContext(), article.url))
        }

        binding.rvSaved.apply {
            adapter = savedAdapter
            layoutManager = LinearLayoutManager(requireContext())
        }

        loadSaved()
    }

    override fun onResume() {
        super.onResume()
        loadSaved() // Refresh when returning to this tab
    }

    private fun loadSaved() {
        val saved = BookmarkManager.getAll(requireContext())
        if (saved.isEmpty()) {
            binding.tvEmpty.visibility = View.VISIBLE
            binding.rvSaved.visibility = View.GONE
        } else {
            binding.tvEmpty.visibility = View.GONE
            binding.rvSaved.visibility = View.VISIBLE
            savedAdapter.submitList(saved)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}