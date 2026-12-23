package com.example.fishpreuner

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.lifecycle.lifecycleScope
import com.example.fishpreuner.core.network.ApiClient
import com.example.fishpreuner.data.remote.dto.BatchProdukDto
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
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

    // Mengambil daftar batch dari API Laravel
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

    // Menampilkan daftar batch
    private fun tampilkanBatch(daftarBatch: List<BatchProdukDto>) {

        layoutDaftarBatch.removeAllViews()

        txtJumlahBatch.text = "Daftar Batch (${daftarBatch.size})"

        if (daftarBatch.isEmpty()) {
            txtBatchKosong.visibility = View.VISIBLE
            return
        }

        txtBatchKosong.visibility = View.GONE

        daftarBatch.forEach { batch ->

            // Kartu batch
            val kartu = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(
                    16.dp(),
                    16.dp(),
                    16.dp(),
                    16.dp()
                )
                setBackgroundResource(R.drawable.bg_kartu_batch)
            }

            // Kode batch
            val kode = buatTeksBatch(
                "Kode Batch: ${batch.kode_batch ?: "-"}",
                14f,
                Color.rgb(13, 39, 72),
                true
            )

            // Tanggal produksi
            val tanggalProduksi = buatTeksBatch(
                "Tanggal Produksi: ${formatTanggal(batch.tanggal_produksi)}",
                13f
            )

            // Tanggal kedaluwarsa
            val tanggalKedaluwarsa = buatTeksBatch(
                "Kedaluwarsa: ${formatTanggal(batch.tanggal_kedaluwarsa)}",
                13f
            )

            // Stok fisik
            val stokFisik = buatTeksBatch(
                "Stok Fisik: ${batch.stok_fisik ?: batch.stok_batch}",
                13f
            )

            // Stok tersedia
            val stokTersedia = buatTeksBatch(
                "Stok Tersedia: ${batch.stok_tersedia ?: 0}",
                13f
            )

            // Status batch
            val status = buatTeksBatch(
                "Status: ${batch.status_batch ?: "-"}",
                13f,
                Color.rgb(0, 130, 95),
                true
            )

            // Tombol kelola ketertelusuran
            val tombolKetertelusuran = buatTombolAksi(
                teks = "Kelola Ketertelusuran",
                warnaLatar = Color.rgb(13, 39, 72),
                warnaTeks = Color.WHITE
            ) {
                val intent = Intent(
                    this@KelolaBatchActivity,
                    KelolaKetertelusuranActivity::class.java
                )

                intent.putExtra("id_batch", batch.id_batch)
                intent.putExtra("kode_batch", batch.kode_batch)

                startActivity(intent)
            }

            // Tombol QR Code
            val tombolQr = buatTombolAksi(
                teks = "Lihat QR Code",
                warnaLatar = Color.WHITE,
                warnaTeks = Color.rgb(0, 145, 110),
                warnaGaris = Color.rgb(0, 155, 122)
            ) {
                val kodeQr = batch.kode_qr

                if (kodeQr.isNullOrBlank()) {
                    tampilkanPesan("QR Code belum tersedia.")
                } else {
                    tampilkanQrCode(kodeQr)
                }
            }

            kartu.addView(kode)
            kartu.addView(tanggalProduksi)
            kartu.addView(tanggalKedaluwarsa)
            kartu.addView(stokFisik)
            kartu.addView(stokTersedia)
            kartu.addView(status)

            kartu.addView(
                tombolKetertelusuran,
                parameterTombol(14)
            )

            kartu.addView(
                tombolQr,
                parameterTombol(9)
            )

            val parameterKartu = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 16.dp()
            }

            layoutDaftarBatch.addView(kartu, parameterKartu)
        }
    }

    // Membuat teks informasi batch
    private fun buatTeksBatch(
        teks: String,
        ukuran: Float,
        warna: Int = Color.rgb(71, 85, 105),
        tebal: Boolean = false
    ): TextView {

        return TextView(this).apply {
            text = teks
            textSize = ukuran
            setTextColor(warna)

            if (tebal) {
                setTypeface(null, android.graphics.Typeface.BOLD)
            }

            setPadding(0, 2.dp(), 0, 2.dp())
        }
    }

    // Membuat tombol dengan desain khusus
    private fun buatTombolAksi(
        teks: String,
        warnaLatar: Int,
        warnaTeks: Int,
        warnaGaris: Int? = null,
        aksi: () -> Unit
    ): Button {

        val background = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = 12.dp().toFloat()
            setColor(warnaLatar)

            if (warnaGaris != null) {
                setStroke(1.dp(), warnaGaris)
            }
        }

        return Button(this).apply {
            text = teks
            isAllCaps = false
            textSize = 13f
            setTextColor(warnaTeks)
            typeface = android.graphics.Typeface.DEFAULT_BOLD

            backgroundTintList = null
            this.background = background

            minHeight = 0
            minimumHeight = 0
            stateListAnimator = null

            elevation = 2.dp().toFloat()

            setPadding(
                16.dp(),
                0,
                16.dp(),
                0
            )

            setOnClickListener {
                aksi()
            }
        }
    }

    // Ukuran dan jarak tombol
    private fun parameterTombol(jarakAtas: Int): LinearLayout.LayoutParams {
        return LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            46.dp()
        ).apply {
            topMargin = jarakAtas.dp()
        }
    }

    // Membuat gambar QR Code
    private fun buatBitmapQr(kodeQr: String): Bitmap {

        val ukuran = 700

        val hints = hashMapOf<EncodeHintType, Any>(
            EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.H,
            EncodeHintType.MARGIN to 2
        )

        val matrix = QRCodeWriter().encode(
            kodeQr,
            BarcodeFormat.QR_CODE,
            ukuran,
            ukuran,
            hints
        )

        val bitmap = Bitmap.createBitmap(
            ukuran,
            ukuran,
            Bitmap.Config.ARGB_8888
        )

        for (x in 0 until ukuran) {
            for (y in 0 until ukuran) {
                bitmap.setPixel(
                    x,
                    y,
                    if (matrix.get(x, y)) Color.BLACK else Color.WHITE
                )
            }
        }

        return bitmap
    }

    // Menampilkan QR Code
    private fun tampilkanQrCode(kodeQr: String) {

        try {
            val bitmap = buatBitmapQr(kodeQr)

            val layout = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(24.dp(), 16.dp(), 24.dp(), 16.dp())
            }

            val judul = TextView(this).apply {
                text = "QR Code Batch"
                textSize = 20f
                setTextColor(Color.BLACK)
                gravity = Gravity.CENTER
            }

            val gambarQr = ImageView(this).apply {
                setImageBitmap(bitmap)
                adjustViewBounds = true
                scaleType = ImageView.ScaleType.FIT_CENTER
                setBackgroundColor(Color.WHITE)
            }

            val teksKode = TextView(this).apply {
                text = kodeQr
                textSize = 14f
                setTextColor(Color.DKGRAY)
                gravity = Gravity.CENTER
                setPadding(0, 12.dp(), 0, 8.dp())
            }

            layout.addView(judul)

            layout.addView(
                gambarQr,
                LinearLayout.LayoutParams(
                    280.dp(),
                    280.dp()
                )
            )

            layout.addView(teksKode)

            AlertDialog.Builder(this)
                .setView(layout)
                .setPositiveButton("Bagikan QR Code") { _, _ ->
                    bagikanQrCode(bitmap, kodeQr)
                }
                .setNegativeButton("Tutup", null)
                .show()

        } catch (e: Exception) {
            tampilkanPesan(
                "Gagal membuat QR Code: ${e.message}"
            )
        }
    }

    // Membagikan gambar QR Code
    private fun bagikanQrCode(bitmap: Bitmap, kodeQr: String) {

        try {
            val folder = File(cacheDir, "qr_codes")

            if (!folder.exists()) {
                folder.mkdirs()
            }

            val file = File(
                folder,
                "QR_${kodeQr}.png"
            )

            FileOutputStream(file).use { output ->
                bitmap.compress(
                    Bitmap.CompressFormat.PNG,
                    100,
                    output
                )
            }

            val uri = FileProvider.getUriForFile(
                this,
                "${applicationContext.packageName}.provider",
                file
            )

            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"

                putExtra(Intent.EXTRA_STREAM, uri)

                putExtra(
                    Intent.EXTRA_TEXT,
                    "QR Code ketertelusuran produk.\nKode batch: $kodeQr"
                )

                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            startActivity(
                Intent.createChooser(
                    intent,
                    "Bagikan QR Code"
                )
            )

        } catch (e: Exception) {
            tampilkanPesan(
                "Gagal membagikan QR Code: ${e.message}"
            )
        }
    }

    // Konversi dp ke pixel
    private fun Int.dp(): Int {
        return (this * resources.displayMetrics.density).toInt()
    }

    // Format tanggal Indonesia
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

            formatTujuan.format(
                formatAsal.parse(tanggal)!!
            )

        } catch (e: Exception) {
            tanggal
        }
    }

    // Menampilkan pesan
    private fun tampilkanPesan(pesan: String) {
        Toast.makeText(
            this,
            pesan,
            Toast.LENGTH_LONG
        ).show()
    }
}
