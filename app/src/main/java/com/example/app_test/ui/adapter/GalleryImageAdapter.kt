package com.example.app_test.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import coil.transform.RoundedCornersTransformation
import com.example.app_test.R
import com.example.app_test.data.model.ImageInfo
import com.example.app_test.databinding.ItemGalleryImageBinding

class GalleryImageAdapter(
    private val onImageClick: ((ImageInfo) -> Unit)? = null
) : ListAdapter<ImageInfo, GalleryImageAdapter.ImageViewHolder>(ImageDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ImageViewHolder {
        val binding = ItemGalleryImageBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ImageViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ImageViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ImageViewHolder(
        private val binding: ItemGalleryImageBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(image: ImageInfo) {
            binding.ivImage.load(image.href) {
                crossfade(true)
                placeholder(R.drawable.placeholder)
                error(R.drawable.placeholder)
                transformations(RoundedCornersTransformation(8f))
            }
            onImageClick?.let { callback ->
                binding.root.setOnClickListener { callback(image) }
            }
        }
    }

    private class ImageDiffCallback : DiffUtil.ItemCallback<ImageInfo>() {
        override fun areItemsTheSame(oldItem: ImageInfo, newItem: ImageInfo): Boolean {
            return oldItem.href == newItem.href
        }

        override fun areContentsTheSame(oldItem: ImageInfo, newItem: ImageInfo): Boolean {
            return oldItem == newItem
        }
    }
}
