package com.example.fishpreuner

import android.net.Uri
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.fishpreuner.core.network.ApiClient
import com.example.fishpreuner.data.remote.dto.KategoriDto
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

class TambahProdukUmkmActivity : AppCompatActivity() {

    private lateinit var edtNama: EditText
    private lateinit var spinnerKategori: Spinner
    private lateinit var edtHarga: EditText
    private lateinit var edtDeskripsi: EditText
    private lateinit var imgPreview: ImageView
    private lateinit var btnSimpan: Button

    private var fotoProdukUri: Uri? = null

    private val daftarKategori = mutableListOf<KategoriDto>()

    // Memilih foto produk dari galeri.
    private val pilihFoto =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            if (uri != null) {
                fotoProdukUri = uri

                // Menampilkan foto yang dipilih tanpa mengubah layout.
                imgPreview.setImageURI(uri)
                imgPreview.scaleType = ImageView.ScaleType.CENTER_CROP
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tambah_produk_umkm)

        edtNama = findViewById(R.id.edtNamaProdukBaru)
        spinnerKategori = findViewById(R.id.spinnerKategoriProdukBaru)
        edtHarga = findViewById(R.id.edtHargaProdukBaru)
        edtDeskripsi = findViewById(R.id.edtDeskripsiProdukBaru)
        imgPreview = findViewById(R.id.imgPreviewProduk)
        btnSimpan = findViewById(R.id.btnSimpanProdukBaru)

        // Tombol kembali.
        findViewById<ImageView>(
            R.id.btnKembaliTambahProduk
        ).setOnClickListener {
            finish()
        }

        // Area foto tetap menggunakan desain awal.
        findViewById<LinearLayout>(
            R.id.btnPilihFotoProduk
        ).setOnClickListener {
            pilihFoto.launch("image/*")
        }

        // Tombol simpan.
        btnSimpan.setOnClickListener {
            validasiDanKirim()
        }

        muatKategori()
    }

    private fun token(): String? {
        return getSharedPreferences(
            "fishpreuner_session",
            MODE_PRIVATE
        ).getString("access_token", null)
    }

    private fun muatKategori() {
        val accessToken = token()

        if (accessToken.isNullOrBlank()) {
            pesan("Sesi login tidak ditemukan. Silakan login kembali.")
            finish()
            return
        }

        lifecycleScope.launch {
            try {
                val response = ApiClient.apiService.getKategori(
                    "Bearer $accessToken"
                )

                if (response.isSuccessful &&
                    response.body()?.success == true
                ) {
                    daftarKategori.clear()
                    daftarKategori.addAll(
                        response.body()?.data.orEmpty()
                    )

                    val namaKategori = mutableListOf("Pilih Kategori")
                    namaKategori.addAll(
                        daftarKategori.map { it.nama_kategori }
                    )

                    spinnerKategori.adapter = ArrayAdapter(
                        this@TambahProdukUmkmActivity,
                        android.R.layout.simple_spinner_item,
                        namaKategori
                    ).also {
                        it.setDropDownViewResource(
                            android.R.layout.simple_spinner_dropdown_item
                        )
                    }

                } else {
                    pesan(
                        response.body()?.message
                            ?: "Kategori gagal dimuat."
                    )
                }

            } catch (e: Exception) {
                pesan("Gagal mengambil kategori: ${e.message}")
            }
        }
    }

    private fun validasiDanKirim() {
        val nama = edtNama.text.toString().trim()

        val harga = edtHarga.text.toString()
            .trim()
            .replace(',', '.')

        val deskripsi = edtDeskripsi.text.toString().trim()

        if (nama.isBlank()) {
            edtNama.error = "Nama produk wajib diisi"
            edtNama.requestFocus()
            return
        }

        if (spinnerKategori.selectedItemPosition <= 0 ||
            daftarKategori.isEmpty()
        ) {
            pesan("Pilih kategori produk.")
            return
        }

        val hargaAngka = harga.toDoubleOrNull()

        if (hargaAngka == null || hargaAngka < 0) {
            edtHarga.error = "Masukkan harga yang valid"
            edtHarga.requestFocus()
            return
        }

        if (deskripsi.isBlank()) {
            edtDeskripsi.error = "Deskripsi produk wajib diisi"
            edtDeskripsi.requestFocus()
            return
        }

        val uri = fotoProdukUri

        if (uri == null) {
            pesan("Foto produk wajib dipilih.")
            return
        }

        val kategoriId =
            daftarKategori[
                spinnerKategori.selectedItemPosition - 1
            ].id_kategori

        kirimProduk(
            kategoriId,
            nama,
            harga,
            deskripsi,
            uri
        )
    }

    private fun kirimProduk(
        kategoriId: Long,
        nama: String,
        harga: String,
        deskripsi: String,
        uri: Uri
    ) {
        val accessToken = token()

        if (accessToken.isNullOrBlank()) {
            pesan("Token tidak ditemukan. Silakan login kembali.")
            return
        }

        btnSimpan.isEnabled = false
        btnSimpan.text = "Mengirim..."

        lifecycleScope.launch {
            try {
                // Membaca file foto dari galeri.
                val bytes = contentResolver
                    .openInputStream(uri)
                    ?.use { it.readBytes() }

                if (bytes == null || bytes.isEmpty()) {
                    pesan("File foto tidak dapat dibaca.")
                    return@launch
                }

                // Maksimal ukuran foto 5 MB.
                if (bytes.size > 5 * 1024 * 1024) {
                    pesan("Ukuran foto maksimal 5 MB.")
                    return@launch
                }

                val mime = contentResolver.getType(uri)
                    ?: "image/jpeg"

                val ekstensi = when (mime) {
                    "image/png" -> "png"
                    "image/webp" -> "webp"
                    else -> "jpg"
                }

                // Mengubah foto menjadi Multipart.
                val requestFile = bytes.toRequestBody(
                    mime.toMediaType()
                )

                val fotoPart = MultipartBody.Part.createFormData(
                    "foto",
                    "foto_produk_${System.currentTimeMillis()}.$ekstensi",
                    requestFile
                )

                fun textPart(value: String) =
                    value.toRequestBody("text/plain".toMediaType())

                // Mengirim data produk dan foto ke Laravel.
                val response = ApiClient.apiService.tambahProduk(
                    authorization = "Bearer $accessToken",
                    idKategori = textPart(kategoriId.toString()),
                    namaProduk = textPart(nama),
                    harga = textPart(harga),
                    deskripsi = textPart(deskripsi),
                    foto = fotoPart
                )

                if (response.isSuccessful &&
                    response.body()?.success == true
                ) {
                    pesan(
                        response.body()?.message
                            ?: "Produk berhasil ditambahkan."
                    )

                    finish()

                } else {
                    pesan(
                        response.body()?.message
                            ?: "Produk gagal ditambahkan (HTTP ${response.code()})."
                    )
                }

            } catch (e: Exception) {
                pesan(
                    "Terjadi kesalahan saat mengirim produk: ${e.message}"
                )

            } finally {
                btnSimpan.isEnabled = true
                btnSimpan.text = "Simpan Produk"
            }
        }
    }

    private fun pesan(teks: String) {
        Toast.makeText(
            this,
            teks,
            Toast.LENGTH_LONG
        ).show()
    }
}
