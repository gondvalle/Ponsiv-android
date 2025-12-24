package com.ponsiv.core.util

sealed class AppError : Exception() {
    data class Network(override val message: String) : AppError()
    data class Server(val code: Int, override val message: String) : AppError()
    data class Authentication(override val message: String) : AppError()
    data class Validation(override val message: String) : AppError()
    data class NotFound(override val message: String) : AppError()
    data class Unknown(override val message: String) : AppError()

    companion object {
        fun fromThrowable(throwable: Throwable): AppError {
            return when (throwable) {
                is AppError -> throwable
                is java.net.UnknownHostException -> Network("Sin conexión a Internet")
                is java.net.SocketTimeoutException -> Network("Tiempo de espera agotado")
                else -> Unknown(throwable.message ?: "Error desconocido")
            }
        }
    }
}
