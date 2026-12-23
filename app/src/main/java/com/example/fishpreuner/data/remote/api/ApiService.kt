package com.example.fishpreuner.data.remote.api

import com.example.fishpreuner.data.remote.dto.AuthResponse
import com.example.fishpreuner.data.remote.dto.LoginRequest
import com.example.fishpreuner.data.remote.dto.RegisterRequest
import com.example.fishpreuner.data.remote.dto.ProdukResponse
import com.example.fishpreuner.data.remote.dto.ProdukPaginatedResponse
import com.example.fishpreuner.data.remote.dto.ProdukDetailResponse
import com.example.fishpreuner.data.remote.dto.KeranjangRequest
import com.example.fishpreuner.data.remote.dto.KeranjangResponse
import com.example.fishpreuner.data.remote.dto.KeranjangItemResponse
import com.example.fishpreuner.data.remote.dto.KeranjangUpdateRequest

import com.example.fishpreuner.data.remote.dto.DashboardUmkmResponse
import com.example.fishpreuner.data.remote.dto.ProdukUmkmResponse
import com.example.fishpreuner.data.remote.dto.TambahProdukResponse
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
import com.example.fishpreuner.data.remote.dto.UpdateLokasiKonsumenRequest
import com.example.fishpreuner.data.remote.dto.LogoutResponse
import com.example.fishpreuner.data.remote.dto.BasicApiResponse

import com.example.fishpreuner.data.remote.dto.NotifikasiPesananResponse
import com.example.fishpreuner.data.remote.dto.JumlahNotifikasiResponse
import com.example.fishpreuner.data.remote.dto.DetailNotifikasiResponse


import com.example.fishpreuner.data.remote.dto.KetertelusuranRequest
import com.example.fishpreuner.data.remote.dto.KetertelusuranResponse
import com.example.fishpreuner.data.remote.dto.KetertelusuranKonsumenResponse

import com.example.fishpreuner.data.remote.dto.CheckoutRequest
import com.example.fishpreuner.data.remote.dto.CheckoutResponse
import com.example.fishpreuner.data.remote.dto.QrisResponse

import com.google.gson.JsonObject

import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody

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
import retrofit2.http.Streaming
import com.example.fishpreuner.data.remote.dto.NotifikasiKedaluwarsaResponse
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

    @GET("produk/{id}")
    suspend fun getDetailProduk(
        @Header("Authorization") authorization: String,
        @Path("id") id: Long
    ): Response<ProdukDetailResponse>

    @GET("umkm/terdekat")
    suspend fun getUmkmTerdekat(
        @Header("Authorization") authorization: String,
        @Query("latitude") latitude: Double? = null,
        @Query("longitude") longitude: Double? = null,
        @Query("radius") radius: Int = 5
    ): Response<UmkmTerdekatResponse>


    // ==============================
    // PENCARIAN, FILTER, DAN PENGURUTAN PRODUK
    // ==============================

    @GET("produk/cari")
    suspend fun cariProduk(
        @Header("Authorization") authorization: String,
        @Query("keyword") keyword: String,
        @Query("per_page") perPage: Int = 20
    ): Response<ProdukPaginatedResponse>

    @GET("produk/filter")
    suspend fun filterProduk(
        @Header("Authorization") authorization: String,
        @Query("id_kategori") idKategori: Long? = null,
        @Query("harga_min") hargaMin: Double? = null,
        @Query("harga_max") hargaMax: Double? = null,
        @Query("per_page") perPage: Int = 20
    ): Response<ProdukPaginatedResponse>

    @GET("produk/urutkan")
    suspend fun urutkanProduk(
        @Header("Authorization") authorization: String,
        @Query("sort_by") sortBy: String,
        @Query("per_page") perPage: Int = 20
    ): Response<ProdukPaginatedResponse>


    // ==============================
    // KERANJANG KONSUMEN
    // ==============================

    @GET("keranjang")
    suspend fun getKeranjang(
        @Header("Authorization") authorization: String
    ): Response<KeranjangResponse>

    @POST("keranjang")
    suspend fun tambahKeKeranjang(
        @Header("Authorization") authorization: String,
        @Body request: KeranjangRequest
    ): Response<KeranjangItemResponse>

    @PUT("keranjang/{id}")
    suspend fun updateJumlahKeranjang(
        @Header("Authorization") authorization: String,
        @Path("id") id: Long,
        @Body request: KeranjangUpdateRequest
    ): Response<KeranjangItemResponse>

    @DELETE("keranjang/{id}")
    suspend fun hapusItemKeranjang(
        @Header("Authorization") authorization: String,
        @Path("id") id: Long
    ): Response<BasicApiResponse>


    // ==============================
    // CHECKOUT PESANAN KONSUMEN
    // ==============================

    @POST("pesanan/checkout")
    suspend fun checkoutPesanan(
        @Header("Authorization") authorization: String,
        @Body request: CheckoutRequest
    ): Response<CheckoutResponse>


    // ==============================
    // PESANAN KONSUMEN
    // ==============================

    @GET("pesanan/")
    suspend fun getPesananKonsumen(
        @Header("Authorization") authorization: String
    ): Response<JsonObject>

    @GET("pesanan/{id}")
    suspend fun getDetailPesananKonsumen(
        @Header("Authorization") authorization: String,
        @Path("id") id: Long
    ): Response<JsonObject>

    @PATCH("pesanan/{id}/batal")
    suspend fun batalkanPesananKonsumen(
        @Header("Authorization") authorization: String,
        @Path("id") id: Long
    ): Response<BasicApiResponse>

    @PATCH("pesanan/{id}/konfirmasi-penerimaan")
    suspend fun konfirmasiPenerimaanPesanan(
        @Header("Authorization") authorization: String,
        @Path("id") id: Long
    ): Response<BasicApiResponse>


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

    @PATCH("konsumen/lokasi")
    suspend fun updateLokasiKonsumen(
        @Header("Authorization") authorization: String,
        @Body request: UpdateLokasiKonsumenRequest
    ): Response<BasicApiResponse>


    // ==============================
    // NOTIFIKASI PESANAN KONSUMEN
    // ==============================

    @GET("notifikasi-pesanan/")
    suspend fun getNotifikasiPesanan(
        @Header("Authorization") authorization: String,
        @Query("page") page: Int = 1
    ): Response<NotifikasiPesananResponse>

    @GET("notifikasi-pesanan/belum-dibaca")
    suspend fun getJumlahNotifikasiBelumDibaca(
        @Header("Authorization") authorization: String
    ): Response<JumlahNotifikasiResponse>

    @GET("notifikasi-pesanan/{id}")
    suspend fun getDetailNotifikasi(
        @Header("Authorization") authorization: String,
        @Path("id") id: Long
    ): Response<DetailNotifikasiResponse>

    @PATCH("notifikasi-pesanan/{id}/dibaca")
    suspend fun tandaiNotifikasiDibaca(
        @Header("Authorization") authorization: String,
        @Path("id") id: Long
    ): Response<BasicApiResponse>

    @PATCH("notifikasi-pesanan/dibaca-semua")
    suspend fun tandaiSemuaNotifikasiDibaca(
        @Header("Authorization") authorization: String
    ): Response<BasicApiResponse>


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

    @Streaming
    @GET("umkm/pesanan/{id}/pembayaran/bukti")
    suspend fun getBuktiPembayaranUmkm(
        @Header("Authorization") authorization: String,
        @Path("id") id: Long
    ): Response<ResponseBody>

    @PATCH("umkm/pesanan/{id}/siapkan")
    suspend fun siapkanPesananUmkm(
        @Header("Authorization") authorization: String,
        @Path("id") id: Long
    ): Response<BasicApiResponse>

    @PATCH("umkm/pesanan/{id}/pembayaran/tunai")
    suspend fun konfirmasiPembayaranTunaiUmkm(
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
    // NOTIFIKASI KEDALUWARSA UMKM
    // ==============================

    @GET("umkm/notifikasi/")
    suspend fun getNotifikasiUmkm(
        @Header("Authorization") authorization: String
    ): Response<NotifikasiKedaluwarsaResponse>

    @PATCH("umkm/notifikasi/{id}/dibaca")
    suspend fun tandaiNotifikasiUmkmDibaca(
        @Header("Authorization") authorization: String,
        @Path("id") id: Long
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


    // ==============================
    // KETERTELUSURAN PRODUK UMKM
    // ==============================

    @POST("umkm/batch/{id}/ketertelusuran")
    suspend fun simpanKetertelusuran(
        @Header("Authorization") authorization: String,
        @Path("id") id: Long,
        @Body request: KetertelusuranRequest
    ): Response<KetertelusuranResponse>


    // ==============================
    // KETERTELUSURAN PRODUK KONSUMEN
    // ==============================

    @GET("ketertelusuran/qr/{kodeQr}")
    suspend fun getKetertelusuranKonsumen(
        @Path("kodeQr") kodeQr: String
    ): Response<KetertelusuranKonsumenResponse>


    // ==============================
    // PENGATURAN QRIS UMKM
    // ==============================

    @GET("umkm/qris")
    suspend fun getQrisUmkm(
        @Header("Authorization") authorization: String
    ): Response<QrisResponse>

    @Multipart
    @POST("umkm/qris")
    suspend fun unggahQrisUmkm(
        @Header("Authorization") authorization: String,
        @Part qris: MultipartBody.Part
    ): Response<QrisResponse>

}
