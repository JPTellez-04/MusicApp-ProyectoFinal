package com.jptellez.musicapp.data.repository

import com.jptellez.musicapp.data.ApiResult
import com.jptellez.musicapp.data.remote.MusicApiService
import com.jptellez.musicapp.data.remote.dto.LoginRequest
import com.jptellez.musicapp.data.remote.dto.RegisterRequest
import com.jptellez.musicapp.data.safeApiCall
import com.jptellez.musicapp.data.local.TokenManager
import com.jptellez.musicapp.data.remote.dto.UserDto

class AuthRepository(
    private val api: MusicApiService,
    private val tokenManager: TokenManager
) {
    suspend fun login(body: LoginRequest): ApiResult<UserDto> {
        val response = safeApiCall { api.login(body).data}
        if(response is ApiResult.Success){
            tokenManager.saveSession(
                token = response.data.access_token,
                userId = response.data.user.id
            )
        }
        return when (response) {
            is ApiResult.Success -> ApiResult.Success(response.data.user)
            is ApiResult.Error -> response
        }
    }
    suspend fun register(body: RegisterRequest): ApiResult<UserDto>{
        val response = safeApiCall {api.register(body).data}

        if(response is ApiResult.Success) {
            tokenManager.saveSession(
                token = response.data.access_token,
                userId = response.data.user.id
            )
        }
        return when (response){
            is ApiResult.Success -> ApiResult.Success(response.data.user)
            is ApiResult.Error -> response
        }
    }

    suspend fun logout() = safeApiCall {
        val response = api.logout()
        tokenManager.clearSession()
        response
    }
}