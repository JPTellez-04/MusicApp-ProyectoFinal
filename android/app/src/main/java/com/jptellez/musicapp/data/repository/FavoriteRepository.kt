package com.jptellez.musicapp.data.repository

import com.jptellez.musicapp.data.ApiResult
import com.jptellez.musicapp.data.remote.MusicApiService
import com.jptellez.musicapp.data.remote.dto.FavoriteRequest
import com.jptellez.musicapp.data.remote.dto.MessageResponse
import com.jptellez.musicapp.data.remote.dto.SongDto
import com.jptellez.musicapp.data.safeApiCall

class FavoriteRepository(
    private val api: MusicApiService
) {
    suspend fun getFavorites(): ApiResult<List<SongDto>> {
        val response = safeApiCall { api.getFavorites().data }
        return when (response){
            is ApiResult.Success -> ApiResult.Success(response.data)
            is ApiResult.Error -> response
        }
    }

    suspend fun addFavorite(body: FavoriteRequest): ApiResult<SongDto> {
        val response = safeApiCall { api.addFavorite(body).data }
        return when (response){
            is ApiResult.Success -> ApiResult.Success(response.data)
            is ApiResult.Error -> response
        }
    }

    suspend fun removeFavorite(musicbrainzId: String): ApiResult<MessageResponse> {
        val response = safeApiCall { api.removeFavorite(musicbrainzId) }
        return when (response){
            is ApiResult.Success -> ApiResult.Success(response.data)
            is ApiResult.Error -> response
        }
    }
}