package com.lokworld.channel.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * API 客户端 - 对齐后端 /api/v1/ 路由
 */
object ApiClient {
    // TODO: 生产环境替换为实际的后端 API 地址
    // 后端运行地址，Android 模拟器用 10.0.2.2 访问本机
    private const val BASE_URL = "http://10.0.2.2:8000/api/v1/"

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
                .addHeader("Content-Type", "application/json")
                .addHeader("Accept", "application/json")
                .apply {
                    // Add auth token if available
                    TokenManager.getToken()?.let {
                        addHeader("Authorization", "Bearer $it")
                    }
                }
                .build()
            chain.proceed(request)
        }
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val apiService: ApiService = retrofit.create(ApiService::class.java)
}

/**
 * Token 管理器
 */
object TokenManager {
    private var accessToken: String? = null
    private var refreshToken: String? = null
    private var userId: Long = 0

    fun setToken(access: String, refresh: String) {
        accessToken = access
        refreshToken = refresh
    }

    fun getToken(): String? = accessToken

    fun getRefreshToken(): String? = refreshToken

    fun setUserId(id: Long) {
        userId = id
    }

    fun getUserId(): Long = userId

    fun clear() {
        accessToken = null
        refreshToken = null
        userId = 0
    }

    fun isLoggedIn(): Boolean = accessToken != null
}
