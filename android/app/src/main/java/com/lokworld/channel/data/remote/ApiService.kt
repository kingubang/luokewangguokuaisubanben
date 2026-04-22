package com.lokworld.channel.data.remote

import com.lokworld.channel.data.model.*
import retrofit2.Response
import retrofit2.http.*

/**
 * API 服务接口 - 对齐后端 /api/v1/ 路由
 */
interface ApiService {

    // ==================== 认证相关 ====================

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<TokenResponse>

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<TokenResponse>

    @POST("auth/wechat/login")
    suspend fun wechatLogin(@Body request: WechatLoginRequest): Response<TokenResponse>

    @POST("auth/qq/login")
    suspend fun qqLogin(@Body request: QQLoginRequest): Response<TokenResponse>

    @POST("auth/refresh")
    suspend fun refreshToken(@Query("refresh_token") refreshToken: String): Response<TokenResponse>

    // ==================== 用户相关 ====================

    @GET("user/me")
    suspend fun getCurrentUser(): Response<User>

    @PUT("user/me")
    suspend fun updateProfile(@Body request: UpdateUserRequest): Response<User>

    @Multipart
    @POST("user/avatar")
    suspend fun uploadAvatar(@Part avatar: okhttp3.MultipartBody.Part): Response<String>

    @POST("user/follow/{userId}")
    suspend fun followUser(@Path("userId") userId: Long): Response<Unit>

    @DELETE("user/follow/{userId}")
    suspend fun unfollowUser(@Path("userId") userId: Long): Response<Unit>

    @GET("user/{userId}")
    suspend fun getUserInfo(@Path("userId") userId: Long): Response<User>

    // ==================== 宠物相关 ====================

    @GET("pets/")
    suspend fun getPetList(
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 20,
        @Query("element_type") elementType: String? = null,
        @Query("rarity") rarity: String? = null,
        @Query("keyword") keyword: String? = null
    ): Response<PetListResponse>

    @GET("pets/types/list")
    suspend fun getElementTypes(): Response<ElementTypesResponse>

    @GET("pets/{petId}")
    suspend fun getPetDetail(@Path("petId") petId: Long): Response<Pet>

    @GET("pets/no/{petNo}")
    suspend fun getPetByNo(@Path("petNo") petNo: String): Response<Pet>

    @POST("pets/compare")
    suspend fun comparePets(@Body request: PetCompareRequest): Response<PetCompareResponse>

    @GET("pets/search")
    suspend fun searchPets(
        @Query("keyword") keyword: String? = null,
        @Query("element") element: String? = null,
        @Query("blood_line") bloodLine: String? = null,
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 20
    ): Response<PetListResponse>

    @GET("pets/{petId}/element-advantage")
    suspend fun getElementAdvantage(@Path("petId") petId: Long): Response<ElementAdvantageResponse>

    @GET("pets/{petId}/recommendations")
    suspend fun getLineupRecommendations(
        @Path("petId") petId: Long,
        @Query("limit") limit: Int = 5
    ): Response<List<LineupResponse>>

    // ==================== 论坛相关 ====================

    @GET("forum/posts")
    suspend fun getPostList(
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 20,
        @Query("type") type: String? = null,
        @Query("category_id") categoryId: Int? = null
    ): Response<PostListResponse>

    @GET("forum/posts/{postId}")
    suspend fun getPostDetail(@Path("postId") postId: Long): Response<Post>

    @POST("forum/posts")
    suspend fun createPost(@Body request: CreatePostRequest): Response<Post>

    @PUT("forum/posts/{postId}")
    suspend fun updatePost(
        @Path("postId") postId: Long,
        @Body request: CreatePostRequest
    ): Response<Post>

    @DELETE("forum/posts/{postId}")
    suspend fun deletePost(@Path("postId") postId: Long): Response<Unit>

    @POST("forum/posts/{postId}/like")
    suspend fun likePost(@Path("postId") postId: Long): Response<Unit>

    @DELETE("forum/posts/{postId}/like")
    suspend fun unlikePost(@Path("postId") postId: Long): Response<Unit>

    @POST("forum/posts/{postId}/collect")
    suspend fun collectPost(@Path("postId") postId: Long): Response<Unit>

    @GET("forum/categories")
    suspend fun getCategories(): Response<List<Category>>

    // ==================== 评论相关 ====================

    @GET("comments/post/{postId}")
    suspend fun getPostComments(
        @Path("postId") postId: Long,
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 20
    ): Response<CommentListResponse>

    @POST("comments")
    suspend fun addComment(@Body request: CreateCommentRequest): Response<Comment>

    @DELETE("comments/{commentId}")
    suspend fun deleteComment(@Path("commentId") commentId: Long): Response<Unit>

    // ==================== 聊天相关 ====================

    @GET("chat/world")
    suspend fun getWorldChatMessages(
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 50
    ): Response<ChatMessageListResponse>

    @POST("chat/world")
    suspend fun sendWorldMessage(@Body request: SendMessageRequest): Response<ChatMessage>

    @GET("chat/sessions")
    suspend fun getChatSessions(): Response<List<ChatSession>>

    @GET("chat/private/{userId}")
    suspend fun getPrivateMessages(
        @Path("userId") userId: Long,
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 50
    ): Response<ChatMessageListResponse>

    @POST("chat/private/{userId}")
    suspend fun sendPrivateMessage(
        @Path("userId") userId: Long,
        @Body request: SendMessageRequest
    ): Response<ChatMessage>

    // ==================== VIP相关 ====================

    @GET("vip/products")
    suspend fun getVipProducts(): Response<List<VipProduct>>

    @POST("vip/subscribe")
    suspend fun subscribeVip(@Body request: VipSubscribeRequest): Response<VipOrder>

    @GET("vip/status")
    suspend fun getVipStatus(): Response<VipStatus>

    // ==================== 阵容推荐相关 ====================

    @GET("lineups")
    suspend fun getLineupList(
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 20
    ): Response<LineupListResponse>

    @GET("lineups/{lineupId}")
    suspend fun getLineupDetail(@Path("lineupId") lineupId: Long): Response<LineupResponse>

    @POST("lineups")
    suspend fun createLineup(@Body request: CreateLineupRequest): Response<LineupResponse>

    @DELETE("lineups/{lineupId}")
    suspend fun deleteLineup(@Path("lineupId") lineupId: Long): Response<Unit>
}

// ==================== 请求/响应模型 ====================

// 认证相关
data class LoginRequest(
    val username: String,
    val password: String
)

data class RegisterRequest(
    val username: String,
    val password: String,
    val nickname: String? = null
)

data class WechatLoginRequest(
    val code: String,
    val state: String? = null
)

data class QQLoginRequest(
    val openid: String,
    val access_token: String? = null
)

data class TokenResponse(
    val access_token: String,
    val refresh_token: String,
    val expires_in: Long
)

// 用户相关
data class UpdateUserRequest(
    val nickname: String? = null,
    val email: String? = null,
    val bio: String? = null
)

// 宠物相关
data class PetCompareRequest(
    val pet_ids: List<Long>
)

data class ElementTypesResponse(
    val types: List<String>,
    val advantages: Map<String, List<String>>
)

// 论坛相关
data class CreatePostRequest(
    val title: String,
    val content: String,
    val post_type: String = "discussion",
    val category_id: Int = 0,
    val tags: List<String>? = null,
    val images: List<String>? = null,
    val related_pets: List<Long>? = null
)

data class PostListResponse(
    val total: Int,
    val page: Int,
    val page_size: Int,
    val items: List<Post>
)

data class Category(
    val id: Int,
    val name: String,
    val description: String?,
    val icon: String?,
    val post_count: Int = 0
)

// 评论相关
data class CreateCommentRequest(
    val post_id: Long,
    val content: String,
    val parent_id: Long? = null
)

data class CommentListResponse(
    val total: Int,
    val page: Int,
    val page_size: Int,
    val items: List<Comment>
)

// 聊天相关
data class SendMessageRequest(
    val content: String
)

data class ChatMessageListResponse(
    val total: Int,
    val page: Int,
    val page_size: Int,
    val items: List<ChatMessage>
)

// VIP相关
data class VipSubscribeRequest(
    val product_id: Long,
    val payment_method: String = "wechat"
)

data class VipProduct(
    val id: Long,
    val name: String,
    val duration_days: Int,
    val price: Double,
    val features: List<String>
)

data class VipOrder(
    val order_no: String,
    val amount: Double,
    val status: String,
    val qr_code: String?
)

data class VipStatus(
    val is_vip: Boolean,
    val level: Int,
    val expire_at: String?,
    val remaining_days: Int = 0
)

// 阵容相关
data class CreateLineupRequest(
    val name: String,
    val description: String?,
    val pets: List<LineupPet>,
    val is_public: Boolean = true
)

data class LineupPet(
    val pet_id: Long,
    val position: Int,
    val rune: String?
)

data class LineupResponse(
    val id: Long,
    val name: String,
    val description: String?,
    val pets: List<Pet>,
    val synergy_effect: String?,
    val likes: Int,
    val usage_count: Int,
    val creator: User?,
    val created_at: String?
)

data class LineupListResponse(
    val total: Int,
    val page: Int,
    val page_size: Int,
    val items: List<LineupResponse>
)
