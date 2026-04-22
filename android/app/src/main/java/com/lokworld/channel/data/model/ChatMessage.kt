package com.lokworld.channel.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

/**
 * 聊天消息
 */
@Entity(tableName = "messages")
data class ChatMessage(
    @PrimaryKey
    @SerializedName("id")
    val id: Long,

    @SerializedName("type")
    val type: String, // world, private, system

    @SerializedName("sender_id")
    val senderId: Long,

    val senderName: String? = null,
    val senderAvatar: String? = null,

    @SerializedName("receiver_id")
    val receiverId: Long?,

    val receiverName: String? = null,

    @SerializedName("content")
    val content: String,

    @SerializedName("created_at")
    val createdAt: String?
) {
    fun isFromMe(currentUserId: Long): Boolean {
        return senderId == currentUserId
    }

    fun isSystemMessage(): Boolean {
        return type == "system" || senderId == 0L
    }
}

/**
 * 私聊会话
 */
data class ChatSession(
    val userId: Long,
    val userName: String?,
    val userAvatar: String?,

    @SerializedName("last_message")
    val lastMessage: String?,

    @SerializedName("last_time")
    val lastTime: String?,

    @SerializedName("unread_count")
    val unreadCount: Int = 0
)
