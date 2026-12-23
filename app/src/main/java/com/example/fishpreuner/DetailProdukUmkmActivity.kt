package com.example.fishpreuner

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import java.text.NumberFormat
import java.util.Locale

class DetailProdukUmkmActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ID = "id_produk"
        const val EXTRA_NAMA = "nama_produk"
        const val EXTRA_KATEGORI = "kategori"
        const val EXTRA_HARGA = "harga"
        const val EXTRA_FOTO = "foto"
        const val EXTRA_DESKRIPSI = "deskripsi"
        const val EXTRA_STOK_FISIK = "stok_fisik"
        const val EXTRA_STOK_TERSEDIA = "stok_tersedia"
        const val EXTRA_STOK_KEDALUWARSA = "stok_kedaluwarsa"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail_produk_umkm)

        // Komponen tampilan.
        val imgFoto = findViewById<ImageView>(R.id.imgDetailProduk)
        val txtKategori = findViewById<TextView>(R.id.txtDetailKategori)
        val txtStatus = findViewById<TextView>(R.id.txtDetailStatus)
        val txtNama = findViewById<TextView>(R.id.txtDetailNama)
        val txtHarga = findViewById<TextView>(R.id.txtDetailHarga)
        val txtDeskripsi = findViewById<TextView>(R.id.txtDetailDeskripsi)

        val txtStokFisik =
            findViewById<TextView>(R.id.txtDetailStokFisik)

        val txtStokTersedia =
            findViewById<TextView>(R.id.txtDetailStokTersedia)

        val txtStokKedaluwarsa =
            findViewById<TextView>(R.id.txtDetailStokKedaluwarsa)

        // Mengambil data produk dari Intent.
        val idProduk = intent.getLongExtra(EXTRA_ID, -1L)
        val nama = intent.getStringExtra(EXTRA_NAMA) ?: "-"
        val kategori = intent.getStringExtra(EXTRA_KATEGORI) ?: "-"
        val harga = intent.getDoubleExtra(EXTRA_HARGA, 0.0)
        val foto = intent.getStringExtra(EXTRA_FOTO)
        val deskripsi = intent.getStringExtra(EXTRA_DESKRIPSI) ?: "-"

        val stokFisik = intent.getIntExtra(EXTRA_STOK_FISIK, 0)
        val stokTersedia = intent.getIntExtra(EXTRA_STOK_TERSEDIA, 0)
        val stokKedaluwarsa =
            intent.getIntExtra(EXTRA_STOK_KEDALUWARSA, 0)

        // Menampilkan data produk.
        txtKategori.text = kategori
        txtNama.text = nama
        txtDeskripsi.text = deskripsi

        val rupiah = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
        rupiah.maximumFractionDigits = 0
        txtHarga.text = rupiah.format(harga)

        // Menampilkan status produk.
        val tersedia = stokTersedia > 0

        txtStatus.text = if (tersedia) "Tersedia" else "Habis"

        txtStatus.setTextColor(
            if (tersedia) 0xFF087443.toInt()
            else 0xFF64748B.toInt()
        )

        // Menampilkan informasi stok.
        txtStokFisik.text = "Stok Fisik\n${stokFisik} unit"
        txtStokTersedia.text = "Tersedia\n${stokTersedia} unit"
        txtStokKedaluwarsa.text =
            "Kedaluwarsa\n${stokKedaluwarsa} unit"

        // Tombol kembali.
        findViewById<ImageView>(R.id.btnKembaliDetail)
            .setOnClickListener {
                finish()
            }

        // Tombol Edit Produk.
        findViewById<TextView>(R.id.btnEditDetail)
            .setOnClickListener {

                if (idProduk <= 0L) {
                    Toast.makeText(
                        this,
                        "ID produk tidak ditemukan.",
                        Toast.LENGTH_SHORT
                    ).show()

                    return@setOnClickListener
                }

                val intentEdit = Intent(
                    this,
                    EditProdukUmkmActivity::class.java
                ).apply {
                    putExtra(EXTRA_ID, idProduk)
                    putExtra(EXTRA_NAMA, nama)
                    putExtra(EXTRA_KATEGORI, kategori)
                    putExtra(EXTRA_HARGA, harga)
                    putExtra(EXTRA_FOTO, foto)
                    putExtra(EXTRA_DESKRIPSI, deskripsi)
                }

                startActivity(intentEdit)
            }

        // Tombol QR Batch.
        findViewById<Button>(R.id.btnLihatQrBatch)
            .setOnClickListener {
                Toast.makeText(
                    this,
                    "Fitur QR batch belum dihubungkan.",
                    Toast.LENGTH_SHORT
                ).show()
            }

        // Memuat foto produk.
        muatFotoProduk(foto, imgFoto)
    }

    private fun muatFotoProduk(
        foto: String?,
        imageView: ImageView
    ) {
        if (foto.isNullOrBlank()) {
            imageView.setImageResource(R.drawable.ic_upload_foto)
            return
        }

        val alamatFoto = if (
            foto.startsWith("http", ignoreCase = true)
        ) {
            foto
        } else {
            "http://192.168.100.10:8000/storage/${foto.trimStart('/')}"
        }

        Glide.with(this)
            .load(alamatFoto)
            .centerCrop()
            .placeholder(R.drawable.ic_upload_foto)
            .error(R.drawable.ic_upload_foto)
            .into(imageView)
    }
}
