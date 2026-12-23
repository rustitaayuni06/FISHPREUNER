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
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.fishpreuner.core.network.ApiClient
import com.example.fishpreuner.data.remote.dto.CheckoutRequest
import com.example.fishpreuner.data.remote.dto.KeranjangItemDto
import java.text.NumberFormat
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class TransaksiKonsumenActivity : AppCompatActivity() {

    private val apiService by lazy { ApiClient.apiService }

    private val token: String
        get() = getSharedPreferences(
            "fishpreuner_session",
            MODE_PRIVATE
        ).getString("access_token", "").orEmpty()

    private lateinit var etNama: EditText
    private lateinit var etTelepon: EditText
    private lateinit var etAlamat: EditText

    private lateinit var rgPenyerahan: RadioGroup
    private lateinit var rgPembayaran: RadioGroup

    private lateinit var bagianAlamat: LinearLayout
    private lateinit var daftarProduk: LinearLayout

    private lateinit var tvTotal: TextView
    private lateinit var btnCheckout: Button

    private var totalBelanja = 0.0
    private var itemsKeranjang: List<KeranjangItemDto> = emptyList()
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
        ambilDataTransaksi()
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
            setPadding(dp(16), 0, dp(16), 0)
            setBackgroundColor(navy)

            layoutParams = LinearLayout.LayoutParams(
                -1,
                dp(58)
            )
        }

        // TOMBOL PANAH KEMBALI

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
            text = "Transaksi"
            textSize = 20f
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(8), 0, 0, 0)
        }

        header.addView(
            judul,
            LinearLayout.LayoutParams(-1, -1)
        )

        root.addView(header)

        // SCROLL VIEW

        val scrollView = ScrollView(this).apply {
            isFillViewport = true
            clipToPadding = false
            setPadding(0, 0, 0, dp(15))

            layoutParams = LinearLayout.LayoutParams(
                -1,
                0,
                1f
            )
        }

        val konten = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(
                dp(15),
                dp(16),
                dp(15),
                dp(20)
            )
        }

        // INFORMASI PENERIMA

        konten.addView(
            buatJudulBagian("Informasi Penerima")
        )

        val kartuPenerima = buatKartu()

        etNama = buatInput(
            "Nama penerima",
            false
        )

        etTelepon = buatInput(
            "Nomor telepon",
            false
        )

        etTelepon.inputType =
            android.text.InputType.TYPE_CLASS_PHONE

        kartuPenerima.addView(
            label("Nama Penerima")
        )
        kartuPenerima.addView(etNama)

        kartuPenerima.addView(
            label("Nomor Telepon")
        )
        kartuPenerima.addView(etTelepon)

        konten.addView(kartuPenerima)

        // METODE PENYERAHAN

        konten.addView(
            buatJudulBagian("Metode Penyerahan")
        )

        val kartuPenyerahan = buatKartu()

        rgPenyerahan = RadioGroup(this).apply {
            orientation = RadioGroup.VERTICAL
        }

        val rbPengiriman = buatRadio(
            "Pengiriman",
            "pengiriman"
        )

        val rbPengambilan = buatRadio(
            "Pengambilan langsung",
            "pengambilan"
        )

        rgPenyerahan.addView(rbPengiriman)
        rgPenyerahan.addView(rbPengambilan)

        rbPengiriman.isChecked = true

        kartuPenyerahan.addView(rgPenyerahan)

        bagianAlamat = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        bagianAlamat.addView(
            label("Alamat Pengiriman")
        )

        etAlamat = buatInput(
            "Masukkan alamat lengkap pengiriman",
            true
        )

        etAlamat.minLines = 3
        etAlamat.gravity = Gravity.TOP

        bagianAlamat.addView(etAlamat)

        kartuPenyerahan.addView(bagianAlamat)

        rgPenyerahan.setOnCheckedChangeListener { group, checkedId ->

            val pilihan = group.findViewById<RadioButton>(
                checkedId
            )?.tag?.toString()

            bagianAlamat.visibility =
                if (pilihan == "pengiriman") {
                    View.VISIBLE
                } else {
                    View.GONE
                }
        }

        konten.addView(kartuPenyerahan)

        // METODE PEMBAYARAN

        konten.addView(
            buatJudulBagian("Metode Pembayaran")
        )

        val kartuPembayaran = buatKartu()

        rgPembayaran = RadioGroup(this).apply {
            orientation = RadioGroup.VERTICAL
        }

        val rbQris = buatRadio(
            "QRIS",
            "qris"
        )

        val rbTunai = buatRadio(
            "Tunai",
            "tunai"
        )

        rgPembayaran.addView(rbQris)
        rgPembayaran.addView(rbTunai)

        rbTunai.isChecked = true

        kartuPembayaran.addView(rgPembayaran)
        konten.addView(kartuPembayaran)

        // RINGKASAN PRODUK

        konten.addView(
            buatJudulBagian("Ringkasan Pesanan")
        )

        val kartuRingkasan = buatKartu()

        daftarProduk = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        kartuRingkasan.addView(daftarProduk)

        val garis = View(this).apply {
            setBackgroundColor(Color.rgb(235, 235, 235))

            layoutParams = LinearLayout.LayoutParams(
                -1,
                dp(1)
            ).apply {
                topMargin = dp(10)
                bottomMargin = dp(10)
            }
        }

        kartuRingkasan.addView(garis)

        val barisTotal = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val teksTotal = TextView(this).apply {
            text = "Total Belanja"
            textSize = 14f
            setTextColor(Color.DKGRAY)
        }

        tvTotal = TextView(this).apply {
            text = rupiah(0.0)
            textSize = 17f
            setTextColor(navy)
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.END
        }

        barisTotal.addView(
            teksTotal,
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        barisTotal.addView(tvTotal)

        kartuRingkasan.addView(barisTotal)
        konten.addView(kartuRingkasan)

        scrollView.addView(konten)
        root.addView(scrollView)

        // TOMBOL CHECKOUT

        val bagianTombol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(
                dp(15),
                dp(10),
                dp(15),
                dp(10)
            )
            setBackgroundColor(Color.WHITE)
            elevation = dp(5).toFloat()
        }

        btnCheckout = Button(this).apply {
            text = "Buat Pesanan"
            textSize = 14f
            isAllCaps = false
            setTextColor(Color.WHITE)
            background = roundedBackground(hijau, 10)
            isEnabled = false

            setOnClickListener {
                konfirmasiCheckout()
            }
        }

        bagianTombol.addView(
            btnCheckout,
            LinearLayout.LayoutParams(-1, dp(48))
        )

        root.addView(bagianTombol)

        setContentView(root)
        ViewCompat.requestApplyInsets(root)
    }

    // ==========================================
    // AMBIL DATA PROFIL DAN KERANJANG
    // ==========================================

    private fun ambilDataTransaksi() {

        if (token.isBlank()) {
            pesan("Sesi login tidak ditemukan. Silakan login kembali.")
            finish()
            return
        }

        lifecycleScope.launch {

            sedangMemuat = true
            btnCheckout.isEnabled = false

            try {

                val profilResponse = withContext(Dispatchers.IO) {
                    apiService.getProfilKonsumen(
                        authorization = "Bearer $token"
                    )
                }

                if (
                    profilResponse.isSuccessful &&
                    profilResponse.body()?.success == true
                ) {

                    val profil = profilResponse.body()?.data

                    etNama.setText(
                        profil?.nama.orEmpty()
                    )

                    etTelepon.setText(
                        profil?.nomor_telepon.orEmpty()
                    )

                    etAlamat.setText(
                        profil?.alamat.orEmpty()
                    )
                }

                val keranjangResponse = withContext(Dispatchers.IO) {
                    apiService.getKeranjang(
                        authorization = "Bearer $token"
                    )
                }

                if (
                    keranjangResponse.isSuccessful &&
                    keranjangResponse.body()?.success == true
                ) {

                    val data = keranjangResponse.body()?.data

                    itemsKeranjang = data?.items.orEmpty()
                    totalBelanja = data?.total ?: 0.0

                    tampilkanRingkasanProduk()

                    btnCheckout.isEnabled =
                        itemsKeranjang.isNotEmpty()

                } else {

                    pesan(
                        keranjangResponse.body()?.message
                            ?: "Gagal mengambil data keranjang."
                    )
                }

            } catch (e: Exception) {

                pesan(
                    e.message ?: "Gagal menghubungi server."
                )

            } finally {

                sedangMemuat = false
            }
        }
    }

    // ==========================================
    // RINGKASAN PRODUK
    // ==========================================

    private fun tampilkanRingkasanProduk() {

        daftarProduk.removeAllViews()

        if (itemsKeranjang.isEmpty()) {

            daftarProduk.addView(
                teks(
                    "Keranjang masih kosong.",
                    13f
                )
            )

            tvTotal.text = rupiah(0.0)
            return
        }

        itemsKeranjang.forEach { item ->

            val baris = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(0, dp(5), 0, dp(5))
            }

            val informasi = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
            }

            informasi.addView(
                teks(item.nama_produk, 13f, true)
            )

            informasi.addView(
                teks(
                    "${item.jumlah} x ${rupiah(
                        item.harga.toDoubleOrNull() ?: 0.0
                    )}",
                    11f
                ).apply {
                    setTextColor(abu)
                }
            )

            val subtotal = teks(
                rupiah(item.subtotal),
                12f,
                true
            ).apply {
                gravity = Gravity.END
            }

            baris.addView(
                informasi,
                LinearLayout.LayoutParams(0, -2, 1f)
            )

            baris.addView(subtotal)

            daftarProduk.addView(baris)
        }

        tvTotal.text = rupiah(totalBelanja)
    }

    // ==========================================
    // KONFIRMASI CHECKOUT
    // ==========================================

    private fun konfirmasiCheckout() {

        if (sedangMemuat) return

        val nama = etNama.text.toString().trim()
        val telepon = etTelepon.text.toString().trim()
        val alamat = etAlamat.text.toString().trim()

        val penyerahan = nilaiRadioTerpilih(
            rgPenyerahan
        )

        val pembayaran = nilaiRadioTerpilih(
            rgPembayaran
        )

        if (nama.isBlank()) {
            etNama.error = "Nama penerima wajib diisi."
            etNama.requestFocus()
            return
        }

        if (telepon.isBlank()) {
            etTelepon.error = "Nomor telepon wajib diisi."
            etTelepon.requestFocus()
            return
        }

        if (telepon.length !in 8..20) {
            etTelepon.error = "Nomor telepon harus 8 sampai 20 karakter."
            etTelepon.requestFocus()
            return
        }

        if (
            !telepon.matches(
                Regex("^[0-9+\\-\\s]{8,20}$")
            )
        ) {
            etTelepon.error = "Format nomor telepon tidak valid."
            etTelepon.requestFocus()
            return
        }

        if (
            penyerahan == "pengiriman" &&
            alamat.length < 10
        ) {
            etAlamat.error = "Alamat minimal 10 karakter."
            etAlamat.requestFocus()
            return
        }

        if (itemsKeranjang.isEmpty()) {
            pesan("Keranjang masih kosong.")
            return
        }

        AlertDialog.Builder(this)
            .setTitle("Konfirmasi Pesanan")
            .setMessage(
                "Apakah kamu yakin ingin membuat pesanan " +
                        "dengan total ${rupiah(totalBelanja)}?"
            )
            .setNegativeButton("Periksa Kembali", null)
            .setPositiveButton("Ya, Buat Pesanan") { _, _ ->

                prosesCheckout(
                    nama = nama,
                    telepon = telepon,
                    alamat = alamat,
                    penyerahan = penyerahan,
                    pembayaran = pembayaran
                )
            }
            .show()
    }

    // ==========================================
    // PROSES CHECKOUT KE BACKEND
    // ==========================================

    private fun prosesCheckout(
        nama: String,
        telepon: String,
        alamat: String,
        penyerahan: String,
        pembayaran: String
    ) {

        if (sedangMemuat) return

        sedangMemuat = true
        btnCheckout.isEnabled = false
        btnCheckout.text = "Memproses..."

        lifecycleScope.launch {

            try {

                val request = CheckoutRequest(
                    nama_penerima = nama,
                    no_telepon_penerima = telepon,
                    metode_penyerahan = penyerahan,
                    alamat_pengiriman = if (
                        penyerahan == "pengiriman"
                    ) alamat else null,
                    metode_pembayaran = pembayaran
                )

                val response = withContext(Dispatchers.IO) {
                    apiService.checkoutPesanan(
                        authorization = "Bearer $token",
                        request = request
                    )
                }

                val hasil = response.body()

                if (
                    response.isSuccessful &&
                    hasil?.success == true
                ) {

                    AlertDialog.Builder(this@TransaksiKonsumenActivity)
                        .setTitle("Pesanan Berhasil")
                        .setMessage(
                            hasil.message.ifBlank {
                                "Checkout berhasil dibuat."
                            }
                        )
                        .setCancelable(false)
                        .setPositiveButton("Lihat Pesanan") { _, _ ->

                            val intent = Intent(
                                this@TransaksiKonsumenActivity,
                                PesananKonsumenActivity::class.java
                            )

                            intent.flags =
                                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                                        Intent.FLAG_ACTIVITY_SINGLE_TOP

                            startActivity(intent)
                            finish()
                        }
                        .show()

                } else {

                    val pesanServer =
                        hasil?.message
                            ?: response.errorBody()?.string()
                            ?: "Checkout gagal diproses."

                    pesan(pesanServer)
                }

            } catch (e: Exception) {

                pesan(
                    e.message ?: "Terjadi kesalahan saat checkout."
                )

            } finally {

                sedangMemuat = false
                btnCheckout.text = "Buat Pesanan"
                btnCheckout.isEnabled =
                    itemsKeranjang.isNotEmpty()
            }
        }
    }

    // ==========================================
    // KOMPONEN TAMPILAN
    // ==========================================

    private fun buatJudulBagian(
        judul: String
    ): TextView {

        return TextView(this).apply {
            text = judul
            textSize = 15f
            setTextColor(navy)
            setTypeface(null, Typeface.BOLD)

            setPadding(
                dp(2),
                dp(15),
                0,
                dp(9)
            )
        }
    }

    private fun buatKartu(): LinearLayout {

        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(
                dp(15),
                dp(13),
                dp(15),
                dp(15)
            )

            background = roundedBackground(
                Color.WHITE,
                14
            )

            elevation = dp(2).toFloat()

            layoutParams = LinearLayout.LayoutParams(
                -1,
                -2
            ).apply {
                bottomMargin = dp(5)
            }
        }
    }

    private fun label(
        isi: String
    ): TextView {

        return TextView(this).apply {
            text = isi
            textSize = 12f
            setTextColor(Color.DKGRAY)
            setTypeface(null, Typeface.BOLD)

            setPadding(
                0,
                dp(8),
                0,
                dp(4)
            )
        }
    }

    private fun buatInput(
        hintText: String,
        multiline: Boolean
    ): EditText {

        return EditText(this).apply {

            hint = hintText
            textSize = 13f
            setTextColor(Color.DKGRAY)
            setHintTextColor(Color.GRAY)

            setPadding(
                dp(12),
                dp(10),
                dp(12),
                dp(10)
            )

            background = roundedBackground(
                Color.rgb(247, 248, 250),
                8
            )

            minHeight = dp(45)

            if (multiline) {
                inputType =
                    android.text.InputType.TYPE_CLASS_TEXT or
                            android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE

                gravity = Gravity.TOP
            } else {
                inputType =
                    android.text.InputType.TYPE_CLASS_TEXT or
                            android.text.InputType.TYPE_TEXT_FLAG_CAP_WORDS
            }

            layoutParams = LinearLayout.LayoutParams(
                -1,
                -2
            ).apply {
                bottomMargin = dp(5)
            }
        }
    }

    private fun buatRadio(
        judul: String,
        nilai: String
    ): RadioButton {

        return RadioButton(this).apply {
            text = judul
            tag = nilai
            textSize = 13f
            setTextColor(Color.DKGRAY)

            buttonTintList =
                ColorStateList.valueOf(navy)

            setPadding(
                dp(3),
                dp(5),
                0,
                dp(5)
            )

            layoutParams = RadioGroup.LayoutParams(
                -1,
                -2
            )
        }
    }

    private fun nilaiRadioTerpilih(
        group: RadioGroup
    ): String {

        val radio = group.findViewById<RadioButton>(
            group.checkedRadioButtonId
        )

        return radio?.tag?.toString().orEmpty()
    }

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

            setPadding(
                0,
                dp(3),
                0,
                dp(3)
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

    private fun rupiah(
        nilai: Double
    ): String {

        val format = NumberFormat.getNumberInstance(
            Locale("id", "ID")
        )

        format.maximumFractionDigits = 0

        return "Rp ${format.format(nilai)}"
    }

    private fun dp(
        nilai: Int
    ): Int {

        return (
                nilai * resources.displayMetrics.density
                ).toInt()
    }

    private fun pesan(
        isi: String
    ) {

        Toast.makeText(
            this,
            isi,
            Toast.LENGTH_LONG
        ).show()
    }
}
