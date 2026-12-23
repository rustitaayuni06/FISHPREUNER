package com.example.fishpreuner.data.remote.dto

data class ProdukPaginatedResponse(
    val success: Boolean,
    val message: String,
    val data: ProdukPaginationData?
)

data class ProdukPaginationData(
    val current_page: Int,
    val data: List<ProdukDto>?,
    val last_page: Int,
    val per_page: Int,
    val total: Int
)