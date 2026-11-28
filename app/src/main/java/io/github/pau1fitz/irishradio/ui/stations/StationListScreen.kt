package io.github.pau1fitz.irishradio.ui.stations

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.pau1fitz.irishradio.data.Station
import io.github.pau1fitz.irishradio.data.stations
import io.github.pau1fitz.irishradio.ui.components.SearchBar
import io.github.pau1fitz.irishradio.ui.components.StationRow
import io.github.pau1fitz.irishradio.ui.theme.IrishRadioTheme

@Composable
fun StationListScreen(
    favouriteIds: Set<String>,
    onStationClick: (Station) -> Unit,
    onToggleFavourite: (Station) -> Unit,
    modifier: Modifier = Modifier,
) {
    var query by remember { mutableStateOf("") }

    val visible = stations.filter { station ->
        query.isBlank() ||
            station.name.contains(query, ignoreCase = true) ||
            station.location.contains(query, ignoreCase = true)
    }

    Column(modifier = modifier.fillMaxSize()) {
        Text(
            text = "Radio Stations",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp),
        )

        SearchBar(
            query = query,
            onQueryChange = { query = it },
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        )

        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(visible, key = { it.id }) { station ->
                StationRow(
                    station = station,
                    isFavourite = station.id in favouriteIds,
                    onClick = { onStationClick(station) },
                    onToggleFavourite = { onToggleFavourite(station) },
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun StationListScreenPreview() {
    IrishRadioTheme {
        StationListScreen(
            favouriteIds = setOf("rte-radio-1", "98fm"),
            onStationClick = {},
            onToggleFavourite = {},
        )
    }
}
