package com.jptellez.musicapp.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.jptellez.musicapp.data.remote.dto.SongDto
import com.jptellez.musicapp.di.AppContainer
import com.jptellez.musicapp.ui.components.BottomNavTab
import com.jptellez.musicapp.ui.screens.auth.LoginScreen
import com.jptellez.musicapp.ui.screens.auth.RegisterScreen
import com.jptellez.musicapp.ui.screens.auth.SplashScreen
import com.jptellez.musicapp.ui.screens.community.CommunityScreen
import com.jptellez.musicapp.ui.screens.community.CommunityViewModel
import com.jptellez.musicapp.ui.screens.community.UserFavoritesScreen
import com.jptellez.musicapp.ui.screens.community.UserFavoritesViewModel
import com.jptellez.musicapp.ui.screens.favorites.FavoritesScreen
import com.jptellez.musicapp.ui.screens.songs.SongDetailScreen
import com.jptellez.musicapp.ui.screens.songs.SongSearchScreen
import com.jptellez.musicapp.viewmodels.FavoritesViewModel
import com.jptellez.musicapp.viewmodels.LoginViewModel
import com.jptellez.musicapp.viewmodels.RegisterViewModel
import com.jptellez.musicapp.viewmodels.SongDetailViewModel
import com.jptellez.musicapp.viewmodels.SongSearchViewModel
import com.jptellez.musicapp.viewmodels.SplashViewModel

@Composable
fun MusicNavigation(appContainer: AppContainer) {
    val backStack = rememberNavBackStack(Splash)

    val navigator = remember(backStack) {
        Navigator(backStack)
    }

    NavDisplay(
        backStack = backStack,
        onBack = { navigator.goBack() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        entryProvider = entryProvider {
            entry<Splash> {
                val viewModel: SplashViewModel = viewModel(
                    factory = SplashViewModel.factory(appContainer.tokenManager)
                )
                val state = viewModel.uiState.collectAsStateWithLifecycle().value

                LaunchedEffect(state.isLoggedIn) {
                    when (state.isLoggedIn) {
                        true -> navigator.replaceAll(Search)
                        false -> navigator.replaceAll(Login)
                        null -> Unit
                    }
                }

                SplashScreen(state = state)
            }

            entry<Login> {
                val viewModel: LoginViewModel = viewModel(
                    factory = LoginViewModel.factory(appContainer.authRepository)
                )
                val state = viewModel.uiState.collectAsStateWithLifecycle().value

                LaunchedEffect(state.isAuthenticated) {
                    if (state.isAuthenticated) {
                        navigator.replaceAll(Search)
                    }
                }

                LoginScreen(
                    state = state,
                    onEmailChange = viewModel::onEmailChange,
                    onPasswordChange = viewModel::onPasswordChange,
                    onLoginClick = viewModel::login,
                    onRegisterClick = { navigator.navigate(Register) }
                )
            }

            entry<Register> {
                val viewModel: RegisterViewModel = viewModel(
                    factory = RegisterViewModel.factory(appContainer.authRepository)
                )
                val state = viewModel.uiState.collectAsStateWithLifecycle().value

                LaunchedEffect(state.isAuthenticated) {
                    if (state.isAuthenticated) {
                        navigator.replaceAll(Search)
                    }
                }

                RegisterScreen(
                    state = state,
                    onNameChange = viewModel::onNameChange,
                    onEmailChange = viewModel::onEmailChange,
                    onPasswordChange = viewModel::onPasswordChange,
                    onPasswordConfirmationChange =
                        viewModel::onPasswordConfirmationChange,
                    onRegisterClick = viewModel::register,
                    onLoginClick = { navigator.goBack() }
                )
            }

            entry<Search> {
                val viewModel: SongSearchViewModel = viewModel(
                    factory = SongSearchViewModel.factory(
                        songRepository = appContainer.songRepository,
                        favoriteRepository = appContainer.favoriteRepository
                    )
                )

                SongSearchScreen(
                    viewModel = viewModel,
                    onSongClick = { song -> navigator.navigate(song.toDetailKey()) },
                    onTabSelected = { tab -> navigator.switchTab(tab.toTopLevelDestination()) }
                )
            }

            entry<Favorites> {
                val viewModel: FavoritesViewModel = viewModel(
                    factory = FavoritesViewModel.factory(
                        favoriteRepository = appContainer.favoriteRepository
                    )
                )

                FavoritesScreen(
                    viewModel = viewModel,
                    onSongClick = { song -> navigator.navigate(song.toDetailKey()) },
                    onTabSelected = { tab -> navigator.switchTab(tab.toTopLevelDestination()) }
                )
            }

            entry<SongDetail> { key ->
                val song = remember(key) {
                    SongDto(
                        musicbrainz_id = key.musicbrainzId,
                        title = key.title,
                        artist = key.artist,
                        album = key.album,
                        release_date = key.releaseDate,
                        cover_url = key.coverUrl
                    )
                }
                val viewModel: SongDetailViewModel = viewModel(
                    key = key.musicbrainzId,
                    factory = SongDetailViewModel.factory(
                        song = song,
                        favoriteRepository = appContainer.favoriteRepository
                    )
                )

                SongDetailScreen(
                    viewModel = viewModel,
                    onNavigateBack = { navigator.goBack() }
                )
            }

            entry<Community> {
                val viewModel: CommunityViewModel = viewModel(
                    factory = CommunityViewModel.provideFactory(appContainer.communityRepository)
                )

                CommunityScreen(
                    viewModel = viewModel,
                    onTabSelected = { tab ->
                        navigator.switchTab(tab.toTopLevelDestination())
                    },
                    onUserClick = { userId ->
                        navigator.navigate(UserFavorites(userId = userId))
                    }
                )
            }

            entry<UserFavorites> { key ->
                val viewModel: UserFavoritesViewModel = viewModel(
                    key = "user_favorites_${key.userId}",
                    factory = UserFavoritesViewModel.provideFactory(
                        communityRepository = appContainer.communityRepository,
                        userId = key.userId
                    )
                )

                UserFavoritesScreen(
                    viewModel = viewModel,
                    onNavigateBack = { navigator.goBack() },
                    onSongClick = { song -> navigator.navigate(song.toDetailKey()) }
                )
            }

            entry<Profile> {
                TopLevelPlaceholder(
                    destination = TopLevelDestination.PROFILE,
                    onTabSelected = navigator::switchTab
                )
            }
        }
    )
}

private fun SongDto.toDetailKey(): SongDetail = SongDetail(
    musicbrainzId = musicbrainz_id,
    title = title,
    artist = artist,
    album = album,
    releaseDate = release_date,
    coverUrl = cover_url
)

private fun BottomNavTab.toTopLevelDestination(): TopLevelDestination = when (this) {
    BottomNavTab.SEARCH -> TopLevelDestination.SEARCH
    BottomNavTab.FAVORITES -> TopLevelDestination.FAVORITES
    BottomNavTab.COMMUNITY -> TopLevelDestination.COMMUNITY
    BottomNavTab.PROFILE -> TopLevelDestination.PROFILE
}

@Composable
private fun TopLevelPlaceholder(
    destination: TopLevelDestination,
    onTabSelected: (TopLevelDestination) -> Unit
) {
    Scaffold(
        bottomBar = {
            NavigationBar {
                TopLevelDestination.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = tab == destination,
                        onClick = { onTabSelected(tab) },
                        icon = {
                            androidx.compose.material3.Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.label
                            )
                        },
                        label = { Text(tab.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(destination.label)
                Text("Esta pantalla todavía está pendiente.")
            }
        }
    }
}