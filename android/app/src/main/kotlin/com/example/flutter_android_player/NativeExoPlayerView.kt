package com.example.flutter_android_player

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.view.View
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import io.flutter.plugin.common.MethodChannel
import io.flutter.plugin.platform.PlatformView

internal class NativeExoPlayerView(
    context: Context,
    url: String?,
    private val channel: MethodChannel,
    private val onDispose: (NativeExoPlayerView) -> Unit = {}
) : PlatformView {

    private val mainHandler = Handler(Looper.getMainLooper())
    private var currentUrl: String? = url
    private var isReleased = false

    private val playerListener = object : Player.Listener {
        override fun onPlaybackStateChanged(playbackState: Int) {
            if (isReleased) return
            when (playbackState) {
                Player.STATE_IDLE -> Unit
                Player.STATE_BUFFERING -> sendEvent("onBuffering")
                Player.STATE_READY -> {
                    if (exoPlayer.playWhenReady) {
                        sendEvent("onPlaying")
                    }
                }
                Player.STATE_ENDED -> sendEvent("onBuffering")
            }
        }

        override fun onIsPlayingChanged(isPlaying: Boolean) {
            if (isReleased) return
            if (isPlaying) {
                sendEvent("onPlaying")
            } else if (exoPlayer.playbackState == Player.STATE_BUFFERING) {
                sendEvent("onBuffering")
            }
        }

        override fun onRenderedFirstFrame() {
            if (isReleased) return
            sendEvent("onFirstFrameRendered")
        }

        override fun onPlayerError(error: PlaybackException) {
            if (isReleased) return
            val message = error.localizedMessage ?: error.message ?: "播放失败"
            sendEvent("onError", message)
        }
    }

    private val exoPlayer: ExoPlayer = ExoPlayer.Builder(context).build().apply {
        repeatMode = Player.REPEAT_MODE_OFF
        playWhenReady = true
        addListener(playerListener)
        if (!url.isNullOrBlank()) {
            sendEvent("onBuffering")
            setMediaItem(MediaItem.fromUri(url))
            prepare()
        }
    }

    private val playerView: PlayerView = PlayerView(context).apply {
        player = exoPlayer
        // 不显示原生控制条，交由 Flutter 的 FAB / 自定义 UI 控制
        useController = false
    }

    override fun getView(): View = playerView

    fun play() {
        if (isReleased) return
        exoPlayer.playWhenReady = true
        exoPlayer.play()
    }

    fun pause() {
        if (isReleased) return
        exoPlayer.playWhenReady = false
        exoPlayer.pause()
    }

    fun retry(url: String? = null) {
        if (isReleased) return
        val targetUrl = if (!url.isNullOrBlank()) url else currentUrl
        if (targetUrl.isNullOrBlank()) return
        currentUrl = targetUrl

        sendEvent("onBuffering")
        exoPlayer.stop()
        exoPlayer.clearMediaItems()
        exoPlayer.setMediaItem(MediaItem.fromUri(targetUrl))
        exoPlayer.playWhenReady = true
        exoPlayer.prepare()
    }

    fun releasePlayer() {
        if (isReleased) return
        isReleased = true
        mainHandler.removeCallbacksAndMessages(null)
        exoPlayer.removeListener(playerListener)
        playerView.player = null
        exoPlayer.release()
    }

    override fun dispose() {
        releasePlayer()
        onDispose(this)
    }

    private fun sendEvent(method: String, arguments: Any? = null) {
        mainHandler.post {
            if (!isReleased) {
                channel.invokeMethod(method, arguments)
            }
        }
    }
}