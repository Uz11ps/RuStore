package com.rustore.util

import com.rustore.data.api.RetrofitClient

/**
 * Конфигурация для работы с RuStore API
 * 
 * ИНСТРУКЦИЯ ПО НАСТРОЙКЕ:
 * 
 * 1. Зарегистрируйтесь в RuStore Console для разработчиков:
 *    https://www.rustore.ru/developer
 * 
 * 2. Создайте приложение в консоли и получите:
 *    - client_id
 *    - client_secret
 * 
 * 3. Получите токен доступа через OAuth 2.0:
 *    Используйте AuthService для получения токена или получите его вручную
 * 
 * 4. Установите токен:
 *    RetrofitClient.setAccessToken("ваш_токен_доступа")
 * 
 * 5. В AppRepository установите useApi = true
 * 
 * ПРИМЕЧАНИЕ: Для тестирования можно использовать статические данные,
 * установив useApi = false в AppRepository
 */
object ApiConfig {
    // Пример настройки токена (замените на реальные значения)
    fun initializeApi(clientId: String, clientSecret: String) {
        // Здесь можно реализовать автоматическое получение токена
        // через AuthService
    }
    
    // Установка токена вручную
    fun setAccessToken(token: String) {
        RetrofitClient.setAccessToken(token)
    }
}

