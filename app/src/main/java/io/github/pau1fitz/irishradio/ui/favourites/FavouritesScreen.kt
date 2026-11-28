package io.github.pau1fitz.irishradio.ui.favourites

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.pau1fitz.irishradio.data.Station
import io.github.pau1fitz.irishradio.data.stations
import io.github.pau1fitz.irishradio.ui.components.StationRow
import io.github.pau1fitz.irishradio.ui.theme.IrishRadioTheme

@Composable
fun FavouritesScreen(
    favouriteIds: Set<String>,
    onStationClick: (Station) -> Unit,
    onToggleFavourite: (Station) -> Unit,
    modifier: Modifier = Modifier,
) {
    val favourites = stations.filter { it.id in favouriteIds }

    Column(modifier = modifier.fillMaxSize()) {
        Text(
            text = "Favourites",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp),
        )

        if (favourites.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "No favourites yet.\nTap the tick on a station to add it here.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(favourites, key = { it.id }) { station ->
                    StationRow(
                        station = station,
                        isFavourite = true,
                        onClick = { onStationClick(station) },
                        onToggleFavourite = { onToggleFavourite(station) },
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun FavouritesScreenPreview() {
    IrishRadioTheme {
        FavouritesScreen(
            favouriteIds = setOf("rte-radio-1", "98fm"),
            onStationClick = {},
            onToggleFavourite = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
fun FavouritesScreenEmptyPreview() {
    IrishRadioTheme {
        FavouritesScreen(
            favouriteIds = emptySet(),
            onStationClick = {},
            onToggleFavourite = {},
        )
    }
}
