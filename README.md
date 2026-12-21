# react-native-kakao-map-v2

React Native wrapper for **Kakao Maps SDK v2** on Android and iOS.

## Native SDK & Compatibility

| Component | Version |
| :--- | :--- |
| React Native | `0.85.x` (New Architecture / Interop) |
| Android Kakao Maps SDK (`com.kakao.maps.open:android`) | `2.15.2` |
| iOS Kakao Maps SDK (`KakaoMapsSDK`) | `2.12.19` |
| Android Min SDK / Compile SDK | `24` / `36` (Kotlin `2.1.20`, Java `17`) |
| Node.js | `>= 20.19.4` |

## Installation

```sh
npm install react-native-kakao-map-v2
# or
yarn add react-native-kakao-map-v2
```

### Android Setup

1. The library automatically registers Kakao's Maven repository (`https://devrepo.kakao.com/nexus/repository/kakaomap-releases/`).
2. Add your Kakao Native App Key to `android/app/src/main/AndroidManifest.xml` inside `<application>`:

```xml
<meta-data
  android:name="com.kakao.vectormap.APP_KEY"
  android:value="YOUR_KAKAO_NATIVE_APP_KEY" />
```

3. Place marker/label drawable icons referenced by name (e.g., `station_marker_active`, `current_location_marker`) in `android/app/src/main/res/drawable*`.

### iOS Setup

1. Install CocoaPods dependencies:

```sh
cd ios && pod install
```

2. Add your Kakao Native App Key to `ios/<YourApp>/Info.plist`:

```xml
<key>KAKAO_APP_KEY</key>
<string>YOUR_KAKAO_NATIVE_APP_KEY</string>
```

3. Add marker/label image assets referenced by name into your Xcode `Images.xcassets`.

## Usage

```tsx
import React, { useState } from 'react';
import { StyleSheet, View } from 'react-native';
import {
  KakaoMapV2View,
  type CameraChangeEvent,
  type BalloonLabelSelectEvent,
  type LodLabelSelectEventEvent,
  type NativeSyntheticEvent,
} from 'react-native-kakao-map-v2';

export default function MapScreen() {
  const [selectedLabelId, setSelectedLabelId] = useState<string | undefined>();

  return (
    <View style={styles.container}>
      <KakaoMapV2View
        style={styles.map}
        centerPosition={{
          latitude: 33.4996,
          longitude: 126.5312,
          zoomLevel: 15,
        }}
        rotate={0}
        tilt={0}
        showCurrentLocationMarker={true}
        currentLocationMarkerOption={{
          markerImage: 'current_location_marker',
          rotateMap: false,
          offsetX: 0.5,
          offsetY: 0.7,
        }}
        balloonLabels={[
          {
            id: 'station-1',
            latitude: 33.4996,
            longitude: 126.5312,
            title: 'Jeju City Hall',
            activeIcon: 'station_marker_active',
            inactiveIcon: 'station_marker_inactive',
          },
        ]}
        selectedBalloonLabel={selectedLabelId}
        routeLines={[
          {
            id: 'route-1',
            segments: [
              {
                coordinates: [
                  { latitude: 33.4996, longitude: 126.5312 },
                  { latitude: 33.506, longitude: 126.493 },
                ],
                lineColor: '#FF6B00',
                lineWidth: 6,
                strokeColor: '#FFFFFF',
                strokeWidth: 2,
              },
            ],
          },
        ]}
        onCameraChange={(e) => {
          console.log('Camera moved:', e.nativeEvent.cameraPosition);
        }}
        onBalloonLabelSelect={(e) => {
          setSelectedLabelId(e.nativeEvent.labelId);
        }}
        onLodLabelSelect={(e) => {
          console.log('LOD label selected:', e.nativeEvent.labelId);
        }}
      />
    </View>
  );
}

const styles = StyleSheet.create({
  container: { flex: 1 },
  map: { flex: 1 },
});
```

## API Reference (`KakaoMapV2View`)

### Props

| Prop | Type | Description |
| :--- | :--- | :--- |
| `style` | `ViewStyle` | **Required.** Layout style for the native map view. |
| `centerPosition` | `CenterPosition` | `{ latitude: number; longitude: number; zoomLevel: number }` |
| `rotate` | `number` | Camera rotation angle (radians). |
| `tilt` | `number` | Camera tilt angle (radians). |
| `lodLabels` | `LodLabel[]` | Level-of-detail map labels with styles, icons, and text lines. |
| `balloonLabels` | `BalloonLabels[]` | Selectable balloon markers with active/inactive icons and title. |
| `selectedBalloonLabel` | `string` | ID of the currently selected balloon label. |
| `routeLines` | `RouteLine[]` | Polylines grouped by `id` and styled `RouteLineSegment[]`. |
| `showCurrentLocationMarker` | `boolean` | Shows or hides the current-location indicator marker. |
| `currentLocationMarkerOption` | `CurrentLocationMarkerOption` | Custom icon, rotation, and anchor offset (`offsetX`, `offsetY`) for the current-location marker. |
| `onCameraChange` | `(e: NativeSyntheticEvent<CameraChangeEvent>) => void` | Fired when the camera stops moving, providing updated position and `gestureType`. |
| `onBalloonLabelSelect` | `(e: NativeSyntheticEvent<BalloonLabelSelectEvent>) => void` | Fired when a balloon label is tapped (or deselected with `labelId: undefined`). |
| `onLodLabelSelect` | `(e: NativeSyntheticEvent<LodLabelSelectEventEvent>) => void` | Fired when a clickable LOD label is tapped (`labelId`, `layerId`). |

### Exported TypeScript Types

All types are exported directly from the package root (`react-native-kakao-map-v2`):
- `KakaoMapV2Props`
- `LatLng`, `CenterPosition`
- `LodLabel`, `LabelStyle`, `TextStyle`, `BalloonLabels`, `CurrentLocationMarkerOption`
- `RouteLine`, `RouteLineSegment`
- `CameraChangeEvent`, `BalloonLabelSelectEvent`, `LodLabelSelectEventEvent`

## Contributing

See the [contributing guide](CONTRIBUTING.md) to learn how to contribute to the repository and the development workflow.

## License

MIT

---

Made with [create-react-native-library](https://github.com/callstack/react-native-builder-bob)
