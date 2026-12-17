package com.example.fishpreuner.data.remote.dto

// Respons utama dari API Dashboard UMKM.
data class DashboardUmkmResponse(
    val success: Boolean,
    val message: String,
    val data: DashboardUmkmDto?
)

// Data utama dashboard.
data class DashboardUmkmDto(
    val nama_usaha: String?,
    val ringkasan_produk_stok: RingkasanProdukStokDto?,
    val ringkasan_pesanan: RingkasanPesananDto?,
    val peringatan_kedaluwarsa: PeringatanKedaluwarsaDto?
)

// Ringkasan jumlah produk dan stok.
data class RingkasanProdukStokDto(
    val total_produk: Int,
    val stok_fisik: Int,
    val stok_tersedia: Int,
    val stok_kedaluwarsa: Int
)

// Ringkasan status pesanan.
data class RingkasanPesananDto(
    val pesanan_baru: Int,
    val diproses: Int,
    val selesai: Int
)

// Informasi peringatan kedaluwarsa.
data class PeringatanKedaluwarsaDto(
    val total: Int,
    val daftar: List<BatchKedaluwarsaDto>
)

// Detail batch yang mendekati kedaluwarsa.
data class BatchKedaluwarsaDto(
    val id_batch: Int,
    val kode_batch: String,
    val tanggal_kedaluwarsa: String,
    val stok_batch: Int,
    val nama_produk: String
)
