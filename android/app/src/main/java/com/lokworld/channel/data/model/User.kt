package com.lokworld.channel.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

/**
 * 用户信息 - 对齐后端 UserResponse Schema
 */
@Entity(tableName = "users")
data class User(
    @PrimaryKey
    @SerializedName("id")
    val id: Long,

    @SerializedName("username")
    val username: String,

    @SerializedName("nickname")
    val nickname: String?,

    @SerializedName("email")
    val email: String?,

    @SerializedName("phone")
    val phone: String?,

    @SerializedName("bio")
    val bio: String?,

    @SerializedName("avatar_url")
    val avatarUrl: String?,

    @SerializedName("level")
    val level: String = "newbie",

    @SerializedName("experience")
    val experience: Int = 0,

    @SerializedName("coin")
    val coin: Int = 0,

    @SerializedName("post_count")
    val postCount: Int = 0,

    @SerializedName("comment_count")
    val commentCount: Int = 0,

    @SerializedName("like_count")
    val likeCount: Int = 0,

    @SerializedName("is_verified")
    val isVerified: Boolean = false,

    @SerializedName("is_vip")
    val isVip: Boolean = false,

    @SerializedName("vip_expire_time")
    val vipExpireTime: String?,

    @SerializedName("created_at")
    val createdAt: String?
) {
    /**
     * 显示名称，优先显示昵称
     */
    fun getDisplayName(): String {
        return nickname?.takeIf { it.isNotBlank() } ?: username
    }

    /**
     * 获取等级显示
     */
    fun getLevelName(): String {
        return when (level.lowercase()) {
            "admin" -> "管理员"
            "moderator" -> "版主"
            "vip" -> "VIP"
            "veteran" -> "资深玩家"
            "member" -> "正式会员"
            "newbie" -> "新手"
            else -> level
        }
    }
}

/**
 * 用户简要信息 - 对齐后端 UserBrief Schema
 */
data class UserBrief(
    @SerializedName("id")
    val id: Long,

    @SerializedName("username")
    val username: String,

    @SerializedName("nickname")
    val nickname: String?,

    @SerializedName("avatar_url")
    val avatarUrl: String?,

    @SerializedName("level")
    val level: String = "newbie",

    @SerializedName("is_verified")
    val isVerified: Boolean = false
) {
    fun getDisplayName(): String {
        return nickname?.takeIf { it.isNotBlank() } ?: username
    }
}
