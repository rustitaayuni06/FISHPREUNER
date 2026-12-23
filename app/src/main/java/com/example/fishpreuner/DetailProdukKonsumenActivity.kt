package com.example.fishpreuner

import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.PopupWindow
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.fishpreuner.core.network.ApiClient
import com.example.fishpreuner.data.remote.dto.KeranjangRequest
import com.example.fishpreuner.data.remote.dto.KetertelusuranKonsumenData
import com.example.fishpreuner.data.remote.dto.ProdukDetailDto
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import java.text.NumberFormat
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DetailProdukKonsumenActivity : AppCompatActivity() {

    private lateinit var imgProduk: ImageView
    private lateinit var tvStatus: TextView
    private lateinit var tvNama: TextView
    private lateinit var tvHarga: TextView
    private lateinit var tvDeskripsi: TextView

    private lateinit var tvKomposisi: TextView
    private lateinit var tvBerat: TextView
    private lateinit var tvKedaluwarsa: TextView

    private lateinit var tvNamaUmkm: TextView
    private lateinit var tvAlamatUmkm: TextView
    private lateinit var tvDeskripsiUmkm: TextView

    private lateinit var tvJumlah: TextView
    private lateinit var btnTambahKeranjang: Button

    private lateinit var scrollDetail: ScrollView
    private lateinit var btnTabProduk: TextView
    private lateinit var btnTabUmkm: TextView
    private lateinit var btnTabQrTrace: TextView

    private var idProduk: Long = -1L
    private var stokTersedia: Int = 0
    private var jumlahProduk: Int = 1

    private val apiService by lazy {
        ApiClient.apiService
    }

    private val token: String
        get() {
            val preferences = getSharedPreferences(
                "fishpreuner_session",
                MODE_PRIVATE
            )

            return preferences.getString(
                "access_token",
                ""
            ).orEmpty()
        }

    private val barcodeLauncher = registerForActivityResult(
        ScanContract()
    ) { result ->

        if (result.contents != null) {
            val kodeQr = ekstrakKodeQr(result.contents)

            if (kodeQr.isNotBlank()) {
                ambilDataKetertelusuran(kodeQr)
            } else {
                tampilkanPesan("Kode QR tidak valid.")
            }
        } else {
            tampilkanPesan("Pemindaian QR dibatalkan.")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(
            R.layout.activity_detail_produk_konsumen
        )

        inisialisasiView()
        ambilIdProduk()
        aturTombol()
        aturTab()

        if (idProduk > 0) {
            ambilDetailProduk()
        } else {
            tampilkanPesan("ID produk tidak ditemukan")
            finish()
        }
    }

    // ==========================================
    // INISIALISASI VIEW
    // ==========================================

    private fun inisialisasiView() {

        imgProduk = findViewById(R.id.imgDetailProduk)

        tvStatus = findViewById(R.id.tvStatusDetailProduk)
        tvNama = findViewById(R.id.tvNamaDetailProduk)
        tvHarga = findViewById(R.id.tvHargaDetailProduk)
        tvDeskripsi = findViewById(R.id.tvDeskripsiDetailProduk)

        tvKomposisi = findViewById(R.id.tvKomposisiProduk)
        tvBerat = findViewById(R.id.tvBeratProduk)
        tvKedaluwarsa = findViewById(R.id.tvKedaluwarsaProduk)

        tvNamaUmkm = findViewById(R.id.tvNamaUmkmDetail)
        tvAlamatUmkm = findViewById(R.id.tvAlamatUmkmDetail)
        tvDeskripsiUmkm = findViewById(R.id.tvDeskripsiUmkmDetail)

        tvJumlah = findViewById(R.id.tvJumlahProduk)
        btnTambahKeranjang = findViewById(R.id.btnTambahKeranjang)

        scrollDetail = findViewById(R.id.scrollDetailProduk)

        btnTabProduk = findViewById(R.id.btnTabProduk)
        btnTabUmkm = findViewById(R.id.btnTabUmkm)
        btnTabQrTrace = findViewById(R.id.btnTabQrTrace)
    }

    private fun ambilIdProduk() {
        idProduk = intent.getLongExtra("id_produk", -1L)
    }

    // ==========================================
    // PENGATURAN TOMBOL
    // ==========================================

    private fun aturTombol() {

        findViewById<View>(R.id.btnKembaliDetail)
            .setOnClickListener {
                finish()
            }

        // Keranjang bagian header
        findViewById<View>(R.id.btnKeranjangDetail)
            .setOnClickListener {
                bukaHalaman(KeranjangKonsumenActivity::class.java)
            }

        // Kurangi jumlah
        findViewById<View>(R.id.btnKurangJumlah)
            .setOnClickListener {

                if (jumlahProduk > 1) {
                    jumlahProduk--
                    perbaruiJumlah()
                }
            }

        // Tambah jumlah
        findViewById<View>(R.id.btnTambahJumlah)
            .setOnClickListener {

                if (jumlahProduk < stokTersedia) {
                    jumlahProduk++
                    perbaruiJumlah()
                } else {
                    tampilkanPesan(
                        "Jumlah melebihi stok tersedia."
                    )
                }
            }

        // Tambah ke keranjang
        btnTambahKeranjang.setOnClickListener {
            tambahKeKeranjang()
        }

        // Cek ketertelusuran
        findViewById<View>(R.id.btnCekKetertelusuran)
            .setOnClickListener {
                bukaScannerQr()
            }

        // Lihat UMKM
        findViewById<View>(R.id.btnLihatUmkm)
            .setOnClickListener {
                scrollKeUmkm()
            }

        // Navigasi Beranda
        findViewById<View>(R.id.navBerandaDetail)
            .setOnClickListener {
                bukaHalaman(DashboardKonsumenActivity::class.java)
            }

        // Navigasi Jelajahi
        findViewById<View>(R.id.navJelajahiDetail)
            .setOnClickListener {
                bukaHalaman(JelajahiKonsumenActivity::class.java)
            }

        // Navigasi Keranjang
        findViewById<View>(R.id.navKeranjangDetail)
            .setOnClickListener {
                bukaHalaman(KeranjangKonsumenActivity::class.java)
            }

        // Navigasi Pesanan
        findViewById<View>(R.id.navPesananDetail)
            .setOnClickListener {
                tampilkanPesan(
                    "Halaman pesanan belum tersedia."
                )
            }

        // Navigasi Profil
        findViewById<View>(R.id.navProfilDetail)
            .setOnClickListener {
                bukaHalaman(ProfilKonsumenActivity::class.java)
            }
    }

    private fun bukaHalaman(halaman: Class<*>) {
        val intent = Intent(this, halaman)
        startActivity(intent)
    }

    // ==========================================
    // PENGATURAN TAB
    // ==========================================

    private fun aturTab() {

        btnTabProduk.setOnClickListener {
            scrollDetail.smoothScrollTo(0, 0)
            pilihTab("produk")
        }

        btnTabUmkm.setOnClickListener {
            scrollKeUmkm()
            pilihTab("umkm")
        }

        btnTabQrTrace.setOnClickListener {
            pilihTab("qr")
            bukaScannerQr()
        }
    }

    private fun pilihTab(tab: String) {

        val semuaTab = listOf(
            btnTabProduk,
            btnTabUmkm,
            btnTabQrTrace
        )

        semuaTab.forEach {
            it.setBackgroundResource(0)
            it.setTextColor(Color.WHITE)
        }

        val tabAktif = when (tab) {
            "produk" -> btnTabProduk
            "umkm" -> btnTabUmkm
            "qr" -> btnTabQrTrace
            else -> btnTabProduk
        }

        tabAktif.setBackgroundResource(
            R.drawable.bg_detail_tab_active
        )

        tabAktif.setTextColor(
            Color.rgb(11, 35, 68)
        )
    }

    private fun scrollKeUmkm() {

        tvNamaUmkm.post {
            scrollDetail.smoothScrollTo(
                0,
                tvNamaUmkm.top
            )
        }
    }

    // ==========================================
    // DETAIL PRODUK
    // ==========================================

    private fun ambilDetailProduk() {

        if (token.isBlank()) {
            tampilkanPesan(
                "Sesi login tidak ditemukan. Silakan login kembali."
            )
            finish()
            return
        }

        btnTambahKeranjang.isEnabled = false

        lifecycleScope.launch {

            try {

                val response = withContext(Dispatchers.IO) {
                    apiService.getDetailProduk(
                        authorization = "Bearer $token",
                        id = idProduk
                    )
                }

                if (
                    response.isSuccessful &&
                    response.body()?.success == true
                ) {

                    val produk = response.body()?.data

                    if (produk != null) {
                        tampilkanDetail(produk)
                    } else {
                        tampilkanPesan(
                            "Data produk tidak ditemukan."
                        )
                    }

                } else {

                    tampilkanPesan(
                        response.body()?.message
                            ?: "Gagal mengambil detail produk."
                    )
                }

            } catch (e: Exception) {

                tampilkanPesan(
                    e.message ?: "Terjadi kesalahan koneksi."
                )
            }
        }
    }

    private fun tampilkanDetail(produk: ProdukDetailDto) {

        tvNama.text = produk.nama_produk

        tvHarga.text = formatRupiah(
            produk.harga
        )

        tvDeskripsi.text = produk.deskripsi
            ?.takeIf { it.isNotBlank() }
            ?: "Deskripsi produk belum tersedia."

        stokTersedia = produk.stok_tersedia

        tvStatus.text = if (stokTersedia > 0) {
            "Stok Tersedia: $stokTersedia"
        } else {
            "Stok Habis"
        }

        btnTambahKeranjang.isEnabled =
            stokTersedia > 0

        tvNamaUmkm.text =
            produk.umkm?.nama_usaha
                ?: "Informasi UMKM belum tersedia"

        tvAlamatUmkm.text =
            produk.umkm?.alamat
                ?: "Alamat UMKM belum tersedia"

        tvDeskripsiUmkm.text =
            produk.umkm?.deskripsi_usaha ?: ""

        tvKomposisi.text =
            "Informasi komposisi belum tersedia."

        tvBerat.text =
            "Informasi berat belum tersedia."

        tvKedaluwarsa.text =
            "Periksa informasi QR Trace."

        tampilkanFoto(produk.foto)

        jumlahProduk = 1
        perbaruiJumlah()
    }

    private fun tampilkanFoto(foto: String?) {

        val pathFoto = foto.orEmpty().trim()

        val alamatFoto = when {

            pathFoto.isBlank() -> null

            pathFoto.startsWith(
                "http://",
                ignoreCase = true
            ) || pathFoto.startsWith(
                "https://",
                ignoreCase = true
            ) -> pathFoto

            else -> {

                val path = pathFoto
                    .replace("\\", "/")
                    .removePrefix("/")
                    .removePrefix("public/")
                    .removePrefix("storage/")

                "http://192.168.100.10:8000/storage/$path"
            }
        }

        Glide.with(this)
            .load(alamatFoto)
            .placeholder(R.drawable.ic_launcher_background)
            .error(R.drawable.ic_launcher_background)
            .centerCrop()
            .into(imgProduk)
    }

    // ==========================================
    // QR SCANNER
    // ==========================================

    private fun bukaScannerQr() {

        val options = ScanOptions().apply {

            setDesiredBarcodeFormats(
                ScanOptions.QR_CODE
            )

            setPrompt(
                "Arahkan kamera ke QR Code batch produk"
            )

            setBeepEnabled(false)
            setOrientationLocked(true)
            setBarcodeImageEnabled(false)
        }

        barcodeLauncher.launch(options)
    }

    private fun ekstrakKodeQr(isiQr: String): String {

        val isi = isiQr.trim()

        if (isi.isBlank()) {
            return ""
        }

        return try {

            val uri = Uri.parse(isi)

            if (
                uri.scheme == "http" ||
                uri.scheme == "https"
            ) {

                uri.path
                    ?.trimEnd('/')
                    ?.substringAfterLast('/')
                    ?.takeIf { it.isNotBlank() }
                    ?: ""

            } else {

                isi.substringBefore("?")
                    .trimEnd('/')
                    .substringAfterLast('/')
            }

        } catch (e: Exception) {

            isi.trim()
        }
    }

    private fun ambilDataKetertelusuran(kodeQr: String) {

        lifecycleScope.launch {

            try {

                val response = withContext(Dispatchers.IO) {

                    apiService.getKetertelusuranKonsumen(
                        kodeQr = kodeQr
                    )
                }

                if (response.isSuccessful) {

                    val hasil = response.body()

                    if (
                        hasil?.success == true &&
                        hasil.data != null
                    ) {

                        tampilkanKetertelusuran(
                            hasil.data
                        )

                    } else {

                        tampilkanPesan(
                            hasil?.message
                                ?: "Data ketertelusuran tidak ditemukan."
                        )
                    }

                } else {

                    tampilkanPesan(
                        "Kode QR tidak ditemukan atau terjadi kesalahan."
                    )
                }

            } catch (e: Exception) {

                tampilkanPesan(
                    e.message
                        ?: "Gagal menghubungi server."
                )
            }
        }
    }

    // ==========================================
    // HASIL QR TRACE
    // ==========================================

    private fun tampilkanKetertelusuran(
        data: KetertelusuranKonsumenData
    ) {

        val produk = data.produk
        val umkm = data.umkm
        val batch = data.batch
        val informasi = data.ketertelusuran

        val riwayat = data.riwayat_ketertelusuran
            ?.joinToString("\n\n") {

                "${it.tanggal_pencatatan ?: "-"}\n" +
                        "${it.informasi_riwayat ?: "-"}"
            }
            .takeUnless { it.isNullOrBlank() }
            ?: "Belum ada riwayat ketertelusuran."

        val isi = """
            INFORMASI PRODUK

            Nama produk:
            ${produk?.nama_produk ?: "-"}

            Kategori:
            ${produk?.kategori ?: "-"}

            Deskripsi:
            ${produk?.deskripsi ?: "-"}


            INFORMASI UMKM

            Nama usaha:
            ${umkm?.nama_usaha ?: "-"}

            Alamat:
            ${umkm?.alamat ?: "-"}


            INFORMASI BATCH

            Kode batch:
            ${batch?.kode_batch ?: "-"}

            Tanggal produksi:
            ${batch?.tanggal_produksi ?: "-"}

            Tanggal kedaluwarsa:
            ${batch?.tanggal_kedaluwarsa ?: "-"}

            Status kedaluwarsa:
            ${batch?.status_kedaluwarsa ?: "-"}


            INFORMASI KETERTELUSURAN

            Asal bahan baku:
            ${informasi?.asal_bahan_baku ?: "-"}

            Identitas produsen:
            ${informasi?.identitas_produsen ?: "-"}

            Lokasi produksi:
            ${informasi?.lokasi_produksi ?: "-"}

            Tanggal pembaruan:
            ${informasi?.tanggal_pembaruan ?: "-"}


            RIWAYAT KETERTELUSURAN

            $riwayat
        """.trimIndent()

        AlertDialog.Builder(this)
            .setTitle("Hasil QR Trace")
            .setMessage(isi)
            .setPositiveButton("Tutup", null)
            .show()
    }

    // ==========================================
    // JUMLAH PRODUK
    // ==========================================

    private fun perbaruiJumlah() {
        tvJumlah.text = jumlahProduk.toString()
    }

    // ==========================================
    // TAMBAH KE KERANJANG
    // ==========================================

    private fun tambahKeKeranjang() {

        if (token.isBlank()) {
            tampilkanPesan("Silakan login kembali.")
            return
        }

        if (stokTersedia <= 0) {
            tampilkanPesan("Produk sedang habis.")
            return
        }

        if (jumlahProduk > stokTersedia) {
            tampilkanPesan(
                "Jumlah melebihi stok tersedia."
            )
            return
        }

        btnTambahKeranjang.isEnabled = false

        lifecycleScope.launch {

            try {

                val response = withContext(Dispatchers.IO) {

                    apiService.tambahKeKeranjang(
                        authorization = "Bearer $token",
                        request = KeranjangRequest(
                            id_produk = idProduk,
                            jumlah = jumlahProduk
                        )
                    )
                }

                if (
                    response.isSuccessful &&
                    response.body()?.success == true
                ) {

                    tampilkanPopupKeranjang()

                } else {

                    tampilkanPesan(
                        response.body()?.message
                            ?: "Gagal menambahkan produk ke keranjang."
                    )
                }

            } catch (e: Exception) {

                tampilkanPesan(
                    e.message
                        ?: "Terjadi kesalahan koneksi."
                )

            } finally {

                btnTambahKeranjang.isEnabled =
                    stokTersedia > 0
            }
        }
    }

    // ==========================================
    // POPUP BERHASIL TAMBAH KERANJANG
    // ==========================================

    private fun tampilkanPopupKeranjang() {

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(
                dp(14),
                dp(14),
                dp(14),
                dp(14)
            )

            background = GradientDrawable().apply {
                setColor(Color.rgb(11, 35, 68))
                cornerRadius = dp(22).toFloat()
            }

            elevation = dp(8).toFloat()
        }

        // IKON CENTANG
        val ikon = TextView(this).apply {
            text = "✓"
            textSize = 22f
            setTextColor(Color.rgb(0, 190, 170))
            gravity = Gravity.CENTER

            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.TRANSPARENT)
                setStroke(
                    dp(2),
                    Color.rgb(0, 190, 170)
                )
            }
        }

        container.addView(
            ikon,
            LinearLayout.LayoutParams(
                dp(38),
                dp(38)
            ).apply {
                marginEnd = dp(12)
            }
        )

        // KETERANGAN PRODUK
        val keterangan = TextView(this).apply {
            text = "${tvNama.text} ($jumlahProduk pak) ditambahkan ke keranjang."
            textSize = 14f
            setTextColor(Color.WHITE)
            maxLines = 3
            gravity = Gravity.CENTER_VERTICAL
        }

        container.addView(
            keterangan,
            LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1f
            )
        )

        // TOMBOL LIHAT KERANJANG
        val lihatKeranjang = TextView(this).apply {
            text = "Lihat Keranjang"
            textSize = 14f
            setTextColor(Color.rgb(0, 190, 170))
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
            setPadding(
                dp(10),
                dp(8),
                dp(4),
                dp(8)
            )
        }

        container.addView(
            lihatKeranjang,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                marginStart = dp(8)
            }
        )

        // POPUP WINDOW
        val popup = PopupWindow(
            container,
            resources.displayMetrics.widthPixels - dp(20),
            ViewGroup.LayoutParams.WRAP_CONTENT,
            false
        ).apply {
            isOutsideTouchable = true
            isFocusable = false

            setBackgroundDrawable(
                ColorDrawable(Color.TRANSPARENT)
            )

            elevation = dp(8).toFloat()
        }

        // KLIK LIHAT KERANJANG
        lihatKeranjang.setOnClickListener {
            popup.dismiss()
            bukaHalaman(
                KeranjangKonsumenActivity::class.java
            )
        }

        // TAMPILKAN POPUP DI BAGIAN BAWAH
        popup.showAtLocation(
            findViewById(android.R.id.content),
            Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL,
            0,
            dp(24)
        )

        // HILANG OTOMATIS SETELAH 3,5 DETIK
        container.postDelayed({
            if (popup.isShowing) {
                popup.dismiss()
            }
        }, 3500)
    }

    // ==========================================
    // KONVERSI DP
    // ==========================================

    private fun dp(nilai: Int): Int {
        return (
                nilai * resources.displayMetrics.density
                ).toInt()
    }

    // ==========================================
    // FORMAT RUPIAH
    // ==========================================

    private fun formatRupiah(harga: String): String {

        val nilai = harga.toDoubleOrNull() ?: 0.0

        val format = NumberFormat.getNumberInstance(
            Locale("id", "ID")
        )

        format.maximumFractionDigits = 0
        format.minimumFractionDigits = 0

        return "Rp ${format.format(nilai)}"
    }

    // ==========================================
    // PESAN
    // ==========================================

    private fun tampilkanPesan(pesan: String) {

        Toast.makeText(
            this,
            pesan,
            Toast.LENGTH_SHORT
        ).show()
    }
}