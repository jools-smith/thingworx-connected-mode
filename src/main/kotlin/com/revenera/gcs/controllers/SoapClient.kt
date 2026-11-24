package com.revenera.gcs.controllers

import org.springframework.beans.factory.annotation.Value
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Service
import org.springframework.web.client.RestClient

class SoapClient(
    val soapAction: String,
    val accessToken: String) {

    private val client = RestClient.create()

    fun call(url:String, request: String): ResponseEntity<String> {

        return client.post()
            .uri(url)
            .header("Authorization", "Bearer $accessToken")
            .header("SOAPAction", "\"$soapAction\"")
            .contentType(MediaType.TEXT_XML)
            .body(request.trimIndent())
            .retrieve()
            .toEntity(String::class.java)
    }
}