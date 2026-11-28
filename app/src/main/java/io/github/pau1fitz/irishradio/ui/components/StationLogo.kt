package io.github.pau1fitz.irishradio.ui.components

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage

private const val TAG = "StationLogo"

@Composable
fun StationLogo(name: String, logoUrl: String?, modifier: Modifier = Modifier) {
    if (logoUrl == null) {
        LogoPlaceholder(shimmer = false, modifier = modifier)
        return
    }

    SubcomposeAsyncImage(
        model = logoUrl,
        contentDescription = "$name logo",
        contentScale = ContentScale.Fit,
        loading = { LogoPlaceholder(shimmer = true) },
        error = { LogoPlaceholder(shimmer = false) },
        onLoading = { Log.d(TAG, "LOADING $name") },
        onSuccess = { Log.d(TAG, "OK      $name from ${it.result.dataSource}") },
        onError = { Log.w(TAG, "FAILED  $name $logoUrl", it.result.throwable) },
        modifier = modifier
            .size(48.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color.White),
    )
}
