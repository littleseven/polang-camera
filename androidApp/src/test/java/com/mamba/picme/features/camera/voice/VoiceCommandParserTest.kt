package com.mamba.picme.features.camera.voice

import com.mamba.picme.agent.core.model.context.MediaType
import com.mamba.picme.domain.model.AiAgentCommand
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VoiceCommandParserTest {
    private val state = VoiceCommandCoordinator.CameraStateSnapshot()

    @Test
    fun `parses capture flip and video commands without remote agent`() {
        assertTrue(parseVoiceCommand("请拍照", state).getOrThrow() is AiAgentCommand.CapturePhoto)
        assertTrue(parseVoiceCommand("switch camera", state).getOrThrow() is AiAgentCommand.FlipCamera)
        assertEquals(
            MediaType.VIDEO,
            (parseVoiceCommand("视频模式", state).getOrThrow() as AiAgentCommand.SwitchMode).mode,
        )
    }

    @Test
    fun `parses zoom and relative exposure`() {
        assertEquals(2.5f, (parseVoiceCommand("调到2.5倍", state).getOrThrow() as AiAgentCommand.AdjustZoom).zoomRatio)
        val adjusted = parseVoiceCommand(
            "增加曝光",
            state.copy(exposureCompensation = 1),
        ).getOrThrow() as AiAgentCommand.AdjustExposure
        assertEquals(2, adjusted.exposure)
    }
}
