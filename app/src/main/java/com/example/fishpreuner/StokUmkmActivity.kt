package com.example.fishpreuner

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.fishpreuner.core.network.ApiClient
import com.example.fishpreuner.data.adapter.StokProdukAdapter
import com.example.fishpreuner.data.remote.dto.ProdukUmkmDto
import kotlinx.coroutines.launch

class StokUmkmActivity : AppCompatActivity() {

    private lateinit var recyclerStok: RecyclerView
    private lateinit var txtStokKosong: TextView
    private lateinit var txtJumlahProdukStok: TextView
    private lateinit var adapterStok: StokProdukAdapter

    private val daftarProduk = mutableListOf<ProdukUmkmDto>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // PENGATURAN STATUS BAR
        WindowCompat.setDecorFitsSystemWindows(window, true)

        window.statusBarColor = Color.rgb(13, 39, 72)

        WindowInsetsControllerCompat(
            window,
            window.decorView
        ).isAppearanceLightStatusBars = false

        // MEMANGGIL LAYOUT
        setContentView(R.layout.activity_stok_umkm)

        // INISIALISASI KOMPONEN
        recyclerStok = findViewById(R.id.recyclerStok)
        txtStokKosong = findViewById(R.id.txtStokKosong)
        txtJumlahProdukStok = findViewById(R.id.txtJumlahProdukStok)

        // ADAPTER PRODUK
        adapterStok = StokProdukAdapter(
            onKelolaBatchClick = { produk ->
                bukaKelolaBatch(produk)
            },

            onHapusClick = { produk ->
                konfirmasiHapus(produk)
            }
        )

        recyclerStok.layoutManager = LinearLayoutManager(this)
        recyclerStok.adapter = adapterStok

        // NAVIGASI BAWAH
        aturNavigasi()
    }

    override fun onResume() {
        super.onResume()
        muatProdukStok()
    }

    // MENGAMBIL TOKEN LOGIN
    private fun token(): String? {
        return getSharedPreferences(
            "fishpreuner_session",
            MODE_PRIVATE
        ).getString("access_token", null)
    }

    // MEMUAT DATA PRODUK DARI API
    private fun muatProdukStok() {

        val accessToken = token()

        if (accessToken.isNullOrBlank()) {
            tampilkanPesan(
                "Sesi login tidak ditemukan. Silakan login kembali."
            )
            finish()
            return
        }

        lifecycleScope.launch {
            try {

                val response = ApiClient.apiService.getProdukSaya(
                    "Bearer $accessToken"
                )

                if (response.isSuccessful) {

                    val hasil = response.body()

                    if (hasil?.success == true) {

                        daftarProduk.clear()

                        daftarProduk.addAll(
                            hasil.data.orEmpty()
                        )

                        adapterStok.updateData(daftarProduk)

                        txtJumlahProdukStok.text =
                            "Daftar Produk (${daftarProduk.size})"

                        if (daftarProduk.isEmpty()) {

                            txtStokKosong.visibility = View.VISIBLE
                            recyclerStok.visibility = View.GONE

                        } else {

                            txtStokKosong.visibility = View.GONE
                            recyclerStok.visibility = View.VISIBLE
                        }

                    } else {

                        tampilkanPesan(
                            hasil?.message
                                ?: "Data stok gagal dimuat."
                        )
                    }

                } else {

                    tampilkanPesan(
                        "Gagal mengambil data stok. HTTP ${response.code()}"
                    )
                }

            } catch (e: Exception) {

                tampilkanPesan(
                    "Koneksi ke server gagal: ${e.message}"
                )
            }
        }
    }

    // MEMBUKA HALAMAN KELOLA BATCH
    private fun bukaKelolaBatch(produk: ProdukUmkmDto) {

        val intent = Intent(
            this,
            KelolaBatchActivity::class.java
        )

        intent.putExtra(
            "id_produk",
            produk.id_produk
        )

        intent.putExtra(
            "nama_produk",
            produk.nama_produk
        )

        startActivity(intent)
    }

    // KONFIRMASI HAPUS PRODUK
    private fun konfirmasiHapus(produk: ProdukUmkmDto) {

        AlertDialog.Builder(this)
            .setTitle("Hapus Produk")
            .setMessage(
                "Apakah kamu yakin ingin menghapus ${produk.nama_produk}?"
            )
            .setNegativeButton("Batal", null)
            .setPositiveButton("Hapus") { _, _ ->

                hapusProdukDariApi(produk)
            }
            .show()
    }

    // MENGHAPUS PRODUK DARI API
    private fun hapusProdukDariApi(produk: ProdukUmkmDto) {

        val accessToken = token()

        if (accessToken.isNullOrBlank()) {

            tampilkanPesan(
                "Token tidak ditemukan. Silakan login kembali."
            )

            return
        }

        lifecycleScope.launch {
            try {

                val response = ApiClient.apiService.hapusProduk(
                    authorization = "Bearer $accessToken",
                    id = produk.id_produk
                )

                if (
                    response.isSuccessful &&
                    response.body()?.success == true
                ) {

                    tampilkanPesan(
                        response.body()?.message
                            ?: "Produk berhasil dihapus."
                    )

                    muatProdukStok()

                } else {

                    val pesan = response.body()?.message
                        ?: if (response.code() == 409) {

                            "Produk tidak dapat dihapus karena masih memiliki batch atau riwayat transaksi."

                        } else {

                            "Produk gagal dihapus. HTTP ${response.code()}"
                        }

                    tampilkanPesan(pesan)
                }

            } catch (e: Exception) {

                tampilkanPesan(
                    "Penghapusan produk gagal: ${e.message}"
                )
            }
        }
    }

    // NAVIGASI BAWAH
    private fun aturNavigasi() {

        findViewById<View>(R.id.navBeranda)
            .setOnClickListener {
                bukaHalaman(DashboardUmkmActivity::class.java)
            }

        findViewById<View>(R.id.navProduk)
            .setOnClickListener {
                bukaHalaman(ProdukUmkmActivity::class.java)
            }

        findViewById<View>(R.id.navPesanan)
            .setOnClickListener {
                bukaHalaman(PesananUmkmActivity::class.java)
            }

        findViewById<View>(R.id.navStok)
            .setOnClickListener {
                // Sudah berada di halaman Stok.
            }

        findViewById<View>(R.id.navProfil)
            .setOnClickListener {
                bukaHalaman(ProfilUmkmActivity::class.java)
            }
    }

    // MEMBUKA HALAMAN LAIN
    private fun bukaHalaman(halaman: Class<*>) {

        val intent = Intent(this, halaman)

        startActivity(intent)

        finish()
    }

    // MENAMPILKAN PESAN
    private fun tampilkanPesan(pesan: String) {

        Toast.makeText(
            this,
            pesan,
            Toast.LENGTH_LONG
        ).show()
    }
}
