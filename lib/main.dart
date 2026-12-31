import 'package:flutter/material.dart';
import 'package:flutter/services.dart';

import 'local_gif_loader.dart';

void main() {
  runApp(const MyApp());
}

class MyApp extends StatelessWidget {
  const MyApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      debugShowCheckedModeBanner: false,
      title: 'Flutter Demo',
      theme: ThemeData(
        colorScheme: ColorScheme.fromSeed(seedColor: Colors.deepPurple),
      ),
      home: const MyHomePage(),
    );
  }
}

class MyHomePage extends StatefulWidget {
  const MyHomePage({super.key});

  @override
  State<MyHomePage> createState() => _MyHomePageState();
}

class _MyHomePageState extends State<MyHomePage> {
  static const MethodChannel _channel = MethodChannel('native_video_player');

  final String _videoUrl =
      'http://112.123.243.37:50085/tsfile/live/1000_1.m3u8?key=txiptv&playlive=0&authid=0';

  bool _isLoading = true;
  String? _errorMessage;

  @override
  void initState() {
    super.initState();
    _channel.setMethodCallHandler(_handleNativeCall);
  }

  Future<void> _handleNativeCall(MethodCall call) async {
    if (!mounted) return;
    switch (call.method) {
      case 'onBuffering':
        setState(() {
          _isLoading = true;
          _errorMessage = null;
        });
        break;
      case 'onPlaying':
      case 'onFirstFrameRendered':
        setState(() {
          _isLoading = false;
          _errorMessage = null;
        });
        break;
      case 'onError':
        setState(() {
          _isLoading = false;
          _errorMessage = call.arguments?.toString() ?? '播放失败';
        });
        break;
    }
  }

  @override
  void dispose() {
    _channel.setMethodCallHandler(null);
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: Colors.black,
      body: Stack(
        fit: StackFit.expand,
        children: [
          AndroidView(
            viewType: 'native_video_player_view',
            creationParams: {'url': _videoUrl},
            creationParamsCodec: const StandardMessageCodec(),
            onPlatformViewCreated: (_) {
              setState(() {
                _isLoading = true;
              });
            },
          ),
          if (_isLoading)
            const LocalGifLoader(
              assetPath: 'assets/loading.gif',
              width: 180,
              height: 180,
            ),
          if (_errorMessage != null)
            Center(
              child: Column(
                mainAxisSize: MainAxisSize.min,
                children: [
                  Text(
                    _errorMessage!,
                    style: const TextStyle(color: Colors.white),
                  ),
                  const SizedBox(height: 12),
                  ElevatedButton(
                    onPressed: () {
                      setState(() {
                        _errorMessage = null;
                        _isLoading = true;
                      });
                      _channel.invokeMethod('retry', {'url': _videoUrl});
                    },
                    child: const Text('重试'),
                  ),
                ],
              ),
            ),
        ],
      ),
    );
  }
}