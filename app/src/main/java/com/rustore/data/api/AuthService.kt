package com.rustore.data.api

import com.google.gson.annotations.SerializedName
import retrofit2.http.Body
import retrofit2.http.POST

/**
 * Сервис для авторизации в RuStore API
 * 
 * Документация:
 * - https://www.rustore.ru/help/work-with-rustore-api/api-authorization-process
 * - https://www.rustore.ru/help/work-with-rustore-api/api-authorization-token
 * 
 * RuStore API использует JWE-токен (JSON Web Encryption), который получается
 * через подпись запроса приватным ключом RSA с алгоритмом SHA-512
 */
interface AuthService {
    /**
     * Получение JWE-токена доступа
     * 
     * Эндпоинт: https://public-api.rustore.ru/public/auth/
     * 
     * Требуется:
     * - keyId: ID ключа из RuStore Console
     * - timestamp: Текущее время в формате ISO 8601
     * - signature: Подпись, созданная с использованием SHA-512 и RSA
     * 
     * Токен действителен 900 секунд (15 минут)
     */
    @POST("auth/")
    suspend fun getAccessToken(
        @Body request: AuthRequest
    ): TokenResponse
}

/**
 * Запрос на получение токена доступа
 */
data class AuthRequest(
    val keyId: String,
    val timestamp: String, // ISO 8601 format
    val signature: String // SHA-512 + RSA signature
)

/**
 * Ответ с токеном доступа
 * 
 * Структура ответа RuStore API:
 * {
 *   "code": "OK",
 *   "message": null,
 *   "body": {
 *     "jwe": "...",
 *     "ttl": 900
 *   },
 *   "timestamp": "..."
 * }
 */
data class TokenResponse(
    val code: String? = null,
    val message: String? = null,
    val body: TokenBody? = null,
    val timestamp: String? = null
) {
    /**
     * Получить JWE токен из ответа
     */
    val token: String?
        get() = body?.jwe
    
    /**
     * Получить время жизни токена в секундах
     */
    val expiresIn: Int
        get() = body?.ttl ?: 900
}

data class TokenBody(
    @SerializedName("jwe") val jwe: String? = null,
    @SerializedName("ttl") val ttl: Int? = null
)

