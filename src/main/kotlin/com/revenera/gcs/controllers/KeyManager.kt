package com.revenera.gcs.controllers

import com.revenera.gcs.ConnectedModeService
import jakarta.annotation.PostConstruct
import jakarta.annotation.PreDestroy
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component

@Component
class KeyManager {
    private val logger = LoggerFactory.getLogger(KeyManager::class.java)

    companion object {
        val der = "SaaSDemoPublic.der"
        val jwt = "SaaSDemoJwt.txt"
    }
    fun getPublicKeyDer(): ByteArray =
        requireNotNull(KeyManager::class.java.getResourceAsStream("/$der")) {
            "$der not found on classpath"
        }.use {
            it.readBytes()
        }

    fun getJwtText(): String =
        requireNotNull(KeyManager::class.java.getResourceAsStream("/$jwt")) {
            "$jwt not found on classpath"
        }.bufferedReader(Charsets.UTF_8).use {
            it.readText()
        }

    @PostConstruct
    fun postConstruct() {
        logger.info("Starting ${ConnectedModeService::class.java}")
    }

    @PreDestroy
    fun preDestroy() {
        logger.info("Stopping ${ConnectedModeService::class.java}")
    }
}