package com.example.fishpreuner.data.remote.dto

import com.google.gson.annotations.SerializedName

data class NotifikasiPesananResponse(
    val success: Boolean,
    val message: String,
    val data: NotifikasiPagination
)

data class NotifikasiPagination(
    val current_page: Int,
    val data: List<NotifikasiPesanan>,
    val last_page: Int,
    val per_page: Int,
    val total: Int
)

data class NotifikasiPesanan(
    @SerializedName("id_notifikasi_pesanan")
    val idNotifikasiPesanan: Long,

    @SerializedName("id_pengguna")
    val idPengguna: Long,

    @SerializedName("id_pesanan")
    val idPesanan: Long?,

    @SerializedName("jenis_notifikasi")
    val jenisNotifikasi: String?,

    val pesan: String,

    @SerializedName("status_baca")
    val statusBaca: Boolean,

    @SerializedName("created_at")
    val createdAt: String?,

    val pesanan: InformasiPesanan?
)

data class InformasiPesanan(
    @SerializedName("id_pesanan")
    val idPesanan: Long,

    @SerializedName("nomor_pesanan")
    val nomorPesanan: String?,

    @SerializedName("status_pesanan")
    val statusPesanan: String?,

    @SerializedName("total_harga")
    val totalHarga: Double?,

    @SerializedName("tanggal_pesanan")
    val tanggalPesanan: String?
)
