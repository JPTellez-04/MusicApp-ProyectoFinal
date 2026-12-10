package com.jptellez.musicapp.ui.screens.favorites

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jptellez.musicapp.data.remote.dto.SongDto
import com.jptellez.musicapp.ui.components.AppScaffold
import com.jptellez.musicapp.ui.components.BottomNavTab
import com.jptellez.musicapp.ui.components.ConfirmDialog
import com.jptellez.musicapp.ui.components.EmptyView
import com.jptellez.musicapp.ui.components.ErrorView
import com.jptellez.musicapp.ui.components.LoadingView
import com.jptellez.musicapp.ui.components.SongCard
import com.jptellez.musicapp.viewmodels.FavoritesViewModel

@Composable
fun FavoritesScreen(
    viewModel: FavoritesViewModel,
    onSongClick: (SongDto) -> Unit,
    onTabSelected: (BottomNavTab) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.loadFavorites()
    }

    if (uiState.songToRemove != null) {
        ConfirmDialog(
            title = "Quitar de favoritos",
            message = "¿Seguro que deseas eliminar \"${uiState.songToRemove!!.title}\" de tus favoritos?",
            confirmText = "Quitar",
            isDestructive = true,
            onConfirm = viewModel::confirmRemoveFavorite,
            onDismiss = viewModel::dismissRemoveDialog
        )
    }

    AppScaffold(
        title = "Favoritos",
        selectedTab = BottomNavTab.FAVORITES,
        onTabSelected = onTabSelected
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                uiState.isLoading -> {
                    LoadingView(message = "Cargando tus favoritos...")
                }

                uiState.errorMessage != null -> {
                    ErrorView(
                        message = uiState.errorMessage!!,
                        onRetry = viewModel::loadFavorites
                    )
                }

                uiState.favorites.isEmpty() -> {
                    EmptyView(
                        title = "Sin favoritos aún",
                        message = "Las canciones que guardes aparecerán aquí.",
                        icon = Icons.Default.FavoriteBorder,
                        actionLabel = "Ir a buscar",
                        onAction = { onTabSelected(BottomNavTab.SEARCH) }
                    )
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(
                            items = uiState.favorites,
                            key = { it.musicbrainz_id }
                        ) { song ->
                            SongCard(
                                title = song.title,
                                artist = song.artist,
                                album = song.album,
                                coverUrl = song.cover_url,
                                isFavorite = true,
                                onFavoriteClick = { viewModel.requestRemoveFavorite(song) },
                                onClick = { onSongClick(song) }
                            )
                        }
                    }
                }
            }
        }
    }
}