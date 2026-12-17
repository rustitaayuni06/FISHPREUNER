package com.example.fishpreuner.data.remote.dto

data class KategoriResponse(
    val success: Boolean,
    val message: String,
    val data: List<KategoriDto>? = emptyList()
)