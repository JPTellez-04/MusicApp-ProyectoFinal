package com.jptellez.musicapp.ui.screens.community

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jptellez.musicapp.data.remote.dto.CommunityUserDto
import com.jptellez.musicapp.data.remote.dto.SongDto
import com.jptellez.musicapp.ui.components.AppScaffold
import com.jptellez.musicapp.ui.components.EmptyView
import com.jptellez.musicapp.ui.components.ErrorView
import com.jptellez.musicapp.ui.components.LoadingView
import com.jptellez.musicapp.ui.components.SongCard
import com.jptellez.musicapp.ui.theme.MusicAppTheme

@Composable
fun UserFavoritesScreen(
    viewModel: UserFavoritesViewModel,
    onNavigateBack: () -> Unit,
    onSongClick: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    UserFavoritesContent(
        uiState = uiState,
        onNavigateBack = onNavigateBack,
        onSongClick = onSongClick,
        onRetry = viewModel::loadUserFavorites,
        modifier = modifier
    )
}

@Composable
fun UserFavoritesContent(
    uiState: UserFavoritesUiState,
    onNavigateBack: () -> Unit,
    onSongClick: (String) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val screenTitle = uiState.user?.let { "Favoritos de ${it.name}" } ?: "Favoritos"

    AppScaffold(
        modifier = modifier,
        title = screenTitle,
        showBottomBar = false,
        onNavigateBack = onNavigateBack
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                uiState.isLoading -> {
                    LoadingView(modifier = Modifier.fillMaxSize())
                }

                uiState.errorMessage != null -> {
                    ErrorView(
                        message = uiState.errorMessage,
                        onRetry = onRetry,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                uiState.favorites.isEmpty() -> {
                    val emptyText = uiState.user?.let {
                        "${it.name} aún no tiene canciones favoritas."
                    } ?: "Este usuario aún no tiene canciones favoritas."

                    EmptyView(
                        message = emptyText,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                else -> {
                    val totalFavorites = uiState.user?.favorites_count ?: uiState.favorites.size
                    val subtitle = if (totalFavorites == 1) {
                        "1 canción favorita"
                    } else {
                        "$totalFavorites canciones favoritas"
                    }

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 4.dp)
                            ) {
                                Text(
                                    text = subtitle,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        items(
                            items = uiState.favorites,
                            key = { it.musicbrainz_id }
                        ) { song ->
                            SongCard(
                                title = song.title,
                                artist = song.artist,
                                album = song.album,
                                coverUrl = song.cover_url,
                                isFavorite = false,
                                showFavoriteButton = false,
                                onFavoriteClick = {},
                                onClick = { onSongClick(song.musicbrainz_id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "UserFavorites - Claro")
@Composable
private fun UserFavoritesScreenPreview() {
    MusicAppTheme {
        UserFavoritesContent(
            uiState = UserFavoritesUiState(
                isLoading = false,
                user = CommunityUserDto(id = 1, name = "Juan Pablote", favorites_count = 2),
                favorites = listOf(
                    SongDto(
                        musicbrainz_id = "mb-1",
                        title = "Welcome to the Black Parade",
                        artist = "My Chemical Romance",
                        album = "The Black Parade",
                        release_date = "2006-10-23",
                        cover_url = null
                    ),
                    SongDto(
                        musicbrainz_id = "mb-2",
                        title = "Helena",
                        artist = "My Chemical Romance",
                        album = "Three Cheers for Sweet Revenge",
                        release_date = "2004-06-08",
                        cover_url = null
                    )
                )
            ),
            onNavigateBack = {},
            onSongClick = {},
            onRetry = {}
        )
    }
}

@Preview(showBackground = true, name = "UserFavorites - Oscuro")
@Composable
private fun UserFavoritesScreenDarkPreview() {
    MusicAppTheme(darkTheme = true) {
        UserFavoritesContent(
            uiState = UserFavoritesUiState(
                isLoading = false,
                user = CommunityUserDto(id = 1, name = "Juan Pablote", favorites_count = 1),
                favorites = listOf(
                    SongDto(
                        musicbrainz_id = "mb-1",
                        title = "Welcome to the Black Parade",
                        artist = "My Chemical Romance",
                        album = "The Black Parade",
                        release_date = "2006-10-23",
                        cover_url = null
                    ),
                    SongDto(
                        musicbrainz_id = "mb-2",
                        title = "Helena",
                        artist = "My Chemical Romance",
                        album = "Three Cheers for Sweet Revenge",
                        release_date = "2004-06-08",
                        cover_url = null
                    )
                )
            ),
            onNavigateBack = {},
            onSongClick = {},
            onRetry = {}
        )
    }
}