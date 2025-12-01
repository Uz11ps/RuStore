package com.rustore.util

import android.content.Context
import android.util.Log
import com.rustore.data.api.AuthRequest
import com.rustore.data.api.RetrofitClient
import com.rustore.data.api.RuStoreConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Инициализатор для настройки RuStore API
 * 
 * Документация:
 * - https://www.rustore.ru/help/work-with-rustore-api/api-authorization-process
 * - https://www.rustore.ru/help/work-with-rustore-api/api-authorization-token
 * 
 * Вызывайте initialize() в Application классе или при запуске приложения
 */
object RuStoreApiInitializer {
    private const val TAG = "RuStoreApiInitializer"
    
    /**
     * Инициализация API с использованием приватного ключа
     * 
     * Процесс авторизации:
     * 1. Создается timestamp в формате ISO 8601
     * 2. Создается подпись (SHA-512 + RSA) для keyId + timestamp
     * 3. Отправляется запрос на https://public-api.rustore.ru/public/auth/
     * 4. Получается JWE токен (действителен 15 минут)
     * 
     * @param context Контекст приложения
     * @param onTokenReceived Callback при успешном получении токена
     * @param onError Callback при ошибке получения токена
     */
    fun initialize(
        context: Context,
        onTokenReceived: ((String) -> Unit)? = null,
        onError: ((Throwable) -> Unit)? = null
    ) {
        // Инициализация конфигурации
        RuStoreConfig.initialize()
        
        // Проверяем, что keyId настроен
        if (RuStoreConfig.KEY_ID == "your_key_id_here") {
            Log.w(TAG, "KEY_ID не настроен. Установите KEY_ID в RuStoreConfig")
            onError?.invoke(IllegalStateException("KEY_ID не настроен"))
            return
        }
        
        // Получаем токен доступа
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val timestamp = RuStoreAuthHelper.getCurrentTimestamp()
                val signature = RuStoreAuthHelper.createSignature(
                    keyId = RuStoreConfig.KEY_ID,
                    timestamp = timestamp
                )
                
                if (signature == null) {
                    throw IllegalStateException("Не удалось создать подпись")
                }
                
                val authRequest = AuthRequest(
                    keyId = RuStoreConfig.KEY_ID,
                    timestamp = timestamp,
                    signature = signature
                )
                
                val authService = RetrofitClient.authService
                val tokenResponse = authService.getAccessToken(authRequest)
                
                // Извлекаем токен из ответа
                val token = tokenResponse.token
                if (token == null) {
                    throw IllegalStateException("Токен не получен из ответа API")
                }
                
                // Устанавливаем токен для использования в API запросах
                RetrofitClient.setAccessToken(token)
                
                Log.d(TAG, "JWE токен успешно получен (действителен ${tokenResponse.expiresIn} секунд)")
                onTokenReceived?.invoke(token)
            } catch (e: Exception) {
                Log.e(TAG, "Ошибка получения токена", e)
                onError?.invoke(e)
            }
        }
    }
    
    /**
     * Установка токена вручную (если токен получен другим способом)
     */
    fun setAccessToken(token: String) {
        RetrofitClient.setAccessToken(token)
    }
}

