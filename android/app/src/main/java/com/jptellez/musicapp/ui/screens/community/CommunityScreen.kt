package com.jptellez.musicapp.ui.screens.community

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jptellez.musicapp.data.remote.dto.CommunityUserDto
import com.jptellez.musicapp.ui.components.AppScaffold
import com.jptellez.musicapp.ui.components.BottomNavTab
import com.jptellez.musicapp.ui.components.EmptyView
import com.jptellez.musicapp.ui.components.ErrorView
import com.jptellez.musicapp.ui.components.LoadingView
import com.jptellez.musicapp.ui.components.UserCard
import com.jptellez.musicapp.ui.theme.MusicAppTheme

@Composable
fun CommunityScreen(
    viewModel: CommunityViewModel,
    onTabSelected: (BottomNavTab) -> Unit,
    onUserClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    CommunityContent(
        uiState = uiState,
        onTabSelected = onTabSelected,
        onUserClick = onUserClick,
        onRefresh = viewModel::loadUsers,
        onLoadMore = viewModel::loadNextPage,
        modifier = modifier
    )
}

@Composable
fun CommunityContent(
    uiState: CommunityUiState,
    onTabSelected: (BottomNavTab) -> Unit,
    onUserClick: (Int) -> Unit,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    modifier: Modifier = Modifier
) {
    AppScaffold(
        modifier = modifier,
        title = "Comunidad",
        selectedTab = BottomNavTab.COMMUNITY,
        onTabSelected = onTabSelected,
        showBottomBar = true,
        topBarActions = {
            IconButton(
                onClick = onRefresh,
                enabled = !uiState.isLoading
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Actualizar comunidad"
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                uiState.isLoading && uiState.users.isEmpty() -> {
                    LoadingView(modifier = Modifier.fillMaxSize())
                }

                uiState.errorMessage != null && uiState.users.isEmpty() -> {
                    ErrorView(
                        message = uiState.errorMessage,
                        onRetry = onRefresh,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                uiState.users.isEmpty() -> {
                    EmptyView(
                        message = "Todavía no hay usuarios en la comunidad.",
                        modifier = Modifier.fillMaxSize()
                    )
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = uiState.users,
                            key = { it.id }
                        ) { user ->
                            UserCard(
                                name = user.name,
                                favoritesCount = user.favorites_count,
                                onClick = { onUserClick(user.id) }
                            )
                        }

                        if (uiState.isLoadingMore) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(28.dp))
                                }
                            }
                        } else if (uiState.loadMoreError != null) {
                            item {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = uiState.loadMoreError,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                    TextButton(onClick = onLoadMore) {
                                        Text(text = "Reintentar")
                                    }
                                }
                            }
                        } else if (uiState.canLoadMore) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    OutlinedButton(onClick = onLoadMore) {
                                        Text(text = "Cargar más")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "Community - Claro")
@Composable
private fun CommunityScreenPreview() {
    MusicAppTheme {
        CommunityContent(
            uiState = CommunityUiState(
                isLoading = false,
                users = listOf(
                    CommunityUserDto(id = 1, name = "Juan Pablo", favorites_count = 67),
                    CommunityUserDto(id = 2, name = "Miguel Ángel", favorites_count = 12),
                    CommunityUserDto(id = 3, name = "Maximiliano Miranda", favorites_count = 51)
                ),
                currentPage = 1,
                lastPage = 2
            ),
            onTabSelected = {},
            onUserClick = {},
            onRefresh = {},
            onLoadMore = {}
        )
    }
}

@Preview(showBackground = true, name = "Community - Oscuro")
@Composable
private fun CommunityScreenDarkPreview() {
    MusicAppTheme(darkTheme = true) {
        CommunityContent(
            uiState = CommunityUiState(
                isLoading = false,
                users = listOf(
                    CommunityUserDto(id = 1, name = "Juan Pablo", favorites_count = 67),
                    CommunityUserDto(id = 2, name = "Miguel Ángel", favorites_count = 12),
                    CommunityUserDto(id = 3, name = "Maximiliano Miranda", favorites_count = 51)
                )
            ),
            onTabSelected = {},
            onUserClick = {},
            onRefresh = {},
            onLoadMore = {}
        )
    }
}