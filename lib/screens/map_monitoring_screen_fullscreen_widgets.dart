part of 'map_monitoring_screen.dart';

extension _MapFullscreenRendering on _MapMonitoringScreenState {
  Widget _buildFullscreenCamera(
    BuildContext context, {
    required bool secondary,
  }) {
    final previewBuilder = _cameraPreviewBuilderFor(secondary);
    if (previewBuilder == null) {
      return const SizedBox.shrink();
    }
    final listenable = _cameraListenableFor(secondary);

    Widget buildFullscreen(BuildContext context) {
      final safePadding = MediaQuery.paddingOf(context);
      final label = _activeCameraLabel(secondary);
      final aiStatus = _aiStatusForPip(secondary);
      final bikeApproach = _bikeApproachForPip(secondary);

      return Positioned.fill(
        child: Material(
          color: Colors.black,
          child: GestureDetector(
            behavior: HitTestBehavior.opaque,
            onDoubleTap: _closeCameraFullscreen,
            child: Stack(
              fit: StackFit.expand,
              children: [
                RepaintBoundary(child: previewBuilder(context)),
                Positioned(
                  left: 12,
                  top: safePadding.top + 10,
                  child: IgnorePointer(
                    child: DecoratedBox(
                      decoration: BoxDecoration(
                        color: Colors.black.withValues(alpha: 0.58),
                        borderRadius: BorderRadius.circular(14),
                      ),
                      child: Padding(
                        padding: const EdgeInsets.symmetric(
                          horizontal: 10,
                          vertical: 6,
                        ),
                        child: Row(
                          mainAxisSize: MainAxisSize.min,
                          children: [
                            Icon(
                              secondary
                                  ? Icons.filter_2_rounded
                                  : Icons.videocam_rounded,
                              size: 16,
                              color: Colors.white,
                            ),
                            const SizedBox(width: 6),
                            Text(
                              label,
                              style: const TextStyle(
                                color: Colors.white,
                                fontSize: 12,
                                fontWeight: FontWeight.w800,
                              ),
                            ),
                          ],
                        ),
                      ),
                    ),
                  ),
                ),
                Positioned(
                  right: 10,
                  top: safePadding.top + 6,
                  child: Material(
                    color: Colors.black.withValues(alpha: 0.58),
                    shape: const CircleBorder(),
                    child: IconButton(
                      tooltip: 'Voltar ao mapa',
                      onPressed: _closeCameraFullscreen,
                      icon: const Icon(
                        Icons.fullscreen_exit_rounded,
                        color: Colors.white,
                      ),
                    ),
                  ),
                ),
                if (aiStatus != null)
                  Positioned(
                    left: 12,
                    right: 72,
                    bottom: safePadding.bottom +
                        (bikeApproach == null ? 46 : 82),
                    child: Align(
                      alignment: Alignment.centerLeft,
                      child: MapAiStatusOverlay(status: aiStatus),
                    ),
                  ),
                if (bikeApproach != null)
                  Positioned(
                    left: 12,
                    right: 72,
                    bottom: safePadding.bottom + 44,
                    child: MapBikeApproachOverlay(status: bikeApproach),
                  ),
                Positioned(
                  left: 0,
                  right: 0,
                  bottom: safePadding.bottom + 8,
                  child: const IgnorePointer(
                    child: Center(
                      child: DecoratedBox(
                        decoration: BoxDecoration(
                          color: Color(0x99000000),
                          borderRadius: BorderRadius.all(Radius.circular(12)),
                        ),
                        child: Padding(
                          padding: EdgeInsets.symmetric(
                            horizontal: 10,
                            vertical: 5,
                          ),
                          child: Text(
                            'Toque duas vezes para voltar ao mapa',
                            style: TextStyle(
                              color: Colors.white,
                              fontSize: 11,
                              fontWeight: FontWeight.w700,
                            ),
                          ),
                        ),
                      ),
                    ),
                  ),
                ),
              ],
            ),
          ),
        ),
      );
    }

    if (listenable == null) return buildFullscreen(context);
    return ListenableBuilder(
      listenable: listenable,
      builder: (context, _) => buildFullscreen(context),
    );
  }
}
