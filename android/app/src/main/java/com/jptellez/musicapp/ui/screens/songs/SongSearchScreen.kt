package com.jptellez.musicapp.ui.screens.songs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jptellez.musicapp.data.remote.dto.SongDto
import com.jptellez.musicapp.ui.components.AppScaffold
import com.jptellez.musicapp.ui.components.BottomNavTab
import com.jptellez.musicapp.ui.components.EmptyView
import com.jptellez.musicapp.ui.components.ErrorView
import com.jptellez.musicapp.ui.components.LoadingView
import com.jptellez.musicapp.ui.components.SongCard
import com.jptellez.musicapp.viewmodels.SongSearchViewModel

@Composable
fun SongSearchScreen(
    viewModel: SongSearchViewModel,
    onSongClick: (SongDto) -> Unit,
    onTabSelected: (BottomNavTab) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refreshFavorites()
    }

    AppScaffold(
        title = "Buscar",
        selectedTab = BottomNavTab.SEARCH,
        onTabSelected = onTabSelected
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            OutlinedTextField(
                value = uiState.query,
                onValueChange = viewModel::onQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                placeholder = { Text("Buscar canción o artista...") },
                singleLine = true,
                leadingIcon = {
                    IconButton(onClick = {
                        focusManager.clearFocus()
                        viewModel.search()
                    }) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Buscar"
                        )
                    }
                },
                trailingIcon = {
                    if (uiState.query.isNotEmpty()) {
                        IconButton(onClick = viewModel::clearQuery) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "Limpiar búsqueda"
                            )
                        }
                    }
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(
                    onSearch = {
                        focusManager.clearFocus()
                        viewModel.search()
                    }
                )
            )

            when {
                uiState.isLoading -> {
                    LoadingView(message = "Buscando canciones...")
                }

                uiState.errorMessage != null -> {
                    ErrorView(
                        message = uiState.errorMessage!!,
                        onRetry = viewModel::search
                    )
                }

                !uiState.hasSearched && uiState.songs.isEmpty() -> {
                    EmptyView(
                        title = "Explora música",
                        message = "Escribe el título de una canción o el nombre de un artista.",
                        icon = Icons.Default.Search
                    )
                }

                uiState.hasSearched && uiState.songs.isEmpty() -> {
                    EmptyView(
                        title = "Sin resultados",
                        message = "No encontramos canciones para \"${uiState.query}\"."
                    )
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            bottom = 16.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(
                            items = uiState.songs,
                            key = { it.musicbrainz_id }
                        ) { song ->
                            SongCard(
                                title = song.title,
                                artist = song.artist,
                                album = song.album,
                                coverUrl = song.cover_url,
                                isFavorite = song.musicbrainz_id in uiState.favoriteIds,
                                onFavoriteClick = { viewModel.toggleFavorite(song) },
                                onClick = { onSongClick(song) }
                            )
                        }
                    }
                }
            }
        }
    }
}