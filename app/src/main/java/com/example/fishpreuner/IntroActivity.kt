package com.example.fishpreuner

import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class IntroActivity : AppCompatActivity() {

    // Menyimpan posisi halaman Intro yang sedang ditampilkan.
    private var halamanSekarang = 0

    // Menyimpan komponen tampilan halaman Intro.
    private lateinit var txtNomorHalaman: TextView
    private lateinit var btnLewati: TextView
    private lateinit var imgIkonIntro: ImageView
    private lateinit var txtJudulIntro: TextView
    private lateinit var txtDeskripsiIntro: TextView
    private lateinit var txtIndikator: TextView
    private lateinit var btnKembali: Button
    private lateinit var btnSelanjutnya: Button

    // Data tiga halaman Intro.
    private val daftarIkon = intArrayOf(
        R.drawable.outline_storefront_24,
        R.drawable.outline_location_on_24,
        R.drawable.baseline_qr_code_scanner_24
    )

    private val daftarJudul = arrayOf(
        "Produk Perikanan Segar dari UMKM Lokal",
        "Cari UMKM Berdasarkan Lokasi Terdekat",
        "Pemesanan Mudah & Ketertelusuran QR Code"
    )

    private val daftarDeskripsi = arrayOf(
        "Temukan ikan segar, udang, dan olahan hasil laut berkualitas langsung dari pelaku UMKM perikanan terpercaya.",
        "Temukan UMKM perikanan terdekat dari lokasi Anda dengan mudah dan praktis.",
        "Pesan produk perikanan dengan mudah dan lacak informasi produk melalui QR Code."
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Menghubungkan Activity dengan layout halaman Intro.
        setContentView(R.layout.activity_intro)

        // Menghubungkan variabel Kotlin dengan komponen XML.
        txtNomorHalaman = findViewById(R.id.txtNomorHalaman)
        btnLewati = findViewById(R.id.btnLewati)
        imgIkonIntro = findViewById(R.id.imgIkonIntro)
        txtJudulIntro = findViewById(R.id.txtJudulIntro)
        txtDeskripsiIntro = findViewById(R.id.txtDeskripsiIntro)
        txtIndikator = findViewById(R.id.txtIndikator)
        btnKembali = findViewById(R.id.btnKembali)
        btnSelanjutnya = findViewById(R.id.btnSelanjutnya)

        // Menampilkan halaman Intro pertama.
        tampilkanHalaman()

        // Tombol Lewati langsung menuju halaman Login.
        btnLewati.setOnClickListener {
            bukaLogin()
        }

        // Tombol Kembali menampilkan halaman sebelumnya.
        btnKembali.setOnClickListener {
            if (halamanSekarang > 0) {
                halamanSekarang--
                tampilkanHalaman()
            }
        }

        // Tombol Selanjutnya berpindah ke halaman berikutnya.
        btnSelanjutnya.setOnClickListener {
            if (halamanSekarang < 2) {
                halamanSekarang++
                tampilkanHalaman()
            } else {
                // Halaman terakhir mengarahkan pengguna ke Login.
                bukaLogin()
            }
        }
    }

    // Memperbarui ikon, judul, deskripsi, indikator, dan tombol.
    private fun tampilkanHalaman() {
        txtNomorHalaman.text = "${halamanSekarang + 1} / 3"
        imgIkonIntro.setImageResource(daftarIkon[halamanSekarang])
        txtJudulIntro.text = daftarJudul[halamanSekarang]
        txtDeskripsiIntro.text = daftarDeskripsi[halamanSekarang]

        // Menandai halaman aktif dengan warna navy.
        val indikator = listOf("●", "●", "●")
        val indikatorBerwarna = indikator.mapIndexed { index, titik ->
            if (index == halamanSekarang) {
                "<font color='#0D2748'>$titik</font>"
            } else {
                "<font color='#CBD5E1'>$titik</font>"
            }
        }
        txtIndikator.text = android.text.Html.fromHtml(
            indikatorBerwarna.joinToString("   "),
            android.text.Html.FROM_HTML_MODE_LEGACY
        )

        // Tombol Kembali hanya muncul mulai halaman kedua.
        btnKembali.visibility =
            if (halamanSekarang == 0) android.view.View.GONE
            else android.view.View.VISIBLE

        // Mengubah teks tombol pada halaman terakhir.
        btnSelanjutnya.text =
            if (halamanSekarang == 2) "Mulai"
            else "Selanjutnya"
    }


    // Membuka halaman Login.
    private fun bukaLogin() {
        val intent = android.content.Intent(
            this,
            LoginActivity::class.java
        )
        startActivity(intent)

        // Menutup halaman Intro agar tidak kembali ke halaman sebelumnya.
        finish()
    }
}
