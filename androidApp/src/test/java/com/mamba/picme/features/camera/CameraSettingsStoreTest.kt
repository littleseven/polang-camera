package com.mamba.picme.features.camera

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import com.mamba.picme.domain.model.VoiceCommandMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class CameraSettingsStoreTest {

    @Test
    fun voiceEntryIsVisibleWithoutEnablingRecognition() = runTest {
        val store = CameraSettingsStore(RuntimeEnvironment.getApplication())

        assertTrue(store.voiceEntryEnabledFlow.first())
        assertEquals(VoiceCommandMode.DISABLED, store.voiceCommandModeFlow.first())
    }
}
