package io.github.pau1fitz.irishradio.ui.map

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import io.github.pau1fitz.irishradio.data.Station
import io.github.pau1fitz.irishradio.data.irelandOutline
import io.github.pau1fitz.irishradio.data.stations
import io.github.pau1fitz.irishradio.ui.components.StationLogo
import io.github.pau1fitz.irishradio.ui.theme.IrishRadioTheme
import io.github.pau1fitz.irishradio.ui.theme.MapCoast
import io.github.pau1fitz.irishradio.ui.theme.MapLand
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt

// National stations are left off because they cover the whole country.
private val localStations = stations.filter { !it.national }

private val MapPadding = 24.dp
private val PinSize = 30.dp
private const val MaxZoom = 4f

private val minLat = irelandOutline.minOf { it.latitude }
private val maxLat = irelandOutline.maxOf { it.latitude }
private val minLon = irelandOutline.minOf { it.longitude }
private val maxLon = irelandOutline.maxOf { it.longitude }

// A degree of longitude is narrower than a degree of latitude this far north.
private val lonScale = cos(Math.toRadians((minLat + maxLat) / 2))

private fun project(latitude: Double, longitude: Double, size: Size, padding: Float): Offset {
    val mapWidth = (maxLon - minLon) * lonScale
    val mapHeight = maxLat - minLat
    val scale = min(
        (size.width - 2 * padding) / mapWidth,
        (size.height - 2 * padding) / mapHeight,
    )
    val offsetX = (size.width - mapWidth * scale) / 2
    val offsetY = (size.height - mapHeight * scale) / 2
    return Offset(
        x = (offsetX + (longitude - minLon) * lonScale * scale).toFloat(),
        y = (offsetY + (maxLat - latitude) * scale).toFloat(),
    )
}

// Stop the map being dragged off screen: at zoom z the map is z times the
// size of the view, so it can move at most (z - 1) view-widths left/up.
private fun clampPan(pan: Offset, zoom: Float, size: Size) = Offset(
    x = pan.x.coerceIn(size.width * (1 - zoom), 0f),
    y = pan.y.coerceIn(size.height * (1 - zoom), 0f),
)

// New pan that keeps `focus` (a point on screen) in the same place while zooming.
private fun panAround(focus: Offset, pan: Offset, oldZoom: Float, newZoom: Float) =
    focus - (focus - pan) * (newZoom / oldZoom)

// Stations whose pins would overlap on screen at the current zoom.
private data class Cluster(val stations: List<Station>, val center: Offset)

private fun cluster(pins: List<Pair<Station, Offset>>, minDistance: Float): List<Cluster> {
    val clusters = mutableListOf<Cluster>()
    for ((station, position) in pins) {
        val index = clusters.indexOfFirst { (it.center - position).getDistance() < minDistance }
        if (index >= 0) {
            clusters[index] = clusters[index].copy(stations = clusters[index].stations + station)
        } else {
            clusters += Cluster(listOf(station), position)
        }
    }
    return clusters
}

@Composable
fun MapScreen(
    onStationClick: (Station) -> Unit,
    modifier: Modifier = Modifier,
) {
    var mapSize by remember { mutableStateOf(Size.Zero) }
    var zoom by remember { mutableFloatStateOf(1f) }
    var pan by remember { mutableStateOf(Offset.Zero) }
    val density = LocalDensity.current
    val paddingPx = with(density) { MapPadding.toPx() }
    val pinSizePx = with(density) { PinSize.toPx() }

    Column(modifier = modifier.fillMaxSize()) {
        Text(
            text = "Local stations",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp),
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clipToBounds()
                .onSizeChanged { mapSize = it.toSize() }
                .pointerInput(Unit) {
                    detectTransformGestures { centroid, panChange, zoomChange, _ ->
                        val newZoom = (zoom * zoomChange).coerceIn(1f, MaxZoom)
                        // Zoom around the point between your fingers, not the corner.
                        val zoomed = panAround(centroid, pan, zoom, newZoom)
                        pan = clampPan(zoomed + panChange, newZoom, mapSize)
                        zoom = newZoom
                    }
                },
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onDoubleTap = {
                                zoom = 1f
                                pan = Offset.Zero
                            },
                        )
                    },
            ) {
                val points = irelandOutline.map { project(it.latitude, it.longitude, size, paddingPx) * zoom + pan }

                // Curve through the midpoints between points instead of straight lines
                // between them, which rounds off the sharp corners.
                val island = Path().apply {
                    val start = (points.last() + points.first()) / 2f
                    moveTo(start.x, start.y)
                    points.forEachIndexed { index, point ->
                        val mid = (point + points[(index + 1) % points.size]) / 2f
                        quadraticTo(point.x, point.y, mid.x, mid.y)
                    }
                    close()
                }
                drawPath(island, MapLand)
                drawPath(island, MapCoast, style = Stroke(width = 1.dp.toPx(), join = StrokeJoin.Round))
            }

            if (mapSize != Size.Zero) {
                val pins = localStations.map { station ->
                    station to project(station.latitude, station.longitude, mapSize, paddingPx) * zoom + pan
                }
                cluster(pins, minDistance = pinSizePx).forEach { cluster ->
                    MapPin(
                        cluster = cluster,
                        onClick = {
                            if (cluster.stations.size == 1) {
                                onStationClick(cluster.stations.first())
                            } else {
                                // Zoom in on the group so its stations spread apart.
                                val newZoom = (zoom * 2).coerceAtMost(MaxZoom)
                                pan = clampPan(panAround(cluster.center, pan, zoom, newZoom), newZoom, mapSize)
                                zoom = newZoom
                            }
                        },
                        modifier = Modifier.offset {
                            val half = PinSize.toPx() / 2
                            IntOffset((cluster.center.x - half).roundToInt(), (cluster.center.y - half).roundToInt())
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun MapPin(
    cluster: Cluster,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val first = cluster.stations.first()
    Box(modifier = modifier) {
        StationLogo(
            name = first.name,
            logoUrl = first.logoUrl,
            modifier = Modifier
                .size(PinSize)
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                .clickable(onClick = onClick),
        )
        if (cluster.stations.size > 1) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 6.dp, y = (-6).dp)
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "${cluster.stations.size}",
                    color = MaterialTheme.colorScheme.onPrimary,
                    style = MaterialTheme.typography.labelSmall,
                )
            }
        }
    }
}

@Preview(showBackground = true, heightDp = 640)
@Composable
fun MapScreenPreview() {
    IrishRadioTheme {
        MapScreen(onStationClick = {})
    }
}
