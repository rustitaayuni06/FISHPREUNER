package com.example.fishpreuner

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.fishpreuner.core.network.ApiClient
import com.example.fishpreuner.data.remote.dto.TambahBatchProdukRequest
import kotlinx.coroutines.launch

class TambahBatchActivity : AppCompatActivity() {

    private lateinit var txtNamaProduk: TextView
    private lateinit var edtTanggalProduksi: EditText
    private lateinit var edtTanggalKedaluwarsa: EditText
    private lateinit var edtStokBatch: EditText
    private lateinit var btnSimpan: Button

    private var idProduk: Long = 0L
    private var namaProduk: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tambah_batch)

        idProduk = intent.getLongExtra("id_produk", 0L)
        namaProduk = intent.getStringExtra("nama_produk") ?: "Produk"

        txtNamaProduk = findViewById(R.id.txtNamaProdukTambahBatch)
        edtTanggalProduksi = findViewById(R.id.edtTanggalProduksi)
        edtTanggalKedaluwarsa = findViewById(R.id.edtTanggalKedaluwarsa)
        edtStokBatch = findViewById(R.id.edtStokBatch)
        btnSimpan = findViewById(R.id.btnSimpanBatch)

        txtNamaProduk.text = namaProduk

        findViewById<Button>(R.id.btnKembaliTambahBatch).setOnClickListener {
            finish()
        }

        btnSimpan.setOnClickListener {
            simpanBatch()
        }
    }

    private fun simpanBatch() {
        val tanggalProduksi = edtTanggalProduksi.text.toString().trim()
        val tanggalKedaluwarsa = edtTanggalKedaluwarsa.text.toString().trim()
        val stokText = edtStokBatch.text.toString().trim()

        if (idProduk == 0L) {
            tampilkanPesan("ID produk tidak ditemukan.")
            return
        }

        if (tanggalProduksi.isEmpty() || tanggalKedaluwarsa.isEmpty() || stokText.isEmpty()) {
            tampilkanPesan("Semua data harus diisi.")
            return
        }

        val stok = stokText.toIntOrNull()

        if (stok == null || stok < 0) {
            tampilkanPesan("Jumlah stok tidak valid.")
            return
        }

        if (tanggalKedaluwarsa <= tanggalProduksi) {
            tampilkanPesan("Tanggal kedaluwarsa harus setelah tanggal produksi.")
            return
        }

        val token = getSharedPreferences(
            "fishpreuner_session",
            MODE_PRIVATE
        ).getString("access_token", null)

        if (token.isNullOrBlank()) {
            tampilkanPesan("Sesi login tidak ditemukan.")
            return
        }

        btnSimpan.isEnabled = false

        lifecycleScope.launch {
            try {
                val request = TambahBatchProdukRequest(
                    id_produk = idProduk,
                    tanggal_produksi = tanggalProduksi,
                    tanggal_kedaluwarsa = tanggalKedaluwarsa,
                    stok_batch = stok
                )

                val response = ApiClient.apiService.tambahBatch(
                    "Bearer $token",
                    request
                )

                if (response.isSuccessful && response.body()?.success == true) {
                    tampilkanPesan("Batch berhasil ditambahkan.")
                    finish()
                } else {
                    tampilkanPesan(
                        response.body()?.message ?: "Gagal menyimpan batch."
                    )
                }
            } catch (e: Exception) {
                tampilkanPesan("Koneksi gagal: ${e.message}")
            } finally {
                btnSimpan.isEnabled = true
            }
        }
    }

    private fun tampilkanPesan(pesan: String) {
        Toast.makeText(this, pesan, Toast.LENGTH_SHORT).show()
    }
}
