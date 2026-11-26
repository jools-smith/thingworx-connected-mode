package com.revenera.gcs.controllers

import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.client.RestClientResponseException

@RestControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(RestClientResponseException::class)
    fun handleRestClientException(
        ex: RestClientResponseException
    ): ResponseEntity<String> {

        return ResponseEntity
            .status(ex.statusCode)
            .headers { headers ->
                ex.responseHeaders?.contentType?.let {
                    headers.contentType = it
                }
            }
            .body(ex.responseBodyAsString)
    }
}