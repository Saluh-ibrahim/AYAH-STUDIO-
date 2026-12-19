package com.ayahstudio.app.audio

import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer

class RecitationPlayer(context: Context) {

private val player = ExoPlayer.Builder(context.applicationContext).build()

fun play(url: String) {
    if (url.isBlank()) return

    val mediaItem = MediaItem.fromUri(url)

    player.setMediaItem(mediaItem)
    player.prepare()
    player.play()
}

fun pause() {
    player.pause()
}

fun stop() {
    player.stop()
    player.clearMediaItems()
}

fun isPlaying(): Boolean {
    return player.isPlaying
}

fun release() {
    player.release()
}

}
