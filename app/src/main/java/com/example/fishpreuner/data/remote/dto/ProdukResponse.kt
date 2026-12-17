package com.example.fishpreuner.data.remote.dto

data class ProdukResponse(
    val success: Boolean,
    val message: String,
    val data: List<ProdukDto>?
)
