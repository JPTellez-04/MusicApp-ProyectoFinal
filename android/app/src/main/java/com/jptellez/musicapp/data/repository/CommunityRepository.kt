package com.jptellez.musicapp.data.repository

import com.jptellez.musicapp.data.ApiResult
import com.jptellez.musicapp.data.remote.MusicApiService
import com.jptellez.musicapp.data.remote.dto.CommunityUserDetailDto
import com.jptellez.musicapp.data.remote.dto.CommunityUserDto
import com.jptellez.musicapp.data.remote.dto.PageResponse
import com.jptellez.musicapp.data.safeApiCall

class CommunityRepository(
    private val api: MusicApiService
) {
    suspend fun getCommunityUsers(
        page: Int = 1
    ): ApiResult<PageResponse<CommunityUserDto>> {
        val response = safeApiCall { api.getCommunityUsers(page) }

        return when (response) {
            is ApiResult.Success -> ApiResult.Success(response.data)
            is ApiResult.Error -> response
        }
    }

    suspend fun getCommunityUser(
        userId: Int
    ): ApiResult<CommunityUserDetailDto> {
        val response = safeApiCall { api.getCommunityUser(userId).data }

        return when (response) {
            is ApiResult.Success -> ApiResult.Success(response.data)
            is ApiResult.Error -> response
        }
    }
}