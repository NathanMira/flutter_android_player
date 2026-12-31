import 'package:flutter/material.dart';

class LocalGifLoader extends StatelessWidget {
  const LocalGifLoader({
    super.key,
    this.assetPath = 'assets/loading.gif',
    this.width = 72,
    this.height = 72,
    this.message = '正在加载...',
    this.backgroundColor = Colors.black38,
  });

  final String assetPath;
  final double width;
  final double height;
  final String? message;
  final Color? backgroundColor;

  @override
  Widget build(BuildContext context) {
    final content = Column(
      mainAxisSize: MainAxisSize.min,
      children: [
        Image.asset(
          assetPath,
          width: width,
          height: height,
          fit: BoxFit.contain,
          gaplessPlayback: true,
        ),
        if (message != null) ...[
          const SizedBox(height: 8),
          Text(
            message!,
            style: const TextStyle(color: Colors.white70, fontSize: 13),
          ),
        ],
      ],
    );

    if (backgroundColor != null) {
      return ColoredBox(
        color: backgroundColor!,
        child: Center(child: content),
      );
    }

    return Center(child: content);
  }
}