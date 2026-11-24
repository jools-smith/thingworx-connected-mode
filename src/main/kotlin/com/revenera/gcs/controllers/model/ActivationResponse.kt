package com.revenera.gcs.controllers.model

data class ActivationResponse(
    val requestHostId: HostId = HostId(),
    val features: List<Feature> = emptyList(),
    val partitions: List<Any> = emptyList()
)