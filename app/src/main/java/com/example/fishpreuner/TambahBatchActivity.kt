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
import org.json.JSONObject
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Locale

class TambahBatchActivity : AppCompatActivity() {

    private lateinit var txtNamaProduk: TextView
    private lateinit var edtTanggalProduksi: EditText
    private lateinit var edtTanggalKedaluwarsa: EditText
    private lateinit var edtStokBatch: EditText
    private lateinit var btnSimpan: Button

    private var idProduk: Long = 0L
    private var namaProduk: String = ""

    private val formatTampilan =
        SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).apply {
            isLenient = false
        }

    private val formatApi =
        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).apply {
            isLenient = false
        }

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

        findViewById<TextView>(R.id.btnKembaliTambahBatch).setOnClickListener {
            finish()
        }

        btnSimpan.setOnClickListener {
            simpanBatch()
        }
    }

    private fun simpanBatch() {
        val produksiInput = edtTanggalProduksi.text.toString().trim()
        val kedaluwarsaInput = edtTanggalKedaluwarsa.text.toString().trim()
        val stokInput = edtStokBatch.text.toString().trim()

        if (idProduk <= 0L) {
            tampilkanPesan("ID produk tidak ditemukan.")
            return
        }

        if (produksiInput.isEmpty() ||
            kedaluwarsaInput.isEmpty() ||
            stokInput.isEmpty()
        ) {
            tampilkanPesan("Semua data harus diisi.")
            return
        }

        val tanggalProduksiDate = parseTanggal(produksiInput)
        val tanggalKedaluwarsaDate = parseTanggal(kedaluwarsaInput)

        if (tanggalProduksiDate == null) {
            tampilkanPesan("Format tanggal produksi harus dd/MM/yyyy.")
            return
        }

        if (tanggalKedaluwarsaDate == null) {
            tampilkanPesan("Format tanggal kedaluwarsa harus dd/MM/yyyy.")
            return
        }

        if (!tanggalKedaluwarsaDate.after(tanggalProduksiDate)) {
            tampilkanPesan("Tanggal kedaluwarsa harus setelah tanggal produksi.")
            return
        }

        val stok = stokInput.toIntOrNull()

        if (stok == null || stok < 0) {
            tampilkanPesan("Stok awal harus berupa angka minimal 0.")
            return
        }

        val tanggalProduksiApi = formatApi.format(tanggalProduksiDate)
        val tanggalKedaluwarsaApi = formatApi.format(tanggalKedaluwarsaDate)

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
                    tanggal_produksi = tanggalProduksiApi,
                    tanggal_kedaluwarsa = tanggalKedaluwarsaApi,
                    stok_batch = stok
                )

                val response = ApiClient.apiService.tambahBatch(
                    "Bearer $token",
                    request
                )

                if (response.isSuccessful) {
                    if (response.body()?.success == true) {
                        tampilkanPesan("Batch berhasil ditambahkan.")
                        finish()
                    } else {
                        tampilkanPesan(
                            response.body()?.message
                                ?: "Batch gagal ditambahkan."
                        )
                    }
                } else {
                    val errorText = response.errorBody()?.string()
                    tampilkanErrorBackend(response.code(), errorText)
                }

            } catch (e: Exception) {
                tampilkanPesan("Terjadi kesalahan: ${e.message}")
            } finally {
                btnSimpan.isEnabled = true
            }
        }
    }

    private fun parseTanggal(tanggal: String): java.util.Date? {
        return try {
            formatTampilan.parse(tanggal)
        } catch (e: ParseException) {
            null
        }
    }

    private fun tampilkanErrorBackend(
        kode: Int,
        errorText: String?
    ) {
        val pesan = try {
            val json = JSONObject(errorText ?: "")
            val errors = json.optJSONObject("errors")

            if (errors != null) {
                val hasil = mutableListOf<String>()
                val keys = errors.keys()

                while (keys.hasNext()) {
                    val key = keys.next()
                    val messages = errors.optJSONArray(key)

                    if (messages != null) {
                        for (i in 0 until messages.length()) {
                            hasil.add("$key: ${messages.optString(i)}")
                        }
                    }
                }

                hasil.joinToString("\n")
            } else {
                json.optString("message", "Gagal menyimpan batch.")
            }
        } catch (e: Exception) {
            errorText ?: "Gagal menyimpan batch."
        }

        android.util.Log.e(
            "TAMBAH_BATCH_ERROR",
            "HTTP $kode: $pesan"
        )

        tampilkanPesan("HTTP $kode: $pesan")
    }

    private fun tampilkanPesan(pesan: String) {
        Toast.makeText(this, pesan, Toast.LENGTH_LONG).show()
    }
}
