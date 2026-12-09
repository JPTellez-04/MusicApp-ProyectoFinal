package com.jptellez.musicapp.data.remote.dto

data class SongDto(
    val musicbrainz_id: String,
    val title: String,
    val artist: String,
    val album: String?,
    val release_date: String?,
    val cover_url: String?
)

data class DataResponse<T>(
    val data: T
)

data class PageResponse<T>(
    val data: List<T>,
    val meta: PageMeta
)

data class PageMeta(
    val current_page: Int,
    val last_page: Int,
    val total: Int
)

data class UserDto(
    val id: Int,
    val name: String,
    val email: String
)

data class AuthDataDto(
    val user: UserDto,
    val access_token: String
)

data class AuthResponse(
    val data: AuthDataDto
)

data class MessageResponse(
    val message: String
)

data class CommunityUserDto(
    val id: Int,
    val name: String,
    val favorites_count: Int
)

data class CommunityUserDetailDto(
    val user: CommunityUserDto,
    val favorites: List<SongDto>,
    val meta: PageMeta
)