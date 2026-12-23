package com.example.fishpreuner

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.fishpreuner.core.network.ApiClient
import com.example.fishpreuner.data.adapter.ProdukKonsumenAdapter
import com.example.fishpreuner.data.remote.dto.KategoriDto
import com.example.fishpreuner.data.remote.dto.ProdukDto
import com.example.fishpreuner.data.remote.dto.UmkmTerdekatDto
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

class DashboardKonsumenActivity : AppCompatActivity() {

    private lateinit var rvKategori: RecyclerView
    private lateinit var rvProduk: RecyclerView
    private lateinit var rvUmkm: RecyclerView
    private lateinit var rvRekomendasi: RecyclerView
    private lateinit var etCariProduk: EditText
    private lateinit var btnSemuaProduk: TextView

    private var accessToken: String = ""

    private var adapterProduk: ProdukKonsumenAdapter? = null

    private var daftarProdukDashboard: List<ProdukDto> = emptyList()
    private var daftarUmkmDashboard: List<UmkmTerdekatDto> = emptyList()
    private var daftarKategori: List<KategoriDto> = emptyList()

    private var pencarianJob: Job? = null
    private var permintaanProdukJob: Job? = null

    private var kategoriTerpilih: Long? = null
    private var pengurutanTerpilih: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard_konsumen)

        val prefs = getSharedPreferences(
            "fishpreuner_session",
            MODE_PRIVATE
        )

        accessToken = prefs.getString("access_token", "") ?: ""

        rvKategori = findViewById(R.id.rvKategoriKonsumen)
        rvProduk = findViewById(R.id.rvProdukKonsumen)
        rvUmkm = findViewById(R.id.rvUmkmTerdekat)
        rvRekomendasi = findViewById(R.id.rvRekomendasiKonsumen)

        etCariProduk = findViewById(R.id.etCariProduk)
        btnSemuaProduk = findViewById(R.id.btnSemuaProduk)

        rvKategori.layoutManager = LinearLayoutManager(
            this,
            LinearLayoutManager.HORIZONTAL,
            false
        )

        rvProduk.layoutManager = GridLayoutManager(this, 2)

        rvUmkm.layoutManager = LinearLayoutManager(
            this,
            LinearLayoutManager.VERTICAL,
            false
        )

        rvRekomendasi.layoutManager = LinearLayoutManager(
            this,
            LinearLayoutManager.VERTICAL,
            false
        )

        rvKategori.isNestedScrollingEnabled = false
        rvProduk.isNestedScrollingEnabled = false
        rvUmkm.isNestedScrollingEnabled = false
        rvRekomendasi.isNestedScrollingEnabled = false

        // =====================================
        // NAVIGASI BAWAH KONSUMEN
        // =====================================

        // NAVIGASI BERANDA
        findViewById<TextView>(R.id.navBerandaKonsumen)
            .setOnClickListener {
                // Sudah berada di halaman Dashboard
            }

        // NAVIGASI JELAJAHI
        findViewById<TextView>(R.id.navJelajahiKonsumen)
            .setOnClickListener {
                bukaHalaman(JelajahiKonsumenActivity::class.java)
            }

        // NAVIGASI KERANJANG
        findViewById<TextView>(R.id.navKeranjangKonsumen)
            .setOnClickListener {
                bukaHalaman(KeranjangKonsumenActivity::class.java)
            }

        // NAVIGASI PESANAN
        findViewById<TextView>(R.id.navPesananKonsumen)
            .setOnClickListener {
                bukaHalaman(PesananKonsumenActivity::class.java)
            }

        // NAVIGASI PROFIL
        findViewById<TextView>(R.id.navProfilKonsumen)
            .setOnClickListener {
                bukaHalaman(ProfilKonsumenActivity::class.java)
            }

        // TOMBOL PENGURUTAN PRODUK
        btnSemuaProduk.setOnClickListener {
            tampilkanMenuPengurutan(it)
        }

        // PENCARIAN PRODUK
        etCariProduk.addTextChangedListener(
            object : android.text.TextWatcher {

                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) {}

                override fun onTextChanged(
                    s: CharSequence?,
                    start: Int,
                    before: Int,
                    count: Int
                ) {
                    pencarianJob?.cancel()

                    val keyword = s.toString().trim()

                    pencarianJob = lifecycleScope.launch {
                        delay(500)

                        if (keyword.length >= 2) {
                            cariProduk(keyword)
                        } else if (keyword.isEmpty()) {
                            kategoriTerpilih = null
                            pengurutanTerpilih = null
                            ambilProduk()
                        }
                    }
                }

                override fun afterTextChanged(
                    s: android.text.Editable?
                ) {}
            }
        )

        if (accessToken.isEmpty()) {
            Toast.makeText(
                this,
                "Silakan login kembali",
                Toast.LENGTH_SHORT
            ).show()

            finish()
            return
        }

        ambilKategori()
        ambilProduk()
        ambilUmkmTerdekat()
    }

    // =====================================
    // FUNGSI NAVIGASI HALAMAN
    // =====================================

    private fun bukaHalaman(halaman: Class<*>) {
        if (this::class.java == halaman) {
            return
        }

        val intent = Intent(this, halaman).apply {
            addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
        }

        startActivity(intent)
    }

    // =====================================
    // MENGAMBIL KATEGORI
    // =====================================

    private fun ambilKategori() {
        lifecycleScope.launch {
            try {
                val response = ApiClient.apiService.getKategori(
                    "Bearer $accessToken"
                )

                if (response.isSuccessful) {

                    val kategori = response.body()?.data.orEmpty()
                    val daftar = kategori.toMutableList()

                    if (daftar.none {
                            it.nama_kategori.equals(
                                "Semua",
                                ignoreCase = true
                            )
                        }) {

                        daftar.add(
                            0,
                            KategoriDto(
                                id_kategori = -1L,
                                nama_kategori = "Semua"
                            )
                        )
                    }

                    daftarKategori = daftar
                    rvKategori.adapter = KategoriAdapter(daftar)

                } else {
                    Toast.makeText(
                        this@DashboardKonsumenActivity,
                        "Gagal mengambil kategori: ${response.code()}",
                        Toast.LENGTH_SHORT
                    ).show()
                }

            } catch (e: Exception) {
                Toast.makeText(
                    this@DashboardKonsumenActivity,
                    "Koneksi kategori gagal: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    // =====================================
    // MENGAMBIL SEMUA PRODUK
    // =====================================

    private fun ambilProduk() {
        permintaanProdukJob?.cancel()

        permintaanProdukJob = lifecycleScope.launch {
            try {
                val response = ApiClient.apiService.getProduk(
                    "Bearer $accessToken"
                )

                if (response.isSuccessful) {

                    daftarProdukDashboard =
                        response.body()?.data.orEmpty()

                    tampilkanProduk(daftarProdukDashboard)

                } else {
                    Toast.makeText(
                        this@DashboardKonsumenActivity,
                        "Gagal mengambil produk: ${response.code()}",
                        Toast.LENGTH_SHORT
                    ).show()
                }

            } catch (e: Exception) {
                Toast.makeText(
                    this@DashboardKonsumenActivity,
                    "Koneksi produk gagal: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    // =====================================
    // MENAMPILKAN PRODUK
    // =====================================

    private fun tampilkanProduk(daftar: List<ProdukDto>) {

        adapterProduk = ProdukKonsumenAdapter(daftar)

        rvProduk.adapter = adapterProduk

        adapterProduk?.updateUmkm(daftarUmkmDashboard)

        tampilkanRekomendasi(daftar)
    }

    // =====================================
    // PENCARIAN PRODUK
    // =====================================

    private fun cariProduk(keyword: String) {
        permintaanProdukJob?.cancel()

        permintaanProdukJob = lifecycleScope.launch {
            try {
                val response = ApiClient.apiService.cariProduk(
                    authorization = "Bearer $accessToken",
                    keyword = keyword
                )

                if (response.isSuccessful) {

                    val hasil = response.body()?.data?.data.orEmpty()

                    tampilkanProduk(hasil)

                    if (hasil.isEmpty()) {
                        Toast.makeText(
                            this@DashboardKonsumenActivity,
                            "Produk tidak ditemukan",
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                } else {
                    Toast.makeText(
                        this@DashboardKonsumenActivity,
                        "Pencarian gagal: ${response.code()}",
                        Toast.LENGTH_SHORT
                    ).show()
                }

            } catch (e: Exception) {
                Toast.makeText(
                    this@DashboardKonsumenActivity,
                    "Pencarian gagal: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    // =====================================
    // FILTER KATEGORI
    // =====================================

    private fun filterProdukKategori(idKategori: Long?) {
        permintaanProdukJob?.cancel()

        kategoriTerpilih = idKategori
        pengurutanTerpilih = null

        permintaanProdukJob = lifecycleScope.launch {
            try {
                val response = ApiClient.apiService.filterProduk(
                    authorization = "Bearer $accessToken",
                    idKategori = idKategori
                )

                if (response.isSuccessful) {

                    val hasil = response.body()?.data?.data.orEmpty()

                    tampilkanProduk(hasil)

                    if (hasil.isEmpty()) {
                        Toast.makeText(
                            this@DashboardKonsumenActivity,
                            "Belum ada produk dalam kategori ini",
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                } else {
                    Toast.makeText(
                        this@DashboardKonsumenActivity,
                        "Filter gagal: ${response.code()}",
                        Toast.LENGTH_SHORT
                    ).show()
                }

            } catch (e: Exception) {
                Toast.makeText(
                    this@DashboardKonsumenActivity,
                    "Filter kategori gagal: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    // =====================================
    // MENU PENGURUTAN
    // =====================================

    private fun tampilkanMenuPengurutan(view: View) {

        val popupMenu = PopupMenu(this, view)

        popupMenu.menu.add(0, 1, 0, "Semua Produk")
        popupMenu.menu.add(0, 2, 1, "Harga Terendah")
        popupMenu.menu.add(0, 3, 2, "Harga Tertinggi")
        popupMenu.menu.add(0, 4, 3, "Produk Terbaru")
        popupMenu.menu.add(0, 5, 4, "Nama A-Z")

        popupMenu.setOnMenuItemClickListener { item ->

            when (item.itemId) {

                1 -> {
                    kategoriTerpilih = null
                    pengurutanTerpilih = null
                    etCariProduk.text.clear()
                    ambilProduk()
                }

                2 -> urutkanProduk("harga_terendah")
                3 -> urutkanProduk("harga_tertinggi")
                4 -> urutkanProduk("terbaru")
                5 -> urutkanProduk("nama_az")
            }

            true
        }

        popupMenu.show()
    }

    // =====================================
    // PENGURUTAN PRODUK
    // =====================================

    private fun urutkanProduk(sortBy: String) {
        permintaanProdukJob?.cancel()

        pengurutanTerpilih = sortBy

        permintaanProdukJob = lifecycleScope.launch {
            try {
                val response = ApiClient.apiService.urutkanProduk(
                    authorization = "Bearer $accessToken",
                    sortBy = sortBy
                )

                if (response.isSuccessful) {

                    val hasil = response.body()?.data?.data.orEmpty()

                    tampilkanProduk(hasil)

                    if (hasil.isEmpty()) {
                        Toast.makeText(
                            this@DashboardKonsumenActivity,
                            "Tidak ada produk tersedia",
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                } else {
                    Toast.makeText(
                        this@DashboardKonsumenActivity,
                        "Pengurutan gagal: ${response.code()}",
                        Toast.LENGTH_SHORT
                    ).show()
                }

            } catch (e: Exception) {
                Toast.makeText(
                    this@DashboardKonsumenActivity,
                    "Pengurutan gagal: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    // =====================================
    // MENGAMBIL UMKM TERDEKAT
    // =====================================

    private fun ambilUmkmTerdekat() {
        lifecycleScope.launch {
            try {
                val response = ApiClient.apiService.getUmkmTerdekat(
                    authorization = "Bearer $accessToken",
                    radius = 5
                )

                if (response.isSuccessful) {

                    val data = response.body()?.data

                    daftarUmkmDashboard = data?.umkm.orEmpty()

                    rvUmkm.adapter = UmkmTerdekatAdapter(
                        daftarUmkmDashboard
                    )

                    adapterProduk?.updateUmkm(daftarUmkmDashboard)

                    tampilkanRekomendasi(daftarProdukDashboard)

                    if (daftarUmkmDashboard.isEmpty()) {
                        Toast.makeText(
                            this@DashboardKonsumenActivity,
                            "Belum ada UMKM dalam radius ${data?.radius_km ?: 5} km",
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                } else {

                    val pesan = when (response.code()) {
                        401 -> "Sesi login berakhir. Silakan login kembali."
                        403 -> "Akun tidak memiliki akses UMKM terdekat."
                        422 -> "Lokasi konsumen belum tersedia. Perbarui lokasi GPS."
                        else -> "Gagal mengambil UMKM: ${response.code()}"
                    }

                    Toast.makeText(
                        this@DashboardKonsumenActivity,
                        pesan,
                        Toast.LENGTH_LONG
                    ).show()
                }

            } catch (e: Exception) {
                Toast.makeText(
                    this@DashboardKonsumenActivity,
                    "Koneksi UMKM gagal: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    // =====================================
    // MENAMPILKAN REKOMENDASI
    // =====================================

    private fun tampilkanRekomendasi(
        sumberProduk: List<ProdukDto> = daftarProdukDashboard
    ) {

        val produkRekomendasi = sumberProduk
            .filter { !it.kode_qr.isNullOrBlank() }
            .take(5)

        rvRekomendasi.adapter = RekomendasiAdapter(
            produkRekomendasi,
            daftarUmkmDashboard
        )
    }

    // =====================================
    // ADAPTER KATEGORI
    // =====================================

    private inner class KategoriAdapter(
        private val daftar: List<KategoriDto>
    ) : RecyclerView.Adapter<KategoriAdapter.ViewHolder>() {

        inner class ViewHolder(
            val container: LinearLayout,
            val imgIkon: ImageView,
            val tvNama: TextView
        ) : RecyclerView.ViewHolder(container)

        override fun onCreateViewHolder(
            parent: ViewGroup,
            viewType: Int
        ): ViewHolder {

            val container = LinearLayout(parent.context).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER

                setPadding(
                    dp(5),
                    dp(5),
                    dp(5),
                    dp(5)
                )

                layoutParams = RecyclerView.LayoutParams(
                    dp(78),
                    dp(64)
                ).apply {
                    marginEnd = dp(8)
                }

                background = GradientDrawable().apply {
                    setColor(Color.WHITE)
                    cornerRadius = dp(12).toFloat()
                    setStroke(
                        dp(1),
                        Color.rgb(224, 227, 232)
                    )
                }
            }

            val imgIkon = ImageView(parent.context).apply {
                layoutParams = LinearLayout.LayoutParams(
                    dp(23),
                    dp(23)
                )

                scaleType = ImageView.ScaleType.FIT_CENTER
                setImageResource(R.drawable.ic_produk_24)
                setColorFilter(Color.rgb(23, 43, 69))
            }

            val tvNama = TextView(parent.context).apply {
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    topMargin = dp(4)
                }

                gravity = Gravity.CENTER
                textSize = 10f
                setTextColor(Color.rgb(23, 43, 69))
                maxLines = 1
            }

            container.addView(imgIkon)
            container.addView(tvNama)

            return ViewHolder(
                container,
                imgIkon,
                tvNama
            )
        }

        override fun onBindViewHolder(
            holder: ViewHolder,
            position: Int
        ) {
            val kategori = daftar[position]

            holder.tvNama.text = kategori.nama_kategori

            holder.imgIkon.setImageResource(
                R.drawable.ic_produk_24
            )

            holder.container.setOnClickListener {

                etCariProduk.text.clear()

                val id = if (kategori.id_kategori == -1L) {
                    null
                } else {
                    kategori.id_kategori
                }

                filterProdukKategori(id)
            }
        }

        override fun getItemCount(): Int = daftar.size
    }

    // =====================================
    // ADAPTER UMKM TERDEKAT
    // =====================================

    private inner class UmkmTerdekatAdapter(
        private val daftar: List<UmkmTerdekatDto>
    ) : RecyclerView.Adapter<UmkmTerdekatAdapter.ViewHolder>() {

        inner class ViewHolder(
            val container: LinearLayout,
            val tvIkon: TextView,
            val tvNama: TextView,
            val tvAlamat: TextView,
            val tvJarak: TextView
        ) : RecyclerView.ViewHolder(container)

        override fun onCreateViewHolder(
            parent: ViewGroup,
            viewType: Int
        ): ViewHolder {

            val container = LinearLayout(parent.context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL

                setPadding(
                    dp(11),
                    dp(10),
                    dp(12),
                    dp(10)
                )

                layoutParams = RecyclerView.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    dp(66)
                ).apply {
                    bottomMargin = dp(9)
                }

                background = GradientDrawable().apply {
                    setColor(Color.WHITE)
                    cornerRadius = dp(16).toFloat()
                    setStroke(
                        dp(1),
                        Color.rgb(225, 228, 234)
                    )
                }
            }

            val tvIkon = TextView(parent.context).apply {
                layoutParams = LinearLayout.LayoutParams(
                    dp(42),
                    dp(42)
                )

                text = "▤"
                textSize = 25f
                gravity = Gravity.CENTER
                setTextColor(Color.rgb(23, 59, 91))

                background = GradientDrawable().apply {
                    setColor(Color.rgb(220, 232, 251))
                    cornerRadius = dp(11).toFloat()
                }
            }

            val infoLayout = LinearLayout(parent.context).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER_VERTICAL

                layoutParams = LinearLayout.LayoutParams(
                    0,
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    1f
                ).apply {
                    marginStart = dp(12)
                    marginEnd = dp(8)
                }
            }

            val tvNama = TextView(parent.context).apply {
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )

                textSize = 13f
                setTextColor(Color.rgb(35, 42, 52))
                setTypeface(null, Typeface.BOLD)
                maxLines = 1
            }

            val tvAlamat = TextView(parent.context).apply {
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    topMargin = dp(3)
                }

                textSize = 10f
                setTextColor(Color.rgb(105, 112, 122))
                maxLines = 1
            }

            infoLayout.addView(tvNama)
            infoLayout.addView(tvAlamat)

            val tvJarak = TextView(parent.context).apply {
                textSize = 10f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.rgb(22, 116, 91))
                gravity = Gravity.CENTER

                setPadding(
                    dp(9),
                    dp(6),
                    dp(9),
                    dp(6)
                )

                background = GradientDrawable().apply {
                    setColor(Color.rgb(211, 250, 240))
                    cornerRadius = dp(20).toFloat()
                }
            }

            container.addView(tvIkon)
            container.addView(infoLayout)
            container.addView(tvJarak)

            return ViewHolder(
                container,
                tvIkon,
                tvNama,
                tvAlamat,
                tvJarak
            )
        }

        override fun onBindViewHolder(
            holder: ViewHolder,
            position: Int
        ) {

            val umkm = daftar[position]

            holder.tvNama.text = umkm.nama_usaha

            holder.tvAlamat.text =
                umkm.alamat ?: "Alamat belum tersedia"

            holder.tvJarak.text = String.format(
                Locale("id", "ID"),
                "%.1f km",
                umkm.jarak_km
            )

            holder.container.setOnClickListener {
                Toast.makeText(
                    this@DashboardKonsumenActivity,
                    "UMKM: ${umkm.nama_usaha}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        override fun getItemCount(): Int {
            return daftar.size
        }
    }

    // =====================================
    // ADAPTER REKOMENDASI
    // =====================================

    private inner class RekomendasiAdapter(
        private val daftar: List<ProdukDto>,
        private val daftarUmkm: List<UmkmTerdekatDto>
    ) : RecyclerView.Adapter<RekomendasiAdapter.ViewHolder>() {

        inner class ViewHolder(
            val container: LinearLayout,
            val tvNama: TextView,
            val tvInfo: TextView,
            val tvHarga: TextView
        ) : RecyclerView.ViewHolder(container)

        override fun onCreateViewHolder(
            parent: ViewGroup,
            viewType: Int
        ): ViewHolder {

            val container = LinearLayout(parent.context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL

                setPadding(
                    dp(14),
                    dp(14),
                    dp(12),
                    dp(14)
                )

                layoutParams = RecyclerView.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    bottomMargin = dp(10)
                }

                background = GradientDrawable().apply {
                    setColor(Color.WHITE)
                    cornerRadius = dp(16).toFloat()
                    setStroke(
                        dp(1),
                        Color.rgb(225, 228, 233)
                    )
                }
            }

            val info = LinearLayout(parent.context).apply {
                orientation = LinearLayout.VERTICAL

                layoutParams = LinearLayout.LayoutParams(
                    0,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    1f
                )
            }

            val tvNama = TextView(parent.context).apply {
                textSize = 14f
                setTextColor(Color.rgb(38, 50, 56))
                setTypeface(null, Typeface.BOLD)
                maxLines = 1
            }

            val tvInfo = TextView(parent.context).apply {
                textSize = 11f
                setTextColor(Color.rgb(110, 119, 132))
                maxLines = 2

                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    topMargin = dp(4)
                }
            }

            val tvHarga = TextView(parent.context).apply {
                textSize = 12f
                setTextColor(Color.rgb(8, 126, 117))
                setTypeface(null, Typeface.BOLD)

                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    topMargin = dp(3)
                }
            }

            info.addView(tvNama)
            info.addView(tvInfo)
            info.addView(tvHarga)

            val panah = TextView(parent.context).apply {
                text = "›"
                textSize = 30f
                setTextColor(Color.rgb(23, 43, 69))
                gravity = Gravity.CENTER

                layoutParams = LinearLayout.LayoutParams(
                    dp(25),
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            }

            container.addView(info)
            container.addView(panah)

            return ViewHolder(
                container,
                tvNama,
                tvInfo,
                tvHarga
            )
        }

        override fun onBindViewHolder(
            holder: ViewHolder,
            position: Int
        ) {
            val produk = daftar[position]

            val umkm = daftarUmkm.firstOrNull {
                it.id_umkm == produk.id_umkm
            }

            holder.tvNama.text = produk.nama_produk

            val namaUmkm = umkm?.nama_usaha ?: "UMKM"

            val jarak = umkm?.let {
                "${it.jarak_km} km"
            } ?: "Jarak tidak tersedia"

            val statusQr = if (!produk.kode_qr.isNullOrBlank()) {
                "Kode QR tersedia"
            } else {
                "Kode QR belum tersedia"
            }

            holder.tvInfo.text =
                "$namaUmkm • $statusQr • $jarak"

            holder.tvHarga.text =
                "Rp ${produk.harga}"

            holder.container.setOnClickListener {
                Toast.makeText(
                    this@DashboardKonsumenActivity,
                    "Rekomendasi: ${produk.nama_produk}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        override fun getItemCount(): Int = daftar.size
    }

    // =====================================
    // KONVERSI DP KE PIXEL
    // =====================================

    private fun dp(nilai: Int): Int {
        return (
                nilai * resources.displayMetrics.density
                ).toInt()
    }
}