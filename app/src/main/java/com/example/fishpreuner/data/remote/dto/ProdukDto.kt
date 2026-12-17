package com.example.fishpreuner.data.remote.dto

// Data produk katalog konsumen.
data class ProdukDto(
    val id_produk: Long,
    val id_umkm: Long,
    val id_kategori: Long,
    val nama_produk: String,
    val harga: String,
    val foto: String?,
    val deskripsi: String?,
    val kode_qr: String?,
    val stok_tersedia: Int,
    val kategori_produk: KategoriProdukKatalogDto? = null
)

// Relasi kategori produk.
data class KategoriProdukKatalogDto(
    val id_kategori: Long,
    val nama_kategori: String
)
