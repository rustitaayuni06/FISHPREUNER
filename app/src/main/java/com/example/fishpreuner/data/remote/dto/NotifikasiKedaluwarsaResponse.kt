package com.example.fishpreuner.data.remote.dto

data class NotifikasiKedaluwarsaResponse(
    val success: Boolean,
    val message: String?,
    val data: List<NotifikasiKedaluwarsaDto>?
)

data class NotifikasiKedaluwarsaDto(
    val id_notifikasi: Long,
    val id_pengguna: Long?,
    val id_batch: Long?,
    val jenis_notifikasi: String?,
    val pesan: String?,
    val status_baca: Boolean,
    val created_at: String?,
    val batch: BatchNotifikasiDto?
)

data class BatchNotifikasiDto(
    val id_batch: Long?,
    val kode_batch: String?,
    val stok_batch: Int?,
    val tanggal_kedaluwarsa: String?,
    val produk: ProdukNotifikasiDto?
)

data class ProdukNotifikasiDto(
    val nama_produk: String?
)
