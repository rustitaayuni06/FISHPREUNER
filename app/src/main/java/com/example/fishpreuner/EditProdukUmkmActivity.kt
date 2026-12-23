package com.example.fishpreuner

import android.app.Dialog
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.fishpreuner.core.network.ApiClient
import com.example.fishpreuner.data.remote.dto.KategoriDto
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.text.NumberFormat
import java.util.Locale

class EditProdukUmkmActivity : AppCompatActivity() {

    private lateinit var edtNama: EditText
    private lateinit var spinnerKategori: Spinner
    private lateinit var edtHarga: EditText
    private lateinit var edtDeskripsi: EditText
    private lateinit var imgPreview: ImageView
    private lateinit var btnSimpan: Button
    private lateinit var btnHapus: Button

    private var fotoProdukUri: Uri? = null
    private var fotoLama: String? = null
    private var idProduk: Long = -1L

    private val daftarKategori = mutableListOf<KategoriDto>()

    // Pemilih foto dari galeri.
    private val pilihFoto =
        registerForActivityResult(
            ActivityResultContracts.GetContent()
        ) { uri ->
            if (uri != null) {
                fotoProdukUri = uri
                imgPreview.setImageURI(uri)
                imgPreview.scaleType = ImageView.ScaleType.CENTER_CROP
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_produk_umkm)

        // Menghubungkan komponen dengan XML.
        edtNama = findViewById(R.id.edtNamaProdukBaru)
        spinnerKategori = findViewById(R.id.spinnerKategoriProdukBaru)
        edtHarga = findViewById(R.id.edtHargaProdukBaru)
        edtDeskripsi = findViewById(R.id.edtDeskripsiProdukBaru)
        imgPreview = findViewById(R.id.imgPreviewProduk)
        btnSimpan = findViewById(R.id.btnSimpanProdukBaru)
        btnHapus = findViewById(R.id.btnHapusProduk)

        // Mengambil ID produk.
        idProduk = intent.getLongExtra(
            DetailProdukUmkmActivity.EXTRA_ID,
            -1L
        )

        if (idProduk <= 0L) {
            pesan("ID produk tidak ditemukan.")
            finish()
            return
        }

        // Mengambil data produk dari halaman sebelumnya.
        val nama = intent.getStringExtra(
            DetailProdukUmkmActivity.EXTRA_NAMA
        ) ?: ""

        val kategori = intent.getStringExtra(
            DetailProdukUmkmActivity.EXTRA_KATEGORI
        ) ?: ""

        val harga = intent.getDoubleExtra(
            DetailProdukUmkmActivity.EXTRA_HARGA,
            0.0
        )

        fotoLama = intent.getStringExtra(
            DetailProdukUmkmActivity.EXTRA_FOTO
        )

        val deskripsi = intent.getStringExtra(
            DetailProdukUmkmActivity.EXTRA_DESKRIPSI
        ) ?: ""

        // Menampilkan data produk sebelumnya.
        edtNama.setText(nama)
        edtHarga.setText(harga.toLong().toString())
        edtDeskripsi.setText(deskripsi)

        btnSimpan.text = "Simpan Perubahan"

        // Tombol kembali.
        findViewById<ImageView>(
            R.id.btnKembaliTambahProduk
        ).setOnClickListener {
            finish()
        }

        // Tombol pilih foto.
        findViewById<LinearLayout>(
            R.id.btnPilihFotoProduk
        ).setOnClickListener {
            pilihFoto.launch("image/*")
        }

        // Tombol simpan perubahan.
        btnSimpan.setOnClickListener {
            validasiDanKirim()
        }

        // Tombol hapus produk.
        btnHapus.setOnClickListener {
            tampilkanKonfirmasiHapus()
        }

        muatFotoLama()
        muatKategori(kategori)
    }

    // Mengambil token login.
    private fun token(): String? {
        return getSharedPreferences(
            "fishpreuner_session",
            MODE_PRIVATE
        ).getString("access_token", null)
    }

    // Menampilkan foto produk sebelumnya.
    private fun muatFotoLama() {
        val foto = fotoLama

        if (foto.isNullOrBlank()) {
            imgPreview.setImageResource(R.drawable.ic_upload_foto)
            return
        }

        val alamatFoto =
            if (foto.startsWith("http", ignoreCase = true)) {
                foto
            } else {
                "http://192.168.100.10:8000/storage/${foto.trimStart('/')}"
            }

        Glide.with(this)
            .load(alamatFoto)
            .centerCrop()
            .placeholder(R.drawable.ic_upload_foto)
            .error(R.drawable.ic_upload_foto)
            .into(imgPreview)
    }

    // Memuat kategori dari API.
    private fun muatKategori(kategoriTerpilih: String) {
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

                if (
                    response.isSuccessful &&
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
                        this@EditProdukUmkmActivity,
                        android.R.layout.simple_spinner_item,
                        namaKategori
                    ).also {
                        it.setDropDownViewResource(
                            android.R.layout.simple_spinner_dropdown_item
                        )
                    }

                    val posisi = daftarKategori.indexOfFirst {
                        it.nama_kategori.equals(
                            kategoriTerpilih,
                            ignoreCase = true
                        )
                    }

                    spinnerKategori.setSelection(
                        if (posisi >= 0) posisi + 1 else 0
                    )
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

    // Validasi data sebelum disimpan.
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

        if (
            spinnerKategori.selectedItemPosition <= 0 ||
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

        val kategoriId = daftarKategori[
            spinnerKategori.selectedItemPosition - 1
        ].id_kategori

        kirimPerubahan(
            kategoriId = kategoriId,
            nama = nama,
            harga = harga,
            deskripsi = deskripsi,
            uri = fotoProdukUri
        )
    }

    // Mengirim perubahan produk ke Laravel.
    private fun kirimPerubahan(
        kategoriId: Long,
        nama: String,
        harga: String,
        deskripsi: String,
        uri: Uri?
    ) {
        val accessToken = token()

        if (accessToken.isNullOrBlank()) {
            pesan("Token tidak ditemukan. Silakan login kembali.")
            return
        }

        btnSimpan.isEnabled = false
        btnSimpan.text = "Menyimpan..."

        lifecycleScope.launch {
            try {
                fun textPart(value: String): RequestBody {
                    return value.toRequestBody(
                        "text/plain".toMediaType()
                    )
                }

                var fotoPart: MultipartBody.Part? = null

                if (uri != null) {
                    val bytes = contentResolver
                        .openInputStream(uri)
                        ?.use { it.readBytes() }

                    if (bytes == null || bytes.isEmpty()) {
                        pesan("File foto tidak dapat dibaca.")
                        return@launch
                    }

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

                    val requestFile = bytes.toRequestBody(
                        mime.toMediaType()
                    )

                    fotoPart = MultipartBody.Part.createFormData(
                        "foto",
                        "foto_produk_${System.currentTimeMillis()}.$ekstensi",
                        requestFile
                    )
                }

                val response = ApiClient.apiService.editProduk(
                    authorization = "Bearer $accessToken",
                    id = idProduk,
                    method = textPart("PUT"),
                    idKategori = textPart(kategoriId.toString()),
                    namaProduk = textPart(nama),
                    harga = textPart(harga),
                    deskripsi = textPart(deskripsi),
                    foto = fotoPart
                )

                if (
                    response.isSuccessful &&
                    response.body()?.success == true
                ) {
                    tampilkanDialogBerhasil(
                        nama = nama,
                        harga = harga,
                        foto = uri
                    )
                } else {
                    pesan(
                        response.body()?.message
                            ?: "Produk gagal diperbarui (HTTP ${response.code()})."
                    )
                }
            } catch (e: Exception) {
                pesan("Terjadi kesalahan: ${e.message}")
            } finally {
                btnSimpan.isEnabled = true
                btnSimpan.text = "Simpan Perubahan"
            }
        }
    }

    // ==========================================
    // POP-UP KONFIRMASI HAPUS PRODUK
    // ==========================================
    private fun tampilkanKonfirmasiHapus() {

        // Membuat dialog khusus menggunakan XML sendiri.
        val dialog = Dialog(this)

        val dialogView = LayoutInflater.from(this)
            .inflate(R.layout.dialog_konfirmasi_hapus, null)

        dialog.setContentView(dialogView)
        dialog.setCancelable(false)

        // Mengambil data produk.
        val nama = intent.getStringExtra(
            DetailProdukUmkmActivity.EXTRA_NAMA
        ) ?: "Nama Produk"

        val kategori = intent.getStringExtra(
            DetailProdukUmkmActivity.EXTRA_KATEGORI
        ) ?: "Kategori Produk"

        dialogView.findViewById<TextView>(
            R.id.txtNamaHapus
        ).text = nama

        dialogView.findViewById<TextView>(
            R.id.txtKategoriHapus
        ).text = kategori

        // Menampilkan foto produk.
        val imgFoto = dialogView.findViewById<ImageView>(
            R.id.imgFotoHapus
        )

        val foto = fotoLama

        if (!foto.isNullOrBlank()) {
            val alamatFoto =
                if (foto.startsWith("http", ignoreCase = true)) {
                    foto
                } else {
                    "http://172.16.100.251:8000/storage/${foto.trimStart('/')}"
                }

            Glide.with(this)
                .load(alamatFoto)
                .centerCrop()
                .placeholder(R.drawable.ic_upload_foto)
                .error(R.drawable.ic_upload_foto)
                .into(imgFoto)
        } else {
            imgFoto.setImageResource(R.drawable.ic_upload_foto)
        }

        // Tombol X.
        dialogView.findViewById<View>(
            R.id.btnTutupHapus
        ).setOnClickListener {
            dialog.dismiss()
        }

        // Tombol Batal.
        dialogView.findViewById<Button>(
            R.id.btnBatalHapus
        ).setOnClickListener {
            dialog.dismiss()
        }

        // Tombol Ya, Hapus.
        dialogView.findViewById<Button>(
            R.id.btnYaHapus
        ).setOnClickListener {
            dialog.dismiss()
            hapusProduk()
        }

        // Menampilkan dialog.
        dialog.show()

        // Mengatur tampilan dialog setelah ditampilkan.
        dialog.window?.apply {
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            setLayout(
                (resources.displayMetrics.widthPixels * 0.88).toInt(),
                WindowManager.LayoutParams.WRAP_CONTENT
            )
            addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)

            attributes = attributes.apply {
                dimAmount = 0.60f
            }
        }
    }

    // ==========================================
    // PROSES HAPUS PRODUK
    // ==========================================
    private fun hapusProduk() {
        val accessToken = token()

        if (accessToken.isNullOrBlank()) {
            pesan("Token tidak ditemukan. Silakan login kembali.")
            return
        }

        btnHapus.isEnabled = false
        btnHapus.text = "Menghapus..."

        lifecycleScope.launch {
            try {
                val response = ApiClient.apiService.hapusProduk(
                    authorization = "Bearer $accessToken",
                    id = idProduk
                )

                if (
                    response.isSuccessful &&
                    response.body()?.success == true
                ) {
                    Toast.makeText(
                        this@EditProdukUmkmActivity,
                        response.body()?.message
                            ?: "Produk berhasil dihapus.",
                        Toast.LENGTH_LONG
                    ).show()

                    setResult(RESULT_OK)
                    finish()
                } else {
                    pesan(
                        response.body()?.message
                            ?: "Produk gagal dihapus (HTTP ${response.code()})."
                    )
                }
            } catch (e: Exception) {
                pesan("Gagal menghapus produk: ${e.message}")
            } finally {
                btnHapus.isEnabled = true
                btnHapus.text = "Hapus Produk"
            }
        }
    }

    // ==========================================
    // POP-UP BERHASIL EDIT PRODUK
    // ==========================================
    private fun tampilkanDialogBerhasil(
        nama: String,
        harga: String,
        foto: Uri?
    ) {
        val dialogView = LayoutInflater.from(this)
            .inflate(R.layout.dialog_produk_berhasil, null)

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()

        dialogView.findViewById<TextView>(
            R.id.txtNamaProdukDialog
        ).text = nama

        val hargaFormat = harga.toDoubleOrNull()?.let {
            "Rp ${NumberFormat.getIntegerInstance(
                Locale("id", "ID")
            ).format(it)}"
        } ?: "Rp $harga"

        dialogView.findViewById<TextView>(
            R.id.txtHargaProdukDialog
        ).text = hargaFormat

        val imgFoto = dialogView.findViewById<ImageView>(
            R.id.imgFotoProdukDialog
        )

        if (foto != null) {
            Glide.with(this)
                .load(foto)
                .centerCrop()
                .into(imgFoto)
        } else {
            val fotoSebelumnya = fotoLama

            if (!fotoSebelumnya.isNullOrBlank()) {
                val alamatFoto =
                    if (fotoSebelumnya.startsWith("http", true)) {
                        fotoSebelumnya
                    } else {
                        "http://172.16.63.42:8000/storage/${fotoSebelumnya.trimStart('/')}"
                    }

                Glide.with(this)
                    .load(alamatFoto)
                    .centerCrop()
                    .into(imgFoto)
            }
        }

        dialogView.findViewById<View>(
            R.id.btnTutupDialog
        ).setOnClickListener {
            dialog.dismiss()
        }

        dialogView.findViewById<Button>(
            R.id.btnKembaliEditProduk
        ).setOnClickListener {
            dialog.dismiss()
        }

        dialogView.findViewById<Button>(
            R.id.btnLihatDaftarProduk
        ).setOnClickListener {
            dialog.dismiss()

            val intent = Intent(
                this,
                ProdukUmkmActivity::class.java
            ).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or
                        Intent.FLAG_ACTIVITY_SINGLE_TOP
            }

            startActivity(intent)
            finish()
        }

        dialog.setCancelable(false)
        dialog.show()

        dialog.window?.apply {
            setBackgroundDrawableResource(android.R.color.transparent)
            setLayout(
                (resources.displayMetrics.widthPixels * 0.88).toInt(),
                WindowManager.LayoutParams.WRAP_CONTENT
            )
        }
    }

    // Menampilkan pesan singkat.
    private fun pesan(teks: String) {
        Toast.makeText(
            this,
            teks,
            Toast.LENGTH_LONG
        ).show()
    }
}