package com.lokworld.channel.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

/**
 * 帖子评论
 */
@Entity(tableName = "comments")
data class Comment(
    @PrimaryKey
    @SerializedName("id")
    val id: Long,

    @SerializedName("post_id")
    val postId: Long,

    @SerializedName("content")
    val content: String,

    @SerializedName("user_id")
    val userId: Long,

    val authorName: String? = null,
    val authorAvatar: String? = null,

    @SerializedName("parent_id")
    val parentId: Long? = null,

    @SerializedName("reply_to_id")
    val replyToId: Long? = null,

    val replyToUserName: String? = null,

    @SerializedName("like_count")
    val likeCount: Int = 0,

    @SerializedName("created_at")
    val createdAt: String?,

    @SerializedName("updated_at")
    val updatedAt: String?
) {
    fun isReply(): Boolean {
        return parentId != null || replyToId != null
    }
}
