package com.rustore.data.repository

import com.rustore.data.api.NetworkError
import com.rustore.data.api.NetworkErrorHandler
import com.rustore.data.api.RetrofitClient
import com.rustore.data.model.AgeRating
import com.rustore.data.model.App
import com.rustore.data.model.Category
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

sealed class RepositoryResult<out T> {
    data class Success<T>(val data: T) : RepositoryResult<T>()
    data class Error(val networkError: NetworkError) : RepositoryResult<Nothing>()
}

class AppRepository {
    private val apiService = RetrofitClient.apiService
    
    // Флаг для переключения между API и статическими данными
    // Для использования реального API RuStore:
    // 1. Установите useApi = true
    // 2. Получите токен доступа через RuStore Console (https://www.rustore.ru/developer)
    // 3. Вызовите RetrofitClient.setAccessToken("ваш_токен")
    private val useApi = true // API включен
    
    suspend fun getAllApps(): RepositoryResult<List<App>> = withContext(Dispatchers.IO) {
        try {
            if (useApi) {
                // Проверяем, что токен установлен (добавляется автоматически через interceptor)
                val token = getAuthToken()
                if (token == null) {
                    return@withContext RepositoryResult.Error(NetworkError.HttpError(401, "Токен не установлен"))
                }
                
                val response = apiService.getApps()
                val apps = response.products.map { it.toApp() }
                RepositoryResult.Success(apps)
            } else {
                RepositoryResult.Success(getStaticApps())
            }
        } catch (e: Exception) {
            val error = NetworkErrorHandler.handleError(e)
            // В случае ошибки возвращаем статические данные как fallback
            RepositoryResult.Success(getStaticApps())
        }
    }
    
    private suspend fun getAuthToken(): String? {
        // Получаем токен из RetrofitClient (установлен через RuStoreApiInitializer)
        return RetrofitClient.getAccessToken()
    }
    
    suspend fun getAppsByCategory(category: Category): RepositoryResult<List<App>> = withContext(Dispatchers.IO) {
        when (val result = getAllApps()) {
            is RepositoryResult.Success -> {
                RepositoryResult.Success(result.data.filter { it.category == category })
            }
            is RepositoryResult.Error -> result
        }
    }
    
    suspend fun getAppById(id: String): RepositoryResult<App?> = withContext(Dispatchers.IO) {
        try {
            if (useApi) {
                val token = getAuthToken()
                if (token == null) {
                    return@withContext RepositoryResult.Error(NetworkError.HttpError(401, "Токен не установлен"))
                }
                
                val appDto = apiService.getAppById(id)
                RepositoryResult.Success(appDto.toApp())
            } else {
                RepositoryResult.Success(getStaticApps().find { it.id == id })
            }
        } catch (e: Exception) {
            val error = NetworkErrorHandler.handleError(e)
            // Fallback на статические данные
            RepositoryResult.Success(getStaticApps().find { it.id == id })
        }
    }
    
    suspend fun getCategoriesWithCount(): RepositoryResult<Map<Category, Int>> = withContext(Dispatchers.IO) {
        try {
            if (useApi) {
                val token = getAuthToken()
                if (token == null) {
                    return@withContext RepositoryResult.Error(NetworkError.HttpError(401, "Токен не установлен"))
                }
                
                val response = apiService.getCategories()
                val categoriesMap = response.categories.mapNotNull { categoryDto ->
                    try {
                        val category = Category.valueOf(categoryDto.name.uppercase())
                        category to categoryDto.getCount()
                    } catch (e: IllegalArgumentException) {
                        null
                    }
                }.toMap()
                
                RepositoryResult.Success(categoriesMap)
            } else {
                // Fallback на статические данные
                val apps = getStaticApps()
                val categoriesMap = Category.entries.associateWith { category ->
                    apps.count { it.category == category }
                }
                RepositoryResult.Success(categoriesMap)
            }
        } catch (e: Exception) {
            val error = NetworkErrorHandler.handleError(e)
            // Fallback на статические данные
            val apps = getStaticApps()
            val categoriesMap = Category.entries.associateWith { category ->
                apps.count { it.category == category }
            }
            RepositoryResult.Success(categoriesMap)
        }
    }
    
    private fun getStaticApps(): List<App> = listOf(
        App(
            id = "1",
            name = "Сбербанк Онлайн",
            developer = "ПАО Сбербанк",
            category = Category.FINANCE,
            icon = "https://play-lh.googleusercontent.com/example1",
            shortDescription = "Банковское приложение для управления финансами",
            fullDescription = "Сбербанк Онлайн — это удобное приложение для управления вашими банковскими счетами. Платите за услуги, переводите деньги, открывайте вклады и многое другое.",
            ageRating = AgeRating.SIX_PLUS,
            screenshots = listOf(
                "https://play-lh.googleusercontent.com/screenshot1",
                "https://play-lh.googleusercontent.com/screenshot2",
                "https://play-lh.googleusercontent.com/screenshot3"
            ),
            apkUrl = "https://example.com/apps/sberbank.apk"
        ),
        App(
            id = "2",
            name = "Яндекс.Карты",
            developer = "Яндекс",
            category = Category.TRANSPORT,
            icon = "https://play-lh.googleusercontent.com/example2",
            shortDescription = "Навигация и карты с пробками",
            fullDescription = "Яндекс.Карты — это навигационное приложение с актуальной информацией о пробках, маршрутах и достопримечательностях. Построение маршрутов на автомобиле, общественном транспорте и пешком.",
            ageRating = AgeRating.ZERO_PLUS,
            screenshots = listOf(
                "https://play-lh.googleusercontent.com/screenshot4",
                "https://play-lh.googleusercontent.com/screenshot5"
            ),
            apkUrl = "https://example.com/apps/yandex-maps.apk"
        ),
        App(
            id = "3",
            name = "Госуслуги",
            developer = "Минцифры России",
            category = Category.GOVERNMENT,
            icon = "https://play-lh.googleusercontent.com/example3",
            shortDescription = "Государственные услуги онлайн",
            fullDescription = "Портал государственных услуг позволяет получать услуги в электронном виде, не выходя из дома. Запись к врачу, получение документов, оплата штрафов и многое другое.",
            ageRating = AgeRating.TWELVE_PLUS,
            screenshots = listOf(
                "https://play-lh.googleusercontent.com/screenshot6",
                "https://play-lh.googleusercontent.com/screenshot7",
                "https://play-lh.googleusercontent.com/screenshot8"
            ),
            apkUrl = "https://example.com/apps/gosuslugi.apk"
        ),
        App(
            id = "4",
            name = "Калькулятор",
            developer = "Android Tools",
            category = Category.TOOLS,
            icon = "https://play-lh.googleusercontent.com/example4",
            shortDescription = "Простой и удобный калькулятор",
            fullDescription = "Мощный калькулятор с поддержкой основных математических операций. Простой интерфейс и высокая точность вычислений.",
            ageRating = AgeRating.ZERO_PLUS,
            screenshots = listOf(
                "https://play-lh.googleusercontent.com/screenshot9"
            ),
            apkUrl = "https://example.com/apps/calculator.apk"
        ),
        App(
            id = "5",
            name = "Танки Онлайн",
            developer = "Game Studio",
            category = Category.GAMES,
            icon = "https://play-lh.googleusercontent.com/example5",
            shortDescription = "Многопользовательская игра про танки",
            fullDescription = "Захватывающая многопользовательская игра, где вы управляете танком и сражаетесь с другими игроками. Разнообразные карты, модификации танков и турниры.",
            ageRating = AgeRating.TWELVE_PLUS,
            screenshots = listOf(
                "https://play-lh.googleusercontent.com/screenshot10",
                "https://play-lh.googleusercontent.com/screenshot11",
                "https://play-lh.googleusercontent.com/screenshot12",
                "https://play-lh.googleusercontent.com/screenshot13"
            ),
            apkUrl = "https://example.com/apps/tanks.apk"
        ),
        App(
            id = "6",
            name = "ВТБ Онлайн",
            developer = "Банк ВТБ",
            category = Category.FINANCE,
            icon = "https://play-lh.googleusercontent.com/example6",
            shortDescription = "Банковское приложение ВТБ",
            fullDescription = "Официальное приложение банка ВТБ для управления счетами, картами и вкладами. Безопасные переводы, оплата услуг и контроль расходов.",
            ageRating = AgeRating.SIX_PLUS,
            screenshots = listOf(
                "https://play-lh.googleusercontent.com/screenshot14",
                "https://play-lh.googleusercontent.com/screenshot15"
            ),
            apkUrl = "https://example.com/apps/vtb.apk"
        )
    )
}
