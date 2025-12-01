package com.rustore.data.api

import com.rustore.data.api.dto.AppDto
import com.rustore.data.api.dto.CategoryDto
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Сервис для работы с RuStore API
 * 
 * Документация API:
 * - https://www.rustore.ru/help/work-with-rustore-api
 * - https://www.rustore.ru/help/work-with-rustore-api/api-product-catalog
 * - https://www.rustore.ru/help/work-with-rustore-api/api-authorization-token
 */
interface ApiService {
    /**
     * Получение списка приложений из каталога
     * Эндпоинт: GET /api/v2/apps
     * Документация: https://www.rustore.ru/help/work-with-rustore-api/api-product-catalog
     * Токен авторизации добавляется автоматически через authInterceptor
     */
    @GET("apps")
    suspend fun getApps(
        @Query("q") query: String? = null,
        @Query("category") category: String? = null,
        @Query("sort") sort: String? = null,
        @Query("limit") limit: Int? = null,
        @Query("offset") offset: Int? = null
    ): ProductsResponse
    
    /**
     * Получение информации о конкретном приложении
     * Токен авторизации добавляется автоматически через authInterceptor
     */
    @GET("apps/{id}")
    suspend fun getAppById(
        @Path("id") id: String
    ): AppDto
    
    /**
     * Получение списка категорий
     * Токен авторизации добавляется автоматически через authInterceptor
     */
    @GET("categories")
    suspend fun getCategories(): CategoriesResponse
}

/**
 * Ответ API со списком продуктов
 */
data class ProductsResponse(
    val products: List<AppDto>,
    val total: Int,
    val limit: Int,
    val offset: Int
)

/**
 * Ответ API со списком категорий
 */
data class CategoriesResponse(
    val categories: List<CategoryDto>
)

