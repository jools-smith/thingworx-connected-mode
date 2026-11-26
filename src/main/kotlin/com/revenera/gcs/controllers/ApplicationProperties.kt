package com.revenera.gcs.controllers

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "application")
data class ApplicationProperties(
    val serverUsername: String,
    val serverPassword: String,
    val producer: String,
    val entitlementOrderService: String,
    val manageDeviceService: String,
    val soapAction: String,
    val accessToken: String,
    val serverJwt: String
)