package com.example.fishpreuner.data.remote.dto
data class KeranjangUpdateRequest(
    val jumlah: Int
)

data class KeranjangResponse(
    val success: Boolean,
    val message: String,
    val data: KeranjangData?
)

data class KeranjangData(
    val id_keranjang: Long? = null,
    val items: List<KeranjangItemDto>? = null,
    val total: Double? = null
)

data class KeranjangItemResponse(
    val success: Boolean,
    val message: String,
    val data: KeranjangItemDto?
)

data class KeranjangItemDto(
    val id_detail_keranjang: Long,
    val id_produk: Long,
    val nama_produk: String,
    val harga: String,
    val jumlah: Int,
    val stok_tersedia: Int,
    val subtotal: Double,
    val produk: KeranjangProdukDto? = null
)

data class KeranjangProdukDto(
    val id_produk: Long,
    val nama_produk: String,
    val harga: String,
    val foto: String?,
    val deskripsi: String?,
    val id_kategori: Long?
)
