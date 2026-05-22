package com.example.news.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.example.news.R
import com.example.news.data.model.NewsArticle
import com.example.news.util.BookmarkManager

class NewsAdapter(
    private val onArticleClick: (NewsArticle) -> Unit
) : ListAdapter<NewsArticle, NewsAdapter.NewsViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NewsViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_news, parent, false)
        return NewsViewHolder(view)
    }

    override fun onBindViewHolder(holder: NewsViewHolder, position: Int) {
        val article = getItem(position)
        holder.bind(article)
        holder.itemView.setOnClickListener { onArticleClick(article) }
    }

    inner class NewsViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val ivThumbnail: ImageView = itemView.findViewById(R.id.ivThumbnail)
        private val tvTitle: TextView      = itemView.findViewById(R.id.tvTitle)
        private val tvAuthor: TextView     = itemView.findViewById(R.id.tvAuthor)
        private val tvDate: TextView       = itemView.findViewById(R.id.tvDate)
        private val ivBookmark: ImageView  = itemView.findViewById(R.id.ivBookmark)

        fun bind(article: NewsArticle) {
            tvTitle.text  = article.title
            tvAuthor.text = article.author
                ?: itemView.context.getString(R.string.unknown_author)
            tvDate.text   = article.publishedAt

            // Load thumbnail
            Glide.with(itemView.context)
                .load(article.imageUrl)
                .transition(DrawableTransitionOptions.withCrossFade())
                .placeholder(R.drawable.placeholder_thumb)
                .error(R.drawable.placeholder_thumb)
                .centerCrop()
                .into(ivThumbnail)

            // Set bookmark icon based on saved state
            updateBookmarkIcon(article)

            // Toggle bookmark on click — does NOT open the article
            ivBookmark.setOnClickListener {
                val ctx = itemView.context
                if (BookmarkManager.isSaved(ctx, article.url)) {
                    BookmarkManager.remove(ctx, article)
                } else {
                    BookmarkManager.save(ctx, article)
                }
                updateBookmarkIcon(article)
            }
        }

        private fun updateBookmarkIcon(article: NewsArticle) {
            val isSaved = BookmarkManager.isSaved(itemView.context, article.url)
            ivBookmark.setImageResource(
                if (isSaved) R.drawable.ic_bookmark_filled
                else R.drawable.ic_bookmark
            )
            ivBookmark.setColorFilter(
                if (isSaved)
                    itemView.context.getColor(R.color.brand_blue)
                else
                    itemView.context.getColor(R.color.text_secondary)
            )
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<NewsArticle>() {
        override fun areItemsTheSame(old: NewsArticle, new: NewsArticle) = old.url == new.url
        override fun areContentsTheSame(old: NewsArticle, new: NewsArticle) = old == new
    }
}