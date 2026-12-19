package com.mamba.picme.agent.core.model.context

data class MediaAsset(
    val id: Long = 0,
    val uri: String,
    val type: MediaType,
    val captureDate: Long,
    val fileName: String,
    val duration: Long? = null,
    val hasFace: Boolean = false,
    val faceId: String? = null,
    val source: String? = null,
    val labels: String? = null,
    val ocrText: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val locationName: String? = null,
    val city: String? = null,
    val indexedAt: Long? = null,
    val faceFocusY: Float? = null,
    val aestheticScore: Float? = null,
    val faceQualityScore: Float? = null,
)

enum class MediaType { PHOTO, VIDEO, DOCUMENT }
