package com.example.fishpreuner.core.network

import com.example.fishpreuner.data.remote.api.ApiService
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {

    // Alamat API Laravel melalui jaringan Wi-Fi.
    private const val BASE_URL = "http://192.168.100.10:8000/api/"

    // Membuat Retrofit satu kali.
    val apiService: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
