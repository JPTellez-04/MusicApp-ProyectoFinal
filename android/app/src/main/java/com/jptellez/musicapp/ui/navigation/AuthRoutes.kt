package com.jptellez.musicapp.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object Splash : NavKey

@Serializable
data object Login : NavKey

@Serializable
data object Register : NavKey

@Serializable
data object Search : NavKey

@Serializable
data object Favorites : NavKey

@Serializable
data object Community : NavKey

@Serializable
data object Profile : NavKey

@Serializable
data class UserFavorites(val userId: Int) : NavKey

@Serializable
data class SongDetail(
    val musicbrainzId: String,
    val title: String,
    val artist: String,
    val album: String? = null,
    val releaseDate: String? = null,
    val coverUrl: String? = null
) : NavKey