package com.example.fishpreuner.data.remote.dto

// Respons daftar pesanan UMKM.
data class PesananUmkmResponse(
    val success: Boolean,
    val message: String,
    val data: PesananPaginationDto?
)

// Struktur pagination Laravel.
data class PesananPaginationDto(
    val current_page: Int?,
    val data: List<PesananUmkmDto>?,
    val last_page: Int?,
    val per_page: Int?,
    val total: Int?
)

// Data utama pesanan.
data class PesananUmkmDto(
    val id_pesanan: Long,
    val id_pengguna: Long?,
    val id_umkm: Long?,
    val nama_penerima: String?,
    val no_telepon_penerima: String?,
    val alamat_pengiriman: String?,
    val metode_penyerahan: String?,
    val nomor_pesanan: String,
    val total_harga: String,
    val status_pesanan: String,
    val tanggal_pesanan: String?,
    val pengguna: PenggunaPesananDto?,
    val detail_pesanan: List<DetailPesananDto>?,
    val pembayaran: PembayaranPesananDto?
)

// Data konsumen.
data class PenggunaPesananDto(
    val id_pengguna: Long?,
    val nama: String?,
    val nomor_telepon: String?
)

// Rincian produk dalam pesanan.
data class DetailPesananDto(
    val id_detail_pesanan: Long,
    val id_pesanan: Long?,
    val id_produk: Long?,
    val jumlah: Int,
    val harga: String,
    val subtotal: String,
    val produk: ProdukPesananDto?
)

// Informasi produk.
data class ProdukPesananDto(
    val id_produk: Long?,
    val nama_produk: String?,
    val harga: String?,
    val foto: String?,
    val deskripsi: String?
)

// Informasi pembayaran.
data class PembayaranPesananDto(
    val id_pembayaran: Long?,
    val id_pesanan: Long?,
    val metode_pembayaran: String?,
    val status_pembayaran: String?,
    val jumlah_pembayaran: String?,
    val bukti_pembayaran: String?,
    val tanggal_unggah_bukti: String?,
    val batas_pembayaran: String?,
    val tanggal_pembayaran: String?,
    val tanggal_verifikasi: String?,
    val catatan_penolakan: String?
)

// Respons detail pesanan.
data class DetailPesananUmkmResponse(
    val success: Boolean,
    val message: String,
    val data: PesananUmkmDto?
)

// Respons tindakan pesanan.
data class PesananActionResponse(
    val success: Boolean,
    val message: String,
    val data: PesananActionData? = null
)

data class PesananActionData(
    val status_pesanan: String?,
    val status_pembayaran: String?
)

// Request verifikasi pembayaran QRIS.
data class VerifikasiPembayaranRequest(
    val aksi: String,
    val catatan_penolakan: String? = null
)
