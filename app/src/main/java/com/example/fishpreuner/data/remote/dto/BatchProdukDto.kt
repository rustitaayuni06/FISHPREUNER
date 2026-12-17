package com.example.fishpreuner.data.remote.dto

data class BatchProdukResponse(
    val success: Boolean,
    val message: String,
    val data: List<BatchProdukDto>?
)

data class DetailBatchProdukResponse(
    val success: Boolean,
    val message: String,
    val data: BatchProdukDto?
)

data class TambahBatchProdukResponse(
    val success: Boolean,
    val message: String,
    val data: BatchProdukDto?,
    val qr_url: String?
)

data class BatchProdukDto(
    val id_batch: Long,
    val id_produk: Long,
    val kode_batch: String?,
    val tanggal_produksi: String,
    val tanggal_kedaluwarsa: String,
    val stok_batch: Int,
    val kode_qr: String?,
    val qr_path: String?,
    val stok_fisik: Int?,
    val stok_direservasi: Int?,
    val stok_tersedia: Int?,
    val status_batch: String?,
    val produk: ProdukBatchDto?,
    val riwayatPenyesuaianStok: List<RiwayatPenyesuaianStokDto>?
)

data class ProdukBatchDto(
    val id_produk: Long?,
    val nama_produk: String?,
    val foto: String?
)

data class RiwayatPenyesuaianStokDto(
    val id: Long?,
    val jenis_penyesuaian: String?,
    val jumlah: Int?,
    val stok_sebelum: Int?,
    val stok_sesudah: Int?,
    val alasan: String?
)

data class TambahBatchProdukRequest(
    val id_produk: Long,
    val tanggal_produksi: String,
    val tanggal_kedaluwarsa: String,
    val stok_batch: Int
)

data class PenyesuaianStokBatchRequest(
    val jenis_penyesuaian: String,
    val jumlah: Int,
    val alasan: String
)

data class UpdateBatchProdukRequest(
    val tanggal_produksi: String?,
    val tanggal_kedaluwarsa: String?
)
