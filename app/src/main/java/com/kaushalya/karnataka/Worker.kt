package com.kaushalya.karnataka

data class Worker(
    val id: String = "",
    val name: String = "",
    val skill: String = "",
    val location: String = "",
    val phone: String = "",
    val experience: String = "",
    val description: String = "",
    val rating: Double = 0.0,
    val ratingCount: Int = 0,
    val profileImageUrl: String = "",
    val costPerDay: String = ""
)