package com.jptellez.musicapp.data.remote

import com.jptellez.musicapp.data.remote.dto.AuthDataDto
import com.jptellez.musicapp.data.remote.dto.AuthResponse
import com.jptellez.musicapp.data.remote.dto.CommunityUserDetailDto
import com.jptellez.musicapp.data.remote.dto.CommunityUserDto
import com.jptellez.musicapp.data.remote.dto.DataResponse
import com.jptellez.musicapp.data.remote.dto.FavoriteRequest
import com.jptellez.musicapp.data.remote.dto.LoginRequest
import com.jptellez.musicapp.data.remote.dto.MessageResponse
import com.jptellez.musicapp.data.remote.dto.PageResponse
import com.jptellez.musicapp.data.remote.dto.RegisterRequest
import com.jptellez.musicapp.data.remote.dto.SongDto
import com.jptellez.musicapp.data.remote.dto.UpdateProfileRequest
import com.jptellez.musicapp.data.remote.dto.UserDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface MusicApiService {

    // ---- Autenticación ----

    @POST("register")
    suspend fun register(
        @Body body: RegisterRequest
    ): AuthResponse

    @POST("login")
    suspend fun login(
        @Body body: LoginRequest
    ): AuthResponse

    @POST("logout")
    suspend fun logout(): MessageResponse

    // ---- Canciones ----

    @GET("songs/search")
    suspend fun searchSongs(
        @Query("q") query: String
    ): DataResponse<List<SongDto>>

    // ---- Favoritos propios ----

    @GET("favorites")
    suspend fun getFavorites(): DataResponse<List<SongDto>>

    @POST("favorites")
    suspend fun addFavorite(
        @Body body: FavoriteRequest
    ): DataResponse<SongDto>

    @DELETE("favorites/{musicbrainzId}")
    suspend fun removeFavorite(
        @Path("musicbrainzId") musicbrainzId: String
    ): MessageResponse

    // ---- Perfil propio ----

    @GET("profile")
    suspend fun getProfile(): DataResponse<UserDto>

    @PATCH("profile")
    suspend fun updateProfile(
        @Body body: UpdateProfileRequest
    ): DataResponse<UserDto>

    // ---- Comunidad ----

    @GET("users")
    suspend fun getCommunityUsers(
        @Query("page") page: Int = 1
    ): PageResponse<CommunityUserDto>

    @GET("users/{userId}")
    suspend fun getCommunityUser(
        @Path("userId") userId: Int
    ): DataResponse<CommunityUserDetailDto>
}