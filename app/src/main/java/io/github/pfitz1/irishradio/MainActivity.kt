package io.github.pfitz1.irishradio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.pfitz1.irishradio.ui.player.NowPlayingBar
import io.github.pfitz1.irishradio.ui.player.PlayerViewModel
import io.github.pfitz1.irishradio.ui.stations.StationListScreen
import io.github.pfitz1.irishradio.ui.theme.IrishRadioTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            IrishRadioTheme {
                val player: PlayerViewModel = viewModel()
                Scaffold(
                    bottomBar = {
                        player.currentStation?.let { station ->
                            NowPlayingBar(
                                station = station,
                                isPlaying = player.isPlaying,
                                onTogglePlayPause = { player.togglePlayPause() },
                                modifier = Modifier.navigationBarsPadding(),
                            )
                        }
                    },
                ) { innerPadding ->
                    StationListScreen(
                        onStationClick = { player.play(it) },
                        modifier = Modifier.padding(innerPadding),
                    )
                }
            }
        }
    }
}
