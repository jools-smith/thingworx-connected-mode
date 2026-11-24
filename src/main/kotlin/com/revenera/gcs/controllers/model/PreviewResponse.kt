package com.revenera.gcs.controllers.model

data class PreviewResponse(
    val requestHostId: HostId = HostId(),
    val features: List<Feature> = emptyList(),
    val statusList: List<Any> = emptyList()
)