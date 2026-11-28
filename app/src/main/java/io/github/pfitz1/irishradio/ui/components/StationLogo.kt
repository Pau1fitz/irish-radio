package io.github.pfitz1.irishradio.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest

@Composable
fun StationLogo(name: String, logoUrl: String?, modifier: Modifier = Modifier) {
    if (logoUrl == null) {
        LetterTile(name, modifier)
        return
    }

    val context = LocalContext.current

    SubcomposeAsyncImage(
        model = ImageRequest.Builder(context)
            .data(logoUrl)
            .addHeader("User-Agent", "IrishRadio/1.0 (+https://github.com/pfitz1/irish-radio)")
            .build(),
        contentDescription = "$name logo",
        contentScale = ContentScale.Fit,
        loading = { LetterTile(name) },
        error = { LetterTile(name) },
        modifier = modifier
            .size(48.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color.White),
    )
}
