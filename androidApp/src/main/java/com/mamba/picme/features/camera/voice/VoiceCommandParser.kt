package com.mamba.picme.features.camera.voice

import com.mamba.picme.agent.core.model.context.MediaType
import com.mamba.picme.domain.model.AiAgentCommand

internal fun parseVoiceCommand(
    transcript: String,
    state: VoiceCommandCoordinator.CameraStateSnapshot,
): Result<AiAgentCommand> {
    val text = transcript.trim().lowercase()
    val zoom = Regex("""(\d+(?:\.\d+)?)\s*(?:倍|x)(?![\d.])""").find(text)
        ?.groupValues?.get(1)?.toFloatOrNull()
    return when {
        text.contains("开始录像") || text.contains("start recording") -> Result.success(AiAgentCommand.ToggleRecording)
        text.contains("停止录像") || text.contains("stop recording") -> Result.success(AiAgentCommand.ToggleRecording)
        text.contains("拍照") || text.contains("拍一张") || text.contains("take photo") || text.contains("capture") ->
            Result.success(AiAgentCommand.CapturePhoto)
        text.contains("翻转") || text.contains("切换摄像头") || text.contains("flip") || text.contains("switch camera") ->
            Result.success(AiAgentCommand.FlipCamera)
        text.contains("视频模式") || text.contains("video mode") -> Result.success(AiAgentCommand.SwitchMode(MediaType.VIDEO))
        text.contains("文档模式") || text.contains("document mode") -> Result.success(AiAgentCommand.SwitchMode(MediaType.DOCUMENT))
        text.contains("拍照模式") || text.contains("photo mode") -> Result.success(AiAgentCommand.SwitchMode(MediaType.PHOTO))
        text.contains("16:9") || text.contains("16比9") -> Result.success(AiAgentCommand.SwitchRatio("16:9"))
        text.contains("4:3") || text.contains("4比3") -> Result.success(AiAgentCommand.SwitchRatio("4:3"))
        text.contains("全屏") || text.contains("full screen") -> Result.success(AiAgentCommand.SwitchRatio("FULL"))
        text.contains("夜景") || text.contains("night") -> Result.success(AiAgentCommand.SwitchScene("NIGHT"))
        text.contains("月亮") || text.contains("moon") -> Result.success(AiAgentCommand.SwitchScene("MOON"))
        text.contains("普通场景") || text.contains("normal scene") -> Result.success(AiAgentCommand.SwitchScene("NONE"))
        zoom != null -> Result.success(AiAgentCommand.AdjustZoom(zoom))
        text.contains("增加曝光") || text.contains("increase exposure") ->
            Result.success(AiAgentCommand.AdjustExposure(state.exposureCompensation + 1))
        text.contains("降低曝光") || text.contains("decrease exposure") ->
            Result.success(AiAgentCommand.AdjustExposure(state.exposureCompensation - 1))
        else -> Result.success(AiAgentCommand.TextReply(""))
    }
}
