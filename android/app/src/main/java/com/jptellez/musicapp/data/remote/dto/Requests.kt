package com.jptellez.musicapp.data.remote.dto

data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String,
    val password_confirmation: String
)

data class FavoriteRequest(
    val musicbrainz_id: String,
    val title: String,
    val artist: String,
    val album: String?,
    val cover_url: String?
)

data class UpdateProfileRequest(
    val name: String? = null,
    val email: String? = null
)