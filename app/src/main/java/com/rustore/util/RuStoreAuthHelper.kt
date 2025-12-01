package com.rustore.util

import com.rustore.data.api.RuStoreConfig
import java.security.KeyFactory
import java.security.PrivateKey
import java.security.Signature
import java.security.spec.PKCS8EncodedKeySpec
import java.time.Instant
import java.time.format.DateTimeFormatter
import java.util.Base64

/**
 * Генератор подписи для авторизации в RuStore API
 * 
 * Документация: https://www.rustore.ru/help/work-with-rustore-api/api-authorization-token
 * 
 * RuStore API требует:
 * 1. keyId - ID ключа из RuStore Console
 * 2. timestamp - Текущее время в формате ISO 8601
 * 3. signature - Подпись, созданная с использованием SHA-512 и RSA
 * 
 * Токен (JWE) действителен 900 секунд (15 минут)
 */
object RuStoreAuthHelper {
    
    /**
     * Создание подписи для запроса токена
     * 
     * @param keyId ID ключа из RuStore Console
     * @param timestamp Время в формате ISO 8601
     * @return Подпись в формате Base64 или null при ошибке
     */
    fun createSignature(keyId: String, timestamp: String): String? {
        return try {
            val privateKey = loadPrivateKey() ?: return null
            
            // Создаем строку для подписи: keyId + timestamp
            val dataToSign = "$keyId$timestamp"
            
            // Подписываем данные с использованием SHA-512 и RSA
            val signature = Signature.getInstance("SHA512withRSA")
            signature.initSign(privateKey)
            signature.update(dataToSign.toByteArray())
            val signatureBytes = signature.sign()
            
            // Возвращаем подпись в формате Base64
            Base64.getEncoder().encodeToString(signatureBytes)
        } catch (e: Exception) {
            null
        }
    }
    
    /**
     * Получение текущего времени в формате ISO 8601
     */
    fun getCurrentTimestamp(): String {
        return DateTimeFormatter.ISO_INSTANT.format(Instant.now())
    }
    
    /**
     * Загрузка приватного ключа из конфигурации
     */
    private fun loadPrivateKey(): PrivateKey? {
        return try {
            val keyString = RuStoreConfig.PRIVATE_KEY
                .replace("-----BEGIN PRIVATE KEY-----", "")
                .replace("-----END PRIVATE KEY-----", "")
                .replace("\n", "")
                .replace(" ", "")
            
            val keyBytes = Base64.getDecoder().decode(keyString)
            val keySpec = PKCS8EncodedKeySpec(keyBytes)
            val keyFactory = KeyFactory.getInstance("RSA")
            keyFactory.generatePrivate(keySpec)
        } catch (e: Exception) {
            null
        }
    }
}

