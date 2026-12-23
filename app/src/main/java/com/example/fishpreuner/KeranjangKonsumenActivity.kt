package com.example.fishpreuner

import android.app.AlertDialog
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.fishpreuner.core.network.ApiClient
import com.example.fishpreuner.data.remote.dto.KeranjangItemDto
import com.example.fishpreuner.data.remote.dto.KeranjangUpdateRequest
import java.text.NumberFormat
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class KeranjangKonsumenActivity : AppCompatActivity() {

    private val apiService by lazy { ApiClient.apiService }

    private val token: String
        get() = getSharedPreferences(
            "fishpreuner_session",
            MODE_PRIVATE
        ).getString("access_token", "").orEmpty()

    private lateinit var daftarProduk: LinearLayout
    private lateinit var tvTotal: TextView
    private lateinit var tvJumlahItem: TextView
    private lateinit var btnCheckout: Button

    private var totalBelanja = 0.0
    private var sedangMemuat = false

    private val navy = Color.rgb(11, 35, 68)
    private val hijau = Color.rgb(0, 99, 77)
    private val abu = Color.rgb(110, 120, 130)
    private val backgroundColor = Color.rgb(249, 249, 251)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, false)

        window.statusBarColor = navy
        window.navigationBarColor = Color.WHITE

        WindowCompat.getInsetsController(
            window,
            window.decorView
        ).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = true
        }

        buatTampilan()
        ambilKeranjang()
    }

    override fun onResume() {
        super.onResume()

        if (::daftarProduk.isInitialized && !sedangMemuat) {
            ambilKeranjang()
        }
    }

    // ==========================================
    // TAMPILAN UTAMA
    // ==========================================

    private fun buatTampilan() {

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(backgroundColor)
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
            setPadding(dp(12), 0, dp(16), 0)
            setBackgroundColor(navy)

            layoutParams = LinearLayout.LayoutParams(
                -1,
                dp(58)
            )
        }

        // TOMBOL KEMBALI
        val btnKembali = ImageView(this).apply {
            setImageResource(R.drawable.ic_arrow_back_24)
            imageTintList = ColorStateList.valueOf(Color.WHITE)
            scaleType = ImageView.ScaleType.CENTER_INSIDE
            contentDescription = "Kembali"

            layoutParams = LinearLayout.LayoutParams(
                dp(40),
                dp(40)
            )

            setOnClickListener {
                finish()
            }
        }

        header.addView(btnKembali)

        // JUDUL HEADER
        val judul = TextView(this).apply {
            text = "Keranjang"
            textSize = 20f
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(5), 0, 0, 0)
        }

        header.addView(
            judul,
            LinearLayout.LayoutParams(-1, -1)
        )

        root.addView(header)

        // GARIS HEADER
        root.addView(View(this).apply {
            setBackgroundColor(Color.rgb(235, 235, 235))
            layoutParams = LinearLayout.LayoutParams(
                -1,
                dp(1)
            )
        })

        // SCROLL VIEW
        val scrollView = ScrollView(this).apply {
            isFillViewport = true
            clipToPadding = false
            setPadding(0, 0, 0, dp(12))

            layoutParams = LinearLayout.LayoutParams(
                -1,
                0,
                1f
            )
        }

        daftarProduk = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL

            setPadding(
                dp(14),
                dp(18),
                dp(14),
                dp(24)
            )
        }

        scrollView.addView(daftarProduk)
        root.addView(scrollView)

        // BOTTOM NAVIGATION
        root.addView(buatBottomNavigation())

        setContentView(root)
        ViewCompat.requestApplyInsets(root)
    }

    // ==========================================
    // BOTTOM NAVIGATION
    // ==========================================

    private fun buatBottomNavigation(): LinearLayout {

        val nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.WHITE)
            elevation = dp(8).toFloat()
            setPadding(0, dp(6), 0, dp(5))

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
            true
        ) {
            ambilKeranjang()
        }

        tambahItemNav(
            nav,
            R.drawable.ic_pesanan_24,
            "Pesanan",
            false
        ) {
            bukaHalaman(PesananKonsumenActivity::class.java)
        }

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

        val kolom = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            isClickable = true
            isFocusable = true

            layoutParams = LinearLayout.LayoutParams(
                0,
                -1,
                1f
            )

            setOnClickListener {
                aksi()
            }
        }

        val ikon = ImageView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                dp(23),
                dp(23)
            )

            setImageResource(iconRes)
            imageTintList = ColorStateList.valueOf(warna)
            scaleType = ImageView.ScaleType.FIT_CENTER
        }

        val teksLabel = TextView(this).apply {
            text = label
            textSize = 10f
            gravity = Gravity.CENTER
            setTextColor(warna)

            setTypeface(
                null,
                if (aktif) Typeface.BOLD else Typeface.NORMAL
            )
        }

        kolom.addView(ikon)

        kolom.addView(
            teksLabel,
            LinearLayout.LayoutParams(-1, -2)
        )

        parent.addView(kolom)
    }

    private fun bukaHalaman(halaman: Class<*>) {
        startActivity(Intent(this, halaman))
    }

    // ==========================================
    // AMBIL DATA KERANJANG
    // ==========================================

    private fun ambilKeranjang() {

        if (token.isBlank()) {
            pesan("Sesi login tidak ditemukan. Silakan login kembali.")
            finish()
            return
        }

        if (sedangMemuat) return

        sedangMemuat = true

        daftarProduk.removeAllViews()
        daftarProduk.addView(
            teks("Memuat keranjang...", 13f)
        )

        lifecycleScope.launch {
            try {

                val response = withContext(Dispatchers.IO) {
                    apiService.getKeranjang(
                        authorization = "Bearer $token"
                    )
                }

                if (
                    response.isSuccessful &&
                    response.body()?.success == true
                ) {

                    val data = response.body()?.data
                    val items = data?.items.orEmpty()

                    totalBelanja = data?.total ?: 0.0

                    tampilkanKeranjang(items)

                    tvTotal.text = rupiah(totalBelanja)

                    tvJumlahItem.text =
                        "Total ${items.sumOf { it.jumlah }} produk"

                    btnCheckout.isEnabled = items.isNotEmpty()

                } else {
                    tampilkanKosong(
                        response.body()?.message
                            ?: "Gagal mengambil data keranjang."
                    )
                }

            } catch (e: Exception) {
                tampilkanKosong(
                    e.message ?: "Koneksi ke server gagal."
                )
            } finally {
                sedangMemuat = false
            }
        }
    }

    // ==========================================
    // TAMPILKAN KERANJANG
    // ==========================================

    private fun tampilkanKeranjang(items: List<KeranjangItemDto>) {

        daftarProduk.removeAllViews()

        if (items.isEmpty()) {
            tampilkanKosong("Keranjang kamu masih kosong.")
            return
        }

        items.forEach { item ->
            daftarProduk.addView(kartuProduk(item))
        }

        daftarProduk.addView(kartuRingkasan(items))
    }

    // ==========================================
    // KARTU PRODUK
    // ==========================================

    private fun kartuProduk(item: KeranjangItemDto): LinearLayout {

        val kartu = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(15), dp(14), dp(15), dp(13))
            background = roundedBackground(Color.WHITE, 15)
            elevation = dp(2).toFloat()
        }

        val namaUmkm = teks("▣  UMKM", 11f, true).apply {
            setTextColor(navy)
        }

        kartu.addView(namaUmkm)

        val garis = View(this).apply {
            setBackgroundColor(Color.rgb(238, 238, 238))
        }

        kartu.addView(
            garis,
            LinearLayout.LayoutParams(-1, dp(1)).apply {
                topMargin = dp(8)
                bottomMargin = dp(9)
            }
        )

        kartu.addView(
            teks(item.nama_produk, 14f, true)
        )

        kartu.addView(
            teks(
                "${rupiah(item.harga.toDoubleOrNull() ?: 0.0)} / pak",
                12f
            ).apply {
                setTextColor(abu)
            }
        )

        val barisBawah = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val kontrol = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val btnKurang = tombolJumlah("−")

        val jumlah = TextView(this).apply {
            text = item.jumlah.toString()
            textSize = 13f
            setTextColor(Color.DKGRAY)
            gravity = Gravity.CENTER
        }

        val btnTambah = tombolJumlah("+")

        kontrol.addView(btnKurang)

        kontrol.addView(
            jumlah,
            LinearLayout.LayoutParams(dp(32), dp(32))
        )

        kontrol.addView(btnTambah)

        btnKurang.setOnClickListener {
            if (item.jumlah > 1) {
                ubahJumlah(item, item.jumlah - 1)
            } else {
                pesan("Jumlah minimal adalah 1.")
            }
        }

        btnTambah.setOnClickListener {
            if (item.jumlah < item.stok_tersedia) {
                ubahJumlah(item, item.jumlah + 1)
            } else {
                pesan("Jumlah melebihi stok tersedia.")
            }
        }

        val subtotal = TextView(this).apply {
            text = rupiah(item.subtotal)
            textSize = 12f
            setTextColor(Color.BLACK)
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.END or Gravity.CENTER_VERTICAL
        }

        barisBawah.addView(kontrol)

        barisBawah.addView(
            View(this),
            LinearLayout.LayoutParams(0, 1, 1f)
        )

        barisBawah.addView(subtotal)

        val barisHapus = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.END
        }

        val hapus = TextView(this).apply {
            text = "Hapus"
            textSize = 11f
            setTextColor(Color.rgb(190, 70, 70))
            setPadding(dp(8), dp(7), dp(4), dp(4))
            isClickable = true

            setOnClickListener {
                hapusProduk(item)
            }
        }

        barisHapus.addView(hapus)

        kartu.addView(barisBawah)
        kartu.addView(barisHapus)

        kartu.layoutParams = LinearLayout.LayoutParams(
            -1,
            -2
        ).apply {
            bottomMargin = dp(13)
        }

        return kartu
    }

    // ==========================================
    // RINGKASAN BELANJA
    // ==========================================

    private fun kartuRingkasan(
        items: List<KeranjangItemDto>
    ): LinearLayout {

        val kartu = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(15), dp(16), dp(15))
            background = roundedBackground(Color.WHITE, 15)
            elevation = dp(2).toFloat()
        }

        val barisTotal = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val labelTotal = teks("Total Belanja", 13f)

        tvTotal = teks(rupiah(totalBelanja), 16f, true).apply {
            setTextColor(navy)
            gravity = Gravity.END
        }

        barisTotal.addView(
            labelTotal,
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        barisTotal.addView(tvTotal)

        tvJumlahItem = teks(
            "Total ${items.sumOf { it.jumlah }} produk",
            11f
        ).apply {
            setTextColor(abu)
        }

        btnCheckout = Button(this).apply {
            text = "Checkout"
            textSize = 13f
            isAllCaps = false
            setTextColor(Color.WHITE)
            background = roundedBackground(hijau, 10)
            isEnabled = items.isNotEmpty()

            // PERUBAHAN: BUKA HALAMAN TRANSAKSI
            setOnClickListener {
                if (items.isNotEmpty()) {

                    val intent = Intent(
                        this@KeranjangKonsumenActivity,
                        TransaksiKonsumenActivity::class.java
                    )

                    startActivity(intent)

                } else {
                    pesan("Keranjang masih kosong.")
                }
            }
        }

        kartu.addView(barisTotal)
        kartu.addView(tvJumlahItem)

        kartu.addView(
            btnCheckout,
            LinearLayout.LayoutParams(-1, dp(44)).apply {
                topMargin = dp(12)
            }
        )

        return kartu
    }

    // ==========================================
    // UBAH JUMLAH
    // ==========================================

    private fun ubahJumlah(
        item: KeranjangItemDto,
        jumlahBaru: Int
    ) {

        if (sedangMemuat) return

        lifecycleScope.launch {

            var perluRefresh = false
            sedangMemuat = true

            try {

                val response = withContext(Dispatchers.IO) {
                    apiService.updateJumlahKeranjang(
                        authorization = "Bearer $token",
                        id = item.id_detail_keranjang,
                        request = KeranjangUpdateRequest(
                            jumlah = jumlahBaru
                        )
                    )
                }

                if (
                    response.isSuccessful &&
                    response.body()?.success == true
                ) {
                    perluRefresh = true
                } else {
                    pesan(
                        response.body()?.message
                            ?: "Gagal mengubah jumlah."
                    )
                }

            } catch (e: Exception) {
                pesan("Gagal menghubungi server.")
            } finally {
                sedangMemuat = false

                if (perluRefresh) {
                    ambilKeranjang()
                }
            }
        }
    }

    // ==========================================
    // HAPUS PRODUK
    // ==========================================

    private fun hapusProduk(item: KeranjangItemDto) {

        if (sedangMemuat) return

        AlertDialog.Builder(this)
            .setTitle("Hapus Produk")
            .setMessage("Hapus ${item.nama_produk} dari keranjang?")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Hapus") { _, _ ->

                lifecycleScope.launch {

                    var perluRefresh = false
                    sedangMemuat = true

                    try {

                        val response = withContext(Dispatchers.IO) {
                            apiService.hapusItemKeranjang(
                                authorization = "Bearer $token",
                                id = item.id_detail_keranjang
                            )
                        }

                        if (
                            response.isSuccessful &&
                            response.body()?.success == true
                        ) {
                            pesan("Produk berhasil dihapus.")
                            perluRefresh = true
                        } else {
                            pesan(
                                response.body()?.message
                                    ?: "Gagal menghapus produk."
                            )
                        }

                    } catch (e: Exception) {
                        pesan("Gagal menghubungi server.")
                    } finally {
                        sedangMemuat = false

                        if (perluRefresh) {
                            ambilKeranjang()
                        }
                    }
                }
            }
            .show()
    }

    // ==========================================
    // KERANJANG KOSONG
    // ==========================================

    private fun tampilkanKosong(pesanKosong: String) {

        daftarProduk.removeAllViews()
        totalBelanja = 0.0

        val kosong = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(15), dp(45), dp(15), dp(35))
        }

        kosong.addView(
            TextView(this).apply {
                text = "🛒"
                textSize = 40f
                gravity = Gravity.CENTER
            }
        )

        kosong.addView(
            teks(pesanKosong, 13f, true).apply {
                gravity = Gravity.CENTER
            }
        )

        daftarProduk.addView(kosong)

        val ringkasan = kartuRingkasan(emptyList())
        daftarProduk.addView(ringkasan)

        tvTotal.text = rupiah(0.0)
        tvJumlahItem.text = "Total 0 produk"
        btnCheckout.isEnabled = false
    }

    // ==========================================
    // KOMPONEN BANTUAN
    // ==========================================

    private fun teks(
        isi: String,
        ukuran: Float,
        tebal: Boolean = false
    ): TextView {

        return TextView(this).apply {
            text = isi
            textSize = ukuran
            setTextColor(Color.rgb(40, 40, 40))

            if (tebal) {
                setTypeface(null, Typeface.BOLD)
            }

            setPadding(0, dp(4), 0, dp(4))
        }
    }

    private fun tombolJumlah(isi: String): TextView {

        return TextView(this).apply {
            text = isi
            textSize = 16f
            gravity = Gravity.CENTER
            setTextColor(navy)

            background = roundedBackground(
                Color.rgb(240, 242, 245),
                7
            )

            layoutParams = LinearLayout.LayoutParams(
                dp(32),
                dp(32)
            )
        }
    }

    private fun roundedBackground(
        warna: Int,
        radius: Int
    ): GradientDrawable {

        return GradientDrawable().apply {
            setColor(warna)
            cornerRadius = dp(radius).toFloat()
        }
    }

    private fun rupiah(nilai: Double): String {

        val format = NumberFormat.getNumberInstance(
            Locale("id", "ID")
        )

        format.maximumFractionDigits = 0

        return "Rp ${format.format(nilai)}"
    }

    private fun dp(nilai: Int): Int {
        return (
                nilai * resources.displayMetrics.density
                ).toInt()
    }

    private fun pesan(isi: String) {
        Toast.makeText(
            this,
            isi,
            Toast.LENGTH_SHORT
        ).show()
    }
}