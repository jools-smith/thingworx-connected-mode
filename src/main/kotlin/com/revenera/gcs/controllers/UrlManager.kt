package com.revenera.gcs.controllers

data class UrlManager(
    val producer: String,
    val domain: String = "com") {

    fun server(id:String) : String =
        "https://$producer.compliance.flexnetoperations.$domain/instances/$id/request"

    fun soap(service:String) : String =
        "https://$producer.flexnetoperations.$domain/flexnet/services/$service"

    fun cmapi(id:String) : String =
        "https://$producer.compliance.flexnetoperations.$domain/api/1.0/instances/$id"
}