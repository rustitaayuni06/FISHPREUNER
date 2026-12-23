package com.example.fishpreuner.ui

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.fishpreuner.core.network.ApiClient
import com.example.fishpreuner.data.remote.dto.KetertelusuranKonsumenData
import kotlinx.coroutines.launch

class HasilKetertelusuranActivity : AppCompatActivity() {

    private lateinit var container: LinearLayout

    private val navy = Color.rgb(13, 39, 72)
    private val green = Color.rgb(12, 146, 119)
    private val darkText = Color.rgb(38, 55, 70)
    private val secondaryText = Color.rgb(100, 116, 139)
    private val backgroundColor = Color.rgb(245, 247, 250)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        buatTampilan()

        val kodeQr = intent.getStringExtra("kode_qr")

        if (kodeQr.isNullOrBlank()) {
            tampilkanPesan("Kode QR tidak ditemukan.")
            return
        }

        ambilDataKetertelusuran(kodeQr)
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    private fun buatTampilan() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(backgroundColor)
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(20), dp(20), dp(20))
            setBackgroundColor(navy)
        }

        val judul = TextView(this).apply {
            text = "Detail Ketertelusuran"
            textSize = 21f
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
        }

        val subjudul = TextView(this).apply {
            text = "Informasi asal dan riwayat produk FISHPREUNER"
            textSize = 12f
            setTextColor(Color.rgb(220, 230, 240))
            setPadding(0, dp(6), 0, 0)
        }

        header.addView(judul)
        header.addView(subjudul)

        val scrollView = ScrollView(this).apply {
            isFillViewport = true
            isVerticalScrollBarEnabled = false
        }

        container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(20))
        }

        scrollView.addView(container)

        root.addView(header)

        root.addView(
            scrollView,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        setContentView(root)
    }

    private fun buatKartu(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(15), dp(16), dp(15))
            background = GradientDrawable().apply {
                setColor(Color.WHITE)
                cornerRadius = dp(14).toFloat()
                setStroke(dp(1), Color.rgb(232, 237, 243))
            }

            elevation = dp(2).toFloat()

            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = dp(14)
            }
        }
    }

    private fun tambahJudulKartu(
        kartu: LinearLayout,
        judul: String,
        nomor: String
    ) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val lingkaran = TextView(this).apply {
            text = nomor
            textSize = 13f
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(navy)
            }
        }

        lingkaran.layoutParams = LinearLayout.LayoutParams(
            dp(30),
            dp(30)
        )

        val title = TextView(this).apply {
            text = judul
            textSize = 15f
            setTextColor(navy)
            setTypeface(null, Typeface.BOLD)
            setPadding(dp(10), 0, 0, 0)
        }

        row.addView(lingkaran)
        row.addView(title)

        kartu.addView(row)

        val garis = View(this).apply {
            setBackgroundColor(Color.rgb(230, 235, 241))
        }

        kartu.addView(
            garis,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(1)
            ).apply {
                topMargin = dp(12)
                bottomMargin = dp(12)
            }
        )
    }

    private fun tambahField(
        kartu: LinearLayout,
        label: String,
        isi: String?
    ) {
        val kolom = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(5), 0, dp(7))
        }

        val labelView = TextView(this).apply {
            text = label
            textSize = 11f
            setTextColor(secondaryText)
        }

        val valueView = TextView(this).apply {
            text = isi?.takeIf { it.isNotBlank() } ?: "-"
            textSize = 14f
            setTextColor(darkText)
            setPadding(0, dp(4), 0, 0)
            setLineSpacing(dp(3).toFloat(), 1f)
            setSingleLine(false)
            includeFontPadding = true
        }

        kolom.addView(labelView)
        kolom.addView(valueView)

        kartu.addView(kolom)
    }

    private fun tambahStatus(
        kartu: LinearLayout,
        status: String?
    ) {
        val nilai = status ?: "-"

        val kedaluwarsa = nilai.equals(
            "Kedaluwarsa",
            ignoreCase = true
        )

        val statusView = TextView(this).apply {
            text = "Status produk: $nilai"
            textSize = 12f
            setTypeface(null, Typeface.BOLD)
            setTextColor(
                if (kedaluwarsa) {
                    Color.rgb(185, 28, 28)
                } else {
                    Color.rgb(21, 128, 61)
                }
            )
            setPadding(dp(12), dp(10), dp(12), dp(10))

            background = GradientDrawable().apply {
                setColor(
                    if (kedaluwarsa) {
                        Color.rgb(254, 226, 226)
                    } else {
                        Color.rgb(220, 252, 231)
                    }
                )
                cornerRadius = dp(9).toFloat()
            }
        }

        kartu.addView(statusView)
    }

    private fun tambahRiwayat(
        kartu: LinearLayout,
        nomor: Int,
        informasi: String?,
        tanggal: String?
    ) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, dp(7), 0, dp(12))
        }

        val angka = TextView(this).apply {
            text = nomor.toString()
            textSize = 12f
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER

            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(green)
            }
        }

        angka.layoutParams = LinearLayout.LayoutParams(
            dp(28),
            dp(28)
        )

        val detail = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), 0, 0, 0)
        }

        val isi = TextView(this).apply {
            text = informasi ?: "-"
            textSize = 13f
            setTextColor(darkText)
            setLineSpacing(dp(3).toFloat(), 1f)
        }

        val waktu = TextView(this).apply {
            text = "Tanggal: ${tanggal ?: "-"}"
            textSize = 11f
            setTextColor(secondaryText)
            setPadding(0, dp(5), 0, 0)
        }

        detail.addView(isi)
        detail.addView(waktu)

        row.addView(angka)
        row.addView(
            detail,
            LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            )
        )

        kartu.addView(row)
    }

    private fun tambahKartu(
        judul: String,
        nomor: String,
        isi: LinearLayout.() -> Unit
    ) {
        val kartu = buatKartu()
        tambahJudulKartu(kartu, judul, nomor)
        kartu.isi()
        container.addView(kartu)
    }

    private fun tampilkanPesan(pesan: String) {
        container.removeAllViews()

        val kartu = buatKartu()

        val teks = TextView(this).apply {
            text = pesan
            textSize = 14f
            setTextColor(darkText)
            gravity = Gravity.CENTER
            setPadding(dp(12), dp(24), dp(12), dp(24))
        }

        kartu.addView(teks)
        container.addView(kartu)

        tambahTombolKembali()
    }

    private fun tambahTombolKembali() {
        val tombol = TextView(this).apply {
            text = "‹     KEMBALI"
            textSize = 14f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(dp(16), dp(15), dp(16), dp(15))

            background = GradientDrawable().apply {
                setColor(navy)
                cornerRadius = dp(12).toFloat()
            }

            elevation = dp(3).toFloat()

            setOnClickListener {
                finish()
            }
        }

        container.addView(
            tombol,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(52)
            ).apply {
                topMargin = dp(5)
                bottomMargin = dp(10)
            }
        )
    }

    private fun tampilkanData(
        data: KetertelusuranKonsumenData
    ) {
        container.removeAllViews()

        val produk = data.produk
        val umkm = data.umkm
        val batch = data.batch
        val trace = data.ketertelusuran

        tambahKartu("INFORMASI PRODUK", "1") {
            tambahField(this, "Nama Produk", produk?.nama_produk)
            tambahField(this, "Kategori", produk?.kategori)
            tambahField(this, "Deskripsi Produk", produk?.deskripsi)
        }

        tambahKartu("INFORMASI UMKM", "2") {
            tambahField(this, "Nama Usaha", umkm?.nama_usaha)
            tambahField(this, "Alamat Usaha", umkm?.alamat)
            tambahField(this, "Deskripsi Usaha", umkm?.deskripsi_usaha)
        }

        tambahKartu("INFORMASI BATCH", "3") {
            tambahField(this, "Kode Batch", batch?.kode_batch)
            tambahField(this, "Tanggal Produksi", batch?.tanggal_produksi)
            tambahField(
                this,
                "Tanggal Kedaluwarsa",
                batch?.tanggal_kedaluwarsa
            )
            tambahStatus(this, batch?.status_kedaluwarsa)
        }

        tambahKartu("INFORMASI KETERTELUSURAN", "4") {
            if (trace != null) {
                tambahField(
                    this,
                    "Asal Bahan Baku",
                    trace.asal_bahan_baku
                )
                tambahField(
                    this,
                    "Identitas Produsen",
                    trace.identitas_produsen
                )
                tambahField(
                    this,
                    "Lokasi Produksi",
                    trace.lokasi_produksi
                )
                tambahField(
                    this,
                    "Pembaruan Terakhir",
                    trace.tanggal_pembaruan
                )
            } else {
                tambahField(
                    this,
                    "Informasi",
                    "Informasi ketertelusuran belum tersedia."
                )
            }
        }

        tambahKartu("RIWAYAT KETERTELUSURAN", "5") {
            val riwayat = data.riwayat_ketertelusuran

            if (riwayat.isNullOrEmpty()) {
                tambahField(
                    this,
                    "Riwayat",
                    "Belum ada riwayat pencatatan."
                )
            } else {
                riwayat.forEachIndexed { index, item ->
                    tambahRiwayat(
                        this,
                        index + 1,
                        item.informasi_riwayat,
                        item.tanggal_pencatatan
                    )
                }
            }
        }

        tambahTombolKembali()
    }

    private fun ambilDataKetertelusuran(kodeQr: String) {
        container.removeAllViews()

        val progress = ProgressBar(this)

        container.addView(
            progress,
            LinearLayout.LayoutParams(
                dp(45),
                dp(45)
            ).apply {
                gravity = Gravity.CENTER
                topMargin = dp(40)
            }
        )

        val pesan = TextView(this).apply {
            text = "Memuat informasi ketertelusuran..."
            textSize = 13f
            setTextColor(secondaryText)
            gravity = Gravity.CENTER
            setPadding(0, dp(14), 0, dp(20))
        }

        container.addView(pesan)

        lifecycleScope.launch {
            try {
                val response = ApiClient.apiService
                    .getKetertelusuranKonsumen(kodeQr)

                if (response.isSuccessful) {
                    val hasil = response.body()

                    if (hasil?.success == true && hasil.data != null) {
                        tampilkanData(hasil.data)
                    } else {
                        tampilkanPesan(
                            hasil?.message
                                ?: "Data ketertelusuran tidak ditemukan."
                        )
                    }
                } else {
                    tampilkanPesan(
                        "Data tidak ditemukan. Kode QR mungkin tidak valid."
                    )
                }

            } catch (e: Exception) {
                tampilkanPesan(
                    "Gagal menghubungi server: ${e.message}"
                )
            }
        }
    }
}
