package com.example.fishpreuner

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.fishpreuner.core.network.ApiClient
import com.example.fishpreuner.data.remote.dto.NotifikasiKedaluwarsaDto
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

class NotifikasiUmkmActivity : AppCompatActivity() {

    private lateinit var container: LinearLayout
    private lateinit var progressBar: ProgressBar
    private lateinit var tvStatus: TextView
    private lateinit var btnSemuaDibaca: TextView

    private var accessToken = ""
    private var sedangMemuat = false

    private val daftarNotifikasi =
        mutableListOf<NotifikasiKedaluwarsaDto>()

    private val biruTua = Color.rgb(13, 39, 72)
    private val biruMuda = Color.rgb(235, 243, 253)
    private val hijau = Color.rgb(35, 135, 95)
    private val merah = Color.rgb(190, 55, 55)
    private val abuAbu = Color.rgb(100, 110, 120)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences(
            "fishpreuner_session",
            MODE_PRIVATE
        )

        accessToken = prefs.getString(
            "access_token",
            ""
        ) ?: ""

        if (accessToken.isBlank()) {
            tampilkanPesan("Sesi login tidak ditemukan.")
            finish()
            return
        }

        buatTampilan()
        ambilNotifikasi()
    }

    // =====================================
    // TAMPILAN UTAMA
    // =====================================

    private fun buatTampilan() {

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(248, 249, 251))
        }

        // HEADER
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(14), dp(8), dp(14), dp(8))
            setBackgroundColor(biruTua)
        }

        val btnKembali = ImageView(this).apply {
            setImageResource(R.drawable.ic_arrow_back_24)
            setColorFilter(Color.WHITE)
            setPadding(dp(5), dp(5), dp(5), dp(5))
            contentDescription = "Kembali"

            setOnClickListener {
                finish()
            }
        }

        header.addView(
            btnKembali,
            LinearLayout.LayoutParams(dp(32), dp(32))
        )

        val judul = TextView(this).apply {
            text = "Notifikasi UMKM"
            textSize = 17f
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
            setPadding(dp(12), 0, 0, 0)
        }

        header.addView(
            judul,
            LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            )
        )

        root.addView(
            header,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(52)
            )
        )

        // TOMBOL TANDAI SEMUA DIBACA
        val barAksi = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.END
            setPadding(dp(12), dp(5), dp(12), dp(5))
        }

        btnSemuaDibaca = TextView(this).apply {
            text = "Tandai Semua Dibaca"
            textSize = 12f
            setTypeface(null, Typeface.BOLD)
            setTextColor(biruTua)
            setPadding(dp(8), dp(8), dp(8), dp(8))

            setOnClickListener {
                tandaiSemuaDibaca()
            }
        }

        barAksi.addView(btnSemuaDibaca)
        root.addView(barAksi)

        // PROGRESS
        progressBar = ProgressBar(this).apply {
            visibility = View.GONE
        }

        root.addView(
            progressBar,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                gravity = Gravity.CENTER
            }
        )

        // STATUS
        tvStatus = TextView(this).apply {
            textSize = 12f
            setTextColor(abuAbu)
            gravity = Gravity.CENTER
            setPadding(dp(16), dp(8), dp(16), dp(8))
        }

        root.addView(tvStatus)

        // DAFTAR NOTIFIKASI
        val scrollView = ScrollView(this).apply {
            isFillViewport = true
            isVerticalScrollBarEnabled = false
        }

        container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(8), dp(14), dp(12))
        }

        scrollView.addView(container)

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

    // =====================================
    // AMBIL NOTIFIKASI DARI API
    // =====================================

    private fun ambilNotifikasi() {

        if (sedangMemuat) return

        sedangMemuat = true
        progressBar.visibility = View.VISIBLE
        tvStatus.text = "Memuat notifikasi..."

        lifecycleScope.launch {
            try {

                val response =
                    ApiClient.apiService.getNotifikasiUmkm(
                        authorization = "Bearer $accessToken"
                    )

                if (response.isSuccessful) {

                    val hasil = response.body()

                    if (hasil?.success == true) {

                        daftarNotifikasi.clear()
                        daftarNotifikasi.addAll(
                            hasil.data.orEmpty()
                        )

                        if (daftarNotifikasi.isEmpty()) {
                            tvStatus.text =
                                "Belum ada notifikasi stok."
                            container.removeAllViews()
                        } else {
                            tvStatus.text = ""
                            tampilkanDaftarNotifikasi()
                        }

                    } else {
                        tvStatus.text =
                            hasil?.message
                                ?: "Data notifikasi tidak tersedia."
                    }

                } else {

                    tvStatus.text = when (response.code()) {
                        401 -> "Sesi login berakhir. Silakan login kembali."
                        403 -> "Akun tidak memiliki akses notifikasi."
                        else -> "Gagal mengambil notifikasi: ${response.code()}"
                    }
                }

            } catch (e: Exception) {

                tvStatus.text =
                    "Koneksi gagal: ${e.message}"

            } finally {
                sedangMemuat = false
                progressBar.visibility = View.GONE
            }
        }
    }

    // =====================================
    // TAMPILKAN DAFTAR NOTIFIKASI
    // =====================================

    private fun tampilkanDaftarNotifikasi() {

        container.removeAllViews()

        daftarNotifikasi.forEach { notifikasi ->
            container.addView(
                buatKartuNotifikasi(notifikasi)
            )
        }
    }

    // =====================================
    // KARTU NOTIFIKASI
    // =====================================

    private fun buatKartuNotifikasi(
        notifikasi: NotifikasiKedaluwarsaDto
    ): View {

        val jenis = notifikasi.jenis_notifikasi
            .orEmpty()
            .lowercase()

        val pesan = notifikasi.pesan.orEmpty()

        val sudahDibaca = notifikasi.status_baca

        val mendekatiKedaluwarsa =
            jenis.contains("mendekati") ||
                    jenis.contains("peringatan")

        val warnaIkon = if (mendekatiKedaluwarsa) {
            Color.rgb(220, 145, 35)
        } else {
            merah
        }

        val ikon = if (mendekatiKedaluwarsa) {
            "!"
        } else {
            "×"
        }

        val kartu = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.TOP
            setPadding(dp(12), dp(12), dp(12), dp(12))

            background = buatBackground(
                if (sudahDibaca) {
                    Color.WHITE
                } else {
                    biruMuda
                }
            )

            elevation = dp(1).toFloat()
        }

        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            bottomMargin = dp(10)
        }

        // IKON
        val icon = TextView(this).apply {
            text = ikon
            textSize = 23f
            gravity = Gravity.CENTER
            setTypeface(null, Typeface.BOLD)
            setTextColor(warnaIkon)
        }

        kartu.addView(
            icon,
            LinearLayout.LayoutParams(dp(35), dp(38))
        )

        // INFORMASI
        val isi = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(8), 0, 0, 0)
        }

        // JUDUL
        val judul = TextView(this).apply {
            text = when {
                mendekatiKedaluwarsa ->
                    "Peringatan Stok Mendekati Kedaluwarsa"

                else ->
                    "Stok Batch Kedaluwarsa"
            }

            textSize = 13f
            setTextColor(Color.rgb(40, 45, 55))
            setTypeface(null, Typeface.BOLD)
        }

        isi.addView(judul)

        // PESAN
        val isiPesan = TextView(this).apply {
            text = pesan
            textSize = 11f
            setTextColor(Color.rgb(95, 100, 110))
            setPadding(0, dp(5), 0, dp(5))
        }

        isi.addView(isiPesan)

        // INFORMASI BATCH
        val batch = notifikasi.batch

        if (batch != null) {

            if (!batch.kode_batch.isNullOrBlank()) {
                isi.addView(
                    teksInformasi("Kode Batch: ${batch.kode_batch}")
                )
            }

            if (batch.stok_batch != null) {
                isi.addView(
                    teksInformasi("Stok: ${batch.stok_batch}")
                )
            }

            if (!batch.tanggal_kedaluwarsa.isNullOrBlank()) {
                isi.addView(
                    teksInformasi(
                        "Tanggal Kedaluwarsa: ${batch.tanggal_kedaluwarsa}"
                    )
                )
            }

            val namaProduk = batch.produk?.nama_produk

            if (!namaProduk.isNullOrBlank()) {
                isi.addView(
                    teksInformasi("Produk: $namaProduk")
                )
            }
        }

        // WAKTU
        val waktu = notifikasi.created_at
            ?.let { formatTanggal(it) }
            ?: "-"

        isi.addView(
            TextView(this).apply {
                text = waktu
                textSize = 10f
                setTextColor(abuAbu)
                setPadding(0, dp(5), 0, 0)
            }
        )

        // STATUS BELUM DIBACA
        if (!sudahDibaca) {

            val tombol = TextView(this).apply {
                text = "Tandai sudah dibaca"
                textSize = 11f
                setTypeface(null, Typeface.BOLD)
                setTextColor(biruTua)
                setPadding(0, dp(8), 0, 0)

                setOnClickListener {
                    tandaiDibaca(notifikasi)
                }
            }

            isi.addView(tombol)
        } else {

            isi.addView(
                TextView(this).apply {
                    text = "Sudah dibaca"
                    textSize = 10f
                    setTextColor(hijau)
                    setPadding(0, dp(7), 0, 0)
                }
            )
        }

        kartu.addView(
            isi,
            LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            )
        )

        kartu.layoutParams = params

        return kartu
    }

    // =====================================
    // TANDAI SATU NOTIFIKASI DIBACA
    // =====================================

    private fun tandaiDibaca(
        notifikasi: NotifikasiKedaluwarsaDto
    ) {

        if (notifikasi.status_baca) return

        lifecycleScope.launch {
            try {

                val response =
                    ApiClient.apiService.tandaiNotifikasiUmkmDibaca(
                        authorization = "Bearer $accessToken",
                        id = notifikasi.id_notifikasi
                    )

                if (response.isSuccessful) {

                    val indeks = daftarNotifikasi.indexOfFirst {
                        it.id_notifikasi == notifikasi.id_notifikasi
                    }

                    if (indeks >= 0) {
                        daftarNotifikasi[indeks] =
                            daftarNotifikasi[indeks].copy(
                                status_baca = true
                            )
                    }

                    tampilkanDaftarNotifikasi()

                    tampilkanPesan(
                        "Notifikasi berhasil ditandai sudah dibaca."
                    )

                } else {
                    tampilkanPesan(
                        "Gagal menandai notifikasi: ${response.code()}"
                    )
                }

            } catch (e: Exception) {
                tampilkanPesan(
                    "Koneksi gagal: ${e.message}"
                )
            }
        }
    }

    // =====================================
    // TANDAI SEMUA DIBACA
    // =====================================

    private fun tandaiSemuaDibaca() {

        val belumDibaca = daftarNotifikasi.filter {
            !it.status_baca
        }

        if (belumDibaca.isEmpty()) {
            tampilkanPesan("Semua notifikasi sudah dibaca.")
            return
        }

        btnSemuaDibaca.isEnabled = false

        lifecycleScope.launch {
            try {

                // API massal belum tersedia pada ApiService UMKM.
                // Tandai satu per satu menggunakan endpoint yang tersedia.

                var berhasil = 0

                for (notifikasi in belumDibaca) {

                    val response =
                        ApiClient.apiService.tandaiNotifikasiUmkmDibaca(
                            authorization = "Bearer $accessToken",
                            id = notifikasi.id_notifikasi
                        )

                    if (response.isSuccessful) {
                        val indeks = daftarNotifikasi.indexOfFirst {
                            it.id_notifikasi == notifikasi.id_notifikasi
                        }

                        if (indeks >= 0) {
                            daftarNotifikasi[indeks] =
                                daftarNotifikasi[indeks].copy(
                                    status_baca = true
                                )
                            berhasil++
                        }
                    }
                }

                tampilkanDaftarNotifikasi()

                tampilkanPesan(
                    "$berhasil dari ${belumDibaca.size} notifikasi berhasil dibaca."
                )

            } catch (e: Exception) {
                tampilkanPesan(
                    "Gagal memperbarui notifikasi: ${e.message}"
                )
            } finally {
                btnSemuaDibaca.isEnabled = true
            }
        }
    }

    // =====================================
    // TEKS INFORMASI
    // =====================================

    private fun teksInformasi(teks: String): TextView {
        return TextView(this).apply {
            text = teks
            textSize = 10f
            setTextColor(abuAbu)
            setPadding(0, dp(2), 0, dp(2))
        }
    }

    // =====================================
    // BACKGROUND KARTU
    // =====================================

    private fun buatBackground(warna: Int): GradientDrawable {
        return GradientDrawable().apply {
            setColor(warna)
            cornerRadius = dp(15).toFloat()
            setStroke(
                dp(1),
                Color.rgb(225, 229, 235)
            )
        }
    }

    // =====================================
    // FORMAT TANGGAL
    // =====================================

    private fun formatTanggal(tanggal: String): String {
        return try {

            val tanggalBersih = tanggal
                .substringBefore(".")
                .removeSuffix("Z")

            val input = SimpleDateFormat(
                "yyyy-MM-dd'T'HH:mm:ss",
                Locale.getDefault()
            )

            val output = SimpleDateFormat(
                "dd MMM yyyy, HH:mm",
                Locale("id", "ID")
            )

            val parsed = input.parse(tanggalBersih)

            parsed?.let {
                output.format(it)
            } ?: tanggal

        } catch (e: Exception) {
            tanggal
        }
    }

    // =====================================
    // DP KE PIXEL
    // =====================================

    private fun dp(nilai: Int): Int {
        return (
                nilai * resources.displayMetrics.density
                ).toInt()
    }

    // =====================================
    // TOAST
    // =====================================

    private fun tampilkanPesan(pesan: String) {
        Toast.makeText(
            this,
            pesan,
            Toast.LENGTH_SHORT
        ).show()
    }
}
