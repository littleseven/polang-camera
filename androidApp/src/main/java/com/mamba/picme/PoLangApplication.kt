package com.mamba.picme

import android.app.Application
import com.mamba.picme.beauty.internal.facedetect.FaceDetectorManager
import com.mamba.picme.beauty.render.PhotoProcessorImpl
import com.mamba.picme.core.image.GpuBeautyProcessor
import com.mamba.picme.core.image.ImageProcessorImpl
import com.mamba.picme.features.camera.CameraSettingsStore
import com.mamba.picme.features.gallery.MediaViewModel

class CameraAppContainer(context: android.content.Context) {
    val faceDetector = FaceDetectorManager(context)
    val userPreferencesRepository = CameraSettingsStore(context)
    val imageProcessor = ImageProcessorImpl(
        GpuBeautyProcessor(context),
        PhotoProcessorImpl(context),
        faceDetector,
    )
    val mediaViewModel = MediaViewModel(context)
}

class PoLangApplication : Application() {
    val container by lazy { CameraAppContainer(this) }
}
