package io.github.pau1fitz.irishradio.ui.player

import android.app.Application
import android.content.ComponentName
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.lifecycle.AndroidViewModel
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import io.github.pau1fitz.irishradio.data.Station
import io.github.pau1fitz.irishradio.playback.PlaybackService
import io.github.pau1fitz.irishradio.data.stations

class PlayerViewModel(application: Application) : AndroidViewModel(application) {

    var currentStation by mutableStateOf<Station?>(null)
        private set
    var isPlaying by mutableStateOf(false)
        private set
    var errorMessage by mutableStateOf<String?>(null)
        private set

    private var controller: MediaController? = null
    private val controllerFuture: ListenableFuture<MediaController>

    private val listener = object : Player.Listener {
        override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
            isPlaying = playWhenReady
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            currentStation = stations.find { it.id == mediaItem?.mediaId }
        }

        override fun onPlayerError(error: PlaybackException) {
            // Stream is down, or no internet. Show the play button again so the
            // user can retry, and tell them what happened.
            controller?.pause()
            val name = currentStation?.name ?: "this station"
            errorMessage = "Couldn't play $name. Check your connection and try again."
        }
    }

    init {
        val token = SessionToken(application, ComponentName(application, PlaybackService::class.java))
        controllerFuture = MediaController.Builder(application, token).buildAsync()
        controllerFuture.addListener({
            val c = controllerFuture.get()
            c.addListener(listener)
            controller = c
            // If the radio was already playing (e.g. app reopened), pick that up.
            currentStation = stations.find { it.id == c.currentMediaItem?.mediaId }
            isPlaying = c.playWhenReady
        }, ContextCompat.getMainExecutor(application))
    }

    fun play(station: Station) {
        val c = controller ?: return
        val item = MediaItem.Builder()
            .setMediaId(station.id)
            .setUri(station.streamUrl)
            .apply { if (".m3u8" in station.streamUrl) setMimeType(MimeTypes.APPLICATION_M3U8) }
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(station.name)
                    .setArtworkUri(station.logoUrl?.toUri())
                    .build()
            )
            .build()
        c.setMediaItem(item)
        c.prepare()
        c.play()
    }

    fun togglePlayPause() {
        val c = controller ?: return
        if (c.playWhenReady) {
            c.pause()
        } else {
            // After an error the player is idle and needs preparing again.
            if (c.playbackState == Player.STATE_IDLE) c.prepare()
            c.play()
        }
    }

    fun clearError() {
        errorMessage = null
    }

    override fun onCleared() {
        controller?.removeListener(listener)
        MediaController.releaseFuture(controllerFuture)
    }
}
