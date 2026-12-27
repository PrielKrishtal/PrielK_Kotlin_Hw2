package com.example.hw2_prielk.model

data class Score(
    val score: Int,
    val timestamp: Long,
    val lat: Double? = null,
    val lng: Double? = null
) {
    val hasLocation: Boolean
        get() = lat != null && lng != null
}