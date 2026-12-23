package com.example.fishpreuner

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.fishpreuner.core.network.ApiClient
import com.example.fishpreuner.data.remote.dto.NotifikasiPesanan
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

class NotifikasiPesananActivity : AppCompatActivity() {

    private lateinit var container: LinearLayout
    private lateinit var progressBar: ProgressBar
    private lateinit var tvStatus: TextView
    private lateinit var btnMuatLagi: Button
    private lateinit var btnSemuaDibaca: Button

    private var accessToken = ""
    private var halamanSaatIni = 1
    private var halamanTerakhir = 1
    private var sedangMemuat = false

    private val daftarNotifikasi =
        mutableListOf<NotifikasiPesanan>()

    private val biruTua = Color.rgb(13, 39, 72)
    private val biruMuda = Color.rgb(235, 243, 253)
    private val abuAbu = Color.rgb(100, 110, 120)
    private val putih = Color.WHITE
    private val hijau = Color.rgb(35, 135, 95)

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
            Toast.makeText(
                this,
                "Sesi login tidak ditemukan. Silakan login kembali.",
                Toast.LENGTH_LONG
            ).show()

            finish()
            return
        }

        buatTampilan()
        ambilNotifikasi(reset = true)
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
            setPadding(
                dp(14),
                dp(8),
                dp(14),
                dp(8)
            )
            setBackgroundColor(biruTua)
        }

        val btnKembali = ImageView(this).apply {
            setImageResource(R.drawable.ic_arrow_back_24)
            setColorFilter(Color.WHITE)
            setPadding(dp(5), dp(5), dp(5), dp(5))
            scaleType = ImageView.ScaleType.FIT_CENTER

            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.rgb(35, 65, 100))
            }

            contentDescription = "Kembali"

            setOnClickListener {
                finish()
            }
        }

        header.addView(
            btnKembali,
            LinearLayout.LayoutParams(
                dp(32),
                dp(32)
            )
        )

        val judul = TextView(this).apply {
            text = "Notifikasi"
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
        btnSemuaDibaca = Button(this).apply {
            text = "Tandai Semua Dibaca"
            textSize = 11f
            isAllCaps = false
            setTextColor(biruTua)
            setBackgroundColor(Color.TRANSPARENT)

            setOnClickListener {
                tandaiSemuaDibaca()
            }
        }

        val barAksi = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.END
            setPadding(
                dp(10),
                0,
                dp(10),
                0
            )

            addView(btnSemuaDibaca)
        }

        root.addView(barAksi)

        // PROGRESS BAR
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
                topMargin = dp(8)
            }
        )

        // STATUS
        tvStatus = TextView(this).apply {
            textSize = 12f
            setTextColor(abuAbu)
            gravity = Gravity.CENTER
            setPadding(
                dp(16),
                dp(8),
                dp(16),
                dp(8)
            )
        }

        root.addView(tvStatus)

        // DAFTAR NOTIFIKASI
        val scrollView = ScrollView(this).apply {
            isFillViewport = true
            isVerticalScrollBarEnabled = false
        }

        container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(
                dp(14),
                dp(8),
                dp(14),
                dp(12)
            )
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

        // TOMBOL MUAT LAGI
        btnMuatLagi = Button(this).apply {
            text = "Muat Notifikasi Berikutnya"
            textSize = 12f
            isAllCaps = false
            setTextColor(biruTua)
            visibility = View.GONE

            setOnClickListener {
                if (
                    halamanSaatIni < halamanTerakhir &&
                    !sedangMemuat
                ) {
                    halamanSaatIni++
                    ambilNotifikasi(reset = false)
                }
            }
        }

        root.addView(btnMuatLagi)

        // NAVIGASI BAWAH
        buatNavigasiBawah(root)

        setContentView(root)
    }

    // =====================================
    // NAVIGASI BAWAH
    // IKON ASLI FISHPREUNER
    // =====================================

    private fun buatNavigasiBawah(root: LinearLayout) {

        val bottomNav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.WHITE)
            elevation = dp(8).toFloat()
            setPadding(
                0,
                dp(5),
                0,
                dp(4)
            )
        }

        val daftarMenu = listOf(
            Triple(
                "Beranda",
                R.drawable.ic_beranda_24,
                0
            ),
            Triple(
                "Jelajahi",
                R.drawable.ic_jelajahi_24,
                1
            ),
            Triple(
                "Keranjang",
                R.drawable.ic_keranjang_24,
                2
            ),
            Triple(
                "Pesanan",
                R.drawable.ic_pesanan_24,
                3
            ),
            Triple(
                "Profil",
                R.drawable.ic_profil,
                4
            )
        )

        daftarMenu.forEach { menu ->

            val item = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(
                    0,
                    dp(3),
                    0,
                    dp(2)
                )
            }

            val ikon = ImageView(this).apply {
                layoutParams = LinearLayout.LayoutParams(
                    dp(23),
                    dp(23)
                )

                setImageResource(menu.second)

                scaleType =
                    ImageView.ScaleType.FIT_CENTER

                setColorFilter(
                    if (menu.third == 4) {
                        biruTua
                    } else {
                        Color.rgb(100, 116, 139)
                    }
                )

                contentDescription = menu.first
            }

            val label = TextView(this).apply {
                text = menu.first
                textSize = 9f
                gravity = Gravity.CENTER

                setTextColor(
                    if (menu.third == 4) {
                        biruTua
                    } else {
                        Color.rgb(100, 116, 139)
                    }
                )

                if (menu.third == 4) {
                    setTypeface(null, Typeface.BOLD)
                }
            }

            item.addView(ikon)

            item.addView(
                label,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    topMargin = dp(2)
                }
            )

            item.setOnClickListener {
                when (menu.third) {

                    0 -> {
                        val intent = Intent(
                            this,
                            DashboardKonsumenActivity::class.java
                        )

                        intent.flags =
                            Intent.FLAG_ACTIVITY_CLEAR_TOP or
                                    Intent.FLAG_ACTIVITY_SINGLE_TOP

                        startActivity(intent)
                        finish()
                    }

                    1 -> Toast.makeText(
                        this,
                        "Menu Jelajahi belum dihubungkan.",
                        Toast.LENGTH_SHORT
                    ).show()

                    2 -> Toast.makeText(
                        this,
                        "Menu Keranjang belum dihubungkan.",
                        Toast.LENGTH_SHORT
                    ).show()

                    3 -> Toast.makeText(
                        this,
                        "Menu Pesanan belum dihubungkan.",
                        Toast.LENGTH_SHORT
                    ).show()

                    4 -> {
                        startActivity(
                            Intent(
                                this,
                                ProfilKonsumenActivity::class.java
                            )
                        )
                        finish()
                    }
                }
            }

            bottomNav.addView(
                item,
                LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    1f
                )
            )
        }

        root.addView(
            bottomNav,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(58)
            )
        )
    }

    // =====================================
    // MENGAMBIL NOTIFIKASI DARI API
    // =====================================

    private fun ambilNotifikasi(reset: Boolean) {

        if (sedangMemuat) return

        if (reset) {
            halamanSaatIni = 1
            daftarNotifikasi.clear()
            container.removeAllViews()
        }

        sedangMemuat = true
        progressBar.visibility = View.VISIBLE
        tvStatus.text = "Memuat notifikasi..."
        btnMuatLagi.isEnabled = false

        lifecycleScope.launch {
            try {

                val response =
                    ApiClient.apiService.getNotifikasiPesanan(
                        authorization = "Bearer $accessToken",
                        page = halamanSaatIni
                    )

                if (response.isSuccessful) {

                    val hasil = response.body()

                    if (hasil?.success == true) {

                        val pagination = hasil.data

                        halamanTerakhir =
                            pagination.last_page

                        daftarNotifikasi.addAll(
                            pagination.data
                        )

                        if (daftarNotifikasi.isEmpty()) {
                            tvStatus.text =
                                "Belum ada notifikasi pesanan."
                        } else {
                            tvStatus.text = ""
                            tampilkanDaftarNotifikasi()
                        }

                        btnMuatLagi.visibility =
                            if (
                                halamanSaatIni < halamanTerakhir
                            ) {
                                View.VISIBLE
                            } else {
                                View.GONE
                            }

                    } else {
                        tvStatus.text =
                            hasil?.message
                                ?: "Data notifikasi tidak tersedia."
                    }

                } else {

                    tvStatus.text = when (response.code()) {
                        401 ->
                            "Sesi login berakhir. Silakan login kembali."

                        403 ->
                            "Akun tidak memiliki akses notifikasi."

                        else ->
                            "Gagal mengambil notifikasi: ${response.code()}"
                    }

                    if (response.code() == 401) {
                        finish()
                    }
                }

            } catch (e: Exception) {

                tvStatus.text =
                    "Koneksi notifikasi gagal: ${e.message}"

            } finally {

                sedangMemuat = false
                progressBar.visibility = View.GONE
                btnMuatLagi.isEnabled = true
            }
        }
    }

    // =====================================
    // MENAMPILKAN DAFTAR NOTIFIKASI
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
        notifikasi: NotifikasiPesanan
    ): View {

        val sudahDibaca = notifikasi.statusBaca

        val jenis =
            notifikasi.jenisNotifikasi.orEmpty().lowercase()

        val pesan =
            notifikasi.pesan.lowercase()

        val ikon = when {
            "tolak" in jenis ||
                    "ditolak" in pesan -> "⊗"

            "siap" in jenis ||
                    "siapkan" in pesan -> "▣"

            "tunai" in jenis ||
                    "cash" in jenis -> "▣"

            "qris" in jenis ||
                    "qris" in pesan -> "✓"

            "terima" in jenis ||
                    "diterima" in pesan -> "✓"

            else -> "●"
        }

        val warnaIkon = when {
            "tolak" in jenis ||
                    "ditolak" in pesan ->
                Color.rgb(190, 55, 55)

            "siap" in jenis ||
                    "siapkan" in pesan ->
                Color.rgb(35, 55, 75)

            "tunai" in jenis ||
                    "cash" in jenis ->
                Color.rgb(35, 135, 105)

            else ->
                Color.rgb(35, 135, 95)
        }

        val kartu = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.TOP

            setPadding(
                dp(12),
                dp(12),
                dp(12),
                dp(12)
            )

            background = buatBackground(
                if (sudahDibaca) putih else biruMuda
            )

            elevation = dp(1).toFloat()
        }

        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            bottomMargin = dp(10)
        }

        // IKON NOTIFIKASI
        val icon = TextView(this).apply {
            text = ikon
            textSize = 23f
            gravity = Gravity.CENTER
            setTypeface(null, Typeface.BOLD)
            setTextColor(warnaIkon)
        }

        kartu.addView(
            icon,
            LinearLayout.LayoutParams(
                dp(35),
                dp(38)
            )
        )

        // BAGIAN INFORMASI
        val isi = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(
                dp(8),
                0,
                0,
                0
            )
        }

        // BARIS JUDUL
        val barisJudul = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val judul = TextView(this).apply {
            text = notifikasi.jenisNotifikasi
                ?.replace("_", " ")
                ?.replaceFirstChar {
                    it.titlecase(Locale.getDefault())
                } ?: "Notifikasi Pesanan"

            textSize = 13f
            setTextColor(Color.rgb(40, 45, 55))
            setTypeface(null, Typeface.BOLD)
        }

        barisJudul.addView(
            judul,
            LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            )
        )

        // TITIK HIJAU UNTUK NOTIFIKASI BARU
        if (!sudahDibaca) {

            val titik = TextView(this).apply {
                text = "●"
                textSize = 12f
                setTextColor(hijau)
            }

            barisJudul.addView(titik)
        }

        isi.addView(barisJudul)

        // PESAN
        val isiPesan = TextView(this).apply {
            text = notifikasi.pesan
            textSize = 11f
            setTextColor(Color.rgb(95, 100, 110))

            setPadding(
                0,
                dp(4),
                0,
                dp(4)
            )
        }

        isi.addView(isiPesan)

        // NOMOR PESANAN
        val nomorPesanan =
            notifikasi.pesanan?.nomorPesanan

        if (!nomorPesanan.isNullOrBlank()) {
            isi.addView(
                teksInformasi("Pesanan $nomorPesanan")
            )
        }

        // STATUS PESANAN
        val statusPesanan =
            notifikasi.pesanan?.statusPesanan

        if (!statusPesanan.isNullOrBlank()) {
            isi.addView(
                teksInformasi("Status: $statusPesanan")
            )
        }

        // WAKTU NOTIFIKASI
        val waktu = notifikasi.createdAt
            ?.let { formatTanggal(it) }
            ?: "-"

        isi.addView(
            TextView(this).apply {
                text = waktu
                textSize = 10f
                setTextColor(Color.rgb(105, 110, 120))

                setPadding(
                    0,
                    dp(3),
                    0,
                    0
                )
            }
        )

        // TOMBOL TANDAI DIBACA
        if (!sudahDibaca) {

            val tombol = TextView(this).apply {
                text = "Tandai sudah dibaca"
                textSize = 11f
                setTypeface(null, Typeface.BOLD)
                setTextColor(biruTua)

                setPadding(
                    0,
                    dp(8),
                    0,
                    0
                )

                setOnClickListener {
                    tandaiSatuDibaca(notifikasi)
                }
            }

            isi.addView(tombol)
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

        kartu.setOnClickListener {
            if (!notifikasi.statusBaca) {
                tandaiSatuDibaca(notifikasi)
            }
        }

        return kartu
    }

    // =====================================
    // INFORMASI TAMBAHAN KARTU
    // =====================================

    private fun teksInformasi(
        teks: String
    ): TextView {

        return TextView(this).apply {
            text = teks
            textSize = 10f
            setTextColor(abuAbu)

            setPadding(
                0,
                dp(2),
                0,
                dp(2)
            )
        }
    }

    // =====================================
    // BACKGROUND KARTU
    // =====================================

    private fun buatBackground(
        warna: Int
    ): GradientDrawable {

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
    // TANDAI SATU NOTIFIKASI DIBACA
    // =====================================

    private fun tandaiSatuDibaca(
        notifikasi: NotifikasiPesanan
    ) {

        if (notifikasi.statusBaca) return

        lifecycleScope.launch {
            try {

                val response =
                    ApiClient.apiService.tandaiNotifikasiDibaca(
                        authorization = "Bearer $accessToken",
                        id = notifikasi.idNotifikasiPesanan
                    )

                if (response.isSuccessful) {

                    val indeks = daftarNotifikasi.indexOfFirst {
                        it.idNotifikasiPesanan ==
                                notifikasi.idNotifikasiPesanan
                    }

                    if (indeks >= 0) {
                        daftarNotifikasi[indeks] =
                            daftarNotifikasi[indeks].copy(
                                statusBaca = true
                            )
                    }

                    tampilkanDaftarNotifikasi()

                    Toast.makeText(
                        this@NotifikasiPesananActivity,
                        "Notifikasi sudah dibaca.",
                        Toast.LENGTH_SHORT
                    ).show()

                } else {

                    Toast.makeText(
                        this@NotifikasiPesananActivity,
                        "Gagal menandai notifikasi: ${response.code()}",
                        Toast.LENGTH_SHORT
                    ).show()
                }

            } catch (e: Exception) {

                Toast.makeText(
                    this@NotifikasiPesananActivity,
                    "Koneksi gagal: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    // =====================================
    // TANDAI SEMUA NOTIFIKASI DIBACA
    // =====================================

    private fun tandaiSemuaDibaca() {

        if (daftarNotifikasi.none { !it.statusBaca }) {

            Toast.makeText(
                this,
                "Semua notifikasi sudah dibaca.",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        btnSemuaDibaca.isEnabled = false

        lifecycleScope.launch {
            try {

                val response =
                    ApiClient.apiService.tandaiSemuaNotifikasiDibaca(
                        authorization = "Bearer $accessToken"
                    )

                if (response.isSuccessful) {

                    for (i in daftarNotifikasi.indices) {
                        daftarNotifikasi[i] =
                            daftarNotifikasi[i].copy(
                                statusBaca = true
                            )
                    }

                    tampilkanDaftarNotifikasi()

                    Toast.makeText(
                        this@NotifikasiPesananActivity,
                        "Semua notifikasi berhasil dibaca.",
                        Toast.LENGTH_SHORT
                    ).show()

                } else {

                    Toast.makeText(
                        this@NotifikasiPesananActivity,
                        "Gagal memperbarui notifikasi: ${response.code()}",
                        Toast.LENGTH_SHORT
                    ).show()
                }

            } catch (e: Exception) {

                Toast.makeText(
                    this@NotifikasiPesananActivity,
                    "Koneksi gagal: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()

            } finally {
                btnSemuaDibaca.isEnabled = true
            }
        }
    }

    // =====================================
    // FORMAT TANGGAL
    // =====================================

    private fun formatTanggal(
        tanggal: String
    ): String {

        return try {

            val input = SimpleDateFormat(
                "yyyy-MM-dd'T'HH:mm:ss",
                Locale.getDefault()
            )

            val output = SimpleDateFormat(
                "dd MMM yyyy, HH:mm",
                Locale("id", "ID")
            )

            val tanggalBersih = tanggal
                .substringBefore(".")
                .removeSuffix("Z")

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
}
