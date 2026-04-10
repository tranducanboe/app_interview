package com.example.app_test.ui.adapter

import android.graphics.Color
import android.text.format.DateUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import coil.transform.RoundedCornersTransformation
import com.example.app_test.R
import com.example.app_test.data.model.FeedListItem
import com.example.app_test.data.model.NewsItem
import com.example.app_test.databinding.ItemArticleBinding
import com.example.app_test.databinding.ItemGalleryBinding
import com.example.app_test.databinding.ItemOverviewBinding
import com.example.app_test.databinding.ItemVideoBinding

class NewsAdapter(
    private val onItemClick: (NewsItem) -> Unit
) : ListAdapter<FeedListItem, RecyclerView.ViewHolder>(FeedDiffCallback()) {

    override fun getItemViewType(position: Int): Int {
        return getItem(position).viewType
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            FeedListItem.VIEW_TYPE_VIDEO -> VideoViewHolder(
                ItemVideoBinding.inflate(inflater, parent, false)
            )
            FeedListItem.VIEW_TYPE_GALLERY -> GalleryViewHolder(
                ItemGalleryBinding.inflate(inflater, parent, false)
            )
            FeedListItem.VIEW_TYPE_ARTICLE -> ArticleViewHolder(
                ItemArticleBinding.inflate(inflater, parent, false)
            )
            else -> OverviewViewHolder(
                ItemOverviewBinding.inflate(inflater, parent, false)
            )
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = getItem(position)
        when (holder) {
            is VideoViewHolder -> holder.bind(item as FeedListItem.VideoItem)
            is GalleryViewHolder -> holder.bind(item as FeedListItem.GalleryItem)
            is ArticleViewHolder -> holder.bind(item as FeedListItem.ArticleItem)
            is OverviewViewHolder -> holder.bind(item as FeedListItem.OverviewItem)
        }
    }

    inner class VideoViewHolder(
        private val binding: ItemVideoBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: FeedListItem.VideoItem) {
            val news = item.newsItem
            binding.tvTitle.text = news.title
            binding.tvPublisher.text = news.publisher.name
            binding.tvTime.text = getTimeAgo(news.publishedDate)

            val imageUrl = news.content?.previewImage?.href
                ?: news.avatar?.href
                ?: news.images?.firstOrNull()?.href

            if (imageUrl != null) {
                binding.ivThumbnail.load(imageUrl) {
                    crossfade(true)
                    placeholder(R.drawable.placeholder)
                    error(R.drawable.placeholder)
                }
                binding.ivThumbnail.setBackgroundColor(
                    parseColor(news.content?.previewImage?.mainColor ?: news.avatar?.mainColor)
                )
            }

            news.content?.duration?.let { duration ->
                val minutes = duration / 1000 / 60
                val seconds = (duration / 1000) % 60
                binding.tvDuration.text = String.format("%02d:%02d", minutes, seconds)
                binding.tvDuration.visibility = View.VISIBLE
            } ?: run {
                binding.tvDuration.visibility = View.GONE
            }

            binding.root.setOnClickListener { onItemClick(news) }
        }
    }

    inner class GalleryViewHolder(
        private val binding: ItemGalleryBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        private val galleryAdapter = GalleryImageAdapter()

        init {
            binding.rvImages.adapter = galleryAdapter
        }

        fun bind(item: FeedListItem.GalleryItem) {
            val news = item.newsItem
            binding.tvTitle.text = news.title
            binding.tvPublisher.text = news.publisher.name
            binding.tvTime.text = getTimeAgo(news.publishedDate)

            news.images?.let { images ->
                galleryAdapter.submitList(images)
            }

            binding.root.setOnClickListener { onItemClick(news) }
        }
    }

    inner class ArticleViewHolder(
        private val binding: ItemArticleBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: FeedListItem.ArticleItem) {
            val news = item.newsItem
            binding.tvTitle.text = news.title
            binding.tvDescription.text = news.description ?: ""
            binding.tvPublisher.text = news.publisher.name
            binding.tvTime.text = getTimeAgo(news.publishedDate)

            news.avatar?.href?.let { url ->
                binding.ivThumbnail.load(url) {
                    crossfade(true)
                    placeholder(R.drawable.placeholder)
                    error(R.drawable.placeholder)
                    transformations(RoundedCornersTransformation(8f))
                }
                binding.ivThumbnail.visibility = View.VISIBLE
            } ?: run {
                binding.ivThumbnail.visibility = View.GONE
            }

            binding.root.setOnClickListener { onItemClick(news) }
        }
    }

    inner class OverviewViewHolder(
        private val binding: ItemOverviewBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: FeedListItem.OverviewItem) {
            val news = item.newsItem
            binding.tvTitle.text = news.title
            binding.tvDescription.text = news.description ?: ""
            binding.tvPublisher.text = news.publisher.name
            binding.tvTime.text = getTimeAgo(news.publishedDate)

            binding.root.setOnClickListener { onItemClick(news) }
        }
    }

    private fun getTimeAgo(dateString: String): CharSequence {
        return try {
            val sdf = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", java.util.Locale.getDefault())
            sdf.timeZone = java.util.TimeZone.getTimeZone("UTC")
            val date = sdf.parse(dateString) ?: return ""
            DateUtils.getRelativeTimeSpanString(
                date.time,
                System.currentTimeMillis(),
                DateUtils.MINUTE_IN_MILLIS,
                DateUtils.FORMAT_ABBREV_RELATIVE
            )
        } catch (e: Exception) {
            ""
        }
    }

    private fun parseColor(colorString: String?): Int {
        return try {
            if (colorString != null) Color.parseColor(colorString) else Color.TRANSPARENT
        } catch (e: Exception) {
            Color.TRANSPARENT
        }
    }
}

class FeedDiffCallback : DiffUtil.ItemCallback<FeedListItem>() {
    override fun areItemsTheSame(oldItem: FeedListItem, newItem: FeedListItem): Boolean {
        return oldItem.id == newItem.id
    }

    override fun areContentsTheSame(oldItem: FeedListItem, newItem: FeedListItem): Boolean {
        return oldItem == newItem
    }
}
