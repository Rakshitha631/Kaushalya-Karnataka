package com.kaushalya.karnataka

data class ServiceCard(
    val id: String = "",
    val serviceName: String = "",
    val price: String = "",
    val priceType: String = "Fixed" // "Fixed" or "Starting at"
)