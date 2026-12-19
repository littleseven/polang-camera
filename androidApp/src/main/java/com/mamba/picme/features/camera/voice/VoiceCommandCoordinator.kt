package com.mamba.picme.features.camera.voice

import com.mamba.picme.agent.core.model.context.MediaType
import com.mamba.picme.agent.core.platform.voice.AsrEngine
import com.mamba.picme.agent.core.platform.voice.InputAudioDevice
import com.mamba.picme.beauty.api.BeautySettings
import com.mamba.picme.beauty.api.FilterType
import com.mamba.picme.beauty.api.StyleFilter
import com.mamba.picme.core.common.Logger
import com.mamba.picme.domain.model.AiAgentCommand
import com.mamba.picme.domain.model.VoiceCommandMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class VoiceCommandCoordinator(
    private val asrEngine: AsrEngine,
    private val onCommand: (AiAgentCommand) -> Unit,
    private val scope: CoroutineScope,
    private val onTranscript: ((String) -> Unit)? = null,
    private val onAgentResponse: ((Result<AiAgentCommand>) -> Unit)? = null,
    context: android.content.Context? = null,
) {
    private val pushToTalkEngine = PushToTalkEngine(asrEngine, scope, context)
    private val wakeWordEngine = WakeWordEngine(asrEngine, scope, context)
    private val commandMutex = Mutex()

    val currentInputDevice: InputAudioDevice get() = pushToTalkEngine.currentInputDevice

    var mode: VoiceCommandMode = VoiceCommandMode.PUSH_TO_TALK
        set(value) {
            if (field == value) return
            if (field == VoiceCommandMode.WAKE_WORD) stopWakeWordListening()
            field = value
        }

    var currentCameraState = CameraStateSnapshot()

    fun startWakeWordListening() {
        if (mode == VoiceCommandMode.WAKE_WORD) wakeWordEngine.start(::processTranscript)
    }

    fun stopWakeWordListening() = wakeWordEngine.stop()
    fun startPushToTalk() = pushToTalkEngine.start(::processTranscript)
    fun stopPushToTalk() = pushToTalkEngine.stop()

    fun release() {
        stopWakeWordListening()
        stopPushToTalk()
        asrEngine.release()
    }

    private fun processTranscript(transcript: String) {
        if (transcript.isBlank()) return
        scope.launch {
            commandMutex.withLock {
                onTranscript?.invoke(transcript)
                val result = parseVoiceCommand(transcript, currentCameraState)
                onAgentResponse?.invoke(result)
                result.onSuccess { command ->
                    if (command !is AiAgentCommand.TextReply) {
                        withContext(Dispatchers.Main) { onCommand(command) }
                    }
                }.onFailure { Logger.e("VoiceCommand", "Unrecognized voice command", it) }
            }
        }
    }

    data class CameraStateSnapshot(
        val beautySettings: BeautySettings = BeautySettings(),
        val filterType: FilterType = FilterType.NONE,
        val styleFilter: StyleFilter = StyleFilter.NONE,
        val zoomRatio: Float = 1f,
        val exposureCompensation: Int = 0,
        val captureMode: MediaType = MediaType.PHOTO,
        val isRecording: Boolean = false,
    )
}
