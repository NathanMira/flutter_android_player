package com.example.flutter_android_player

import android.content.Context
import androidx.media3.common.util.UnstableApi
import io.flutter.embedding.android.FlutterActivity
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.plugin.common.MethodCall
import io.flutter.plugin.common.MethodChannel
import io.flutter.plugin.common.StandardMessageCodec
import io.flutter.plugin.platform.PlatformView
import io.flutter.plugin.platform.PlatformViewFactory

@UnstableApi
class MainActivity : FlutterActivity() {
    private var activePlayerView: NativeExoPlayerView? = null

    override fun configureFlutterEngine(flutterEngine: FlutterEngine) {
        super.configureFlutterEngine(flutterEngine)

        val channel = MethodChannel(
            flutterEngine.dartExecutor.binaryMessenger,
            "native_video_player"
        )

        channel.setMethodCallHandler { call: MethodCall, result: MethodChannel.Result ->
            when (call.method) {
                "play" -> {
                    activePlayerView?.play()
                    result.success(null)
                }
                "pause" -> {
                    activePlayerView?.pause()
                    result.success(null)
                }
                "retry" -> {
                    val url = (call.arguments as? Map<*, *>)?.get("url") as? String
                    activePlayerView?.retry(url)
                    result.success(null)
                }
                else -> result.notImplemented()
            }
        }

        flutterEngine.platformViewsController.registry.registerViewFactory(
            "native_video_player_view",
            object : PlatformViewFactory(StandardMessageCodec.INSTANCE) {
                override fun create(context: Context, viewId: Int, args: Any?): PlatformView {
                    val params = args as? Map<*, *>
                    val url = params?.get("url") as? String
                    return NativeExoPlayerView(context, url, channel) { disposedView ->
                        if (activePlayerView === disposedView) {
                            activePlayerView = null
                        }
                    }.also {
                        activePlayerView = it
                    }
                }
            }
        )
    }

    override fun onStop() {
        super.onStop()
        activePlayerView?.pause()
    }

    override fun onDestroy() {
        activePlayerView?.releasePlayer()
        activePlayerView = null
        super.onDestroy()
    }
}