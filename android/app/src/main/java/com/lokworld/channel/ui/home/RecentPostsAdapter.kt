package com.lokworld.channel.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.lokworld.channel.R
import com.lokworld.channel.data.model.Post
import com.lokworld.channel.databinding.ItemForumPostBinding

class RecentPostsAdapter(
    private val onItemClick: (Post) -> Unit
) : ListAdapter<Post, RecentPostsAdapter.ViewHolder>(PostDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemForumPostBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(
        private val binding: ItemForumPostBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        init {
            binding.root.setOnClickListener {
                val position = adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    onItemClick(getItem(position))
                }
            }
        }

        fun bind(post: Post) {
            binding.apply {
                authorName.text = post.authorName
                postTitle.text = post.title
                postContent.text = post.content
                postTime.text = post.createdAt

                // VIP 标识
                vipBadge.visibility = if (post.isVip) {
                    android.view.View.VISIBLE
                } else {
                    android.view.View.GONE
                }

                // 头像
                Glide.with(authorAvatar)
                    .load(post.authorAvatar)
                    .placeholder(android.R.drawable.ic_menu_myplaces)
                    .circleCrop()
                    .into(authorAvatar)

                // 帖子图片
                if (!post.imageUrl.isNullOrEmpty()) {
                    postImage.visibility = android.view.View.VISIBLE
                    Glide.with(postImage)
                        .load(post.imageUrl)
                        .into(postImage)
                } else {
                    postImage.visibility = android.view.View.GONE
                }

                // 统计数据
                likeCount.text = "❤️ ${post.likeCount}"
                commentCount.text = "💬 ${post.commentCount}"
            }
        }
    }

    class PostDiffCallback : DiffUtil.ItemCallback<Post>() {
        override fun areItemsTheSame(oldItem: Post, newItem: Post): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Post, newItem: Post): Boolean {
            return oldItem == newItem
        }
    }
}
