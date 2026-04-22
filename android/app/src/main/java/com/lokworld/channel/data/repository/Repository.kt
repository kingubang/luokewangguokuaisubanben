package com.lokworld.channel.data.repository

import com.lokworld.channel.LokWorldApp
import com.lokworld.channel.data.local.PetDatabase
import com.lokworld.channel.data.model.*
import com.lokworld.channel.data.remote.ApiService
import com.lokworld.channel.data.remote.TokenManager
import kotlinx.coroutines.flow.Flow

/**
 * 宠物仓库 - 对齐后端 API 响应格式
 */
class PetRepository(
    private val apiService: ApiService = LokWorldApp.getApiService(),
    private val database: PetDatabase = LokWorldApp.instance.database
) {
    private val petDao = database.petDao()

    fun getLocalPets(): Flow<List<Pet>> = petDao.getAllPets()

    suspend fun getPetList(
        page: Int = 1,
        pageSize: Int = 20,
        elementType: String? = null,
        rarity: String? = null,
        keyword: String? = null
    ): Result<List<Pet>> {
        return try {
            val response = apiService.getPetList(page, pageSize, elementType, rarity, keyword)
            if (response.isSuccessful) {
                val petListResponse = response.body()
                val pets = petListResponse?.items ?: emptyList()
                // Cache to local database
                if (page == 1) {
                    petDao.deleteAllPets()
                }
                petDao.insertPets(pets)
                Result.success(pets)
            } else {
                Result.failure(Exception("获取宠物列表失败: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getPetDetail(petId: Long): Result<Pet> {
        return try {
            val response = apiService.getPetDetail(petId)
            if (response.isSuccessful) {
                response.body()?.let { pet ->
                    petDao.insertPet(pet)
                    Result.success(pet)
                } ?: Result.failure(Exception("宠物不存在"))
            } else {
                Result.failure(Exception("获取宠物详情失败: ${response.message()}"))
            }
        } catch (e: Exception) {
            // Try to get from local cache
            petDao.getPetById(petId)?.let {
                Result.success(it)
            } ?: Result.failure(e)
        }
    }

    suspend fun comparePets(petIds: List<Long>): Result<PetCompareResponse> {
        return try {
            val response = apiService.comparePets(PetCompareRequest(petIds))
            if (response.isSuccessful) {
                response.body()?.let {
                    Result.success(it)
                } ?: Result.failure(Exception("对比失败"))
            } else {
                Result.failure(Exception("对比失败: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getElementAdvantages(petId: Long): Result<ElementAdvantageResponse> {
        return try {
            val response = apiService.getElementAdvantage(petId)
            if (response.isSuccessful) {
                response.body()?.let {
                    Result.success(it)
                } ?: Result.failure(Exception("获取属性克制失败"))
            } else {
                Result.failure(Exception("获取属性克制失败: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun searchPets(
        keyword: String? = null,
        element: String? = null,
        bloodLine: String? = null,
        page: Int = 1,
        pageSize: Int = 20
    ): Result<PetListResponse> {
        return try {
            val response = apiService.searchPets(keyword, element, bloodLine, page, pageSize)
            if (response.isSuccessful) {
                response.body()?.let {
                    Result.success(it)
                } ?: Result.failure(Exception("搜索失败"))
            } else {
                Result.failure(Exception("搜索失败: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getLocalPetById(petId: Long): Flow<Pet?> {
        return kotlinx.coroutines.flow.flow {
            emit(petDao.getPetById(petId))
        }
    }
}

/**
 * 论坛仓库 - 对齐后端 API 响应格式
 */
class ForumRepository(
    private val apiService: ApiService = LokWorldApp.getApiService(),
    private val database: PetDatabase = LokWorldApp.instance.database
) {
    private val postDao = database.postDao()

    fun getLocalPosts(): Flow<List<Post>> = postDao.getAllPosts()

    suspend fun getPostList(
        page: Int = 1,
        pageSize: Int = 20,
        type: String? = null,
        categoryId: Int? = null
    ): Result<PostListResponse> {
        return try {
            val response = apiService.getPostList(page, pageSize, type, categoryId)
            if (response.isSuccessful) {
                response.body()?.let {
                    Result.success(it)
                } ?: Result.failure(Exception("获取帖子列表失败"))
            } else {
                Result.failure(Exception("获取帖子列表失败: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getPostDetail(postId: Long): Result<Post> {
        return try {
            val response = apiService.getPostDetail(postId)
            if (response.isSuccessful) {
                response.body()?.let {
                    postDao.insertPost(it)
                    Result.success(it)
                } ?: Result.failure(Exception("帖子不存在"))
            } else {
                Result.failure(Exception("获取帖子详情失败: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createPost(
        title: String,
        content: String,
        postType: String = "discussion",
        categoryId: Int = 0,
        tags: List<String>? = null,
        images: List<String>? = null
    ): Result<Post> {
        return try {
            val request = CreatePostRequest(
                title = title,
                content = content,
                post_type = postType,
                category_id = categoryId,
                tags = tags,
                images = images
            )
            val response = apiService.createPost(request)
            if (response.isSuccessful) {
                response.body()?.let {
                    Result.success(it)
                } ?: Result.failure(Exception("发帖失败"))
            } else {
                Result.failure(Exception("发帖失败: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updatePost(
        postId: Long,
        title: String,
        content: String,
        postType: String = "discussion",
        categoryId: Int = 0
    ): Result<Post> {
        return try {
            val request = CreatePostRequest(
                title = title,
                content = content,
                post_type = postType,
                category_id = categoryId
            )
            val response = apiService.updatePost(postId, request)
            if (response.isSuccessful) {
                response.body()?.let {
                    Result.success(it)
                } ?: Result.failure(Exception("更新失败"))
            } else {
                Result.failure(Exception("更新失败: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deletePost(postId: Long): Result<Unit> {
        return try {
            val response = apiService.deletePost(postId)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("删除失败: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun likePost(postId: Long): Result<Unit> {
        return try {
            val response = apiService.likePost(postId)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("点赞失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getPostComments(postId: Long, page: Int = 1, pageSize: Int = 20): Result<CommentListResponse> {
        return try {
            val response = apiService.getPostComments(postId, page, pageSize)
            if (response.isSuccessful) {
                response.body()?.let {
                    Result.success(it)
                } ?: Result.failure(Exception("获取评论失败"))
            } else {
                Result.failure(Exception("获取评论失败: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addComment(postId: Long, content: String, parentId: Long? = null): Result<Comment> {
        return try {
            val request = CreateCommentRequest(post_id = postId, content = content, parent_id = parentId)
            val response = apiService.addComment(request)
            if (response.isSuccessful) {
                response.body()?.let {
                    Result.success(it)
                } ?: Result.failure(Exception("评论失败"))
            } else {
                Result.failure(Exception("评论失败: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getCategories(): Result<List<Category>> {
        return try {
            val response = apiService.getCategories()
            if (response.isSuccessful) {
                Result.success(response.body() ?: emptyList())
            } else {
                Result.failure(Exception("获取分类失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

/**
 * 聊天仓库 - 对齐后端 API 响应格式
 */
class ChatRepository(
    private val apiService: ApiService = LokWorldApp.getApiService(),
    private val database: PetDatabase = LokWorldApp.instance.database
) {
    private val messageDao = database.messageDao()

    fun getLocalMessages(): Flow<List<ChatMessage>> = messageDao.getAllMessages()

    fun getRecentWorldMessages(limit: Int = 50): Flow<List<ChatMessage>> {
        return messageDao.getRecentWorldMessages(limit)
    }

    suspend fun getWorldMessages(page: Int = 1, pageSize: Int = 50): Result<ChatMessageListResponse> {
        return try {
            val response = apiService.getWorldChatMessages(page, pageSize)
            if (response.isSuccessful) {
                response.body()?.let {
                    if (page == 1) {
                        messageDao.deleteAllMessages()
                    }
                    messageDao.insertMessages(it.items)
                    Result.success(it)
                } ?: Result.failure(Exception("获取消息失败"))
            } else {
                Result.failure(Exception("获取消息失败: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun sendWorldMessage(content: String): Result<ChatMessage> {
        return try {
            val response = apiService.sendWorldMessage(SendMessageRequest(content))
            if (response.isSuccessful) {
                response.body()?.let {
                    messageDao.insertMessage(it)
                    Result.success(it)
                } ?: Result.failure(Exception("发送失败"))
            } else {
                Result.failure(Exception("发送失败: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getChatSessions(): Result<List<ChatSession>> {
        return try {
            val response = apiService.getChatSessions()
            if (response.isSuccessful) {
                Result.success(response.body() ?: emptyList())
            } else {
                Result.failure(Exception("获取会话列表失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getPrivateMessages(userId: Long, page: Int = 1): Result<ChatMessageListResponse> {
        return try {
            val response = apiService.getPrivateMessages(userId, page)
            if (response.isSuccessful) {
                response.body()?.let {
                    Result.success(it)
                } ?: Result.failure(Exception("获取私信失败"))
            } else {
                Result.failure(Exception("获取私信失败: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun sendPrivateMessage(userId: Long, content: String): Result<ChatMessage> {
        return try {
            val response = apiService.sendPrivateMessage(userId, SendMessageRequest(content))
            if (response.isSuccessful) {
                response.body()?.let {
                    Result.success(it)
                } ?: Result.failure(Exception("发送失败"))
            } else {
                Result.failure(Exception("发送失败: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

/**
 * 用户仓库 - 对齐后端 API 响应格式
 */
class UserRepository(
    private val apiService: ApiService = LokWorldApp.getApiService(),
    private val database: PetDatabase = LokWorldApp.instance.database
) {
    private val userDao = database.userDao()

    suspend fun getCurrentUser(): Result<User> {
        return try {
            val response = apiService.getCurrentUser()
            if (response.isSuccessful) {
                response.body()?.let {
                    userDao.insertUser(it)
                    Result.success(it)
                } ?: Result.failure(Exception("获取用户信息失败"))
            } else {
                Result.failure(Exception("获取用户信息失败: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun login(username: String, password: String): Result<TokenResponse> {
        return try {
            val response = apiService.login(LoginRequest(username, password))
            if (response.isSuccessful) {
                response.body()?.let { tokenResponse ->
                    TokenManager.setToken(tokenResponse.access_token, tokenResponse.refresh_token)
                    Result.success(tokenResponse)
                } ?: Result.failure(Exception("登录失败"))
            } else {
                Result.failure(Exception("登录失败: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun register(username: String, password: String, nickname: String? = null): Result<TokenResponse> {
        return try {
            val response = apiService.register(RegisterRequest(username, password, nickname))
            if (response.isSuccessful) {
                response.body()?.let {
                    TokenManager.setToken(it.access_token, it.refresh_token)
                    Result.success(it)
                } ?: Result.failure(Exception("注册失败"))
            } else {
                Result.failure(Exception("注册失败: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun wechatLogin(code: String): Result<TokenResponse> {
        return try {
            val response = apiService.wechatLogin(WechatLoginRequest(code = code))
            if (response.isSuccessful) {
                response.body()?.let { tokenResponse ->
                    TokenManager.setToken(tokenResponse.access_token, tokenResponse.refresh_token)
                    Result.success(tokenResponse)
                } ?: Result.failure(Exception("微信登录失败"))
            } else {
                Result.failure(Exception("微信登录失败: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun qqLogin(openid: String, accessToken: String? = null): Result<TokenResponse> {
        return try {
            val response = apiService.qqLogin(QQLoginRequest(openid = openid, access_token = accessToken))
            if (response.isSuccessful) {
                response.body()?.let { tokenResponse ->
                    TokenManager.setToken(tokenResponse.access_token, tokenResponse.refresh_token)
                    Result.success(tokenResponse)
                } ?: Result.failure(Exception("QQ登录失败"))
            } else {
                Result.failure(Exception("QQ登录失败: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun refreshToken(): Result<TokenResponse> {
        val refreshToken = TokenManager.getRefreshToken() ?: return Result.failure(Exception("无刷新令牌"))
        return try {
            val response = apiService.refreshToken(refreshToken)
            if (response.isSuccessful) {
                response.body()?.let { tokenResponse ->
                    TokenManager.setToken(tokenResponse.access_token, tokenResponse.refresh_token)
                    Result.success(tokenResponse)
                } ?: Result.failure(Exception("刷新令牌失败"))
            } else {
                Result.failure(Exception("刷新令牌失败: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun logout() {
        TokenManager.clear()
    }

    fun isLoggedIn(): Boolean = TokenManager.isLoggedIn()
}
