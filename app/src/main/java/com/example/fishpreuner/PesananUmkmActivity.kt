package com.example.fishpreuner

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

import com.example.fishpreuner.adapter.PesananUmkmAdapter
import com.example.fishpreuner.data.remote.dto.PesananUmkmDto
import com.example.fishpreuner.data.repository.PesananUmkmRepository

import kotlinx.coroutines.launch

class PesananUmkmActivity : AppCompatActivity() {

    private lateinit var recyclerPesanan: RecyclerView
    private lateinit var txtJumlahPesanan: TextView
    private lateinit var txtPesananKosong: TextView
    private lateinit var btnRefreshPesanan: ImageView

    private lateinit var adapter: PesananUmkmAdapter

    private val repository = PesananUmkmRepository()

    private val semuaPesanan =
        mutableListOf<PesananUmkmDto>()

    private var statusAktif = "semua"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pesanan_umkm)

        inisialisasiView()
        aturRecyclerView()
        aturNavigasi()
        aturTabPesanan()

        btnRefreshPesanan.setOnClickListener {
            ambilPesanan()
        }

        ambilPesanan()
    }

    // ==========================================
    // INISIALISASI VIEW
    // ==========================================

    private fun inisialisasiView() {

        recyclerPesanan =
            findViewById(R.id.recyclerPesanan)

        txtJumlahPesanan =
            findViewById(R.id.txtJumlahPesanan)

        txtPesananKosong =
            findViewById(R.id.txtPesananKosong)

        btnRefreshPesanan =
            findViewById(R.id.btnRefreshPesanan)
    }

    // ==========================================
    // RECYCLERVIEW
    // ==========================================

    private fun aturRecyclerView() {

        adapter = PesananUmkmAdapter(
            mutableListOf()
        ) { pesanan ->

            // Membuka halaman detail pesanan
            val intent = Intent(
                this,
                DetailPesananUmkmActivity::class.java
            )

            // Mengirim ID pesanan ke halaman detail
            intent.putExtra(
                "id_pesanan",
                pesanan.id_pesanan
            )

            startActivity(intent)
        }

        recyclerPesanan.layoutManager =
            LinearLayoutManager(this)

        recyclerPesanan.adapter = adapter
    }

    // ==========================================
    // NAVIGASI
    // ==========================================

    private fun aturNavigasi() {

        findViewById<View>(R.id.navBeranda)
            .setOnClickListener {
                bukaHalaman(
                    DashboardUmkmActivity::class.java
                )
            }

        findViewById<View>(R.id.navProduk)
            .setOnClickListener {
                bukaHalaman(
                    ProdukUmkmActivity::class.java
                )
            }

        findViewById<View>(R.id.navPesanan)
            .setOnClickListener {
                // Sudah berada di halaman pesanan.
            }

        findViewById<View>(R.id.navStok)
            .setOnClickListener {
                bukaHalaman(
                    StokUmkmActivity::class.java
                )
            }

        findViewById<View>(R.id.navProfil)
            .setOnClickListener {
                bukaHalaman(
                    ProfilUmkmActivity::class.java
                )
            }
    }

    private fun bukaHalaman(halaman: Class<*>) {

        val intent = Intent(this, halaman)

        startActivity(intent)
        finish()
    }

    // ==========================================
    // TOKEN AUTENTIKASI
    // ==========================================

    private fun token(): String? {

        return getSharedPreferences(
            "fishpreuner_session",
            MODE_PRIVATE
        ).getString("access_token", null)
    }

    // ==========================================
    // MENGAMBIL PESANAN DARI BACKEND
    // ==========================================

    private fun ambilPesanan() {

        val accessToken = token()

        if (accessToken.isNullOrBlank()) {

            tampilkanPesan(
                "Sesi login tidak ditemukan. Silakan login kembali."
            )

            finish()
            return
        }

        btnRefreshPesanan.isEnabled = false
        btnRefreshPesanan.alpha = 0.5f

        lifecycleScope.launch {

            try {

                val response =
                    repository.getPesananUmkm(
                        "Bearer $accessToken"
                    )

                if (response.isSuccessful) {

                    val hasil = response.body()

                    if (hasil?.success == true) {

                        semuaPesanan.clear()

                        semuaPesanan.addAll(
                            hasil.data?.data.orEmpty()
                        )

                        tampilkanPesananSesuaiTab()

                    } else {

                        tampilkanPesan(
                            hasil?.message
                                ?: "Data pesanan gagal dimuat."
                        )
                    }

                } else {

                    val pesanError =
                        response.errorBody()
                            ?.string()
                            ?.takeIf { it.isNotBlank() }

                    tampilkanPesan(
                        pesanError
                            ?: "Gagal mengambil pesanan. HTTP ${response.code()}"
                    )
                }

            } catch (e: Exception) {

                tampilkanPesan(
                    "Koneksi ke server gagal: ${e.message}"
                )

            } finally {

                btnRefreshPesanan.isEnabled = true
                btnRefreshPesanan.alpha = 1.0f
            }
        }
    }

    // ==========================================
    // FILTER TAB PESANAN
    // ==========================================

    private fun aturTabPesanan() {

        findViewById<TextView>(R.id.tabSemuaPesanan)
            .setOnClickListener {

                statusAktif = "semua"

                tampilkanPesananSesuaiTab()
            }

        findViewById<TextView>(R.id.tabPesananBaru)
            .setOnClickListener {

                statusAktif = "menunggu_konfirmasi"

                tampilkanPesananSesuaiTab()
            }

        findViewById<TextView>(R.id.tabDiproses)
            .setOnClickListener {

                statusAktif = "diproses"

                tampilkanPesananSesuaiTab()
            }

        findViewById<TextView>(R.id.tabSiapDiterima)
            .setOnClickListener {

                statusAktif = "siap_diterima"

                tampilkanPesananSesuaiTab()
            }

        findViewById<TextView>(R.id.tabSelesai)
            .setOnClickListener {

                statusAktif = "selesai"

                tampilkanPesananSesuaiTab()
            }
    }

    // ==========================================
    // MENAMPILKAN PESANAN BERDASARKAN STATUS
    // ==========================================

    private fun tampilkanPesananSesuaiTab() {

        val daftarFilter = when (statusAktif) {

            "semua" -> semuaPesanan

            else -> semuaPesanan.filter {
                it.status_pesanan.equals(
                    statusAktif,
                    ignoreCase = true
                )
            }
        }

        adapter.updateData(daftarFilter)

        txtJumlahPesanan.text =
            "${daftarFilter.size} Pesanan"

        if (daftarFilter.isEmpty()) {

            txtPesananKosong.visibility =
                View.VISIBLE

            recyclerPesanan.visibility =
                View.GONE

        } else {

            txtPesananKosong.visibility =
                View.GONE

            recyclerPesanan.visibility =
                View.VISIBLE
        }

        perbaruiTampilanTab()
    }

    // ==========================================
    // TAMPILAN TAB AKTIF
    // ==========================================

    private fun perbaruiTampilanTab() {

        val semuaTab = listOf(
            R.id.tabSemuaPesanan,
            R.id.tabPesananBaru,
            R.id.tabDiproses,
            R.id.tabSiapDiterima,
            R.id.tabSelesai
        )

        semuaTab.forEach { id ->

            findViewById<TextView>(id)
                .setBackgroundResource(
                    R.drawable.bg_tab_pesanan
                )
        }

        val tabAktif = when (statusAktif) {

            "semua" ->
                R.id.tabSemuaPesanan

            "menunggu_konfirmasi" ->
                R.id.tabPesananBaru

            "diproses" ->
                R.id.tabDiproses

            "siap_diterima" ->
                R.id.tabSiapDiterima

            "selesai" ->
                R.id.tabSelesai

            else ->
                R.id.tabSemuaPesanan
        }

        findViewById<TextView>(tabAktif)
            .setBackgroundResource(
                R.drawable.bg_tab_pesanan_aktif
            )
    }

    // ==========================================
    // PESAN
    // ==========================================

    private fun tampilkanPesan(pesan: String) {

        Toast.makeText(
            this,
            pesan,
            Toast.LENGTH_LONG
        ).show()
    }
}
