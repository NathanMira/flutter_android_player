# flutter_android_player

Flutter 界面嵌入 Android [Media3 ExoPlayer](https://developer.android.com/media/media3/exoplayer)，播放 HLS（`.m3u8`）。缓冲、首帧和错误由原生播放器回调到 Flutter，Flutter 只负责加载动画和重试。

当前只在 Android 上有原生播放器。iOS 及其他平台没有对应的 PlatformView。

## 运行

需要 Flutter SDK（Dart `^3.12.2`）和 Android 设备或模拟器。工程 `minSdk` 跟随 Flutter 默认值，当前构建为 24。

```bash
flutter pub get
flutter run
```

播放地址写在 `lib/main.dart` 的 `_videoUrl`。示例地址是 HTTP，因此 `AndroidManifest.xml` 打开了 `android:usesCleartextTraffic="true"`。换 HTTPS 源后可以关掉明文流量。

Release 目前仍使用 debug 签名，见 `android/app/build.gradle.kts`。

## 结构

```
lib/main.dart                         Flutter 页面、PlatformView、状态
lib/local_gif_loader.dart             本地 GIF 加载层
assets/loading.gif
android/.../MainActivity.kt           注册 ViewFactory 与 MethodChannel
android/.../NativeExoPlayerView.kt    ExoPlayer + PlayerView
```

页面是全屏黑色 `AndroidView`，上面叠一层加载动画。出错时显示错误文案和「重试」。原生控制条关闭（`useController = false`）。Activity 进入 `onStop` 时暂停，`onDestroy` 时释放播放器。

## 通道

| 方向 | 名称 | 说明 |
| --- | --- | --- |
| PlatformView | `native_video_player_view` | `creationParams`: `{ "url": String }` |
| MethodChannel | `native_video_player` | 控制与事件 |

Flutter → 原生：

| 方法 | 参数 | 行为 |
| --- | --- | --- |
| `play` | 无 | 继续播放 |
| `pause` | 无 | 暂停 |
| `retry` | `{ "url": String }`，可省略 | 用新地址或当前地址重新 `prepare` |

原生 → Flutter：

| 方法 | 参数 | Flutter 行为 |
| --- | --- | --- |
| `onBuffering` | 无 | 显示加载层 |
| `onPlaying` | 无 | 隐藏加载层 |
| `onFirstFrameRendered` | 无 | 隐藏加载层 |
| `onError` | 错误文案 | 隐藏加载层，显示重试 |

## 原生依赖

`android/app/build.gradle.kts` 固定 Media3 `1.5.1`：

- `androidx.media3:media3-exoplayer`
- `androidx.media3:media3-exoplayer-hls`
- `androidx.media3:media3-ui`
