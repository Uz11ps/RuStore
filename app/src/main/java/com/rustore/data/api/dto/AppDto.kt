package com.rustore.data.api.dto

import com.rustore.data.model.AgeRating
import com.rustore.data.model.App
import com.rustore.data.model.Category
import com.google.gson.annotations.SerializedName

/**
 * DTO для приложения из RuStore API
 * Структура может отличаться от реального API - проверьте документацию:
 * https://www.rustore.ru/help/work-with-rustore-api/api-product-catalog
 */
data class AppDto(
    val id: String,
    val name: String,
    val developer: String? = null,
    val developerName: String? = null, // Альтернативное поле
    val category: String? = null,
    val categoryId: String? = null, // Альтернативное поле
    val icon: String? = null,
    val iconUrl: String? = null, // Альтернативное поле
    val shortDescription: String? = null,
    val description: String? = null, // Альтернативное поле
    val fullDescription: String? = null,
    val ageRating: String? = null,
    val ageLimit: String? = null, // Альтернативное поле
    val screenshots: List<String>? = null,
    val screenshotUrls: List<String>? = null, // Альтернативное поле
    val apkUrl: String? = null,
    val downloadUrl: String? = null, // Альтернативное поле
    val packageName: String? = null
) {
    fun toApp(): App {
        // Маппинг с обработкой различных вариантов полей API
        val categoryEnum = try {
            when {
                category != null -> Category.valueOf(category.uppercase())
                categoryId != null -> Category.valueOf(categoryId.uppercase())
                else -> Category.TOOLS // Значение по умолчанию
            }
        } catch (e: IllegalArgumentException) {
            Category.TOOLS
        }
        
        val ageRatingEnum = try {
            when {
                ageRating != null -> AgeRating.valueOf(ageRating.uppercase().replace("-", "_"))
                ageLimit != null -> AgeRating.valueOf(ageLimit.uppercase().replace("-", "_"))
                else -> AgeRating.ZERO_PLUS
            }
        } catch (e: IllegalArgumentException) {
            AgeRating.ZERO_PLUS
        }
        
        return App(
            id = id,
            name = name,
            developer = developer ?: developerName ?: "Неизвестный разработчик",
            category = categoryEnum,
            icon = icon ?: iconUrl ?: "",
            shortDescription = shortDescription ?: description ?: "",
            fullDescription = fullDescription ?: description ?: shortDescription ?: "",
            ageRating = ageRatingEnum,
            screenshots = screenshots ?: screenshotUrls ?: emptyList(),
            apkUrl = apkUrl ?: downloadUrl
        )
    }
}

/**
 * DTO для категории из RuStore API
 */
data class CategoryDto(
    val id: String? = null,
    val name: String,
    @SerializedName("displayName") val displayNameValue: String? = null, // Маппится из поля "displayName" API
    val appCount: Int? = null,
    val productCount: Int? = null // Альтернативное поле
) {
    fun getDisplayName(): String = displayNameValue ?: name
    
    fun getCount(): Int = appCount ?: productCount ?: 0
}

