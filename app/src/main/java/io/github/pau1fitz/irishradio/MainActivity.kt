package io.github.pau1fitz.irishradio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.pau1fitz.irishradio.ui.player.NowPlayingBar
import io.github.pau1fitz.irishradio.ui.player.PlayerViewModel
import io.github.pau1fitz.irishradio.ui.favourites.FavouritesScreen
import io.github.pau1fitz.irishradio.ui.favourites.FavouritesViewModel
import io.github.pau1fitz.irishradio.ui.map.MapScreen
import io.github.pau1fitz.irishradio.ui.stations.StationListScreen
import io.github.pau1fitz.irishradio.ui.theme.IrishRadioTheme

private enum class Tab(val label: String, val icon: ImageVector) {
    Stations("Stations", Icons.Filled.Radio),
    Map("Map", Icons.Filled.Public),
    Favourites("Favourites", Icons.Filled.CheckCircle),
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            IrishRadioTheme {
                val player: PlayerViewModel = viewModel()
                val favourites: FavouritesViewModel = viewModel()
                var selectedTab by rememberSaveable { mutableStateOf(Tab.Stations) }
                val snackbarHostState = remember { SnackbarHostState() }

                // Show playback errors as a snackbar, then clear them.
                LaunchedEffect(player.errorMessage) {
                    player.errorMessage?.let { message ->
                        snackbarHostState.showSnackbar(message)
                        player.clearError()
                    }
                }

                Scaffold(
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        Column {
                            player.currentStation?.let { station ->
                                NowPlayingBar(
                                    station = station,
                                    isPlaying = player.isPlaying,
                                    onTogglePlayPause = { player.togglePlayPause() },
                                )
                            }
                            NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceVariant) {
                                Tab.entries.forEach { tab ->
                                    NavigationBarItem(
                                        selected = tab == selectedTab,
                                        onClick = { selectedTab = tab },
                                        icon = { Icon(tab.icon, contentDescription = null) },
                                        label = { Text(tab.label) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.primary,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            indicatorColor = MaterialTheme.colorScheme.surface,
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        ),
                                    )
                                }
                            }
                        }
                    },
                ) { innerPadding ->
                    val screenModifier = Modifier.padding(innerPadding)
                    when (selectedTab) {
                        Tab.Stations -> StationListScreen(
                            favouriteIds = favourites.favouriteIds,
                            onStationClick = { player.play(it) },
                            onToggleFavourite = { favourites.toggle(it.id) },
                            modifier = screenModifier,
                        )
                        Tab.Map -> MapScreen(
                            onStationClick = { player.play(it) },
                            modifier = screenModifier,
                        )
                        Tab.Favourites -> FavouritesScreen(
                            favouriteIds = favourites.favouriteIds,
                            onStationClick = { player.play(it) },
                            onToggleFavourite = { favourites.toggle(it.id) },
                            modifier = screenModifier,
                        )
                    }
                }
            }
        }
    }
}
