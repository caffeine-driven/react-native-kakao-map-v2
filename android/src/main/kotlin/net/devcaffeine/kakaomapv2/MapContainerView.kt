package net.devcaffeine.kakaomapv2

import android.graphics.PointF
import android.util.Log
import android.view.View
import android.widget.RelativeLayout
import com.facebook.react.bridge.LifecycleEventListener
import com.facebook.react.bridge.ReactApplicationContext
import com.facebook.react.uimanager.ThemedReactContext
import com.facebook.react.uimanager.UIManagerHelper
import com.facebook.react.uimanager.events.Event
import com.kakao.vectormap.KakaoMap
import com.kakao.vectormap.KakaoMapReadyCallback
import com.kakao.vectormap.LatLng
import com.kakao.vectormap.MapLifeCycleCallback
import com.kakao.vectormap.MapView
import com.kakao.vectormap.graphics.gl.GLSurfaceView as KakaoGLSurfaceView
import com.kakao.vectormap.graphics.vk.VKSurfaceView as KakaoVKSurfaceView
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
  KakaoMap.OnTerrainClickListener,
  LifecycleEventListener {
  private val logTag = "KakaoMapV2View"
  private var mapView: MapView
  var kakaoMap: KakaoMap? = null
    private set

  private var isStarted = false
  private var isPaused = false
  private var isFinished = false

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
    reactContext.addLifecycleEventListener(this)
    startMapView()
  }

  private fun startMapView() {
    isStarted = true
    isPaused = false
    mapView.start(object : MapLifeCycleCallback() {
      override fun onMapDestroy() {
        Log.i(logTag, "onMapDestroy")
      }

      override fun onMapError(error: Exception?) {
        Log.e(logTag, "KakaoMap Failed", error)
      }
    }, MapLifecycleHandler())
    mapView.setFinishManually(true)
  }

  public fun start(lifeCycleCallback: MapLifeCycleCallback, vararg readyCallback: KakaoMapReadyCallback) {
    isStarted = true
    isPaused = false
    mapView.start(lifeCycleCallback, *readyCallback)
    mapView.setFinishManually(true)
  }

  private fun pauseMapIfNeeded() {
    if (isStarted && !isPaused && !isFinished) {
      mapView.pause()
      isPaused = true
    }
  }

  private fun resumeMapIfNeeded() {
    if (isStarted && isPaused && !isFinished && isAttachedToWindow && visibility == View.VISIBLE) {
      when (val surface = mapView.surfaceView) {
        is KakaoGLSurfaceView -> {
          surface.onResume()
          mapView.resume()
          surface.requestRender()
        }
        is KakaoVKSurfaceView -> {
          surface.onResume()
          mapView.resume()
          surface.requestRender()
        }
        else -> {
          mapView.resume()
        }
      }
      isPaused = false
    }
  }

  override fun onAttachedToWindow() {
    super.onAttachedToWindow()
    post { resumeMapIfNeeded() }
  }

  override fun onDetachedFromWindow() {
    pauseMapIfNeeded()
    super.onDetachedFromWindow()
  }

  override fun onVisibilityChanged(changedView: View, visibility: Int) {
    super.onVisibilityChanged(changedView, visibility)
    if (visibility == View.VISIBLE) {
      post { resumeMapIfNeeded() }
    } else {
      pauseMapIfNeeded()
    }
  }

  override fun onHostResume() {
    post { resumeMapIfNeeded() }
  }

  override fun onHostPause() {
    pauseMapIfNeeded()
  }

  override fun onHostDestroy() {
    destroy()
  }

  fun destroy() {
    if (isFinished) {
      return
    }
    isFinished = true
    reactContext.removeLifecycleEventListener(this)
    if (isStarted) {
      mapView.finish()
    }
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
