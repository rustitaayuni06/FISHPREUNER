package com.example.fishpreuner.data.remote.dto

data class ProfilUmkmResponse(
    val success: Boolean,
    val message: String,
    val data: ProfilUmkmDto?
)

data class ProfilUmkmDto(
    val id_umkm: Int,
    val nama_usaha: String,
    val alamat: String,
    val deskripsi_usaha: String?,
    val garis_lintang: Double?,
    val garis_bujur: Double?,
    val email: String?
)

data class UpdateProfilUmkmRequest(
    val nama_usaha: String,
    val alamat: String,
    val deskripsi_usaha: String?
)
