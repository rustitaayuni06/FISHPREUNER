package com.example.fishpreuner

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.fishpreuner.core.network.ApiClient
import com.google.gson.JsonObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.NumberFormat
import java.util.Locale

class PesananKonsumenActivity : AppCompatActivity() {

    private val navy = Color.rgb(23, 74, 124)
    private val abu = Color.rgb(120, 130, 140)
    private val warnaBackground = Color.rgb(249, 249, 251)

    private lateinit var containerPesanan: LinearLayout
    private lateinit var containerTab: LinearLayout
    private lateinit var progressBar: ProgressBar

    private var daftarPesanan = mutableListOf<JsonObject>()
    private var statusAktif = "Semua"

    private val daftarStatus = listOf(
        "Semua",
        "Menunggu",
        "Diproses",
        "Siap Diterima",
        "Selesai",
        "Dibatalkan"
    )

    private val apiService = ApiClient.apiService

    private val token: String?
        get() = getSharedPreferences(
            "fishpreuner_session",
            MODE_PRIVATE
        ).getString("access_token", null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = Color.WHITE
        window.navigationBarColor = Color.WHITE

        WindowCompat.getInsetsController(
            window,
            window.decorView
        ).isAppearanceLightStatusBars = true

        buatTampilan()
        ambilDaftarPesanan()
    }

    override fun onResume() {
        super.onResume()

        if (::containerPesanan.isInitialized) {
            ambilDaftarPesanan()
        }
    }

    private fun buatTampilan() {

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(warnaBackground)
            layoutParams = LinearLayout.LayoutParams(-1, -1)
        }

        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->

            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            view.setPadding(
                0,
                systemBars.top,
                0,
                systemBars.bottom
            )

            insets
        }

        // HEADER
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(Color.WHITE)
            setPadding(dp(18), 0, dp(18), 0)

            layoutParams = LinearLayout.LayoutParams(
                -1,
                dp(58)
            )
        }

        val tvHeader = TextView(this).apply {
            text = "Pesanan"
            textSize = 21f
            setTextColor(Color.rgb(30, 30, 30))
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER_VERTICAL
        }

        header.addView(
            tvHeader,
            LinearLayout.LayoutParams(-1, -1)
        )

        root.addView(header)
        root.addView(garis())

        // TAB STATUS
        val scrollTab = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            setBackgroundColor(Color.WHITE)

            layoutParams = LinearLayout.LayoutParams(
                -1,
                dp(58)
            )
        }

        containerTab = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(12), 0, dp(12), 0)
        }

        scrollTab.addView(containerTab)
        root.addView(scrollTab)

        buatTabStatus()
        root.addView(garis())

        // LOADING
        progressBar = ProgressBar(this).apply {
            visibility = View.GONE
            layoutParams = LinearLayout.LayoutParams(
                -2,
                -2
            ).apply {
                gravity = Gravity.CENTER
                topMargin = dp(20)
                bottomMargin = dp(10)
            }
        }

        root.addView(progressBar)

        // KONTEN
        val scrollKonten = ScrollView(this).apply {
            isFillViewport = true

            layoutParams = LinearLayout.LayoutParams(
                -1,
                0,
                1f
            )
        }

        containerPesanan = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(
                dp(18),
                dp(16),
                dp(18),
                dp(24)
            )
        }

        scrollKonten.addView(containerPesanan)
        root.addView(scrollKonten)

        // NAVIGASI BAWAH
        root.addView(buatNavigasiBawah())

        setContentView(root)
        ViewCompat.requestApplyInsets(root)
    }

    private fun garis(): View {
        return View(this).apply {
            setBackgroundColor(Color.rgb(235, 235, 235))
            layoutParams = LinearLayout.LayoutParams(
                -1,
                dp(1)
            )
        }
    }

    // TAB STATUS
    private fun buatTabStatus() {

        containerTab.removeAllViews()

        daftarStatus.forEach { status ->

            val aktif = status == statusAktif

            val tab = TextView(this).apply {
                text = status
                textSize = 13f
                gravity = Gravity.CENTER

                setTypeface(
                    null,
                    if (aktif) Typeface.BOLD else Typeface.NORMAL
                )

                setTextColor(if (aktif) navy else abu)

                setPadding(
                    dp(14),
                    dp(9),
                    dp(14),
                    dp(9)
                )

                setBackground(
                    if (aktif) {
                        GradientDrawable().apply {
                            setColor(Color.rgb(232, 241, 250))
                            cornerRadius = dp(20).toFloat()
                        }
                    } else {
                        null
                    }
                )

                setOnClickListener {
                    statusAktif = status
                    buatTabStatus()
                    tampilkanDaftarPesanan()
                }
            }

            val params = LinearLayout.LayoutParams(
                -2,
                dp(38)
            )

            params.setMargins(
                dp(4),
                0,
                dp(4),
                0
            )

            containerTab.addView(tab, params)
        }
    }

    // MENGAMBIL PESANAN DARI LARAVEL
    private fun ambilDaftarPesanan() {

        val accessToken = token

        if (accessToken.isNullOrBlank()) {
            tampilkanPesanKosong(
                "Sesi login tidak ditemukan. Silakan login kembali."
            )
            return
        }

        progressBar.visibility = View.VISIBLE

        lifecycleScope.launch {

            try {

                val response = withContext(Dispatchers.IO) {
                    apiService.getPesananKonsumen(
                        "Bearer $accessToken"
                    )
                }

                progressBar.visibility = View.GONE

                if (response.isSuccessful) {

                    val body = response.body()

                    if (body == null) {
                        tampilkanPesanKosong(
                            "Respons server tidak tersedia."
                        )
                        return@launch
                    }

                    daftarPesanan.clear()

                    val data = body.get("data")

                    if (data != null && data.isJsonObject) {

                        val pagination = data.asJsonObject
                        val arrayPesanan = pagination.get("data")

                        if (
                            arrayPesanan != null &&
                            arrayPesanan.isJsonArray
                        ) {
                            arrayPesanan.asJsonArray.forEach { item ->

                                if (item.isJsonObject) {
                                    daftarPesanan.add(
                                        item.asJsonObject
                                    )
                                }
                            }
                        }
                    }

                    tampilkanDaftarPesanan()

                } else {

                    val pesanError = try {
                        response.errorBody()?.string()
                    } catch (e: Exception) {
                        null
                    }

                    tampilkanPesanKosong(
                        "Gagal mengambil pesanan. Periksa koneksi dan login kamu."
                    )
                }

            } catch (e: Exception) {

                progressBar.visibility = View.GONE

                tampilkanPesanKosong(
                    "Tidak dapat terhubung ke server. Periksa koneksi internet."
                )
            }
        }
    }

    // FILTER STATUS
    private fun filterPesanan(): List<JsonObject> {

        return when (statusAktif) {

            "Menunggu" -> daftarPesanan.filter {
                nilai(it, "status_pesanan") == "menunggu_konfirmasi"
            }

            "Diproses" -> daftarPesanan.filter {
                nilai(it, "status_pesanan") == "diproses"
            }

            "Siap Diterima" -> daftarPesanan.filter {
                nilai(it, "status_pesanan") == "siap_diterima"
            }

            "Selesai" -> daftarPesanan.filter {
                nilai(it, "status_pesanan") == "selesai"
            }

            "Dibatalkan" -> daftarPesanan.filter {
                nilai(it, "status_pesanan") == "dibatalkan"
            }

            else -> daftarPesanan
        }
    }

    // MENAMPILKAN DAFTAR PESANAN
    private fun tampilkanDaftarPesanan() {

        containerPesanan.removeAllViews()

        val hasilFilter = filterPesanan()

        if (hasilFilter.isEmpty()) {
            tampilkanPesanKosong(
                "Belum ada pesanan pada kategori ini."
            )
            return
        }

        hasilFilter.forEach { pesanan ->
            containerPesanan.addView(
                buatKartuPesanan(pesanan)
            )
        }
    }

    // KARTU PESANAN
    private fun buatKartuPesanan(
        pesanan: JsonObject
    ): LinearLayout {

        val kartu = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(15), dp(14), dp(15), dp(14))

            background = GradientDrawable().apply {
                setColor(Color.WHITE)
                cornerRadius = dp(12).toFloat()
                setStroke(dp(1), Color.rgb(235, 235, 235))
            }

            elevation = dp(1).toFloat()

            layoutParams = LinearLayout.LayoutParams(
                -1,
                -2
            ).apply {
                bottomMargin = dp(14)
            }
        }

        val nomor = nilai(pesanan, "nomor_pesanan")
        val status = nilai(pesanan, "status_pesanan")

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val tvNomor = TextView(this).apply {
            text = nomor.ifBlank { "Pesanan" }
            textSize = 13f
            setTextColor(Color.rgb(40, 40, 40))
            setTypeface(null, Typeface.BOLD)

            layoutParams = LinearLayout.LayoutParams(
                0,
                -2,
                1f
            )
        }

        val tvStatus = TextView(this).apply {
            text = labelStatus(status)
            textSize = 11f
            setTypeface(null, Typeface.BOLD)
            setTextColor(warnaStatus(status))
            setPadding(dp(10), dp(6), dp(10), dp(6))

            background = GradientDrawable().apply {
                setColor(warnaStatus(status).let {
                    Color.argb(
                        25,
                        Color.red(it),
                        Color.green(it),
                        Color.blue(it)
                    )
                })
                cornerRadius = dp(15).toFloat()
            }
        }

        header.addView(tvNomor)
        header.addView(tvStatus)
        kartu.addView(header)

        kartu.addView(jarak(12))

        kartu.addView(TextView(this).apply {
            text = "Tanggal: ${nilai(pesanan, "tanggal_pesanan")}"
            textSize = 12f
            setTextColor(abu)
        })

        kartu.addView(jarak(8))

        // DETAIL PRODUK
        val detailArray = pesanan.getAsJsonArray("detail_pesanan")

        if (detailArray != null) {

            detailArray.forEach { item ->

                if (!item.isJsonObject) return@forEach

                val detail = item.asJsonObject
                val produk = detail.getAsJsonObject("produk")

                val namaProduk = produk?.let {
                    nilai(it, "nama_produk")
                } ?: "Produk"

                val jumlah = nilai(detail, "jumlah")
                val subtotal = angka(detail, "subtotal")

                kartu.addView(TextView(this).apply {
                    text = "$namaProduk  x$jumlah"
                    textSize = 13f
                    setTextColor(Color.rgb(55, 55, 55))
                })

                kartu.addView(TextView(this).apply {
                    text = formatRupiah(subtotal)
                    textSize = 12f
                    setTextColor(abu)
                })

                kartu.addView(jarak(7))
            }
        }

        kartu.addView(garis())
        kartu.addView(jarak(10))

        val total = angka(pesanan, "total_harga")

        val barisTotal = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        barisTotal.addView(TextView(this).apply {
            text = "Total Pesanan"
            textSize = 13f
            setTextColor(abu)

            layoutParams = LinearLayout.LayoutParams(
                0,
                -2,
                1f
            )
        })

        barisTotal.addView(TextView(this).apply {
            text = formatRupiah(total)
            textSize = 15f
            setTextColor(navy)
            setTypeface(null, Typeface.BOLD)
        })

        kartu.addView(barisTotal)
        kartu.addView(jarak(12))

        // TOMBOL AKSI
        val barisTombol = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.END
        }

        val idPesanan = angka(pesanan, "id_pesanan").toLong()

        val tombolDetail = tombol(
            "Detail",
            Color.WHITE,
            navy,
            navy
        ) {
            tampilkanDetailPesanan(idPesanan)
        }

        barisTombol.addView(tombolDetail)

        if (status == "menunggu_konfirmasi") {

            barisTombol.addView(jarakHorizontal(8))

            barisTombol.addView(
                tombol(
                    "Batalkan",
                    Color.rgb(255, 242, 242),
                    Color.rgb(190, 50, 50),
                    Color.rgb(190, 50, 50)
                ) {
                    konfirmasiPembatalan(idPesanan)
                }
            )
        }

        if (status == "siap_diterima") {

            barisTombol.addView(jarakHorizontal(8))

            barisTombol.addView(
                tombol(
                    "Pesanan Diterima",
                    navy,
                    Color.WHITE,
                    navy
                ) {
                    konfirmasiPenerimaan(idPesanan)
                }
            )
        }

        kartu.addView(barisTombol)

        return kartu
    }

    // DETAIL PESANAN
    private fun tampilkanDetailPesanan(id: Long) {

        val accessToken = token ?: return

        lifecycleScope.launch {

            try {

                val response = withContext(Dispatchers.IO) {
                    apiService.getDetailPesananKonsumen(
                        "Bearer $accessToken",
                        id
                    )
                }

                if (!response.isSuccessful) {
                    pesan("Gagal mengambil detail pesanan.")
                    return@launch
                }

                val body = response.body()
                val pesanan = body?.getAsJsonObject("data")

                if (pesanan == null) {
                    pesan("Data detail pesanan tidak ditemukan.")
                    return@launch
                }

                val detailArray = pesanan.getAsJsonArray(
                    "detail_pesanan"
                )

                val teks = StringBuilder()

                teks.append(
                    "Nomor Pesanan: ${nilai(pesanan, "nomor_pesanan")}\n\n"
                )

                teks.append(
                    "Status: ${labelStatus(nilai(pesanan, "status_pesanan"))}\n\n"
                )

                teks.append("Produk:\n")

                detailArray?.forEach { item ->

                    if (!item.isJsonObject) return@forEach

                    val detail = item.asJsonObject
                    val produk = detail.getAsJsonObject("produk")

                    teks.append(
                        "- ${
                            produk?.let {
                                nilai(it, "nama_produk")
                            } ?: "Produk"
                        }\n"
                    )

                    teks.append(
                        "  Jumlah: ${nilai(detail, "jumlah")}\n"
                    )

                    teks.append(
                        "  Subtotal: ${formatRupiah(angka(detail, "subtotal"))}\n\n"
                    )
                }

                teks.append(
                    "Total: ${formatRupiah(angka(pesanan, "total_harga"))}\n"
                )

                teks.append(
                    "Metode Penyerahan: ${nilai(pesanan, "metode_penyerahan")}\n"
                )

                teks.append(
                    "Alamat: ${nilai(pesanan, "alamat_pengiriman")}\n"
                )

                val pembayaran = pesanan.getAsJsonObject("pembayaran")

                if (pembayaran != null) {
                    teks.append(
                        "\nMetode Pembayaran: ${
                            nilai(pembayaran, "metode_pembayaran")
                        }\n"
                    )

                    teks.append(
                        "Status Pembayaran: ${
                            nilai(pembayaran, "status_pembayaran")
                        }\n"
                    )
                }

                AlertDialog.Builder(this@PesananKonsumenActivity)
                    .setTitle("Detail Pesanan")
                    .setMessage(teks.toString())
                    .setPositiveButton("Tutup", null)
                    .show()

            } catch (e: Exception) {
                pesan("Gagal memuat detail pesanan.")
            }
        }
    }

    // PEMBATALAN PESANAN
    private fun konfirmasiPembatalan(id: Long) {

        AlertDialog.Builder(this)
            .setTitle("Batalkan Pesanan?")
            .setMessage(
                "Apakah kamu yakin ingin membatalkan pesanan ini?"
            )
            .setNegativeButton("Tidak", null)
            .setPositiveButton("Ya, Batalkan") { _, _ ->
                batalkanPesanan(id)
            }
            .show()
    }

    private fun batalkanPesanan(id: Long) {

        val accessToken = token ?: return

        lifecycleScope.launch {

            try {

                val response = withContext(Dispatchers.IO) {
                    apiService.batalkanPesananKonsumen(
                        "Bearer $accessToken",
                        id
                    )
                }

                val body = response.body()

                if (response.isSuccessful && body?.success == true) {
                    pesan("Pesanan berhasil dibatalkan.")
                    ambilDaftarPesanan()
                } else {
                    pesan(
                        body?.message
                            ?: "Pesanan gagal dibatalkan."
                    )
                }

            } catch (e: Exception) {
                pesan("Tidak dapat membatalkan pesanan.")
            }
        }
    }

    // KONFIRMASI PENERIMAAN
    private fun konfirmasiPenerimaan(id: Long) {

        AlertDialog.Builder(this)
            .setTitle("Konfirmasi Penerimaan")
            .setMessage(
                "Pastikan pesanan sudah kamu terima. Lanjutkan konfirmasi?"
            )
            .setNegativeButton("Belum", null)
            .setPositiveButton("Ya, Sudah Diterima") { _, _ ->
                prosesKonfirmasiPenerimaan(id)
            }
            .show()
    }

    private fun prosesKonfirmasiPenerimaan(id: Long) {

        val accessToken = token ?: return

        lifecycleScope.launch {

            try {

                val response = withContext(Dispatchers.IO) {
                    apiService.konfirmasiPenerimaanPesanan(
                        "Bearer $accessToken",
                        id
                    )
                }

                val body = response.body()

                if (response.isSuccessful && body?.success == true) {
                    pesan("Penerimaan pesanan berhasil dikonfirmasi.")
                    ambilDaftarPesanan()
                } else {
                    pesan(
                        body?.message
                            ?: "Konfirmasi penerimaan gagal."
                    )
                }

            } catch (e: Exception) {
                pesan("Tidak dapat mengonfirmasi penerimaan.")
            }
        }
    }

    // TAMPILAN KOSONG
    private fun tampilkanPesanKosong(pesanKosong: String) {

        containerPesanan.removeAllViews()

        val wrapper = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(
                dp(20),
                dp(65),
                dp(20),
                dp(30)
            )
        }

        wrapper.addView(TextView(this).apply {
            text = "📦"
            textSize = 55f
            gravity = Gravity.CENTER
        })

        wrapper.addView(TextView(this).apply {
            text = pesanKosong
            textSize = 14f
            setTextColor(abu)
            gravity = Gravity.CENTER
            setPadding(0, dp(15), 0, 0)
        })

        containerPesanan.addView(
            wrapper,
            LinearLayout.LayoutParams(-1, -2)
        )
    }

    // NAVIGASI BAWAH
    private fun buatNavigasiBawah(): LinearLayout {

        val nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.WHITE)
            elevation = dp(8).toFloat()
            setPadding(0, dp(7), 0, dp(5))

            layoutParams = LinearLayout.LayoutParams(
                -1,
                dp(62)
            )
        }

        tambahItemNav(
            nav,
            R.drawable.ic_beranda_24,
            "Beranda",
            false
        ) {
            bukaHalaman(DashboardKonsumenActivity::class.java)
        }

        tambahItemNav(
            nav,
            R.drawable.ic_jelajahi_24,
            "Jelajahi",
            false
        ) {
            bukaHalaman(JelajahiKonsumenActivity::class.java)
        }

        tambahItemNav(
            nav,
            R.drawable.ic_keranjang_24,
            "Keranjang",
            false
        ) {
            bukaHalaman(KeranjangKonsumenActivity::class.java)
        }

        tambahItemNav(
            nav,
            R.drawable.ic_pesanan_24,
            "Pesanan",
            true
        ) {}

        tambahItemNav(
            nav,
            R.drawable.ic_profil,
            "Profil",
            false
        ) {
            bukaHalaman(ProfilKonsumenActivity::class.java)
        }

        return nav
    }

    private fun tambahItemNav(
        parent: LinearLayout,
        iconRes: Int,
        label: String,
        aktif: Boolean,
        aksi: () -> Unit
    ) {

        val warna = if (aktif) navy else abu

        val item = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER

            layoutParams = LinearLayout.LayoutParams(
                0,
                -1,
                1f
            )

            setOnClickListener {
                aksi()
            }
        }

        val imgIcon = ImageView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                dp(24),
                dp(24)
            )

            setImageResource(iconRes)
            imageTintList = ColorStateList.valueOf(warna)
            scaleType = ImageView.ScaleType.FIT_CENTER
        }

        val tvLabel = TextView(this).apply {
            text = label
            textSize = 10f
            gravity = Gravity.CENTER
            setTextColor(warna)

            setTypeface(
                null,
                if (aktif) Typeface.BOLD else Typeface.NORMAL
            )
        }

        item.addView(imgIcon)
        item.addView(tvLabel)
        parent.addView(item)
    }

    private fun tombol(
        teks: String,
        warnaLatar: Int,
        warnaTeks: Int,
        warnaGaris: Int,
        aksi: () -> Unit
    ): TextView {

        return TextView(this).apply {
            text = teks
            textSize = 11f
            gravity = Gravity.CENTER
            setTextColor(warnaTeks)
            setTypeface(null, Typeface.BOLD)
            setPadding(dp(12), dp(9), dp(12), dp(9))

            background = GradientDrawable().apply {
                setColor(warnaLatar)
                cornerRadius = dp(8).toFloat()
                setStroke(dp(1), warnaGaris)
            }

            setOnClickListener {
                aksi()
            }
        }
    }

    private fun jarak(tinggi: Int): View {
        return View(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                1,
                dp(tinggi)
            )
        }
    }

    private fun jarakHorizontal(lebar: Int): View {
        return View(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                dp(lebar),
                1
            )
        }
    }

    // HELPER JSON
    private fun nilai(
        json: JsonObject,
        key: String
    ): String {

        return try {
            if (
                json.has(key) &&
                !json.get(key).isJsonNull
            ) {
                json.get(key).asString
            } else {
                "-"
            }
        } catch (e: Exception) {
            "-"
        }
    }

    private fun angka(
        json: JsonObject,
        key: String
    ): Double {

        return try {
            if (
                json.has(key) &&
                !json.get(key).isJsonNull
            ) {
                json.get(key).asDouble
            } else {
                0.0
            }
        } catch (e: Exception) {
            0.0
        }
    }

    private fun formatRupiah(nilai: Double): String {

        return NumberFormat.getCurrencyInstance(
            Locale("id", "ID")
        ).format(nilai)
    }

    private fun labelStatus(status: String): String {

        return when (status) {
            "menunggu_konfirmasi" -> "Menunggu Konfirmasi"
            "diproses" -> "Diproses"
            "siap_diterima" -> "Siap Diterima"
            "selesai" -> "Selesai"
            "dibatalkan" -> "Dibatalkan"
            else -> status
        }
    }

    private fun warnaStatus(status: String): Int {

        return when (status) {
            "menunggu_konfirmasi" -> Color.rgb(210, 140, 30)
            "diproses" -> Color.rgb(35, 115, 190)
            "siap_diterima" -> Color.rgb(20, 145, 105)
            "selesai" -> Color.rgb(30, 145, 80)
            "dibatalkan" -> Color.rgb(190, 50, 50)
            else -> abu
        }
    }

    private fun pesan(teks: String) {
        Toast.makeText(
            this,
            teks,
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun bukaHalaman(kelas: Class<*>) {
        startActivity(Intent(this, kelas))
        finish()
    }

    private fun dp(value: Int): Int {
        return (
                value * resources.displayMetrics.density
                ).toInt()
    }
}