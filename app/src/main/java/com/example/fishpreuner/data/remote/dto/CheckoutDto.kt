package com.example.fishpreuner.data.remote.dto

import com.google.gson.JsonElement

data class CheckoutRequest(
    val nama_penerima: String,
    val no_telepon_penerima: String,
    val metode_penyerahan: String,
    val alamat_pengiriman: String? = null,
    val metode_pembayaran: String
)

data class CheckoutResponse(
    val success: Boolean,
    val message: String,
    val data: JsonElement? = null
)