package com.example.fishpreuner.data.remote.dto

data class KategoriDto(
    val id_kategori: Long,
    val nama_kategori: String,
    val deskripsi: String? = null
)