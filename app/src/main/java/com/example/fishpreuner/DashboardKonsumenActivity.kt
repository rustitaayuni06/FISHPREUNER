package com.example.fishpreuner

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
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
import kotlinx.coroutines.launch

class DashboardKonsumenActivity : AppCompatActivity() {

    private lateinit var rvKategori: RecyclerView
    private lateinit var rvProduk: RecyclerView
    private lateinit var rvUmkm: RecyclerView
    private lateinit var rvRekomendasi: RecyclerView

    private var accessToken: String = ""

    private var adapterProduk: ProdukKonsumenAdapter? = null

    private var daftarProdukDashboard: List<ProdukDto> = emptyList()
    private var daftarUmkmDashboard: List<UmkmTerdekatDto> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard_konsumen)

        val prefs = getSharedPreferences(
            "fishpreuner_session",
            MODE_PRIVATE
        )

        accessToken = prefs.getString("access_token", "") ?: ""

        // Menghubungkan RecyclerView.
        rvKategori = findViewById(R.id.rvKategoriKonsumen)
        rvProduk = findViewById(R.id.rvProdukKonsumen)
        rvUmkm = findViewById(R.id.rvUmkmTerdekat)
        rvRekomendasi = findViewById(R.id.rvRekomendasiKonsumen)

        // Kategori horizontal.
        rvKategori.layoutManager = LinearLayoutManager(
            this,
            LinearLayoutManager.HORIZONTAL,
            false
        )

        // Produk dua kolom.
        rvProduk.layoutManager = GridLayoutManager(this, 2)

        // UMKM vertikal.
        rvUmkm.layoutManager = LinearLayoutManager(
            this,
            LinearLayoutManager.VERTICAL,
            false
        )

        // Rekomendasi vertikal.
        rvRekomendasi.layoutManager = LinearLayoutManager(
            this,
            LinearLayoutManager.VERTICAL,
            false
        )

        rvKategori.isNestedScrollingEnabled = false
        rvProduk.isNestedScrollingEnabled = false
        rvUmkm.isNestedScrollingEnabled = false
        rvRekomendasi.isNestedScrollingEnabled = false

        // Navigasi ke halaman profil konsumen.
        findViewById<TextView>(R.id.navProfilKonsumen)
            .setOnClickListener {
                startActivity(
                    Intent(
                        this,
                        ProfilKonsumenActivity::class.java
                    )
                )
            }

        if (accessToken.isEmpty()) {
            Toast.makeText(
                this,
                "Silakan login kembali",
                Toast.LENGTH_SHORT
            ).show()

            finish()
            return
        }

        // Mengambil data dari API.
        ambilKategori()
        ambilProduk()
        ambilUmkmTerdekat()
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
                    val daftarKategori = kategori.toMutableList()

                    if (daftarKategori.none {
                            it.nama_kategori.equals(
                                "Semua",
                                ignoreCase = true
                            )
                        }) {

                        daftarKategori.add(
                            KategoriDto(
                                id_kategori = -1L,
                                nama_kategori = "Semua"
                            )
                        )
                    }

                    rvKategori.adapter = KategoriAdapter(daftarKategori)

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
    // MENGAMBIL PRODUK
    // =====================================

    private fun ambilProduk() {
        lifecycleScope.launch {
            try {
                val response = ApiClient.apiService.getProduk(
                    "Bearer $accessToken"
                )

                if (response.isSuccessful) {

                    daftarProdukDashboard =
                        response.body()?.data.orEmpty()

                    adapterProduk = ProdukKonsumenAdapter(
                        daftarProdukDashboard
                    )

                    rvProduk.adapter = adapterProduk

                    // Memperbarui rekomendasi.
                    tampilkanRekomendasi()

                    // Memasukkan data UMKM jika sudah tersedia.
                    adapterProduk?.updateUmkm(daftarUmkmDashboard)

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

                    // Menampilkan daftar UMKM.
                    rvUmkm.adapter = UmkmTerdekatAdapter(
                        daftarUmkmDashboard
                    )

                    // Memperbarui informasi UMKM pada kartu produk.
                    adapterProduk?.updateUmkm(daftarUmkmDashboard)

                    // Memperbarui rekomendasi setelah data UMKM tersedia.
                    tampilkanRekomendasi()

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

    private fun tampilkanRekomendasi() {

        // Mengambil maksimal lima produk yang memiliki kode QR.
        val produkRekomendasi = daftarProdukDashboard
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
                Toast.makeText(
                    this@DashboardKonsumenActivity,
                    "Kategori: ${kategori.nama_kategori}",
                    Toast.LENGTH_SHORT
                ).show()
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
                    dp(12),
                    dp(12),
                    dp(12),
                    dp(12)
                )

                layoutParams = RecyclerView.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    bottomMargin = dp(10)
                }

                background = GradientDrawable().apply {
                    setColor(Color.WHITE)
                    cornerRadius = dp(14).toFloat()
                    setStroke(
                        dp(1),
                        Color.rgb(226, 230, 236)
                    )
                }
            }

            val imgIkon = ImageView(parent.context).apply {
                layoutParams = LinearLayout.LayoutParams(
                    dp(48),
                    dp(48)
                )

                setImageResource(R.drawable.ic_produk_24)
                scaleType = ImageView.ScaleType.FIT_CENTER
                setColorFilter(Color.rgb(23, 43, 69))

                background = GradientDrawable().apply {
                    setColor(Color.rgb(239, 244, 250))
                    cornerRadius = dp(12).toFloat()
                }

                setPadding(
                    dp(10),
                    dp(10),
                    dp(10),
                    dp(10)
                )
            }

            val infoLayout = LinearLayout(parent.context).apply {
                orientation = LinearLayout.VERTICAL

                layoutParams = LinearLayout.LayoutParams(
                    0,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    1f
                ).apply {
                    marginStart = dp(12)
                }
            }

            val tvNama = TextView(parent.context).apply {
                textSize = 14f
                setTextColor(Color.rgb(23, 43, 69))
                setTypeface(null, Typeface.BOLD)
                maxLines = 1
            }

            val tvAlamat = TextView(parent.context).apply {
                textSize = 11f
                setTextColor(Color.rgb(110, 119, 132))
                maxLines = 2

                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    topMargin = dp(5)
                }
            }

            infoLayout.addView(tvNama)
            infoLayout.addView(tvAlamat)

            val tvJarak = TextView(parent.context).apply {
                textSize = 10f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.rgb(25, 105, 75))
                gravity = Gravity.CENTER

                setPadding(
                    dp(8),
                    dp(6),
                    dp(8),
                    dp(6)
                )

                background = GradientDrawable().apply {
                    setColor(Color.rgb(226, 246, 236))
                    cornerRadius = dp(20).toFloat()
                }
            }

            container.addView(imgIkon)
            container.addView(infoLayout)
            container.addView(tvJarak)

            return ViewHolder(
                container,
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

            holder.tvJarak.text =
                "${umkm.jarak_km} km"

            holder.container.setOnClickListener {
                Toast.makeText(
                    this@DashboardKonsumenActivity,
                    "UMKM: ${umkm.nama_usaha}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        override fun getItemCount(): Int = daftar.size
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
