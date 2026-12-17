package com.example.fishpreuner.data.remote.dto

data class LoginRequest(
    val email: String,
    val kata_sandi: String,
    val nama_perangkat: String? = "Android"
)

data class RegisterRequest(
    val nama: String,
    val email: String,
    val kata_sandi: String,
    val kata_sandi_confirmation: String,
    val peran: String,
    val nomor_telepon: String? = null,
    val nama_perangkat: String? = "Android",
    val nama_usaha: String? = null,
    val alamat: String? = null,
    val deskripsi_usaha: String? = null
)

data class AuthResponse(
    val success: Boolean,
    val message: String,
    val token_type: String? = null,
    val access_token: String? = null,
    val expires_at: String? = null,
    val data: PenggunaDto? = null
)

data class PenggunaDto(
    val id_pengguna: Int? = null,
    val nama: String? = null,
    val email: String? = null,
    val peran: String? = null,
    val nomor_telepon: String? = null
)
