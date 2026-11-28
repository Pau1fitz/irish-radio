package io.github.pfitz1.irishradio.ui.stations

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.pfitz1.irishradio.data.Station
import io.github.pfitz1.irishradio.data.stations
import io.github.pfitz1.irishradio.ui.components.SearchBar
import io.github.pfitz1.irishradio.ui.theme.IrishRadioTheme

@Composable
fun StationListScreen(
    onStationClick: (Station) -> Unit,
    modifier: Modifier = Modifier,
) {
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(Filter.All) }

    val visible = stations.filter { station ->
        val matchesFilter = when (filter) {
            Filter.All -> true
            Filter.National -> station.national
            Filter.Local -> !station.national
        }
        val matchesQuery = query.isBlank() ||
            station.name.contains(query, ignoreCase = true) ||
            station.location.contains(query, ignoreCase = true)
        matchesFilter && matchesQuery
    }

    Column(modifier = modifier.fillMaxSize()) {
        SearchBar(
            query = query,
            onQueryChange = { query = it },
            placeholder = "Search stations or counties…",
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        )

        FilterChips(
            selected = filter,
            onSelect = { filter = it },
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Irish stations",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = "${visible.size} stations",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
            )
        }

        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(visible, key = { it.id }) { station ->
                StationRow(station, onClick = { onStationClick(station) })
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun StationListScreenPreview() {
    IrishRadioTheme {
        StationListScreen(onStationClick = {})
    }
}
