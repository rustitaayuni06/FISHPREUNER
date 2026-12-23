package com.example.fishpreuner

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.fishpreuner.core.network.ApiClient
import com.example.fishpreuner.data.adapter.ProdukUmkm
import com.example.fishpreuner.data.adapter.ProdukUmkmAdapter
import com.example.fishpreuner.data.remote.dto.ProdukUmkmDto
import kotlinx.coroutines.launch
import java.util.Locale

class ProdukUmkmActivity : AppCompatActivity() {

    private lateinit var recyclerProduk: RecyclerView
    private lateinit var adapterProduk: ProdukUmkmAdapter
    private lateinit var edtCariProduk: EditText
    private lateinit var txtJumlahProduk: TextView

    private lateinit var btnFilterKategori: TextView
    private lateinit var btnFilterStatus: TextView
    private lateinit var btnFilterUrutan: TextView

    private val daftarProduk = mutableListOf<ProdukUmkm>()

    private var kategoriAktif = "Semua Kategori"
    private var statusAktif = "Semua Status"
    private var urutanAktif = "Terbaru"

    private val daftarKategori =
        mutableListOf("Semua Kategori")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, true)

        window.statusBarColor = Color.rgb(13, 39, 72)

        WindowInsetsControllerCompat(
            window,
            window.decorView
        ).isAppearanceLightStatusBars = false

        setContentView(R.layout.activity_produk_umkm)

        recyclerProduk = findViewById(R.id.recyclerProduk)
        edtCariProduk = findViewById(R.id.edtCariProduk)
        txtJumlahProduk = findViewById(R.id.txtJumlahProduk)

        btnFilterKategori = findViewById(R.id.btnFilterKategori)
        btnFilterStatus = findViewById(R.id.btnFilterStatus)
        btnFilterUrutan = findViewById(R.id.btnFilterUrutan)

        adapterProduk = ProdukUmkmAdapter(
            onEditClick = { produk ->

                val intentEdit = Intent(
                    this,
                    EditProdukUmkmActivity::class.java
                ).apply {

                    putExtra(
                        DetailProdukUmkmActivity.EXTRA_ID,
                        produk.id
                    )

                    putExtra(
                        DetailProdukUmkmActivity.EXTRA_NAMA,
                        produk.namaProduk
                    )

                    putExtra(
                        DetailProdukUmkmActivity.EXTRA_KATEGORI,
                        produk.kategori
                    )

                    putExtra(
                        DetailProdukUmkmActivity.EXTRA_HARGA,
                        produk.harga
                    )

                    putExtra(
                        DetailProdukUmkmActivity.EXTRA_FOTO,
                        produk.foto
                    )

                    putExtra(
                        DetailProdukUmkmActivity.EXTRA_DESKRIPSI,
                        produk.deskripsi
                    )
                }

                startActivity(intentEdit)
            },

            onDeleteClick = { produk ->
                konfirmasiHapus(produk)
            },

            onDetailClick = { produk ->

                val intentBatch = Intent(
                    this,
                    KelolaBatchActivity::class.java
                ).apply {

                    putExtra("id_produk", produk.id)
                    putExtra("nama_produk", produk.namaProduk)
                }

                startActivity(intentBatch)
            }
        )

        recyclerProduk.layoutManager =
            LinearLayoutManager(this)

        recyclerProduk.adapter = adapterProduk

        edtCariProduk.addTextChangedListener(
            object : android.text.TextWatcher {

                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) = Unit

                override fun onTextChanged(
                    s: CharSequence?,
                    start: Int,
                    before: Int,
                    count: Int
                ) {
                    terapkanFilter()
                }

                override fun afterTextChanged(
                    s: android.text.Editable?
                ) = Unit
            }
        )

        btnFilterKategori.setOnClickListener {
            tampilkanPilihanKategori()
        }

        btnFilterStatus.setOnClickListener {
            tampilkanPilihanStatus()
        }

        btnFilterUrutan.setOnClickListener {
            tampilkanPilihanUrutan()
        }

        findViewById<Button>(
            R.id.btnTambahProduk
        ).setOnClickListener {

            startActivity(
                Intent(
                    this,
                    TambahProdukUmkmActivity::class.java
                )
            )
        }

        aturNavigasi()
        muatKategori()
    }

    override fun onResume() {
        super.onResume()
        muatProdukDariApi()
    }

    private fun token(): String? {

        return getSharedPreferences(
            "fishpreuner_session",
            MODE_PRIVATE
        ).getString("access_token", null)
    }

    private fun muatKategori() {

        val accessToken = token()

        if (accessToken.isNullOrBlank()) return

        lifecycleScope.launch {

            try {

                val response =
                    ApiClient.apiService.getKategori(
                        "Bearer $accessToken"
                    )

                if (
                    response.isSuccessful &&
                    response.body()?.success == true
                ) {

                    daftarKategori.clear()
                    daftarKategori.add("Semua Kategori")

                    response.body()?.data.orEmpty().forEach {
                        daftarKategori.add(it.nama_kategori)
                    }

                } else {

                    tampilkanPesan(
                        response.body()?.message
                            ?: "Kategori gagal dimuat"
                    )
                }

            } catch (e: Exception) {

                tampilkanPesan(
                    "Koneksi kategori gagal: ${e.message}"
                )
            }
        }
    }

    private fun muatProdukDariApi() {

        val accessToken = token()

        if (accessToken.isNullOrBlank()) {

            tampilkanPesan(
                "Token tidak ditemukan. Silakan login kembali."
            )

            return
        }

        lifecycleScope.launch {

            try {

                val response =
                    ApiClient.apiService.getProdukSaya(
                        "Bearer $accessToken"
                    )

                if (
                    response.isSuccessful &&
                    response.body()?.success == true
                ) {

                    val dataApi =
                        response.body()?.data.orEmpty()

                    daftarProduk.clear()

                    daftarProduk.addAll(
                        dataApi.map {
                            it.toModelTampilan()
                        }
                    )

                    terapkanFilter()

                } else {

                    tampilkanPesan(
                        response.body()?.message
                            ?: "Produk gagal dimuat"
                    )
                }

            } catch (e: Exception) {

                tampilkanPesan(
                    "Tidak dapat terhubung ke server: ${e.message}"
                )
            }
        }
    }

    private fun ProdukUmkmDto.toModelTampilan(): ProdukUmkm {

        return ProdukUmkm(
            id = id_produk,
            namaProduk = nama_produk,
            kategori = kategori_produk ?.nama_kategori ?: "Tanpa kategori",
            harga = harga.toDoubleOrNull() ?: 0.0,
            foto = foto,
            deskripsi = deskripsi,
            stokFisik = stok_fisik,
            stokTersedia = stok_tersedia,
            stokKedaluwarsa = stok_kedaluwarsa
        )
    }

    private fun tampilkanPilihanKategori() {

        val pilihan = daftarKategori.toTypedArray()

        AlertDialog.Builder(this)
            .setTitle("Filter Kategori")
            .setItems(pilihan) { _, index ->

                kategoriAktif = pilihan[index]

                btnFilterKategori.text =
                    if (kategoriAktif == "Semua Kategori") {
                        "Kategori ▾"
                    } else {
                        "$kategoriAktif ▾"
                    }

                terapkanFilter()
            }
            .show()
    }

    private fun tampilkanPilihanStatus() {

        val pilihan = arrayOf(
            "Semua Status",
            "Tersedia",
            "Habis"
        )

        AlertDialog.Builder(this)
            .setTitle("Filter Status")
            .setItems(pilihan) { _, index ->

                statusAktif = pilihan[index]

                btnFilterStatus.text =
                    if (statusAktif == "Semua Status") {
                        "Status ▾"
                    } else {
                        "$statusAktif ▾"
                    }

                terapkanFilter()
            }
            .show()
    }

    private fun tampilkanPilihanUrutan() {

        val pilihan = arrayOf(
            "Terbaru",
            "Nama A-Z",
            "Harga Terendah",
            "Harga Tertinggi"
        )

        AlertDialog.Builder(this)
            .setTitle("Urutkan Produk")
            .setItems(pilihan) { _, index ->

                urutanAktif = pilihan[index]

                btnFilterUrutan.text =
                    "$urutanAktif ▾"

                terapkanFilter()
            }
            .show()
    }

    private fun terapkanFilter() {

        val kataKunci = edtCariProduk.text
            .toString()
            .trim()
            .lowercase(Locale.ROOT)

        val hasil = daftarProduk.filter { produk ->

            val cocokNama = produk.namaProduk
                .lowercase(Locale.ROOT)
                .contains(kataKunci)

            val cocokKategori =
                kategoriAktif == "Semua Kategori" ||
                        produk.kategori == kategoriAktif

            val cocokStatus = when (statusAktif) {
                "Tersedia" -> produk.stokTersedia > 0
                "Habis" -> produk.stokTersedia <= 0
                else -> true
            }

            cocokNama && cocokKategori && cocokStatus

        }.toMutableList()

        when (urutanAktif) {

            "Nama A-Z" ->
                hasil.sortBy {
                    it.namaProduk.lowercase(Locale.ROOT)
                }

            "Harga Terendah" ->
                hasil.sortBy {
                    it.harga
                }

            "Harga Tertinggi" ->
                hasil.sortByDescending {
                    it.harga
                }

            else ->
                hasil.sortByDescending {
                    it.id
                }
        }

        adapterProduk.updateData(hasil)

        txtJumlahProduk.text =
            "Menampilkan ${hasil.size} produk"
    }

    private fun konfirmasiHapus(produk: ProdukUmkm) {

        AlertDialog.Builder(this)
            .setTitle("Hapus Produk")
            .setMessage(
                "Yakin ingin menghapus ${produk.namaProduk}?"
            )
            .setNegativeButton("Batal", null)
            .setPositiveButton("Hapus") { _, _ ->

                hapusProdukDariApi(produk)
            }
            .show()
    }

    private fun hapusProdukDariApi(produk: ProdukUmkm) {

        val accessToken = token()

        if (accessToken.isNullOrBlank()) {

            tampilkanPesan(
                "Token tidak ditemukan. Silakan login kembali."
            )

            return
        }

        lifecycleScope.launch {

            try {

                val response =
                    ApiClient.apiService.hapusProduk(
                        authorization = "Bearer $accessToken",
                        id = produk.id
                    )

                if (
                    response.isSuccessful &&
                    response.body()?.success == true
                ) {

                    tampilkanPesan(
                        response.body()?.message
                            ?: "Produk dihapus"
                    )

                    muatProdukDariApi()

                } else {

                    val pesan =
                        response.body()?.message
                            ?: if (response.code() == 409) {
                                "Produk masih memiliki data terkait."
                            } else {
                                "Produk gagal dihapus (HTTP ${response.code()})."
                            }

                    tampilkanPesan(pesan)
                }

            } catch (e: Exception) {

                tampilkanPesan(
                    "Penghapusan gagal: ${e.message}"
                )
            }
        }
    }

    private fun tampilkanPesan(pesan: String) {

        Toast.makeText(
            this,
            pesan,
            Toast.LENGTH_LONG
        ).show()
    }

    private fun aturNavigasi() {

        findViewById<View>(R.id.navBeranda).setOnClickListener {
            bukaHalaman(DashboardUmkmActivity::class.java)
        }

        findViewById<View>(R.id.navProduk).setOnClickListener {
            // Sudah berada di halaman Produk.
        }

        findViewById<View>(R.id.navPesanan).setOnClickListener {
            bukaHalaman(PesananUmkmActivity::class.java)
        }

        findViewById<View>(R.id.navStok).setOnClickListener {
            bukaHalaman(StokUmkmActivity::class.java)
        }

        findViewById<View>(R.id.navProfil).setOnClickListener {
            bukaHalaman(ProfilUmkmActivity::class.java)
        }
    }

    private fun bukaHalaman(halaman: Class<*>) {

        val intent = Intent(this, halaman)

        startActivity(intent)

        finish()
    }
}
