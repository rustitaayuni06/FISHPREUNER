package com.example.fishpreuner.data.repository

import com.example.fishpreuner.core.network.ApiClient
import com.example.fishpreuner.data.remote.api.ApiService
import com.example.fishpreuner.data.remote.dto.*
import retrofit2.Response

class PesananUmkmRepository(
    private val apiService: ApiService = ApiClient.apiService
) {

    // 1. Mengambil daftar pesanan UMKM
    suspend fun getPesananUmkm(
        token: String
    ): Response<PesananUmkmResponse> {
        return apiService.getPesananUmkm(
            authorization = token
        )
    }

    // 2. Mengambil detail pesanan UMKM
    suspend fun getDetailPesananUmkm(
        token: String,
        idPesanan: Long
    ): Response<DetailPesananUmkmResponse> {
        return apiService.getDetailPesananUmkm(
            authorization = token,
            id = idPesanan
        )
    }

    // 3. Mengonfirmasi pesanan
    suspend fun konfirmasiPesanan(
        token: String,
        idPesanan: Long
    ): Response<BasicApiResponse> {
        return apiService.konfirmasiPesananUmkm(
            authorization = token,
            id = idPesanan
        )
    }

    // 4. Verifikasi pembayaran QRIS
    suspend fun verifikasiPembayaran(
        token: String,
        idPesanan: Long,
        request: VerifikasiPembayaranRequest
    ): Response<PesananActionResponse> {
        return apiService.verifikasiPembayaranUmkm(
            authorization = token,
            id = idPesanan,
            request = request
        )
    }

    // 5. Menyiapkan pesanan
    suspend fun siapkanPesanan(
        token: String,
        idPesanan: Long
    ): Response<BasicApiResponse> {
        return apiService.siapkanPesananUmkm(
            authorization = token,
            id = idPesanan
        )
    }

    // 6. Konfirmasi pembayaran tunai
    suspend fun konfirmasiPembayaranTunai(
        token: String,
        idPesanan: Long
    ): Response<BasicApiResponse> {
        return apiService.konfirmasiPembayaranTunaiUmkm(
            authorization = token,
            id = idPesanan
        )
    }
}
