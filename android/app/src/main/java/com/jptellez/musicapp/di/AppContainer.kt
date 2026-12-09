package com.jptellez.musicapp.di

import android.content.Context
import com.jptellez.musicapp.data.local.TokenManager
import com.jptellez.musicapp.data.remote.NetworkModule
import com.jptellez.musicapp.data.repository.AuthRepository
import com.jptellez.musicapp.data.repository.CommunityRepository
import com.jptellez.musicapp.data.repository.FavoriteRepository
import com.jptellez.musicapp.data.repository.ProfileRepository
import com.jptellez.musicapp.data.repository.SongRepository

class AppContainer(context: Context) {
    val tokenManager = TokenManager(context)

    private val api = NetworkModule.createApi(tokenManager)

    val authRepository = AuthRepository(api, tokenManager)
    val songRepository = SongRepository(api)
    val favoriteRepository = FavoriteRepository(api)
    val profileRepository = ProfileRepository(api)
    val communityRepository = CommunityRepository(api)
}