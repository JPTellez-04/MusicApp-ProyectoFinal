package com.jptellez.musicapp.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation3.runtime.NavKey

enum class TopLevelDestination(
    val key: NavKey,
    val label: String,
    val icon: ImageVector
) {
    SEARCH(Search, "Buscar", Icons.Outlined.Search),
    FAVORITES(Favorites, "Favoritos", Icons.Outlined.FavoriteBorder),
    COMMUNITY(Community, "Comunidad", Icons.Outlined.AccountCircle),
    PROFILE(Profile, "Perfil", Icons.Outlined.Person)
}