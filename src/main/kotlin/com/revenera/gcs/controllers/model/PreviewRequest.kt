package com.revenera.gcs.controllers.model

import java.time.Instant

data class PreviewRequest(
    val hostId: HostId = HostId()
)

data class ClsAuthorizationRequest(
    val user: String,
    val password: String
)

data class ClsAuthorizationResponse(
    val expires: String,
    val token: String) {

    companion object {
        val MIN = ClsAuthorizationResponse(
            expires = Instant.MIN.toString(),
            token = ""
        )
    }

    fun expiresAsInstant(): Instant =
        Instant.parse(expires)

    fun hasExpired(seconds: Long = 60L): Boolean =
        expiresAsInstant().isBefore(Instant.now().minusSeconds(seconds))

}