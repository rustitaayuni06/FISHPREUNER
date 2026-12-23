package com.example.fishpreuner.data.remote.dto

data class KetertelusuranRequest(
    val asal_bahan_baku: String,
    val identitas_produsen: String,
    val lokasi_produksi: String
)

data class KetertelusuranResponse(
    val success: Boolean,
    val message: String,
    val data: KetertelusuranData?
)

data class KetertelusuranData(
    val id_ketertelusuran: Long?,
    val id_produk: Long?,
    val id_batch: Long?,
    val asal_bahan_baku: String?,
    val identitas_produsen: String?,
    val lokasi_produksi: String?,
    val tanggal_pembaruan: String?
)
