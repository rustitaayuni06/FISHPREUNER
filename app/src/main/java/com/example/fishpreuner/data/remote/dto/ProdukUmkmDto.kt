package com.example.fishpreuner.data.remote.dto

// Envelope respons GET /api/umkm/produk-saya.
data class ProdukUmkmResponse(
    val success: Boolean,
    val message: String,
    val data: List<ProdukUmkmDto>?
)

// Objek produk yang sudah ditambahkan data hitung stok oleh controller.
data class ProdukUmkmDto(
    val id_produk: Long,
    val id_umkm: Long,
    val id_kategori: Long,
    val nama_produk: String,
    val harga: String,
    val foto: String?,
    val deskripsi: String?,
    val kode_qr: String?,
    val stok_fisik: Int,
    val stok_tersedia: Int,
    val stok_kedaluwarsa: Int,
    val kategori_produk: KategoriProdukDto?
)

// Relasi kategori_produk dari Eloquent.
data class KategoriProdukDto(
    val id_kategori: Long,
    val nama_kategori: String
)

// Envelope respons POST /api/umkm/produk.
data class TambahProdukResponse(
    val success: Boolean,
    val message: String,
    val data: TambahProdukData?
)

data class TambahProdukData(
    val produk: ProdukUmkmDto?,
    val qr_code_path: String?
)

// Respons sederhana untuk operasi hapus.
data class BasicApiResponse(
    val success: Boolean,
    val message: String
)
