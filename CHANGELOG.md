# Changelog

All notable changes to `react-native-kakao-map-v2` are documented in this file.

## [0.3.0] - 2026-12-19

### Changed
- Upgraded React Native target and example app to `0.85.3` and React `19.2.3`.
- Upgraded Android Kakao Maps SDK (`com.kakao.maps.open:android`) from `2.13.0` to `2.15.2`.
- Fixed Android `MapView` lifecycle handling (`pause`/`resume`/`finish` across window detach/attach, visibility changes, host lifecycle, and view drop) to prevent black screens when navigating back to a map screen.
- Upgraded iOS Kakao Maps SDK (`KakaoMapsSDK`) from `2.12.10` to `2.12.19`.
- Fixed iOS balloon marker updates reusing stale `PoiStyle` entries (calling `removePoiStyle` before re-adding), preserved selected marker state across label reloads, and removed temporary `UIHostingController` subviews after snapshotting.
- Modernized Android library Gradle configuration (`compileSdk` / `targetSdk` `36`, Kotlin `2.1.20`, Java `17`, replaced deprecated `lintOptions` with `lint`).
- Removed template `codegenConfig.ios.componentProvider` so React Native's New Architecture uses the Fabric Paper ViewManager interop layer on iOS instead of registering `KakaoMapV2View` as an unimplemented Fabric `RCTComponentViewProtocol` class.
- Re-exported all TypeScript types (`common`, `camera`, `labels`, `lines`, `event`) from the package root.
- Replaced template `README.md` with full setup, usage, and API documentation.

## [0.2.1] - 2025-12-17

### Fixed
- Scoped Android map state per view instance and preserved marker selection across updates.

## [0.2.0] - 2025-12-17

### Changed
- Upgraded React Native and Kakao Maps SDK versions (`2.13.0` Android / `2.12.10` iOS).

## [0.1.0] - 2024-06-26

### Added
- Initial Android and iOS implementation of `KakaoMapV2View` with camera controls, LOD labels, balloon markers, route lines, and current location marker.
