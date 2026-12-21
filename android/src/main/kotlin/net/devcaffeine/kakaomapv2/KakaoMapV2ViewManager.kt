package net.devcaffeine.kakaomapv2

import com.facebook.react.bridge.ReactApplicationContext
import com.facebook.react.bridge.ReadableArray
import com.facebook.react.bridge.ReadableMap
import com.facebook.react.uimanager.SimpleViewManager
import com.facebook.react.uimanager.ThemedReactContext
import com.facebook.react.uimanager.annotations.ReactProp

class KakaoMapV2ViewManager(
  private val applicationContext: ReactApplicationContext
) : SimpleViewManager<MapContainerView>() {

  override fun getName() = "KakaoMapV2View"

  override fun createViewInstance(reactContext: ThemedReactContext): MapContainerView {
    return MapContainerView(reactContext, applicationContext)
  }

  override fun onDropViewInstance(view: MapContainerView) {
    view.destroy()
    super.onDropViewInstance(view)
  }

  @ReactProp(name = "centerPosition")
  public fun setCenter(view: MapContainerView, camera: ReadableMap){
    if (camera.hasKey("latitude") && camera.hasKey("longitude") && camera.hasKey("zoomLevel")) {
      val latitude = camera.getDouble("latitude")
      val longitude = camera.getDouble("longitude")
      val zoomLevel = camera.getInt("zoomLevel")
      view.cameraManager.updateCenter(latitude, longitude, zoomLevel)
      val kakaoMap = view.kakaoMap
      if (kakaoMap != null && !view.currentLocationMarkerManager.enabled) {
        view.cameraManager.updateCameraCenter(kakaoMap)
      }
    }
  }

  @ReactProp(name = "rotate", defaultDouble = 0.0)
  public fun rotateMap(view: MapContainerView, rotate: Double) {
    view.cameraManager.updateRotation(rotate)
    val kakaoMap = view.kakaoMap
    if (kakaoMap != null && !view.currentLocationMarkerManager.enabled) {
      view.cameraManager.updateCameraRotation(kakaoMap)
    }
  }

  @ReactProp(name = "tilt", defaultDouble = 0.0)
  public fun tiltMap(view: MapContainerView, tilt: Double) {
    view.cameraManager.updateTilt(tilt)
    val kakaoMap = view.kakaoMap
    if (kakaoMap != null && !view.currentLocationMarkerManager.enabled) {
      view.cameraManager.updateCameraTilt(kakaoMap)
    }
  }

  @ReactProp(name = "lodLabels")
  public fun lodLabels(view: MapContainerView, lodLabels: ReadableArray) {
    view.lodLabelManager.loadLabels(lodLabels)
    view.lodLabelManager.renderLabels(view.kakaoMap)
  }

  @ReactProp(name = "balloonLabels")
  public fun loadBalloonLabels(view: MapContainerView, lodLabels: ReadableArray) {
    view.balloonMarkerManager.loadLabels(lodLabels)
    view.balloonMarkerManager.render(view.kakaoMap)
  }

  @ReactProp(name = "selectedBalloonLabel")
  public fun selectedBalloonLabel(view: MapContainerView, labelId: String?) {
    view.balloonMarkerManager.onSelectLabel(labelId)
  }

  @ReactProp(name = "showCurrentLocationMarker", defaultBoolean = false)
  public fun showCurrentLocationMarker(view: MapContainerView, show: Boolean) {
    if (show){
      view.currentLocationMarkerManager.show(view.kakaoMap)
    } else {
      view.currentLocationMarkerManager.hide(view.kakaoMap)
    }
  }

  @ReactProp(name = "currentLocationMarkerOption")
  public fun currentLocationMarkerOption(view: MapContainerView, markerOptionMap: ReadableMap?) {
    view.currentLocationMarkerManager.loadOption(markerOptionMap)
    val kakaoMap = view.kakaoMap
    if (kakaoMap != null) {
      view.currentLocationMarkerManager.updateVisibility(kakaoMap)
    }
  }

  @ReactProp(name = "routeLines")
  public fun routeLines(view: MapContainerView, routeLines: ReadableArray?) {
    view.routeLineManager.loadLines(routeLines)
    val kakaoMap = view.kakaoMap
    if (kakaoMap != null) {
      view.routeLineManager.renderLines(kakaoMap)
    }
  }

  override fun getExportedCustomDirectEventTypeConstants(): MutableMap<String, Any> {
    return mutableMapOf(
      "onCameraChange" to mapOf("registrationName" to "onCameraChange"),
      "onBalloonLabelSelect" to mapOf("registrationName" to "onBalloonLabelSelect"),
      "onLodLabelSelect" to mapOf("registrationName" to "onLodLabelSelect"),
    )
  }
}
