package com.example.fishpreuner

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.fishpreuner.core.network.ApiClient
import com.example.fishpreuner.data.remote.dto.BatchProdukDto
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

class KelolaBatchActivity : AppCompatActivity() {

    private lateinit var txtNamaProduk: TextView
    private lateinit var txtJumlahBatch: TextView
    private lateinit var txtBatchKosong: TextView
    private lateinit var layoutDaftarBatch: LinearLayout
    private lateinit var btnTambahBatch: Button

    private var idProduk: Long = 0L
    private var namaProduk: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_kelola_batch)

        idProduk = intent.getLongExtra("id_produk", 0L)
        namaProduk = intent.getStringExtra("nama_produk") ?: "Produk"

        txtNamaProduk = findViewById(R.id.txtNamaProdukBatch)
        txtJumlahBatch = findViewById(R.id.txtJumlahBatch)
        txtBatchKosong = findViewById(R.id.txtBatchKosong)
        layoutDaftarBatch = findViewById(R.id.layoutDaftarBatch)
        btnTambahBatch = findViewById(R.id.btnTambahBatch)

        txtNamaProduk.text = namaProduk

        btnTambahBatch.setOnClickListener {
            val intent = Intent(this, TambahBatchActivity::class.java)
            intent.putExtra("id_produk", idProduk)
            intent.putExtra("nama_produk", namaProduk)
            startActivity(intent)
        }

        findViewById<View>(R.id.btnKembaliBatch).setOnClickListener {
            finish()
        }

        // Navigasi bawah
        findViewById<View>(R.id.navBerandaBatch).setOnClickListener {
            bukaHalaman(DashboardUmkmActivity::class.java)
        }

        findViewById<View>(R.id.navProdukBatch).setOnClickListener {
            bukaHalaman(ProdukUmkmActivity::class.java)
        }

        findViewById<View>(R.id.navPesananBatch).setOnClickListener {
            bukaHalaman(PesananUmkmActivity::class.java)
        }

        findViewById<View>(R.id.navStokBatch).setOnClickListener {
            bukaHalaman(StokUmkmActivity::class.java)
        }

        findViewById<View>(R.id.navProfilBatch).setOnClickListener {
            bukaHalaman(ProfilUmkmActivity::class.java)
        }
    }

    private fun bukaHalaman(halaman: Class<*>) {
        startActivity(Intent(this, halaman))
        finish()
    }

    override fun onResume() {
        super.onResume()
        muatDaftarBatch()
    }

    private fun muatDaftarBatch() {
        val token = getSharedPreferences(
            "fishpreuner_session",
            MODE_PRIVATE
        ).getString("access_token", null)

        if (token.isNullOrBlank()) {
            tampilkanPesan("Sesi login tidak ditemukan.")
            finish()
            return
        }

        lifecycleScope.launch {
            try {
                val response = ApiClient.apiService.getBatchProduk(
                    "Bearer $token"
                )

                if (response.isSuccessful) {
                    val hasil = response.body()

                    if (hasil?.success == true) {
                        val daftarBatch = hasil.data.orEmpty()
                            .filter { it.id_produk == idProduk }
                            .sortedBy { it.tanggal_kedaluwarsa }

                        tampilkanBatch(daftarBatch)
                    } else {
                        tampilkanPesan(
                            hasil?.message ?: "Data batch gagal dimuat."
                        )
                    }
                } else {
                    tampilkanPesan(
                        "Gagal mengambil batch. HTTP ${response.code()}"
                    )
                }
            } catch (e: Exception) {
                tampilkanPesan(
                    "Koneksi server gagal: ${e.message}"
                )
            }
        }
    }

    private fun tampilkanBatch(daftarBatch: List<BatchProdukDto>) {
        layoutDaftarBatch.removeAllViews()

        txtJumlahBatch.text = "Daftar Batch (${daftarBatch.size})"

        if (daftarBatch.isEmpty()) {
            txtBatchKosong.visibility = View.VISIBLE
            return
        }

        txtBatchKosong.visibility = View.GONE

        daftarBatch.forEach { batch ->

            val kartu = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(20, 20, 20, 20)
                setBackgroundResource(R.drawable.bg_kartu_batch)
            }

            val kode = TextView(this).apply {
                text = "Kode Batch: ${batch.kode_batch ?: "-"}"
                textSize = 16f
            }

            val tanggalProduksi = TextView(this).apply {
                text = "Tanggal Produksi: ${formatTanggal(batch.tanggal_produksi)}"
                textSize = 14f
            }

            val tanggalKedaluwarsa = TextView(this).apply {
                text = "Kedaluwarsa: ${formatTanggal(batch.tanggal_kedaluwarsa)}"
                textSize = 14f
            }

            val stokFisik = TextView(this).apply {
                text = "Stok Fisik: ${batch.stok_fisik ?: batch.stok_batch}"
                textSize = 14f
            }

            val stokTersedia = TextView(this).apply {
                text = "Stok Tersedia: ${batch.stok_tersedia ?: 0}"
                textSize = 14f
            }

            val status = TextView(this).apply {
                text = "Status: ${batch.status_batch ?: "-"}"
                textSize = 14f
            }

            val tombolQr = Button(this).apply {
                text = "Lihat QR Code"

                setOnClickListener {
                    val kodeQr = batch.kode_qr ?: "QR belum tersedia"

                    Toast.makeText(
                        this@KelolaBatchActivity,
                        kodeQr,
                        Toast.LENGTH_LONG
                    ).show()
                }
            }

            kartu.addView(kode)
            kartu.addView(tanggalProduksi)
            kartu.addView(tanggalKedaluwarsa)
            kartu.addView(stokFisik)
            kartu.addView(stokTersedia)
            kartu.addView(status)
            kartu.addView(tombolQr)

            val parameter = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = (
                        16 * resources.displayMetrics.density
                        ).toInt()
            }

            layoutDaftarBatch.addView(kartu, parameter)
        }
    }

    private fun formatTanggal(tanggal: String): String {
        return try {
            val formatAsal = SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.getDefault()
            )

            val formatTujuan = SimpleDateFormat(
                "dd MMMM yyyy",
                Locale("id", "ID")
            )

            formatTujuan.format(formatAsal.parse(tanggal)!!)
        } catch (e: Exception) {
            tanggal
        }
    }

    private fun tampilkanPesan(pesan: String) {
        Toast.makeText(
            this,
            pesan,
            Toast.LENGTH_LONG
        ).show()
    }
}
