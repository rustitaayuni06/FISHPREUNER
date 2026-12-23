package com.example.fishpreuner

import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.fishpreuner.core.network.ApiClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

class PengaturanQrisActivity : AppCompatActivity() {

    private lateinit var imgQris: ImageView
    private lateinit var txtStatus: TextView
    private lateinit var progress: ProgressBar
    private lateinit var btnUnggah: Button
    private lateinit var btnGanti: Button

    private var token: String = ""
    private var qrisTersedia = false

    private val pilihGambar =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            if (uri != null) {
                unggahQris(uri)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pengaturan_qris)

        imgQris = findViewById(R.id.imgQrisUmkm)
        txtStatus = findViewById(R.id.txtStatusQris)
        progress = findViewById(R.id.progressQris)
        btnUnggah = findViewById(R.id.btnUnggahQris)
        btnGanti = findViewById(R.id.btnGantiQris)

        token = getSharedPreferences(
            "fishpreuner_session",
            MODE_PRIVATE
        ).getString("access_token", "") ?: ""

        findViewById<View>(R.id.btnKembaliQris).setOnClickListener {
            finish()
        }

        btnUnggah.setOnClickListener {
            bukaGaleri()
        }

        btnGanti.setOnClickListener {
            bukaGaleri()
        }

        if (token.isBlank()) {
            pesan("Token login tidak ditemukan. Silakan login kembali.")
            finish()
            return
        }

        aturTampilanTombol()
        ambilQris()
    }

    private fun bukaGaleri() {
        pilihGambar.launch("image/*")
    }

    private fun aturTampilanTombol() {
        btnUnggah.visibility =
            if (qrisTersedia) View.GONE else View.VISIBLE

        btnGanti.visibility =
            if (qrisTersedia) View.VISIBLE else View.GONE
    }

    private fun ambilQris() {
        lifecycleScope.launch {
            try {
                tampilkanLoading(true)

                val response = ApiClient.apiService.getQrisUmkm(
                    "Bearer $token"
                )

                if (response.isSuccessful) {
                    val body = response.body()

                    if (body?.success == true) {
                        val qrisUrl = body.data?.qris_url

                        if (!qrisUrl.isNullOrBlank()) {
                            qrisTersedia = true
                            txtStatus.text = "QRIS berhasil dimuat"
                            aturTampilanTombol()
                            tampilkanGambar(qrisUrl)
                        } else {
                            qrisTersedia = false
                            imgQris.setImageDrawable(null)
                            txtStatus.text = "QRIS belum diunggah"
                            aturTampilanTombol()
                        }
                    } else {
                        pesan(body?.message ?: "Data QRIS tidak ditemukan.")
                    }
                } else {
                    pesan("Gagal mengambil QRIS. HTTP ${response.code()}")
                }

            } catch (e: Exception) {
                pesan("Terjadi kesalahan: ${e.message}")
            } finally {
                tampilkanLoading(false)
            }
        }
    }

    private fun tampilkanGambar(url: String) {
        lifecycleScope.launch {
            try {
                tampilkanLoading(true)

                val bitmap = withContext(Dispatchers.IO) {
                    val connection =
                        URL(url).openConnection() as HttpURLConnection

                    try {
                        connection.connectTimeout = 15000
                        connection.readTimeout = 15000
                        connection.connect()

                        if (connection.responseCode !in 200..299) {
                            throw Exception("Gambar tidak dapat diakses.")
                        }

                        connection.inputStream.use { input ->
                            BitmapFactory.decodeStream(input)
                        }
                    } finally {
                        connection.disconnect()
                    }
                }

                if (bitmap != null) {
                    imgQris.setImageBitmap(bitmap)
                } else {
                    pesan("Format gambar QRIS tidak dapat dibaca.")
                }

            } catch (e: Exception) {
                pesan("Gagal menampilkan QRIS: ${e.message}")
            } finally {
                tampilkanLoading(false)
            }
        }
    }

    private fun unggahQris(uri: Uri) {
        lifecycleScope.launch {
            var fileSementara: File? = null

            try {
                tampilkanLoading(true)
                btnUnggah.isEnabled = false
                btnGanti.isEnabled = false

                val mimeType = contentResolver.getType(uri)
                    ?: "image/jpeg"

                val ekstensi = when (mimeType) {
                    "image/jpeg" -> ".jpg"
                    "image/png" -> ".png"
                    "image/webp" -> ".webp"
                    else -> {
                        pesan("Gunakan gambar JPG, PNG, atau WEBP.")
                        return@launch
                    }
                }

                fileSementara = withContext(Dispatchers.IO) {
                    val file = File(
                        cacheDir,
                        "qris_${System.currentTimeMillis()}$ekstensi"
                    )

                    contentResolver.openInputStream(uri)?.use { input ->
                        file.outputStream().use { output ->
                            input.copyTo(output)
                        }
                    } ?: throw Exception("File gambar tidak dapat dibaca.")

                    file
                }

                if (fileSementara.length() > 5 * 1024 * 1024) {
                    pesan("Ukuran gambar maksimal 5 MB.")
                    return@launch
                }

                val requestBody = fileSementara.asRequestBody(
                    mimeType.toMediaTypeOrNull()
                )

                val bagianGambar = MultipartBody.Part.createFormData(
                    "qris",
                    fileSementara.name,
                    requestBody
                )

                val response = ApiClient.apiService.unggahQrisUmkm(
                    authorization = "Bearer $token",
                    qris = bagianGambar
                )

                if (response.isSuccessful &&
                    response.body()?.success == true
                ) {
                    val qrisUrl = response.body()?.data?.qris_url

                    qrisTersedia = true
                    aturTampilanTombol()

                    if (!qrisUrl.isNullOrBlank()) {
                        txtStatus.text = "QRIS berhasil disimpan"
                        tampilkanGambar(qrisUrl)
                    }

                    pesan(
                        response.body()?.message
                            ?: "QRIS berhasil disimpan."
                    )

                } else {
                    pesan(
                        response.errorBody()?.string()
                            ?: response.body()?.message
                            ?: "Gagal menyimpan QRIS."
                    )
                }

            } catch (e: Exception) {
                pesan("Gagal mengunggah QRIS: ${e.message}")
            } finally {
                fileSementara?.delete()
                tampilkanLoading(false)
                btnUnggah.isEnabled = true
                btnGanti.isEnabled = true
            }
        }
    }

    private fun tampilkanLoading(aktif: Boolean) {
        progress.visibility =
            if (aktif) View.VISIBLE else View.GONE
    }

    private fun pesan(teks: String) {
        Toast.makeText(
            this,
            teks,
            Toast.LENGTH_LONG
        ).show()
    }
}
