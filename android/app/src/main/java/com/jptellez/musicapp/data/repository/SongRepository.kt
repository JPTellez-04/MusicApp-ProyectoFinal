package com.jptellez.musicapp.data.repository

import com.jptellez.musicapp.data.ApiResult
import com.jptellez.musicapp.data.remote.MusicApiService
import com.jptellez.musicapp.data.remote.dto.SongDto
import com.jptellez.musicapp.data.safeApiCall

class SongRepository(
    private val api: MusicApiService
) {
    suspend fun searchSongs(query: String): ApiResult<List<SongDto>> {
        val response = safeApiCall { api.searchSongs(query).data }
        return when (response){
            is ApiResult.Success -> ApiResult.Success(response.data)
            is ApiResult.Error -> response
        }
    }
}