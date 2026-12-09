package com.jptellez.musicapp.data.repository

import com.jptellez.musicapp.data.ApiResult
import com.jptellez.musicapp.data.remote.MusicApiService
import com.jptellez.musicapp.data.remote.dto.UpdateProfileRequest
import com.jptellez.musicapp.data.remote.dto.UserDto
import com.jptellez.musicapp.data.safeApiCall

class ProfileRepository(
    private val api: MusicApiService
) {
    suspend fun getProfile(): ApiResult<UserDto> {
        val response = safeApiCall {api.getProfile().data }

        return when (response) {
            is ApiResult.Success -> ApiResult.Success(response.data)
            is ApiResult.Error -> response
        }
    }

    suspend fun updateProfile(
        body: UpdateProfileRequest
    ): ApiResult<UserDto> {
        val response = safeApiCall { api.updateProfile(body).data }

        return when (response) {
            is ApiResult.Success -> ApiResult.Success(response.data)
            is ApiResult.Error -> response
        }
    }
}