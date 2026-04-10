package com.example.app_test.ui.adapter

import android.graphics.Color
import android.text.SpannableString
import android.text.Spanned
import android.text.TextPaint
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.app_test.R
import com.example.app_test.data.model.DetailResponse
import com.example.app_test.data.model.Markup
import com.example.app_test.data.model.Section
import com.example.app_test.data.model.SectionContent
import com.example.app_test.databinding.ItemDetailImageBinding
import com.example.app_test.databinding.ItemDetailTextBinding
import com.example.app_test.databinding.ItemDetailVideoBinding

class DetailAdapter : ListAdapter<Section, RecyclerView.ViewHolder>(DetailDiffCallback()) {

    companion object {
        const val TYPE_TEXT = 1
        const val TYPE_IMAGE = 3
        const val TYPE_VIDEO = 2
    }

    override fun getItemViewType(position: Int): Int {
        return getItem(position).sectionType
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = android.view.LayoutInflater.from(parent.context)
        return when (viewType) {
            TYPE_TEXT -> TextViewHolder(
                ItemDetailTextBinding.inflate(inflater, parent, false)
            )
            TYPE_IMAGE -> ImageViewHolder(
                ItemDetailImageBinding.inflate(inflater, parent, false)
            )
            TYPE_VIDEO -> VideoViewHolder(
                ItemDetailVideoBinding.inflate(inflater, parent, false)
            )
            else -> TextViewHolder(
                ItemDetailTextBinding.inflate(inflater, parent, false)
            )
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val section = getItem(position)
        when (holder) {
            is TextViewHolder -> holder.bind(section)
            is ImageViewHolder -> holder.bind(section)
            is VideoViewHolder -> holder.bind(section)
        }
    }

    inner class TextViewHolder(
        private val binding: ItemDetailTextBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        private val context = binding.root.context
        private var linkClickListener: ((String) -> Unit)? = null

        fun bind(section: Section) {
            val content = section.content ?: return
            val text = content.text ?: return

            if (content.markups.isNullOrEmpty()) {
                binding.tvContent.text = text
                binding.tvContent.movementMethod = null
            } else {
                val spannable = SpannableString(text)
                content.markups.forEach { markup ->
                    applyMarkup(spannable, markup, text.length)
                }
                binding.tvContent.text = spannable
                binding.tvContent.movementMethod = LinkMovementMethod.getInstance()
            }
        }

        private fun applyMarkup(spannable: SpannableString, markup: Markup, textLength: Int) {
            if (markup.start < 0 || markup.end > textLength || markup.start >= markup.end) return

            val linkColor = context.getColor(R.color.blue)

            val clickableSpan = object : ClickableSpan() {
                override fun onClick(widget: View) {
                    markup.href?.let { linkClickListener?.invoke(it) }
                }

                override fun updateDrawState(ds: TextPaint) {
                    super.updateDrawState(ds)
                    when (markup.markupType) {
                        1 -> {
                            ds.isFakeBoldText = true
                        }
                        2, 3 -> {
                            ds.color = linkColor
                        }
                        4 -> {
                            ds.color = linkColor
                            ds.isUnderlineText = true
                        }
                    }
                }
            }

            spannable.setSpan(
                clickableSpan,
                markup.start,
                markup.end,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        }

        fun setLinkClickListener(listener: (String) -> Unit) {
            this.linkClickListener = listener
        }
    }

    inner class ImageViewHolder(
        private val binding: ItemDetailImageBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        private var webClickListener: (() -> Unit)? = null

        fun bind(section: Section) {
            val content = section.content ?: return
            val imageUrl = content.href ?: return

            binding.ivImage.load(imageUrl) {
                crossfade(true)
                placeholder(R.drawable.placeholder)
                error(R.drawable.placeholder)
            }

            content.mainColor?.let { colorStr ->
                try {
                    binding.ivImage.setBackgroundColor(Color.parseColor(colorStr))
                } catch (e: Exception) { }
            }

            binding.tvCaption.text = content.caption ?: ""
            binding.tvCaption.visibility = if (content.caption.isNullOrEmpty()) View.GONE else View.VISIBLE

            binding.root.setOnClickListener { webClickListener?.invoke() }
        }

        fun setWebClickListener(listener: () -> Unit) {
            this.webClickListener = listener
        }
    }

    inner class VideoViewHolder(
        private val binding: ItemDetailVideoBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        private var playClickListener: (() -> Unit)? = null

        fun bind(section: Section) {
            val content = section.content ?: return
            val previewUrl = content.previewImage?.href
                ?: content.href

            if (previewUrl != null) {
                binding.ivPreview.load(previewUrl) {
                    crossfade(true)
                    placeholder(R.drawable.placeholder)
                    error(R.drawable.placeholder)
                }
            }

            content.mainColor?.let { colorStr ->
                try {
                    binding.ivPreview.setBackgroundColor(Color.parseColor(colorStr))
                } catch (e: Exception) { }
            }

            content.duration?.let { duration ->
                val minutes = duration / 1000 / 60
                val seconds = (duration / 1000) % 60
                binding.tvDuration.text = String.format("%02d:%02d", minutes, seconds)
                binding.tvDuration.visibility = View.VISIBLE
            } ?: run {
                binding.tvDuration.visibility = View.GONE
            }

            binding.tvCaption.text = content.caption ?: ""
            binding.tvCaption.visibility = if (content.caption.isNullOrEmpty()) View.GONE else View.VISIBLE

            binding.root.setOnClickListener { playClickListener?.invoke() }
        }

        fun setPlayClickListener(listener: () -> Unit) {
            this.playClickListener = listener
        }
    }
}

class DetailDiffCallback : DiffUtil.ItemCallback<Section>() {
    override fun areItemsTheSame(oldItem: Section, newItem: Section): Boolean {
        return oldItem.sectionType == newItem.sectionType && oldItem.content == newItem.content
    }

    override fun areContentsTheSame(oldItem: Section, newItem: Section): Boolean {
        return oldItem == newItem
    }
}
