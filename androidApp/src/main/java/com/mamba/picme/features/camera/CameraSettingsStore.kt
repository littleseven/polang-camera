package com.mamba.picme.features.camera

import android.content.Context
import android.content.SharedPreferences
import com.mamba.picme.agent.core.model.context.MediaType
import com.mamba.picme.beauty.api.BeautySettings
import com.mamba.picme.beauty.api.FilterType
import com.mamba.picme.beauty.api.StyleFilter
import com.mamba.picme.domain.model.BeautyStrategy
import com.mamba.picme.domain.model.CameraAspectRatioMode
import com.mamba.picme.domain.model.CameraGridMode
import com.mamba.picme.domain.model.CameraMemoryState
import com.mamba.picme.domain.model.CameraSceneMode
import com.mamba.picme.domain.model.DetectionModelType
import com.mamba.picme.domain.model.DetectionStage
import com.mamba.picme.domain.model.FaceDetectIntervalProfile
import com.mamba.picme.domain.model.FaceDetectionEngineMode
import com.mamba.picme.domain.model.InferenceDevicePreference
import com.mamba.picme.domain.model.InferenceEngineType
import com.mamba.picme.domain.model.StageConfig
import com.mamba.picme.domain.model.VoiceCommandMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.withContext
import org.json.JSONObject

class CameraSettingsStore(context: Context) {
    private val preferences = context.getSharedPreferences("camera_settings", Context.MODE_PRIVATE)

    val beautyStrategyFlow = flowOf(BeautyStrategy.BIG_BEAUTY)
    val debugUiEnabledFlow = booleanFlow("debug_ui", false)
    val showCameraInfoInPreviewFlow = booleanFlow("show_camera_info", false)
    val showFaceDebugOverlayFlow = booleanFlow("show_face_debug", false)
    val showLogOverlayFlow = booleanFlow("show_log_overlay", false)
    val faceDetectionEngineModeFlow = enumFlow("face_engine", FaceDetectionEngineMode.MEDIAPIPE)
    val faceDetectionLandmarkModeFlow = booleanFlow("face_landmark_mode", true)
    val adaptiveFaceDetectionIntervalEnabledFlow = booleanFlow("adaptive_face_interval", true)
    val faceDetectIntervalProfileFlow = enumFlow("face_interval", FaceDetectIntervalProfile.BALANCED)
    val glEngineRecoveryAvailableAtFlow = longFlow("gl_recovery_at", 0L)
    val roiStageConfigFlow = stageFlow("roi_stage", StageConfig.defaultRoi())
    val landmarkStageConfigFlow = stageFlow("landmark_stage", StageConfig.defaultLandmark())
    val voiceCommandModeFlow = enumFlow("voice_mode", VoiceCommandMode.DISABLED)
    val voiceEntryEnabledFlow = booleanFlow("voice_entry", false)
    val cameraMemoryStateFlow = preferenceFlow(CAMERA_MEMORY) { readCameraMemory(it) }

    suspend fun updateCameraMemoryState(state: CameraMemoryState) = withContext(Dispatchers.IO) {
        preferences.edit().putString(CAMERA_MEMORY, writeCameraMemory(state)).apply()
    }

    suspend fun updateVoiceCommandMode(mode: VoiceCommandMode) = withContext(Dispatchers.IO) {
        preferences.edit().putString("voice_mode", mode.name).apply()
    }

    suspend fun updateShowLogOverlay(show: Boolean) = withContext(Dispatchers.IO) {
        preferences.edit().putBoolean("show_log_overlay", show).apply()
    }

    suspend fun persistGlEngineFallback(cooldownMs: Long) = withContext(Dispatchers.IO) {
        preferences.edit().putLong("gl_recovery_at", System.currentTimeMillis() + cooldownMs).apply()
    }

    private fun booleanFlow(key: String, default: Boolean): Flow<Boolean> =
        preferenceFlow(key) { it.getBoolean(key, default) }

    private fun longFlow(key: String, default: Long): Flow<Long> =
        preferenceFlow(key) { it.getLong(key, default) }

    private inline fun <reified T : Enum<T>> enumFlow(key: String, default: T): Flow<T> =
        preferenceFlow(key) { prefs ->
            prefs.getString(key, null)?.let { value -> runCatching { enumValueOf<T>(value) }.getOrNull() } ?: default
        }

    private fun stageFlow(key: String, default: StageConfig): Flow<StageConfig> = preferenceFlow(key) { prefs ->
        val model = prefs.enumValue<DetectionModelType>("${key}_model") ?: default.modelType
        val engine = prefs.enumValue<InferenceEngineType>("${key}_engine") ?: model.toEngineType()
        val device = prefs.enumValue<InferenceDevicePreference>("${key}_device") ?: default.devicePreference
        StageConfig(default.stage, model, engine, device)
    }

    private inline fun <reified T : Enum<T>> SharedPreferences.enumValue(key: String): T? =
        getString(key, null)?.let { value -> runCatching { enumValueOf<T>(value) }.getOrNull() }

    private fun <T> preferenceFlow(key: String, read: (SharedPreferences) -> T): Flow<T> = callbackFlow {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, changed ->
            if (changed == key) trySend(read(preferences))
        }
        trySend(read(preferences))
        preferences.registerOnSharedPreferenceChangeListener(listener)
        awaitClose { preferences.unregisterOnSharedPreferenceChangeListener(listener) }
    }

    private fun readCameraMemory(prefs: SharedPreferences): CameraMemoryState {
        val defaults = CameraMemoryState()
        val json = prefs.getString(CAMERA_MEMORY, null)?.let { runCatching { JSONObject(it) }.getOrNull() } ?: JSONObject()
        val beauty = readBeauty(json.optJSONObject("beauty") ?: JSONObject())
        return CameraMemoryState(
            useFrontCamera = json.optBoolean("front", defaults.useFrontCamera),
            captureMode = json.enumValue("captureMode", defaults.captureMode),
            selectedFilter = json.enumValue("filter", defaults.selectedFilter),
            selectedStyleFilter = json.enumValue("style", defaults.selectedStyleFilter),
            beautySettings = beauty,
            aspectRatio = json.enumValue("ratio", defaults.aspectRatio),
            zoomRatio = json.optDouble("zoom", defaults.zoomRatio.toDouble()).toFloat(),
            exposureCompensation = json.optInt("exposure", defaults.exposureCompensation),
            whiteBalanceMode = json.optInt("whiteBalance", defaults.whiteBalanceMode),
            sceneMode = json.enumValue("scene", defaults.sceneMode),
            gridMode = json.enumValue("grid", defaults.gridMode),
        )
    }

    private fun writeCameraMemory(state: CameraMemoryState): String = JSONObject().apply {
        put("front", state.useFrontCamera)
        put("captureMode", state.captureMode.name)
        put("filter", state.selectedFilter.name)
        put("style", state.selectedStyleFilter.name)
        put("beauty", writeBeauty(state.beautySettings))
        put("ratio", state.aspectRatio.name)
        put("zoom", state.zoomRatio.toDouble())
        put("exposure", state.exposureCompensation)
        put("whiteBalance", state.whiteBalanceMode)
        put("scene", state.sceneMode.name)
        put("grid", state.gridMode.name)
    }.toString()

    private fun readBeauty(json: JSONObject): BeautySettings {
        val defaults = BeautySettings()
        return BeautySettings(
            enabled = json.optBoolean("enabled", defaults.enabled),
            smoothing = json.float("smoothing", defaults.smoothing),
            whitening = json.float("whitening", defaults.whitening),
            slimFace = json.float("slimFace", defaults.slimFace),
            bigEyes = json.float("bigEyes", defaults.bigEyes),
            lipColor = json.float("lipColor", defaults.lipColor),
            lipColorIndex = json.optInt("lipColorIndex", defaults.lipColorIndex),
            blush = json.float("blush", defaults.blush),
            blushColorFamily = json.optInt("blushColorFamily", defaults.blushColorFamily),
            bodyEnhancement = json.float("bodyEnhancement", defaults.bodyEnhancement),
            legExtension = json.float("legExtension", defaults.legExtension),
            exposure = json.float("exposure", defaults.exposure),
            contrast = json.float("contrast", defaults.contrast),
            saturation = json.float("saturation", defaults.saturation),
            temperature = json.float("temperature", defaults.temperature),
            tint = json.float("tint", defaults.tint),
            brightness = json.float("brightness", defaults.brightness),
            redAdjustment = json.float("redAdjustment", defaults.redAdjustment),
            greenAdjustment = json.float("greenAdjustment", defaults.greenAdjustment),
            blueAdjustment = json.float("blueAdjustment", defaults.blueAdjustment),
            colorFilter = json.enumValue("colorFilter", defaults.colorFilter),
            styleFilter = json.enumValue("styleFilter", defaults.styleFilter),
        )
    }

    private fun writeBeauty(value: BeautySettings) = JSONObject().apply {
        put("enabled", value.enabled)
        put("smoothing", value.smoothing.toDouble())
        put("whitening", value.whitening.toDouble())
        put("slimFace", value.slimFace.toDouble())
        put("bigEyes", value.bigEyes.toDouble())
        put("lipColor", value.lipColor.toDouble())
        put("lipColorIndex", value.lipColorIndex)
        put("blush", value.blush.toDouble())
        put("blushColorFamily", value.blushColorFamily)
        put("bodyEnhancement", value.bodyEnhancement.toDouble())
        put("legExtension", value.legExtension.toDouble())
        put("exposure", value.exposure.toDouble())
        put("contrast", value.contrast.toDouble())
        put("saturation", value.saturation.toDouble())
        put("temperature", value.temperature.toDouble())
        put("tint", value.tint.toDouble())
        put("brightness", value.brightness.toDouble())
        put("redAdjustment", value.redAdjustment.toDouble())
        put("greenAdjustment", value.greenAdjustment.toDouble())
        put("blueAdjustment", value.blueAdjustment.toDouble())
        put("colorFilter", value.colorFilter.name)
        put("styleFilter", value.styleFilter.name)
    }

    private fun JSONObject.float(key: String, default: Float): Float = optDouble(key, default.toDouble()).toFloat()

    private inline fun <reified T : Enum<T>> JSONObject.enumValue(key: String, default: T): T =
        optString(key, null)?.let { value -> runCatching { enumValueOf<T>(value) }.getOrNull() } ?: default

    private companion object { const val CAMERA_MEMORY = "camera_memory" }
}
