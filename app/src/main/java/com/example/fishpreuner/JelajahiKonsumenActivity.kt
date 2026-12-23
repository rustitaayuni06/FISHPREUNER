package com.example.fishpreuner

import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.fishpreuner.core.network.ApiClient
import com.example.fishpreuner.data.adapter.ProdukKonsumenAdapter
import com.example.fishpreuner.data.remote.dto.KategoriDto
import com.example.fishpreuner.data.remote.dto.ProdukDto
import com.example.fishpreuner.data.remote.dto.UmkmTerdekatDto
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class JelajahiKonsumenActivity : AppCompatActivity() {

    private lateinit var rvProduk: RecyclerView
    private lateinit var containerKategori: LinearLayout
    private lateinit var tvJumlahProduk: TextView
    private lateinit var tvUrutkan: TextView

    private var accessToken = ""

    private var daftarProduk = listOf<ProdukDto>()
    private var daftarUmkm = listOf<UmkmTerdekatDto>()
    private var daftarKategori = listOf<KategoriDto>()

    private var kategoriTerpilih: Long? = null
    private var permintaanJob: Job? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // PENGATURAN STATUS BAR
        WindowCompat.setDecorFitsSystemWindows(window, true)
        window.statusBarColor = Color.parseColor("#0B2344")

        WindowInsetsControllerCompat(
            window,
            window.decorView
        ).isAppearanceLightStatusBars = false

        setContentView(R.layout.activity_jelajahi_konsumen)

        // SESSION LOGIN
        val prefs = getSharedPreferences(
            "fishpreuner_session",
            MODE_PRIVATE
        )

        accessToken = prefs.getString("access_token", "") ?: ""

        if (accessToken.isEmpty()) {
            Toast.makeText(
                this,
                "Silakan login kembali",
                Toast.LENGTH_SHORT
            ).show()

            finish()
            return
        }

        // INISIALISASI VIEW
        rvProduk = findViewById(R.id.rvProdukJelajahi)
        containerKategori = findViewById(R.id.containerKategoriJelajahi)
        tvJumlahProduk = findViewById(R.id.tvJumlahProdukJelajahi)
        tvUrutkan = findViewById(R.id.tvUrutkanJelajahi)

        // GRID PRODUK 2 KOLOM
        rvProduk.layoutManager = GridLayoutManager(this, 2)
        rvProduk.isNestedScrollingEnabled = false

        // MENU URUTKAN
        tvUrutkan.setOnClickListener {
            tampilkanMenuUrutkan(it)
        }

        // TOMBOL TERDEKAT
        findViewById<View>(R.id.btnTerdekatJelajahi)
            .setOnClickListener {
                ambilUmkm()
                tampilkanPesan(
                    "Memperbarui informasi UMKM terdekat"
                )
            }

        // NAVIGASI
        aturNavigasi()

        // TAMPILKAN KATEGORI AWAL
        tampilkanKategori()

        // AMBIL DATA AWAL
        ambilKategori()
        ambilProduk()
        ambilUmkm()
    }

    // =====================================
    // FUNGSI NAVIGASI HALAMAN
    // =====================================

    private fun bukaHalaman(halaman: Class<*>) {

        if (this::class.java == halaman) {
            return
        }

        val intent = Intent(this, halaman).apply {
            addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
        }

        startActivity(intent)
    }

    // =====================================
    // MENGAMBIL KATEGORI
    // =====================================

    private fun ambilKategori() {
        lifecycleScope.launch {
            try {
                val response = ApiClient.apiService.getKategori(
                    "Bearer $accessToken"
                )

                if (response.isSuccessful) {
                    daftarKategori =
                        response.body()?.data.orEmpty()

                    tampilkanKategori()
                } else {
                    tampilkanPesan(
                        "Gagal mengambil kategori: ${response.code()}"
                    )
                }

            } catch (e: Exception) {
                tampilkanPesan(
                    "Koneksi kategori gagal: ${e.message}"
                )
            }
        }
    }

    // =====================================
    // MENAMPILKAN KATEGORI
    // =====================================

    private fun tampilkanKategori() {
        containerKategori.removeAllViews()

        tambahTombolKategori("Semua", null)

        daftarKategori.forEach { kategori ->
            tambahTombolKategori(
                kategori.nama_kategori,
                kategori.id_kategori
            )
        }

        perbaruiKategoriAktif()
    }

    // =====================================
    // MEMBUAT TOMBOL KATEGORI
    // =====================================

    private fun tambahTombolKategori(
        nama: String,
        idKategori: Long?
    ) {
        val tombol = TextView(this).apply {

            text = nama
            textSize = 10f
            gravity = Gravity.CENTER
            includeFontPadding = false

            setPadding(
                dp(13),
                0,
                dp(13),
                0
            )

            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                dp(29)
            ).apply {
                marginEnd = dp(7)
            }

            setOnClickListener {
                kategoriTerpilih = idKategori

                perbaruiKategoriAktif()
                filterKategori(idKategori)
            }
        }

        tombol.tag = idKategori

        containerKategori.addView(tombol)
    }

    // =====================================
    // UPDATE KATEGORI AKTIF
    // =====================================

    private fun perbaruiKategoriAktif() {

        for (i in 0 until containerKategori.childCount) {

            val tombol =
                containerKategori.getChildAt(i) as TextView

            val aktif = tombol.tag == kategoriTerpilih

            tombol.setTextColor(
                if (aktif) Color.rgb(11, 35, 68)
                else Color.WHITE
            )

            tombol.background = GradientDrawable().apply {

                setColor(
                    if (aktif) Color.WHITE
                    else Color.rgb(23, 57, 91)
                )

                cornerRadius = dp(18).toFloat()
            }
        }
    }

    // =====================================
    // MENGAMBIL SEMUA PRODUK
    // =====================================

    private fun ambilProduk() {

        permintaanJob?.cancel()

        permintaanJob = lifecycleScope.launch {
            try {
                val response = ApiClient.apiService.getProduk(
                    "Bearer $accessToken"
                )

                if (response.isSuccessful) {

                    daftarProduk =
                        response.body()?.data.orEmpty()

                    tampilkanProduk(daftarProduk)

                } else {
                    tampilkanPesan(
                        "Gagal mengambil produk: ${response.code()}"
                    )
                }

            } catch (e: Exception) {
                tampilkanPesan(
                    "Koneksi produk gagal: ${e.message}"
                )
            }
        }
    }

    // =====================================
    // MENAMPILKAN PRODUK
    // =====================================

    private fun tampilkanProduk(data: List<ProdukDto>) {

        rvProduk.adapter = ProdukKonsumenAdapter(data).apply {
            updateUmkm(daftarUmkm)
        }

        tvJumlahProduk.text =
            "${data.size} produk ditemukan"

        findViewById<TextView>(R.id.tvProdukKosong).visibility =
            if (data.isEmpty()) View.VISIBLE else View.GONE
    }

    // =====================================
    // FILTER KATEGORI
    // =====================================

    private fun filterKategori(idKategori: Long?) {

        permintaanJob?.cancel()

        permintaanJob = lifecycleScope.launch {
            try {
                val response = ApiClient.apiService.filterProduk(
                    authorization = "Bearer $accessToken",
                    idKategori = idKategori
                )

                if (response.isSuccessful) {

                    val hasil =
                        response.body()?.data?.data.orEmpty()

                    tampilkanProduk(hasil)

                } else {
                    tampilkanPesan(
                        "Filter kategori gagal: ${response.code()}"
                    )
                }

            } catch (e: Exception) {
                tampilkanPesan(
                    "Filter gagal: ${e.message}"
                )
            }
        }
    }

    // =====================================
    // MENU PENGURUTAN
    // =====================================

    private fun tampilkanMenuUrutkan(view: View) {

        val popup = PopupMenu(this, view)

        popup.menu.add(0, 1, 0, "Semua Produk")
        popup.menu.add(0, 2, 1, "Harga Terendah")
        popup.menu.add(0, 3, 2, "Harga Tertinggi")
        popup.menu.add(0, 4, 3, "Produk Terbaru")
        popup.menu.add(0, 5, 4, "Nama A-Z")

        popup.setOnMenuItemClickListener { item ->

            when (item.itemId) {

                1 -> {
                    kategoriTerpilih = null
                    perbaruiKategoriAktif()
                    ambilProduk()
                }

                2 -> urutkanProduk("harga_terendah")

                3 -> urutkanProduk("harga_tertinggi")

                4 -> urutkanProduk("terbaru")

                5 -> urutkanProduk("nama_az")
            }

            true
        }

        popup.show()
    }

    // =====================================
    // PENGURUTAN PRODUK
    // =====================================

    private fun urutkanProduk(sortBy: String) {

        permintaanJob?.cancel()

        permintaanJob = lifecycleScope.launch {
            try {
                val response = ApiClient.apiService.urutkanProduk(
                    authorization = "Bearer $accessToken",
                    sortBy = sortBy
                )

                if (response.isSuccessful) {

                    val hasil =
                        response.body()?.data?.data.orEmpty()

                    tampilkanProduk(hasil)

                } else {
                    tampilkanPesan(
                        "Pengurutan gagal: ${response.code()}"
                    )
                }

            } catch (e: Exception) {
                tampilkanPesan(
                    "Pengurutan gagal: ${e.message}"
                )
            }
        }
    }

    // =====================================
    // MENGAMBIL UMKM TERDEKAT
    // =====================================

    private fun ambilUmkm() {

        lifecycleScope.launch {
            try {
                val response = ApiClient.apiService.getUmkmTerdekat(
                    authorization = "Bearer $accessToken",
                    radius = 5
                )

                if (response.isSuccessful) {

                    daftarUmkm =
                        response.body()?.data?.umkm.orEmpty()

                    (rvProduk.adapter as? ProdukKonsumenAdapter)
                        ?.updateUmkm(daftarUmkm)

                } else {
                    tampilkanPesan(
                        "Gagal mengambil data UMKM terdekat"
                    )
                }

            } catch (e: Exception) {
                tampilkanPesan(
                    "Koneksi UMKM gagal: ${e.message}"
                )
            }
        }
    }

    // =====================================
    // NAVIGASI BAWAH
    // =====================================

    private fun aturNavigasi() {

        // BERANDA
        findViewById<TextView>(R.id.navBerandaJelajahi)
            .setOnClickListener {
                bukaHalaman(DashboardKonsumenActivity::class.java)
            }

        // JELAJAHI
        // Halaman sedang aktif, tidak perlu membuka Activity baru.

        // KERANJANG
        findViewById<TextView>(R.id.navKeranjangJelajahi)
            .setOnClickListener {
                bukaHalaman(KeranjangKonsumenActivity::class.java)
            }

        // PESANAN
        findViewById<TextView>(R.id.navPesananJelajahi)
            .setOnClickListener {
                bukaHalaman(PesananKonsumenActivity::class.java)
            }

        // PROFIL
        findViewById<TextView>(R.id.navProfilJelajahi)
            .setOnClickListener {
                bukaHalaman(ProfilKonsumenActivity::class.java)
            }
    }

    // =====================================
    // UTILITAS
    // =====================================

    private fun tampilkanPesan(pesan: String) {
        Toast.makeText(
            this,
            pesan,
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun dp(nilai: Int): Int {
        return (
                nilai * resources.displayMetrics.density
                ).toInt()
    }
}
