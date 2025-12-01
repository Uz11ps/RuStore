package com.rustore.data.api

import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    // Базовый URL для RuStore Public API (для авторизации)
    // Документация: https://www.rustore.ru/help/work-with-rustore-api/api-authorization-token
    private const val PUBLIC_API_URL = "https://public-api.rustore.ru/public/"
    
    // Базовый URL для RuStore API (для работы с данными)
    // Документация: https://www.rustore.ru/help/work-with-rustore-api/api-product-catalog
    private const val BASE_URL = "https://api.rustore.ru/api/v2/"
    
    // Токен доступа для авторизации (получается через OAuth 2.0)
    // В реальном приложении токен должен храниться безопасно (например, в EncryptedSharedPreferences)
    private var accessToken: String? = null
    
    fun setAccessToken(token: String) {
        accessToken = token
    }
    
    fun getAccessToken(): String? {
        return accessToken
    }
    
    // Interceptor для добавления токена авторизации в заголовки
    private val authInterceptor = Interceptor { chain ->
        val originalRequest = chain.request()
        val newRequest = if (accessToken != null) {
            originalRequest.newBuilder()
                .header("Authorization", "Bearer $accessToken")
                .header("Content-Type", "application/json")
                .build()
        } else {
            originalRequest.newBuilder()
                .header("Content-Type", "application/json")
                .build()
        }
        chain.proceed(newRequest)
    }
    
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }
    
    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(authInterceptor)
        .addInterceptor(loggingInterceptor)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()
    
    // Retrofit для работы с данными API
    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    
    // Retrofit для авторизации (использует другой базовый URL)
    private val authRetrofit = Retrofit.Builder()
        .baseUrl(PUBLIC_API_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    
    val apiService: ApiService = retrofit.create(ApiService::class.java)
    val authService: AuthService = authRetrofit.create(AuthService::class.java)
}

