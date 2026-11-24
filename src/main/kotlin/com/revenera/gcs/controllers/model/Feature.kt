package com.revenera.gcs.controllers.model

data class Feature(
    val name: String = "",
    val version: String = "",
    val count: String = "",
    val expires: String = "",
    val finalExpiry: String = "",
    val vendorString: String = "",
    val renewInterval: Int = 0,
    val notice: String = "",
    val issuer: String = "",
    val serialNumber: String = "",
    val issuedDate: String = "",
    val lineItemsInfo: List<LineItemInfo> = emptyList(),
    val maxCount: String = ""
)