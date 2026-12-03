part of 'map_monitoring_screen.dart';

extension _MapCameraSources on _MapMonitoringScreenState {
  WidgetBuilder? _cameraPreviewBuilderFor(bool secondary) {
    if (secondary) {
      if (_secondaryUsesExternal) return widget.secondaryCameraPreviewBuilder;
      final controller = _secondaryMapCamera;
      return controller == null ? null : (_) => controller.buildPreview();
    }
    if (_primaryUsesExternal) return widget.cameraPreviewBuilder;
    final controller = _primaryMapCamera;
    return controller == null ? null : (_) => controller.buildPreview();
  }

  Listenable? _cameraListenableFor(bool secondary) {
    if (secondary) {
      return _secondaryUsesExternal
          ? widget.secondaryCameraListenable
          : _secondaryMapCamera;
    }
    return _primaryUsesExternal ? widget.cameraListenable : _primaryMapCamera;
  }

  double? Function()? _cameraAspectRatioProviderFor(bool secondary) {
    if (secondary) {
      if (_secondaryUsesExternal) return widget.secondaryCameraAspectRatioProvider;
      final controller = _secondaryMapCamera;
      return controller == null ? null : () => controller.previewAspectRatio;
    }
    if (_primaryUsesExternal) return widget.cameraAspectRatioProvider;
    final controller = _primaryMapCamera;
    return controller == null ? null : () => controller.previewAspectRatio;
  }

  double? _cameraFallbackAspectRatioFor(bool secondary) {
    if (secondary) return 16 / 9;
    return _primaryUsesExternal ? widget.cameraAspectRatio : 16 / 9;
  }

  BikeApproachStatus? _bikeApproachForPip(bool secondary) {
    if (secondary || !_primaryUsesExternal) return null;
    if (widget.bikeApproachEnabledProvider?.call() != true) return null;
    final source = _activeCameraConfig(false);
    if (source == null || source.isFrontCameraTest) return null;
    final status = widget.bikeApproachStatusProvider?.call();
    if (status == null) return null;
    if (!MapBikeConsolidationPolicy.shouldShowApproachOverlay(
      status: status,
      aiStatus: widget.cameraAiStatusProvider?.call(),
    )) {
      return null;
    }
    return status;
  }

  MonitorAiPipStatus? _aiStatusForPip(bool secondary) {
    if (secondary) {
      if (_secondaryUsesExternal) {
        return widget.secondaryCameraAiStatusProvider?.call();
      }
      return _secondaryMapCamera?.aiPipStatus;
    }
    if (_primaryUsesExternal) return widget.cameraAiStatusProvider?.call();
    return _primaryMapCamera?.aiPipStatus;
  }
}
