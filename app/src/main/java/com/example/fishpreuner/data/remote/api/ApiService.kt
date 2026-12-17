package com.example.fishpreuner.data.remote.api

import com.example.fishpreuner.data.remote.dto.AuthResponse
import com.example.fishpreuner.data.remote.dto.LoginRequest
import com.example.fishpreuner.data.remote.dto.RegisterRequest
import com.example.fishpreuner.data.remote.dto.ProdukResponse
import com.example.fishpreuner.data.remote.dto.DashboardUmkmResponse
import com.example.fishpreuner.data.remote.dto.ProdukUmkmResponse
import com.example.fishpreuner.data.remote.dto.TambahProdukResponse
import com.example.fishpreuner.data.remote.dto.BasicApiResponse
import com.example.fishpreuner.data.remote.dto.PesananUmkmResponse
import com.example.fishpreuner.data.remote.dto.DetailPesananUmkmResponse
import com.example.fishpreuner.data.remote.dto.PesananActionResponse
import com.example.fishpreuner.data.remote.dto.VerifikasiPembayaranRequest
import com.example.fishpreuner.data.remote.dto.ProfilUmkmResponse
import com.example.fishpreuner.data.remote.dto.UpdateProfilUmkmRequest
import com.example.fishpreuner.data.remote.dto.UpdateLokasiUmkmRequest
import com.example.fishpreuner.data.remote.dto.BatchProdukResponse
import com.example.fishpreuner.data.remote.dto.DetailBatchProdukResponse
import com.example.fishpreuner.data.remote.dto.TambahBatchProdukResponse
import com.example.fishpreuner.data.remote.dto.TambahBatchProdukRequest
import com.example.fishpreuner.data.remote.dto.UpdateBatchProdukRequest
import com.example.fishpreuner.data.remote.dto.PenyesuaianStokBatchRequest
import com.example.fishpreuner.data.remote.dto.KategoriResponse
import com.example.fishpreuner.data.remote.dto.UmkmTerdekatResponse
import com.example.fishpreuner.data.remote.dto.ProfilKonsumenResponse
import com.example.fishpreuner.data.remote.dto.UpdateProfilKonsumenRequest
import com.example.fishpreuner.data.remote.dto.LogoutResponse

import okhttp3.MultipartBody
import okhttp3.RequestBody

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PATCH
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    // ==============================
    // AUTENTIKASI
    // ==============================

    @POST("auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<AuthResponse>

    @GET("auth/me")
    suspend fun getMe(
        @Header("Authorization") authorization: String
    ): Response<AuthResponse>

    @POST("auth/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<AuthResponse>

    @POST("auth/logout")
    suspend fun logout(
        @Header("Authorization") authorization: String
    ): Response<LogoutResponse>


    // ==============================
    // KATEGORI, PRODUK, DAN UMKM TERDEKAT
    // ==============================

    @GET("kategori")
    suspend fun getKategori(
        @Header("Authorization") authorization: String
    ): Response<KategoriResponse>

    @GET("produk")
    suspend fun getProduk(
        @Header("Authorization") authorization: String
    ): Response<ProdukResponse>

    @GET("umkm/terdekat")
    suspend fun getUmkmTerdekat(
        @Header("Authorization") authorization: String,
        @Query("latitude") latitude: Double? = null,
        @Query("longitude") longitude: Double? = null,
        @Query("radius") radius: Int = 5
    ): Response<UmkmTerdekatResponse>


    // ==============================
    // PROFIL KONSUMEN
    // ==============================

    @GET("konsumen/profil")
    suspend fun getProfilKonsumen(
        @Header("Authorization") authorization: String
    ): Response<ProfilKonsumenResponse>

    @PUT("konsumen/profil")
    suspend fun updateProfilKonsumen(
        @Header("Authorization") authorization: String,
        @Body request: UpdateProfilKonsumenRequest
    ): Response<ProfilKonsumenResponse>


    // ==============================
    // DASHBOARD UMKM
    // ==============================

    @GET("umkm/dashboard")
    suspend fun getDashboardUmkm(
        @Header("Authorization") authorization: String
    ): Response<DashboardUmkmResponse>


    // ==============================
    // MANAJEMEN PRODUK UMKM
    // ==============================

    @GET("umkm/produk-saya")
    suspend fun getProdukSaya(
        @Header("Authorization") authorization: String
    ): Response<ProdukUmkmResponse>

    @Multipart
    @POST("umkm/produk")
    suspend fun tambahProduk(
        @Header("Authorization") authorization: String,
        @Part("id_kategori") idKategori: RequestBody,
        @Part("nama_produk") namaProduk: RequestBody,
        @Part("harga") harga: RequestBody,
        @Part("deskripsi") deskripsi: RequestBody,
        @Part foto: MultipartBody.Part
    ): Response<TambahProdukResponse>

    @DELETE("umkm/produk/{id}")
    suspend fun hapusProduk(
        @Header("Authorization") authorization: String,
        @Path("id") id: Long
    ): Response<BasicApiResponse>

    @Multipart
    @POST("umkm/produk/{id}")
    suspend fun editProduk(
        @Header("Authorization") authorization: String,
        @Path("id") id: Long,
        @Part("_method") method: RequestBody,
        @Part("id_kategori") idKategori: RequestBody,
        @Part("nama_produk") namaProduk: RequestBody,
        @Part("harga") harga: RequestBody,
        @Part("deskripsi") deskripsi: RequestBody,
        @Part foto: MultipartBody.Part?
    ): Response<TambahProdukResponse>


    // ==============================
    // MANAJEMEN PESANAN UMKM
    // ==============================

    @GET("umkm/pesanan/")
    suspend fun getPesananUmkm(
        @Header("Authorization") authorization: String
    ): Response<PesananUmkmResponse>

    @GET("umkm/pesanan/{id}")
    suspend fun getDetailPesananUmkm(
        @Header("Authorization") authorization: String,
        @Path("id") id: Long
    ): Response<DetailPesananUmkmResponse>

    @PATCH("umkm/pesanan/{id}/konfirmasi")
    suspend fun konfirmasiPesananUmkm(
        @Header("Authorization") authorization: String,
        @Path("id") id: Long
    ): Response<BasicApiResponse>

    @PATCH("umkm/pesanan/{id}/pembayaran/verifikasi")
    suspend fun verifikasiPembayaranUmkm(
        @Header("Authorization") authorization: String,
        @Path("id") id: Long,
        @Body request: VerifikasiPembayaranRequest
    ): Response<PesananActionResponse>

    @PATCH("umkm/pesanan/{id}/siapkan")
    suspend fun siapkanPesananUmkm(
        @Header("Authorization") authorization: String,
        @Path("id") id: Long
    ): Response<BasicApiResponse>

    @PATCH("umkm/pesanan/{id}/pembayaran/tunai")
    suspend fun konfirmasiPembayaranTunai(
        @Header("Authorization") authorization: String,
        @Path("id") id: Long
    ): Response<BasicApiResponse>


    // ==============================
    // PROFIL DAN LOKASI UMKM
    // ==============================

    @GET("umkm/profil")
    suspend fun getProfilUmkm(
        @Header("Authorization") authorization: String
    ): Response<ProfilUmkmResponse>

    @PUT("umkm/profil")
    suspend fun updateProfilUmkm(
        @Header("Authorization") authorization: String,
        @Body request: UpdateProfilUmkmRequest
    ): Response<ProfilUmkmResponse>

    @PATCH("umkm/lokasi")
    suspend fun updateLokasiUmkm(
        @Header("Authorization") authorization: String,
        @Body request: UpdateLokasiUmkmRequest
    ): Response<BasicApiResponse>


    // ==============================
    // MANAJEMEN BATCH PRODUK UMKM
    // ==============================

    @GET("umkm/batch")
    suspend fun getBatchProduk(
        @Header("Authorization") authorization: String
    ): Response<BatchProdukResponse>

    @GET("umkm/batch/{id}")
    suspend fun getDetailBatch(
        @Header("Authorization") authorization: String,
        @Path("id") id: Long
    ): Response<DetailBatchProdukResponse>

    @POST("umkm/batch")
    suspend fun tambahBatch(
        @Header("Authorization") authorization: String,
        @Body request: TambahBatchProdukRequest
    ): Response<TambahBatchProdukResponse>

    @PUT("umkm/batch/{id}")
    suspend fun updateBatch(
        @Header("Authorization") authorization: String,
        @Path("id") id: Long,
        @Body request: UpdateBatchProdukRequest
    ): Response<DetailBatchProdukResponse>

    @POST("umkm/batch/{id}/penyesuaian-stok")
    suspend fun penyesuaianStokBatch(
        @Header("Authorization") authorization: String,
        @Path("id") id: Long,
        @Body request: PenyesuaianStokBatchRequest
    ): Response<DetailBatchProdukResponse>

    @DELETE("umkm/batch/{id}")
    suspend fun hapusBatch(
        @Header("Authorization") authorization: String,
        @Path("id") id: Long
    ): Response<BasicApiResponse>
}
