package com.ponsiv.core.util

sealed class AppError(message: String) : Exception(message) {
    object NotFound : AppError("El recurso solicitado no existe.")
    object InvalidCredentials : AppError("Email o contraseña incorrectos.")
    object EmailAlreadyUsed : AppError("Ese email ya está registrado.")
    object DecodingFailed : AppError("No se pudo decodificar la respuesta.")
    object PersistenceFailed : AppError("No se pudieron guardar los datos.")
    object MissingSession : AppError("Debes iniciar sesión para continuar.")
    object MissingUser : AppError("El usuario no está disponible.")
    object Cancelled : AppError("La operación se canceló.")
    object BrandNotFound : AppError("No encontramos una marca con esas credenciales.")
    data class Underlying(val error: Throwable) :
        AppError(error.message ?: "Error desconocido")
}
