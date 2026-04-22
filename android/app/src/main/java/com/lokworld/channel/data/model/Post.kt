package com.lokworld.channel.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

/**
 * 论坛帖子 - 对齐后端 PostResponse Schema
 */
@Entity(tableName = "posts")
data class Post(
    @PrimaryKey
    @SerializedName("id")
    val id: Long,

    @SerializedName("title")
    val title: String,

    @SerializedName("content")
    val content: String,

    @SerializedName("user_id")
    val userId: Long,

    val authorName: String? = null,
    val authorAvatar: String? = null,

    @SerializedName("category_id")
    val categoryId: Int = 0,

    @SerializedName("post_type")
    val postType: String = "discussion",

    val tagsJson: String? = null,
    val imagesJson: String? = null,
    val relatedPetsJson: String? = null,

    @SerializedName("visibility")
    val visibility: String = "public",

    @SerializedName("views")
    val views: Int = 0,

    @SerializedName("likes")
    val likes: Int = 0,

    @SerializedName("collects")
    val collects: Int = 0,

    @SerializedName("comment_count")
    val commentCount: Int = 0,

    @SerializedName("status")
    val status: String = "pending",

    @SerializedName("is_pinned")
    val isPinned: Boolean = false,

    @SerializedName("is_essence")
    val isEssence: Boolean = false,

    @SerializedName("created_at")
    val createdAt: String?,

    @SerializedName("updated_at")
    val updatedAt: String?,

    @SerializedName("published_at")
    val publishedAt: String?
) {
    fun getPostTypeName(): String {
        return when (postType.lowercase()) {
            "guide" -> "攻略"
            "discussion" -> "讨论"
            "question" -> "问答"
            "news" -> "资讯"
            "showoff" -> "秀宠"
            else -> postType
        }
    }

    fun getAuthorName(): String {
        return authorName ?: "未知用户"
    }
}

/**
 * 帖子评论
 */
@Entity(tableName = "comments")
@TypeConverters(Converters::class)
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
    val parentId: Long?,

    @SerializedName("reply_to_id")
    val replyToId: Long?,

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
