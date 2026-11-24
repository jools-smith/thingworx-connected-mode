package com.revenera.gcs.controllers.model

import com.fasterxml.jackson.annotation.JsonProperty

data class ActivationRequest(
    val hostId: HostId = HostId(),
    @JsonProperty("borrow-interval")
    val borrowInterval: String = "",
    val incremental: Boolean = false,
    val partial: Boolean = false,
    val features: List<LicenseFeature> = emptyList()
)