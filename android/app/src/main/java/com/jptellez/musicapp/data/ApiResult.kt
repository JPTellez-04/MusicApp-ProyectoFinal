package com.jptellez.musicapp.data

import retrofit2.HttpException
import java.io.IOException

sealed interface ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>

    data class Error(
        val message: String,
        val code: Int? = null
    ) : ApiResult<Nothing>
}

suspend fun <T> safeApiCall(
    call: suspend () -> T
): ApiResult<T> {
    return try {
        ApiResult.Success(call())
    } catch (error: HttpException) {
        ApiResult.Error(
            message = "Error del servidor (${error.code()})",
            code = error.code()
        )
    } catch (error: IOException) {
        ApiResult.Error("No se pudo conectar con el servidor.")
    } catch (error: Exception) {
        ApiResult.Error(error.message ?: "Ocurrió un error inesperado.")
    }
}