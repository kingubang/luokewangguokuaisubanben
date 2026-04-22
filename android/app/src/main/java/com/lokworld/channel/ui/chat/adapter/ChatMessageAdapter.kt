package com.lokworld.channel.ui.chat.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.lokworld.channel.data.model.ChatMessage
import com.lokworld.channel.data.remote.TokenManager
import com.lokworld.channel.databinding.ItemChatMessageBinding

class ChatMessageAdapter : ListAdapter<ChatMessage, ChatMessageAdapter.ViewHolder>(MessageDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemChatMessageBinding.inflate(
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
        private val binding: ItemChatMessageBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(message: ChatMessage) {
            val isFromMe = message.senderId == TokenManager.getUserId()

            if (isFromMe) {
                binding.myMessageContainer.visibility = View.VISIBLE
                binding.otherMessageContainer.visibility = View.GONE

                binding.myMessage.text = message.content
                binding.myTime.text = message.createdAt
            } else {
                binding.myMessageContainer.visibility = View.GONE
                binding.otherMessageContainer.visibility = View.VISIBLE

                binding.otherName.text = message.senderName
                binding.otherMessage.text = message.content

                Glide.with(binding.otherAvatar)
                    .load(message.senderAvatar)
                    .placeholder(android.R.drawable.ic_menu_myplaces)
                    .circleCrop()
                    .into(binding.otherAvatar)
            }
        }
    }

    class MessageDiffCallback : DiffUtil.ItemCallback<ChatMessage>() {
        override fun areItemsTheSame(oldItem: ChatMessage, newItem: ChatMessage): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: ChatMessage, newItem: ChatMessage): Boolean {
            return oldItem == newItem
        }
    }
}
