package com.mamba.picme.features.camera.voice

import android.content.Context
import com.mamba.picme.agent.core.platform.voice.AsrEngine

fun createDefaultAsrEngine(context: Context): AsrEngine = SystemAsrEngine(context)
