package com.revenera.gcs.controllers

/** handy place top generate the various FNO/CLS URLs */
data class UrlManager(
    val producer: String,
    val domain: String = "com") {

    fun soap(service:String) : String =
        "https://$producer.flexnetoperations.$domain/flexnet/services/$service"

    // compliance endpoints...

    private fun compliance() = "https://$producer.compliance.flexnetoperations.$domain"

    fun authorize() : String =
        "${compliance()}/flexnet/uar/v1/token"

    fun server(id:String) : String =
        "${compliance()}/instances/$id/request"

    fun cmapi(id:String) : String =
        "${compliance()}/api/1.0/instances/$id"
}