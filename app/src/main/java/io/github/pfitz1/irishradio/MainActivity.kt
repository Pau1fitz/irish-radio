package io.github.pfitz1.irishradio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import io.github.pfitz1.irishradio.ui.stations.StationListScreen
import io.github.pfitz1.irishradio.ui.theme.IrishRadioTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            IrishRadioTheme {
                Scaffold { innerPadding ->
                    StationListScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}
