package com.example.fishpreuner.data.remote.dto

data class ProfilKonsumenResponse(
    val success: Boolean,
    val message: String,
    val data: ProfilKonsumenDto?
)

data class ProfilKonsumenDto(
    val id_pengguna: Long,
    val nama: String,
    val email: String,
    val nomor_telepon: String?,
    val alamat: String?,
    val garis_lintang: Double?,
    val garis_bujur: Double?
)
