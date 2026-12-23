package com.example.fishpreuner.data.remote.dto

import com.google.gson.annotations.SerializedName

data class JumlahNotifikasiResponse(
    val success: Boolean,
    val message: String,
    val data: JumlahNotifikasiData
)

data class JumlahNotifikasiData(
    @SerializedName("jumlah_belum_dibaca")
    val jumlahBelumDibaca: Int
)
