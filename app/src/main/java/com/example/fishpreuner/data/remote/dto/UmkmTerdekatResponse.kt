package com.example.fishpreuner.data.remote.dto

data class UmkmTerdekatResponse(
    val success: Boolean,
    val message: String,
    val data: UmkmTerdekatData?
)

data class UmkmTerdekatData(
    val lokasi_konsumen: LokasiKonsumenDto?,
    val radius_km: Double,
    val total_umkm: Int,
    val umkm: List<UmkmTerdekatDto>?
)

data class LokasiKonsumenDto(
    val latitude: Double,
    val longitude: Double
)

data class UmkmTerdekatDto(
    val id_umkm: Long,
    val nama_usaha: String,
    val alamat: String?,
    val latitude: Double,
    val longitude: Double,
    val jarak_km: Double
)
