package com.example.fishpreuner.data.remote.dto

data class KetertelusuranKonsumenResponse(
    val success: Boolean,
    val message: String,
    val data: KetertelusuranKonsumenData?
)

data class KetertelusuranKonsumenData(
    val produk: ProdukTraceDto?,
    val umkm: UmkmTraceDto?,
    val batch: BatchTraceDto?,
    val ketertelusuran: InformasiTraceDto?,
    val riwayat_ketertelusuran: List<RiwayatTraceDto>?
)

data class ProdukTraceDto(
    val nama_produk: String?,
    val foto: String?,
    val deskripsi: String?,
    val kategori: String?
)

data class UmkmTraceDto(
    val nama_usaha: String?,
    val alamat: String?,
    val deskripsi_usaha: String?
)

data class BatchTraceDto(
    val kode_batch: String?,
    val tanggal_produksi: String?,
    val tanggal_kedaluwarsa: String?,
    val status_kedaluwarsa: String?
)

data class InformasiTraceDto(
    val asal_bahan_baku: String?,
    val identitas_produsen: String?,
    val lokasi_produksi: String?,
    val tanggal_pembaruan: String?
)

data class RiwayatTraceDto(
    val informasi_riwayat: String?,
    val tanggal_pencatatan: String?
)
