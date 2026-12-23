package com.example.fishpreuner.data.remote.dto

data class QrisResponse(
    val success: Boolean,
    val message: String,
    val data: QrisData?
)

data class QrisData(
    val qris_url: String?
)
