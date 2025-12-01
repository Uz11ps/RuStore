package com.rustore.data.api

import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLException

sealed class NetworkError {
    data class HttpError(val code: Int, val message: String) : NetworkError()
    object NoInternet : NetworkError()
    object Timeout : NetworkError()
    object Unknown : NetworkError()
}

object NetworkErrorHandler {
    fun handleError(throwable: Throwable): NetworkError {
        return when (throwable) {
            is UnknownHostException -> NetworkError.NoInternet
            is SocketTimeoutException -> NetworkError.Timeout
            is SSLException -> NetworkError.Unknown
            is IOException -> {
                if (throwable.message?.contains("Unable to resolve host") == true) {
                    NetworkError.NoInternet
                } else {
                    NetworkError.Unknown
                }
            }
            is retrofit2.HttpException -> {
                NetworkError.HttpError(
                    code = throwable.code(),
                    message = throwable.message()
                )
            }
            else -> NetworkError.Unknown
        }
    }
    
    fun getErrorMessage(error: NetworkError): String {
        return when (error) {
            is NetworkError.HttpError -> {
                when (error.code) {
                    500 -> "Ошибка сервера (500). Попробуйте позже."
                    404 -> "Данные не найдены (404)."
                    403 -> "Доступ запрещен (403)."
                    401 -> "Требуется авторизация (401)."
                    else -> "Ошибка сети: ${error.code}. ${error.message}"
                }
            }
            NetworkError.NoInternet -> "Нет подключения к интернету. Проверьте соединение."
            NetworkError.Timeout -> "Превышено время ожидания. Проверьте соединение."
            NetworkError.Unknown -> "Неизвестная ошибка сети. Попробуйте позже."
        }
    }
}

