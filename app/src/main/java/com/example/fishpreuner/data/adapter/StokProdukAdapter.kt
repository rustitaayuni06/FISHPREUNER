package com.example.fishpreuner.data.adapter

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.fishpreuner.R
import com.example.fishpreuner.data.remote.dto.ProdukUmkmDto
import java.text.NumberFormat
import java.util.Locale

class StokProdukAdapter(
    private val onKelolaBatchClick: (ProdukUmkmDto) -> Unit,
    private val onHapusClick: (ProdukUmkmDto) -> Unit
) : RecyclerView.Adapter<StokProdukAdapter.StokViewHolder>() {

    private val daftarProduk = mutableListOf<ProdukUmkmDto>()

    class StokViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val imgFotoProduk: ImageView =
            itemView.findViewById(R.id.imgFotoProduk)

        val txtNamaProduk: TextView =
            itemView.findViewById(R.id.txtNamaProduk)

        val txtKategoriHarga: TextView =
            itemView.findViewById(R.id.txtKategoriHarga)

        val txtStatusProduk: TextView =
            itemView.findViewById(R.id.txtStatusProduk)

        val txtStokFisik: TextView =
            itemView.findViewById(R.id.txtStokFisik)

        val txtStokTersedia: TextView =
            itemView.findViewById(R.id.txtStokTersedia)

        val txtStokKedaluwarsa: TextView =
            itemView.findViewById(R.id.txtStokKedaluwarsa)

        val btnKelolaBatch: TextView =
            itemView.findViewById(R.id.btnKelolaBatch)

        val btnHapus: TextView =
            itemView.findViewById(R.id.btnHapusStok)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): StokViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_stok_produk, parent, false)

        return StokViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: StokViewHolder,
        position: Int
    ) {

        val produk = daftarProduk[position]

        holder.txtNamaProduk.text = produk.nama_produk

        val kategori = produk.kategori_produk?.nama_kategori
            ?: "Tanpa kategori"

        val harga = try {
            NumberFormat.getCurrencyInstance(
                Locale("id", "ID")
            ).apply {
                maximumFractionDigits = 0
                minimumFractionDigits = 0
            }.format(produk.harga.toDoubleOrNull() ?: 0.0)
        } catch (e: Exception) {
            "Rp ${produk.harga}"
        }

        holder.txtKategoriHarga.text = "$kategori · $harga"

        // Status produk berdasarkan stok yang tersedia.
        val tersedia = produk.stok_tersedia > 0

        holder.txtStatusProduk.text =
            if (tersedia) "Aktif" else "Habis"

        // Ringkasan stok berasal dari backend.
        holder.txtStokFisik.text =
            "${produk.stok_fisik} pak"

        holder.txtStokTersedia.text =
            "${produk.stok_tersedia} pak"

        holder.txtStokKedaluwarsa.text =
            "${produk.stok_kedaluwarsa} pak"

        // Memuat foto produk dari database Laravel.
        val foto = produk.foto?.trim().orEmpty()

        Glide.with(holder.itemView.context)
            .clear(holder.imgFotoProduk)

        if (foto.isNotBlank()) {
            val urlFoto = buatUrlFoto(foto)

            Glide.with(holder.itemView.context)
                .load(urlFoto)
                .placeholder(R.drawable.ic_produk_24)
                .error(R.drawable.ic_produk_24)
                .centerCrop()
                .into(holder.imgFotoProduk)
        } else {
            holder.imgFotoProduk.setImageResource(
                R.drawable.ic_produk_24
            )
        }

        // Aksi kelola batch dan hapus.
        holder.btnKelolaBatch.setOnClickListener {
            onKelolaBatchClick(produk)
        }

        holder.btnHapus.setOnClickListener {
            onHapusClick(produk)
        }
    }

    private fun buatUrlFoto(foto: String): String {
        val fotoBersih = foto.trim()

        val pathFoto = if (
            fotoBersih.startsWith("http://", ignoreCase = true) ||
            fotoBersih.startsWith("https://", ignoreCase = true)
        ) {
            val uri = Uri.parse(fotoBersih)
            uri.encodedPath.orEmpty()
        } else {
            fotoBersih
        }

        val pathAkhir = when {
            pathFoto.startsWith("/storage/") -> pathFoto
            pathFoto.startsWith("storage/") -> "/$pathFoto"
            pathFoto.startsWith("/produk/") -> "/storage$pathFoto"
            pathFoto.startsWith("produk/") -> "/storage/$pathFoto"
            else -> "/storage/${pathFoto.trimStart('/')}"
        }

        return "http://192.168.100.10:8000$pathAkhir"
    }

    override fun getItemCount(): Int = daftarProduk.size

    fun updateData(dataBaru: List<ProdukUmkmDto>) {
        daftarProduk.clear()
        daftarProduk.addAll(dataBaru)
        notifyDataSetChanged()
    }
}
