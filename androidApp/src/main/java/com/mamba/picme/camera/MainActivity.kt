package com.mamba.picme.camera

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.provider.MediaStore
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.mamba.picme.PoLangApplication
import com.mamba.picme.features.camera.CameraScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val container = (application as PoLangApplication).container
        setContent {
            CameraScreen(
                onNavigateToGallery = ::openSystemGallery,
                onNavigateBack = ::finish,
                viewModel = container.mediaViewModel,
                isActivePage = true,
            )
        }
    }

    private fun openSystemGallery() {
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, "image/*")
        }
        try {
            startActivity(intent)
        } catch (_: ActivityNotFoundException) {
        }
    }
}
