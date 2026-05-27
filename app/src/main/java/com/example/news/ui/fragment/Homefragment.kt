package com.example.news.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.example.news.NewsDetailActivity
import com.example.news.R
import com.example.news.adapter.NewsAdapter
import com.example.news.databinding.FragmentHomeBinding
import com.example.news.viewmodel.NewsViewModel

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val viewModel: NewsViewModel by viewModels()
    private lateinit var newsAdapter: NewsAdapter

    private val categories = listOf("Semua", "Ekonomi", "Teknologi", "Bisnis", "Dunia")
    private var selectedCategory = "Semua"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupCategoryTags()
        setupRecyclerView()
        setupScrollListener()
        observeViewModel()
    }

    private fun setupScrollListener() {
        binding.root.setOnScrollChangeListener { v: androidx.core.widget.NestedScrollView, _, scrollY, _, _ ->
            // Check if we reached the bottom
            if (scrollY == v.getChildAt(0).measuredHeight - v.measuredHeight) {
                viewModel.loadMore()
            }
        }
    }

    private fun setupCategoryTags() {
        val inflater = LayoutInflater.from(requireContext())
        categories.forEach { category ->
            val tag = inflater.inflate(
                R.layout.item_category_tag, binding.llCategoryTags, false
            ) as TextView
            tag.text = category
            updateTagStyle(tag, category == selectedCategory)
            tag.setOnClickListener {
                selectedCategory = category
                refreshTagStyles()
                viewModel.filterByCategory(category)
            }
            binding.llCategoryTags.addView(tag)
        }
    }

    private fun refreshTagStyles() {
        for (i in 0 until binding.llCategoryTags.childCount) {
            val tag = binding.llCategoryTags.getChildAt(i) as? TextView ?: continue
            updateTagStyle(tag, tag.text == selectedCategory)
        }
    }

    private fun updateTagStyle(tag: TextView, isSelected: Boolean) {
        if (isSelected) {
            tag.setBackgroundResource(R.drawable.bg_tag_selected)
            tag.setTextColor(ContextCompat.getColor(requireContext(), R.color.white))
        } else {
            tag.setBackgroundResource(R.drawable.bg_tag_default)
            tag.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary))
        }
    }

    private fun setupRecyclerView() {
        newsAdapter = NewsAdapter { article ->
            startActivity(NewsDetailActivity.newIntent(requireContext(), article.url))
        }
        binding.rvNews.apply {
            adapter = newsAdapter
            layoutManager = LinearLayoutManager(requireContext())
            isNestedScrollingEnabled = false
        }
    }

    private fun observeViewModel() {
        viewModel.heroArticle.observe(viewLifecycleOwner) { hero ->
            if (hero == null) {
                binding.cardHero.visibility = View.GONE
                return@observe
            }
            binding.cardHero.visibility = View.VISIBLE
            binding.tvHeroTitle.text  = hero.title
            binding.tvHeroSource.text = hero.source
            binding.tvHeroDate.text   = hero.publishedAt

            Glide.with(this)
                .load(hero.imageUrl)
                .transition(DrawableTransitionOptions.withCrossFade())
                .placeholder(R.drawable.placeholder_hero)
                .error(R.drawable.placeholder_hero)
                .centerCrop()
                .into(binding.ivHeroImage)

            binding.cardHero.setOnClickListener {
                startActivity(NewsDetailActivity.newIntent(requireContext(), hero.url))
            }
        }

        viewModel.newsList.observe(viewLifecycleOwner) { articles ->
            newsAdapter.submitList(articles)
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        viewModel.isLoadMore.observe(viewLifecycleOwner) { isLoadMore ->
            binding.progressBarLoadMore.visibility = if (isLoadMore) View.VISIBLE else View.GONE
        }

        viewModel.loadNews()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}