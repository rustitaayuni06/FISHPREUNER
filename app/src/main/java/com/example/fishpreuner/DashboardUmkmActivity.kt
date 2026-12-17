package com.example.fishpreuner

import android.content.Intent
import android.os.Bundle
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.fishpreuner.core.network.ApiClient
import kotlinx.coroutines.launch

class DashboardUmkmActivity : AppCompatActivity() {

    // Komponen navigasi dashboard.
    private lateinit var navBeranda: LinearLayout
    private lateinit var navProduk: LinearLayout
    private lateinit var navPesanan: LinearLayout
    private lateinit var navStok: LinearLayout
    private lateinit var navProfil: LinearLayout

    // Tombol notifikasi dan peringatan.
    private lateinit var btnNotifikasi: FrameLayout
    private lateinit var btnPeringatan: LinearLayout

    // Komponen teks untuk menampilkan data dashboard.
    private lateinit var txtNamaUsaha: TextView
    private lateinit var txtTotalProduk: TextView
    private lateinit var txtTotalStok: TextView
    private lateinit var txtStokTersedia: TextView
    private lateinit var txtStokKedaluwarsa: TextView
    private lateinit var txtPesananBaru: TextView
    private lateinit var txtPesananDiproses: TextView
    private lateinit var txtPesananSelesai: TextView
    private lateinit var txtInfoKedaluwarsa: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Menampilkan layout dashboard UMKM.
        setContentView(R.layout.activity_dashboard_umkm)

        // Menghubungkan komponen navigasi dengan XML.
        navBeranda = findViewById(R.id.navBeranda)
        navProduk = findViewById(R.id.navProduk)
        navPesanan = findViewById(R.id.navPesanan)
        navStok = findViewById(R.id.navStok)
        navProfil = findViewById(R.id.navProfil)

        // Menghubungkan tombol notifikasi dan peringatan.
        btnNotifikasi = findViewById(R.id.btnNotifikasiUmkm)
        btnPeringatan = findViewById(R.id.btnPeringatanKedaluwarsa)

        // Menghubungkan teks informasi dashboard.
        txtNamaUsaha = findViewById(R.id.txtNamaUsaha)
        txtTotalProduk = findViewById(R.id.txtTotalProduk)
        txtTotalStok = findViewById(R.id.txtTotalStok)
        txtStokTersedia = findViewById(R.id.txtStokTersedia)
        txtStokKedaluwarsa = findViewById(R.id.txtStokKedaluwarsa)
        txtPesananBaru = findViewById(R.id.txtPesananBaru)
        txtPesananDiproses = findViewById(R.id.txtPesananDiproses)
        txtPesananSelesai = findViewById(R.id.txtPesananSelesai)
        txtInfoKedaluwarsa = findViewById(R.id.txtInfoKedaluwarsa)

        // Mengatur aksi navigasi dashboard.
        aturNavigasi()

        // Mengambil data dashboard dari Laravel.
        ambilDataDashboard()
    }

    // Mengatur aksi ketika menu dashboard ditekan.
    private fun aturNavigasi() {

        // Menu Beranda menampilkan pesan halaman aktif.
        navBeranda.setOnClickListener {
            tampilkanPesan("Kamu berada di Beranda")
        }

        // Menu Produk membuka halaman Produk Saya.
        navProduk.setOnClickListener {
            val intent = Intent(this, ProdukUmkmActivity::class.java)
            startActivity(intent)
        }

        // Menu Pesanan sementara menampilkan pesan.
        navPesanan.setOnClickListener {
            startActivity(
                Intent(this, PesananUmkmActivity::class.java)
            )
        }

        // Menu Stok membuka halaman Stok UMKM.
        navStok.setOnClickListener {
            val intent = Intent(this, StokUmkmActivity::class.java)
            startActivity(intent)
        }

        // Menu Profil sementara menampilkan pesan.
        navProfil.setOnClickListener {
            startActivity(
                Intent(this, ProfilUmkmActivity::class.java)
            )
        }

        // Tombol notifikasi sementara menampilkan pesan.
        btnNotifikasi.setOnClickListener {
            tampilkanPesan("Halaman Notifikasi akan segera dibuat")
        }

        // Tombol peringatan sementara menampilkan pesan.
        btnPeringatan.setOnClickListener {
            tampilkanPesan("Detail kedaluwarsa akan segera dibuat")
        }
    }

    // Mengambil token login dan meminta data dashboard ke API.
    private fun ambilDataDashboard() {

        // Mengambil sesi login dari SharedPreferences.
        val session = getSharedPreferences(
            "fishpreuner_session",
            MODE_PRIVATE
        )

        val token = session.getString("access_token", null)

        // Memastikan pengguna sudah memiliki token login.
        if (token.isNullOrBlank()) {
            tampilkanPesan("Token login tidak ditemukan. Silakan login kembali.")
            finish()
            return
        }

        // Memulai proses pengambilan data melalui coroutine.
        lifecycleScope.launch {
            try {

                // Mengirim token untuk mengakses endpoint dashboard UMKM.
                val response = ApiClient.apiService.getDashboardUmkm(
                    "Bearer $token"
                )

                if (response.isSuccessful) {
                    val hasil = response.body()

                    if (hasil?.success == true && hasil.data != null) {

                        // Menampilkan data yang diterima dari Laravel.
                        val data = hasil.data

                        txtNamaUsaha.text = data.nama_usaha ?: "Nama Usaha"

                        // Menampilkan ringkasan produk dan stok.
                        data.ringkasan_produk_stok?.let { stok ->
                            txtTotalProduk.text = stok.total_produk.toString()
                            txtTotalStok.text = stok.stok_fisik.toString()
                            txtStokTersedia.text = stok.stok_tersedia.toString()
                            txtStokKedaluwarsa.text =
                                stok.stok_kedaluwarsa.toString()
                        }

                        // Menampilkan ringkasan pesanan.
                        data.ringkasan_pesanan?.let { pesanan ->
                            txtPesananBaru.text =
                                pesanan.pesanan_baru.toString()

                            txtPesananDiproses.text =
                                pesanan.diproses.toString()

                            txtPesananSelesai.text =
                                pesanan.selesai.toString()
                        }

                        // Menampilkan informasi batch yang mendekati kedaluwarsa.
                        val daftarPeringatan =
                            data.peringatan_kedaluwarsa?.daftar

                        val batchPertama = daftarPeringatan?.firstOrNull()

                        if (batchPertama != null) {
                            txtInfoKedaluwarsa.text =
                                "${batchPertama.nama_produk} | " +
                                        "Batch ${batchPertama.kode_batch} | " +
                                        "Stok ${batchPertama.stok_batch} | " +
                                        "Kedaluwarsa ${batchPertama.tanggal_kedaluwarsa}"
                        } else {
                            txtInfoKedaluwarsa.text =
                                "Tidak ada batch yang mendekati kedaluwarsa."
                        }

                    } else {
                        // Menampilkan pesan jika data dashboard tidak tersedia.
                        tampilkanPesan(
                            hasil?.message ?: "Data dashboard tidak ditemukan."
                        )
                    }

                } else {
                    // Menangani kegagalan respons dari server.
                    tampilkanPesan(
                        "Gagal mengambil data dashboard. Kode: ${response.code()}"
                    )
                }

            } catch (e: Exception) {
                // Menangani kesalahan koneksi atau proses API.
                tampilkanPesan(
                    "Koneksi ke server gagal: ${e.message}"
                )
            }
        }
    }

    // Menampilkan pesan singkat kepada pengguna.
    private fun tampilkanPesan(pesan: String) {
        Toast.makeText(
            this,
            pesan,
            Toast.LENGTH_SHORT
        ).show()
    }
}
