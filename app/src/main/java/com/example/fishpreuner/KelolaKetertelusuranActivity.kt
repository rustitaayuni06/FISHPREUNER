package com.example.fishpreuner

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.fishpreuner.core.network.ApiClient
import com.example.fishpreuner.data.remote.dto.KetertelusuranRequest
import kotlinx.coroutines.launch

class KelolaKetertelusuranActivity : AppCompatActivity() {

    private lateinit var txtKodeBatch: TextView
    private lateinit var edtAsalBahanBaku: EditText
    private lateinit var edtIdentitasProdusen: EditText
    private lateinit var edtLokasiProduksi: EditText
    private lateinit var btnSimpan: Button

    private var idBatch: Long = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_kelola_ketertelusuran)

        idBatch = intent.getLongExtra("id_batch", 0L)
        val kodeBatch = intent.getStringExtra("kode_batch") ?: "-"

        txtKodeBatch = findViewById(R.id.txtKodeBatchKetertelusuran)
        edtAsalBahanBaku = findViewById(R.id.edtAsalBahanBaku)
        edtIdentitasProdusen = findViewById(R.id.edtIdentitasProdusen)
        edtLokasiProduksi = findViewById(R.id.edtLokasiProduksi)
        btnSimpan = findViewById(R.id.btnSimpanKetertelusuran)

        txtKodeBatch.text = "Kode Batch: $kodeBatch"

        findViewById<TextView>(R.id.btnKembaliKetertelusuran)
            .setOnClickListener {
                finish()
            }

        btnSimpan.setOnClickListener {
            simpanKetertelusuran()
        }

        if (idBatch <= 0L) {
            tampilkanPesan("ID batch tidak valid.")
            finish()
        }
    }

    private fun simpanKetertelusuran() {

        val asalBahanBaku = edtAsalBahanBaku.text.toString().trim()
        val identitasProdusen = edtIdentitasProdusen.text.toString().trim()
        val lokasiProduksi = edtLokasiProduksi.text.toString().trim()

        if (asalBahanBaku.isEmpty()) {
            edtAsalBahanBaku.error = "Asal bahan baku wajib diisi"
            edtAsalBahanBaku.requestFocus()
            return
        }

        if (identitasProdusen.isEmpty()) {
            edtIdentitasProdusen.error = "Identitas produsen wajib diisi"
            edtIdentitasProdusen.requestFocus()
            return
        }

        if (lokasiProduksi.isEmpty()) {
            edtLokasiProduksi.error = "Lokasi produksi wajib diisi"
            edtLokasiProduksi.requestFocus()
            return
        }

        val token = getSharedPreferences(
            "fishpreuner_session",
            MODE_PRIVATE
        ).getString("access_token", null)

        if (token.isNullOrBlank()) {
            tampilkanPesan("Sesi login tidak ditemukan.")
            finish()
            return
        }

        btnSimpan.isEnabled = false
        btnSimpan.text = "Menyimpan..."

        lifecycleScope.launch {
            try {
                val request = KetertelusuranRequest(
                    asal_bahan_baku = asalBahanBaku,
                    identitas_produsen = identitasProdusen,
                    lokasi_produksi = lokasiProduksi
                )

                val response = ApiClient.apiService.simpanKetertelusuran(
                    authorization = "Bearer $token",
                    id = idBatch,
                    request = request
                )

                if (response.isSuccessful) {
                    val hasil = response.body()

                    if (hasil?.success == true) {
                        tampilkanPesan(
                            hasil.message.ifBlank {
                                "Informasi ketertelusuran berhasil disimpan."
                            }
                        )
                        finish()
                    } else {
                        tampilkanPesan(
                            hasil?.message ?: "Gagal menyimpan informasi."
                        )
                    }
                } else {
                    val pesan = when (response.code()) {
                        401 -> "Sesi login berakhir. Silakan login kembali."
                        403 -> "Kamu tidak memiliki akses ke batch ini."
                        404 -> "Batch tidak ditemukan atau bukan milik UMKM kamu."
                        422 -> "Data yang dimasukkan belum sesuai."
                        else -> "Gagal menyimpan. HTTP ${response.code()}"
                    }

                    tampilkanPesan(pesan)
                }

            } catch (e: Exception) {
                tampilkanPesan(
                    "Koneksi server gagal: ${e.message}"
                )
            } finally {
                btnSimpan.isEnabled = true
                btnSimpan.text = "Simpan Informasi"
            }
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
