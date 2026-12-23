package com.example.fishpreuner

import android.app.Dialog
import android.graphics.BitmapFactory
import android.os.Bundle
import android.view.View
import android.view.Window
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.fishpreuner.core.network.ApiClient
import com.example.fishpreuner.data.remote.dto.PesananUmkmDto
import com.example.fishpreuner.data.remote.dto.VerifikasiPembayaranRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.NumberFormat
import java.util.Locale

class DetailPesananUmkmActivity : AppCompatActivity() {

    private lateinit var btnKembali: ImageButton

    private lateinit var txtNomor: TextView
    private lateinit var txtTanggal: TextView
    private lateinit var txtStatus: TextView
    private lateinit var txtStatusPesananRingkas: TextView

    private lateinit var txtNamaKonsumen: TextView
    private lateinit var txtTelepon: TextView
    private lateinit var txtAlamat: TextView

    private lateinit var layoutProduk: LinearLayout

    private lateinit var txtMetodePenyerahan: TextView
    private lateinit var txtMetodePembayaran: TextView
    private lateinit var txtStatusPembayaran: TextView
    private lateinit var txtCatatanPenolakan: TextView

    private lateinit var txtTanggalBuktiQris: TextView
    private lateinit var imgBuktiPembayaranQris: ImageView
    private lateinit var txtBuktiKosong: TextView

    private lateinit var txtTotal: TextView

    private lateinit var btnAksiUtama: Button
    private lateinit var btnAksiPembayaran: Button

    private var idPesanan: Long = -1L
    private var token: String = ""

    private var pesananSaatIni: PesananUmkmDto? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail_pesanan_umkm)

        inisialisasiView()

        idPesanan = intent.getLongExtra("id_pesanan", -1L)

        val accessToken = getSharedPreferences(
            "fishpreuner_session",
            MODE_PRIVATE
        ).getString("access_token", null)

        if (accessToken.isNullOrEmpty()) {
            tampilkanPesan(
                "Sesi login tidak ditemukan. Silakan login kembali."
            )
            finish()
            return
        }

        if (idPesanan <= 0L) {
            tampilkanPesan("ID pesanan tidak ditemukan.")
            finish()
            return
        }

        token = "Bearer $accessToken"

        btnKembali.setOnClickListener {
            finish()
        }

        btnAksiUtama.setOnClickListener {
            prosesAksiUtama()
        }

        btnAksiPembayaran.setOnClickListener {
            tampilkanDialogPenolakan()
        }

        imgBuktiPembayaranQris.setOnClickListener {
            tampilkanFotoBesar()
        }

        ambilDetailPesanan()
    }

    // ==========================================
    // INISIALISASI VIEW
    // ==========================================

    private fun inisialisasiView() {

        btnKembali = findViewById(R.id.btnKembaliDetailPesanan)

        txtNomor = findViewById(R.id.txtDetailNomorPesanan)
        txtTanggal = findViewById(R.id.txtDetailTanggalPesanan)
        txtStatus = findViewById(R.id.txtDetailStatusPesanan)

        txtStatusPesananRingkas =
            findViewById(R.id.txtStatusPesananRingkas)

        txtNamaKonsumen =
            findViewById(R.id.txtDetailNamaKonsumen)

        txtTelepon =
            findViewById(R.id.txtDetailTeleponKonsumen)

        txtAlamat =
            findViewById(R.id.txtDetailAlamat)

        layoutProduk =
            findViewById(R.id.layoutDetailProdukPesanan)

        txtMetodePenyerahan =
            findViewById(R.id.txtDetailMetodePenyerahan)

        txtMetodePembayaran =
            findViewById(R.id.txtDetailMetodePembayaran)

        txtStatusPembayaran =
            findViewById(R.id.txtDetailStatusPembayaran)

        txtCatatanPenolakan =
            findViewById(R.id.txtDetailCatatanPenolakan)

        txtTanggalBuktiQris =
            findViewById(R.id.txtTanggalBuktiQris)

        imgBuktiPembayaranQris =
            findViewById(R.id.imgBuktiPembayaranQris)

        txtBuktiKosong =
            findViewById(R.id.txtBuktiKosong)

        txtTotal =
            findViewById(R.id.txtDetailTotalPesanan)

        btnAksiUtama =
            findViewById(R.id.btnAksiUtamaPesanan)

        btnAksiPembayaran =
            findViewById(R.id.btnAksiPembayaranPesanan)
    }

    // ==========================================
    // MENGAMBIL DETAIL PESANAN
    // ==========================================

    private fun ambilDetailPesanan() {

        lifecycleScope.launch {

            try {

                val response =
                    ApiClient.apiService.getDetailPesananUmkm(
                        authorization = token,
                        id = idPesanan
                    )

                if (response.isSuccessful) {

                    val hasil = response.body()

                    if (hasil?.success == true && hasil.data != null) {

                        pesananSaatIni = hasil.data

                        tampilkanDetail(hasil.data)

                    } else {

                        tampilkanPesan(
                            hasil?.message
                                ?: "Detail pesanan tidak ditemukan."
                        )
                    }

                } else {

                    tampilkanPesan(
                        "Gagal mengambil detail pesanan. HTTP ${response.code()}"
                    )
                }

            } catch (e: Exception) {

                tampilkanPesan(
                    "Terjadi kesalahan: ${e.message}"
                )
            }
        }
    }

    // ==========================================
    // MENAMPILKAN DETAIL PESANAN
    // ==========================================

    private fun tampilkanDetail(pesanan: PesananUmkmDto) {

        txtNomor.text = pesanan.nomor_pesanan

        txtTanggal.text =
            pesanan.tanggal_pesanan ?: "-"

        txtStatusPesananRingkas.text =
            formatStatus(pesanan.status_pesanan)

        txtNamaKonsumen.text =
            pesanan.pengguna?.nama
                ?: pesanan.nama_penerima
                        ?: "-"

        txtTelepon.text =
            pesanan.pengguna?.nomor_telepon
                ?: pesanan.no_telepon_penerima
                        ?: "-"

        txtAlamat.text =
            pesanan.alamat_pengiriman ?: "-"

        txtMetodePenyerahan.text =
            pesanan.metode_penyerahan ?: "-"

        txtTotal.text =
            formatRupiah(pesanan.total_harga)

        tampilkanProduk(pesanan)

        val pembayaran = pesanan.pembayaran

        txtMetodePembayaran.text =
            pembayaran?.metode_pembayaran ?: "-"

        txtStatusPembayaran.text =
            pembayaran?.status_pembayaran
                ?.let { formatStatus(it) }
                ?: "Belum tersedia"

        txtTanggalBuktiQris.text =
            pembayaran?.tanggal_unggah_bukti ?: "-"

        val catatan = pembayaran?.catatan_penolakan

        if (!catatan.isNullOrBlank()) {

            txtCatatanPenolakan.visibility = View.VISIBLE

            txtCatatanPenolakan.text =
                "Catatan penolakan: $catatan"

        } else {

            txtCatatanPenolakan.visibility = View.GONE
        }

        val metode =
            pembayaran?.metode_pembayaran
                ?.trim()
                ?.lowercase()

        if (metode == "qris") {

            imgBuktiPembayaranQris.visibility = View.VISIBLE
            ambilBuktiPembayaran()

        } else {

            imgBuktiPembayaranQris.visibility = View.GONE
            txtBuktiKosong.visibility = View.GONE
            txtTanggalBuktiQris.text = "-"
        }

        aturTombolAksi(pesanan)
    }

    // ==========================================
    // MENGAMBIL GAMBAR BUKTI QRIS
    // ==========================================

    private fun ambilBuktiPembayaran() {

        lifecycleScope.launch {

            try {

                imgBuktiPembayaranQris.visibility = View.GONE
                txtBuktiKosong.visibility = View.VISIBLE
                txtBuktiKosong.text = "Memuat bukti pembayaran..."

                val response =
                    ApiClient.apiService.getBuktiPembayaranUmkm(
                        authorization = token,
                        id = idPesanan
                    )

                if (response.isSuccessful) {

                    val bytes = withContext(Dispatchers.IO) {
                        response.body()?.bytes()
                    }

                    if (bytes != null) {

                        val bitmap = withContext(Dispatchers.IO) {
                            BitmapFactory.decodeByteArray(
                                bytes,
                                0,
                                bytes.size
                            )
                        }

                        if (bitmap != null) {

                            imgBuktiPembayaranQris.setImageBitmap(bitmap)

                            imgBuktiPembayaranQris.visibility =
                                View.VISIBLE

                            txtBuktiKosong.visibility =
                                View.GONE

                        } else {

                            tampilkanBuktiKosong(
                                "File bukti tidak dapat dibaca."
                            )
                        }

                    } else {

                        tampilkanBuktiKosong(
                            "Bukti pembayaran kosong."
                        )
                    }

                } else {

                    tampilkanBuktiKosong(
                        "Bukti pembayaran belum tersedia."
                    )
                }

            } catch (e: Exception) {

                tampilkanBuktiKosong(
                    "Gagal memuat bukti pembayaran."
                )
            }
        }
    }

    private fun tampilkanBuktiKosong(pesan: String) {

        imgBuktiPembayaranQris.visibility = View.GONE
        txtBuktiKosong.visibility = View.VISIBLE
        txtBuktiKosong.text = pesan
    }

    // ==========================================
    // MEMPERBESAR FOTO BUKTI
    // ==========================================

    private fun tampilkanFotoBesar() {

        if (
            imgBuktiPembayaranQris.drawable == null ||
            imgBuktiPembayaranQris.visibility != View.VISIBLE
        ) {

            tampilkanPesan("Bukti pembayaran belum tersedia.")
            return
        }

        val gambarBesar = ImageView(this).apply {
            setImageDrawable(imgBuktiPembayaranQris.drawable)
            adjustViewBounds = true
            scaleType = ImageView.ScaleType.FIT_CENTER
        }

        AlertDialog.Builder(this)
            .setTitle("Bukti Pembayaran QRIS")
            .setView(gambarBesar)
            .setPositiveButton("Tutup", null)
            .show()
    }

    // ==========================================
    // MENAMPILKAN RINCIAN PRODUK
    // ==========================================

    private fun tampilkanProduk(pesanan: PesananUmkmDto) {

        layoutProduk.removeAllViews()

        val daftarProduk =
            pesanan.detail_pesanan.orEmpty()

        if (daftarProduk.isEmpty()) {
            tambahTextProduk("Tidak ada rincian produk.")
            return
        }

        daftarProduk.forEachIndexed { index, detail ->

            val namaProduk =
                detail.produk?.nama_produk
                    ?: "Produk tidak diketahui"

            tambahTextProduk(
                "$namaProduk\n" +
                        "Jumlah: ${detail.jumlah}\n" +
                        "Harga: ${formatRupiah(detail.harga)}\n" +
                        "Subtotal: ${formatRupiah(detail.subtotal)}"
            )

            if (index != daftarProduk.lastIndex) {

                val garis = View(this).apply {

                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        1
                    ).apply {
                        topMargin = 12
                        bottomMargin = 12
                    }

                    setBackgroundColor(0xFFE2E8F0.toInt())
                }

                layoutProduk.addView(garis)
            }
        }
    }

    private fun tambahTextProduk(teks: String) {

        val textView = TextView(this).apply {
            text = teks
            textSize = 12f
            setTextColor(0xFF202A38.toInt())
            setPadding(0, 6, 0, 6)
        }

        layoutProduk.addView(textView)
    }

    // ==========================================
    // MENGATUR TOMBOL SESUAI STATUS
    // ==========================================

    private fun aturTombolAksi(pesanan: PesananUmkmDto) {

        btnAksiUtama.visibility = View.GONE
        btnAksiPembayaran.visibility = View.GONE

        val statusPesanan = pesanan.status_pesanan
            .trim()
            .lowercase()

        val metodePembayaran = pesanan.pembayaran
            ?.metode_pembayaran
            ?.trim()
            ?.lowercase()

        val statusPembayaran = pesanan.pembayaran
            ?.status_pembayaran
            ?.trim()
            ?.lowercase()

        // VERIFIKASI QRIS
        if (
            metodePembayaran == "qris" &&
            statusPembayaran == "menunggu_verifikasi" &&
            statusPesanan == "menunggu_konfirmasi"
        ) {

            txtStatus.text = "Menunggu Verifikasi"

            btnAksiUtama.text = "✓  Terima Pembayaran"
            btnAksiUtama.visibility = View.VISIBLE

            btnAksiPembayaran.text = "⊗  Tolak Pembayaran"
            btnAksiPembayaran.visibility = View.VISIBLE

            return
        }

        // QRIS SUDAH DITERIMA
        if (
            metodePembayaran == "qris" &&
            statusPembayaran == "dibayar" &&
            statusPesanan == "menunggu_konfirmasi"
        ) {

            txtStatus.text = "Pembayaran Diterima"

            btnAksiUtama.text = "Konfirmasi Pesanan"
            btnAksiUtama.visibility = View.VISIBLE

            return
        }

        when (statusPesanan) {

            "menunggu_konfirmasi" -> {

                txtStatus.text = formatStatus(statusPesanan)

                if (metodePembayaran == "tunai") {

                    btnAksiUtama.text = "Konfirmasi Pesanan"
                    btnAksiUtama.visibility = View.VISIBLE
                }
            }

            "diproses" -> {

                txtStatus.text = "Diproses"

                btnAksiUtama.text = "Siapkan Pesanan"
                btnAksiUtama.visibility = View.VISIBLE
            }

            "siap_diterima" -> {

                txtStatus.text = "Siap Diterima"

                if (
                    metodePembayaran == "tunai" &&
                    statusPembayaran == "belum_bayar"
                ) {

                    btnAksiPembayaran.text =
                        "Konfirmasi Pembayaran Tunai"

                    btnAksiPembayaran.visibility = View.VISIBLE
                }
            }

            else -> {

                txtStatus.text = formatStatus(statusPesanan)
            }
        }
    }

    // ==========================================
    // AKSI UTAMA
    // ==========================================

    private fun prosesAksiUtama() {

        val pesanan = pesananSaatIni ?: return

        val metode = pesanan.pembayaran
            ?.metode_pembayaran
            ?.trim()
            ?.lowercase()

        val statusPembayaran = pesanan.pembayaran
            ?.status_pembayaran
            ?.trim()
            ?.lowercase()

        when {

            metode == "qris" &&
                    statusPembayaran == "menunggu_verifikasi" -> {

                tampilkanDialogVerifikasiQris()
            }

            pesanan.status_pesanan.trim().lowercase() ==
                    "menunggu_konfirmasi" -> {

                konfirmasiPesanan()
            }

            pesanan.status_pesanan.trim().lowercase() ==
                    "diproses" -> {

                siapkanPesanan()
            }
        }
    }

    // ==========================================
    // DIALOG VERIFIKASI PEMBAYARAN QRIS
    // ==========================================

    private fun tampilkanDialogVerifikasiQris() {

        val pesanan = pesananSaatIni ?: return

        val dialog = Dialog(this)

        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.dialog_verifikasi_qris)
        dialog.setCancelable(true)

        val nomorPesanan = dialog.findViewById<TextView>(
            R.id.txtDialogNomorPesanan
        )

        val namaKonsumen = dialog.findViewById<TextView>(
            R.id.txtDialogNamaKonsumen
        )

        val totalQris = dialog.findViewById<TextView>(
            R.id.txtDialogTotalQris
        )

        val btnYa = dialog.findViewById<Button>(
            R.id.btnDialogYaVerifikasi
        )

        val btnBatal = dialog.findViewById<Button>(
            R.id.btnDialogBatalVerifikasi
        )

        nomorPesanan.text = pesanan.nomor_pesanan

        namaKonsumen.text =
            pesanan.pengguna?.nama
                ?: pesanan.nama_penerima
                        ?: "-"

        totalQris.text = formatRupiah(pesanan.total_harga)

        btnYa.setOnClickListener {

            dialog.dismiss()

            verifikasiPembayaran(
                aksi = "terima",
                catatan = null
            )
        }

        btnBatal.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()

        dialog.window?.apply {

            setBackgroundDrawableResource(
                android.R.color.transparent
            )

            setLayout(
                (resources.displayMetrics.widthPixels * 0.90).toInt(),
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
    }

    // ==========================================
    // DIALOG PENOLAKAN QRIS
    // ==========================================

    private fun tampilkanDialogPenolakan() {

        val pesanan = pesananSaatIni ?: return

        val metode = pesanan.pembayaran
            ?.metode_pembayaran
            ?.trim()
            ?.lowercase()

        if (metode != "qris") {
            konfirmasiPembayaranTunai()
            return
        }

        val inputCatatan = EditText(this).apply {
            hint = "Masukkan alasan penolakan bukti pembayaran"
            minLines = 3
            setPadding(32, 24, 32, 24)
        }

        AlertDialog.Builder(this)
            .setTitle("Tolak Pembayaran QRIS")
            .setMessage(
                "Berikan alasan agar konsumen dapat memperbaiki bukti pembayaran."
            )
            .setView(inputCatatan)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Tolak Pembayaran") { _, _ ->

                val catatan =
                    inputCatatan.text.toString().trim()

                if (catatan.isBlank()) {

                    tampilkanPesan(
                        "Catatan penolakan wajib diisi."
                    )

                } else {

                    verifikasiPembayaran(
                        aksi = "tolak",
                        catatan = catatan
                    )
                }
            }
            .show()
    }

    // ==========================================
    // VERIFIKASI PEMBAYARAN QRIS
    // ==========================================

    private fun verifikasiPembayaran(
        aksi: String,
        catatan: String? = null
    ) {

        lifecycleScope.launch {

            btnAksiUtama.isEnabled = false
            btnAksiPembayaran.isEnabled = false

            try {

                val request = VerifikasiPembayaranRequest(
                    aksi = aksi,
                    catatan_penolakan = catatan
                )

                val response =
                    ApiClient.apiService.verifikasiPembayaranUmkm(
                        authorization = token,
                        id = idPesanan,
                        request = request
                    )

                val hasil = response.body()

                if (
                    response.isSuccessful &&
                    hasil?.success == true
                ) {

                    tampilkanPesan(hasil.message)
                    ambilDetailPesanan()

                } else {

                    tampilkanPesan(
                        hasil?.message
                            ?: "Verifikasi pembayaran gagal."
                    )
                }

            } catch (e: Exception) {

                tampilkanPesan(
                    "Terjadi kesalahan: ${e.message}"
                )

            } finally {

                btnAksiUtama.isEnabled = true
                btnAksiPembayaran.isEnabled = true
            }
        }
    }

    // ==========================================
    // KONFIRMASI PESANAN
    // ==========================================

    private fun konfirmasiPesanan() {

        jalankanAksi {

            ApiClient.apiService.konfirmasiPesananUmkm(
                authorization = token,
                id = idPesanan
            )
        }
    }

    // ==========================================
    // SIAPKAN PESANAN
    // ==========================================

    private fun siapkanPesanan() {

        jalankanAksi {

            ApiClient.apiService.siapkanPesananUmkm(
                authorization = token,
                id = idPesanan
            )
        }
    }

    // ==========================================
    // KONFIRMASI PEMBAYARAN TUNAI
    // ==========================================

    private fun konfirmasiPembayaranTunai() {

        jalankanAksi {

            ApiClient.apiService.konfirmasiPembayaranTunaiUmkm(
                authorization = token,
                id = idPesanan
            )
        }
    }

    // ==========================================
    // MENJALANKAN AKSI PESANAN
    // ==========================================

    private fun jalankanAksi(
        aksi: suspend () -> retrofit2.Response<*>
    ) {

        lifecycleScope.launch {

            btnAksiUtama.isEnabled = false
            btnAksiPembayaran.isEnabled = false

            try {

                val response = aksi()

                if (response.isSuccessful) {

                    tampilkanPesan(
                        "Tindakan berhasil diproses."
                    )

                    ambilDetailPesanan()

                } else {

                    tampilkanPesan(
                        "Tindakan gagal. HTTP ${response.code()}"
                    )
                }

            } catch (e: Exception) {

                tampilkanPesan(
                    "Terjadi kesalahan: ${e.message}"
                )

            } finally {

                btnAksiUtama.isEnabled = true
                btnAksiPembayaran.isEnabled = true
            }
        }
    }

    // ==========================================
    // FORMAT STATUS
    // ==========================================

    private fun formatStatus(status: String): String {

        return status
            .replace("_", " ")
            .split(" ")
            .joinToString(" ") { kata ->
                kata.replaceFirstChar {
                    it.uppercase()
                }
            }
    }

    // ==========================================
    // FORMAT RUPIAH
    // ==========================================

    private fun formatRupiah(nilai: String?): String {

        val angka = nilai
            ?.replace(",", "")
            ?.toDoubleOrNull()
            ?: 0.0

        return NumberFormat.getCurrencyInstance(
            Locale.forLanguageTag("id-ID")
        ).format(angka)
    }

    // ==========================================
    // PESAN
    // ==========================================

    private fun tampilkanPesan(pesan: String) {

        Toast.makeText(
            this,
            pesan,
            Toast.LENGTH_LONG
        ).show()
    }
}
