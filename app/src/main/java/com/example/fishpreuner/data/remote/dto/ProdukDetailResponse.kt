package com.example.fishpreuner.data.remote.dto

data class ProdukDetailResponse(
    val success: Boolean,
    val message: String,
    val data: ProdukDetailDto?
)

data class ProdukDetailDto(
    val id_produk: Long,
    val id_umkm: Long,
    val id_kategori: Long,
    val nama_produk: String,
    val harga: String,
    val foto: String?,
    val deskripsi: String?,
    val kode_qr: String?,
    val stok_tersedia: Int,
    val kategori_produk: KategoriProdukKatalogDto?,
    val umkm: UmkmDetailDto?
)

data class UmkmDetailDto(
    val id_umkm: Long,
    val nama_usaha: String,
    val alamat: String?,
    val deskripsi_usaha: String?
)
