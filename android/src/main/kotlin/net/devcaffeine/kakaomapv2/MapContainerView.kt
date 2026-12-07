package net.devcaffeine.kakaomapv2

import android.graphics.PointF
import android.util.Log
import android.widget.RelativeLayout
import com.facebook.react.bridge.ReactApplicationContext
import com.facebook.react.uimanager.ThemedReactContext
import com.facebook.react.uimanager.UIManagerHelper
import com.facebook.react.uimanager.events.Event
import com.kakao.vectormap.KakaoMap
import com.kakao.vectormap.KakaoMapReadyCallback
import com.kakao.vectormap.LatLng
import com.kakao.vectormap.MapLifeCycleCallback
import com.kakao.vectormap.MapView
import net.devcaffeine.kakaomapv2.camera.KakaoMapCameraManager
import net.devcaffeine.kakaomapv2.event.NativeEventEmitter
import net.devcaffeine.kakaomapv2.event.ViewEventDispatcher
import net.devcaffeine.kakaomapv2.label.balloon.BalloonMarkerManager
import net.devcaffeine.kakaomapv2.label.delegater.LabelEventDelegator
import net.devcaffeine.kakaomapv2.label.location.CurrentLocationMarkerManager
import net.devcaffeine.kakaomapv2.label.lodlabel.LodLabelManager
import net.devcaffeine.kakaomapv2.lines.RouteLineManager

class MapContainerView(
  private val reactContext: ThemedReactContext,
  applicationContext: ReactApplicationContext
) : RelativeLayout(reactContext),
  ViewEventDispatcher,
  KakaoMap.OnTerrainClickListener {
  private val logTag = "KakaoMapV2View"
  private var mapView: MapView
  var kakaoMap: KakaoMap? = null
    private set

  private val nativeEventEmitter = NativeEventEmitter(this, reactContext)
  val lodLabelManager = LodLabelManager(applicationContext, nativeEventEmitter)
  val balloonMarkerManager = BalloonMarkerManager(applicationContext, nativeEventEmitter)
  val cameraManager = KakaoMapCameraManager(nativeEventEmitter)
  private val labelEventListener = LabelEventDelegator(balloonMarkerManager)
  val currentLocationMarkerManager = CurrentLocationMarkerManager(applicationContext)
  val routeLineManager = RouteLineManager()

  init {
    inflate(reactContext, R.layout.layout_map_container, this)
    mapView = findViewById(R.id.map_view)
    mapView.start(object : MapLifeCycleCallback() {
      override fun onMapDestroy() {
        Log.i(logTag, "onMapDestroy")
      }

      override fun onMapError(error: Exception?) {
        Log.e(logTag, "KakaoMap Failed", error)
      }
    }, MapLifecycleHandler())
  }

  public fun start(lifeCycleCallback: MapLifeCycleCallback, vararg readyCallback: KakaoMapReadyCallback) {
    mapView.start(lifeCycleCallback, *readyCallback)
  }

  inner class MapLifecycleHandler : KakaoMapReadyCallback() {
    override fun onMapReady(kakaoMap: KakaoMap) {
      Log.i(logTag, "KakaoMapV2 has been initialized")
      this@MapContainerView.kakaoMap = kakaoMap
      kakaoMap.setOnCameraMoveEndListener(cameraManager)
      kakaoMap.setOnLabelClickListener(labelEventListener)
      kakaoMap.setOnLodLabelClickListener(lodLabelManager)
      kakaoMap.setOnTerrainClickListener(this@MapContainerView)
      lodLabelManager.renderLabels(kakaoMap)
      balloonMarkerManager.render(kakaoMap)
      currentLocationMarkerManager.updateVisibility(kakaoMap)
      routeLineManager.renderLines(kakaoMap)
    }

    override fun getZoomLevel(): Int {
      return cameraManager.getZoomLevel()
    }

    override fun getPosition(): LatLng {
      return cameraManager.getLatLng()
    }
  }

  override fun <T : Event<T>> dispatchEvent(event: T) {
    val dispatcher = UIManagerHelper.getEventDispatcherForReactTag(reactContext, id)
    dispatcher?.dispatchEvent(event)
  }

  override fun getViewId(): Int = id

  override fun getSurfaceId(): Int = reactContext.surfaceId

  override fun onTerrainClicked(kakaoMap: KakaoMap?, position: LatLng?, screenPoint: PointF?) {
    balloonMarkerManager.onSelectLabel(null)
  }
}
