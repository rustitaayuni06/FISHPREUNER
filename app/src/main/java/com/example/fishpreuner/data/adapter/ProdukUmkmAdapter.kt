package com.example.fishpreuner.data.adapter

import android.graphics.Color
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.fishpreuner.R
import java.text.NumberFormat
import java.util.Locale

data class ProdukUmkm(
    val id: Long,
    val namaProduk: String,
    val kategori: String,
    val harga: Double,
    val foto: String?,
    val deskripsi: String?,
    val stokFisik: Int,
    val stokTersedia: Int,
    val stokKedaluwarsa: Int
)

class ProdukUmkmAdapter(
    private val onEditClick: (ProdukUmkm) -> Unit,
    private val onDeleteClick: (ProdukUmkm) -> Unit,
    private val onDetailClick: (ProdukUmkm) -> Unit = {}
) : RecyclerView.Adapter<ProdukUmkmAdapter.ProdukViewHolder>() {

    private val daftarProduk = mutableListOf<ProdukUmkm>()

    companion object {
        private const val BASE_IMAGE_URL =
            "http://192.168.100.10:8000"
    }

    inner class ProdukViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val imgFotoProduk: ImageView =
            itemView.findViewById(R.id.imgFotoProduk)

        val txtNamaProduk: TextView =
            itemView.findViewById(R.id.txtNamaProduk)

        val txtKategoriProduk: TextView =
            itemView.findViewById(R.id.txtKategoriProduk)

        val txtHargaProduk: TextView =
            itemView.findViewById(R.id.txtHargaProduk)

        val txtStatusProduk: TextView =
            itemView.findViewById(R.id.txtStatusProduk)

        val txtStokFisik: TextView =
            itemView.findViewById(R.id.txtStokFisik)

        val txtStokTersedia: TextView =
            itemView.findViewById(R.id.txtStokTersedia)

        val txtStokKedaluwarsa: TextView =
            itemView.findViewById(R.id.txtStokKedaluwarsa)

        val btnDetailProduk: TextView =
            itemView.findViewById(R.id.btnDetailProduk)

        val btnEditProduk: TextView =
            itemView.findViewById(R.id.btnEditProduk)

        val btnHapusProduk: TextView =
            itemView.findViewById(R.id.btnHapusProduk)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ProdukViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_produk_umkm, parent, false)

        return ProdukViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: ProdukViewHolder,
        position: Int
    ) {

        val produk = daftarProduk[position]

        // Informasi produk.
        holder.txtNamaProduk.text = produk.namaProduk
        holder.txtKategoriProduk.text = produk.kategori
        holder.txtHargaProduk.text = formatRupiah(produk.harga)

        // Informasi stok.
        holder.txtStokFisik.text = produk.stokFisik.toString()
        holder.txtStokTersedia.text = produk.stokTersedia.toString()
        holder.txtStokKedaluwarsa.text =
            produk.stokKedaluwarsa.toString()

        // Status produk.
        if (produk.stokTersedia > 0) {

            holder.txtStatusProduk.text = "Tersedia"

            holder.txtStatusProduk.setTextColor(
                Color.parseColor("#15803D")
            )

            holder.txtStatusProduk.setBackgroundResource(
                R.drawable.bg_status_produk
            )

        } else {

            holder.txtStatusProduk.text = "Stok Habis"

            holder.txtStatusProduk.setTextColor(
                Color.parseColor("#64748B")
            )

            holder.txtStatusProduk.setBackgroundResource(
                R.drawable.bg_status_habis
            )
        }

        // Menampilkan foto produk.
        val foto = produk.foto?.trim().orEmpty()

        // Hapus permintaan Glide sebelumnya pada ImageView.
        Glide.with(holder.itemView.context)
            .clear(holder.imgFotoProduk)

        if (foto.isNotBlank()) {

            val urlFoto = buatUrlFoto(foto)

            android.util.Log.d(
                "CEK_FOTO",
                "Nama produk: ${produk.namaProduk}"
            )

            android.util.Log.d(
                "CEK_FOTO",
                "Path foto dari backend: $foto"
            )

            android.util.Log.d(
                "CEK_FOTO",
                "URL foto Android: $urlFoto"
            )

            Glide.with(holder.itemView.context)
                .load(urlFoto)
                .placeholder(R.drawable.logo_fishpreuner)
                .error(R.drawable.logo_fishpreuner)
                .centerCrop()
                .into(holder.imgFotoProduk)

        } else {

            holder.imgFotoProduk.setImageResource(
                R.drawable.logo_fishpreuner
            )
        }

        // Tombol Detail.
        holder.btnDetailProduk.setOnClickListener {
            onDetailClick(produk)
        }

        // Tombol Edit.
        holder.btnEditProduk.setOnClickListener {
            onEditClick(produk)
        }

        // Tombol Hapus.
        holder.btnHapusProduk.setOnClickListener {
            onDeleteClick(produk)
        }
    }

    /**
     * Menyesuaikan URL foto dari backend Laravel
     * dengan alamat server yang digunakan Android.
     */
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

            pathFoto.startsWith("/storage/") ->
                pathFoto

            pathFoto.startsWith("storage/") ->
                "/$pathFoto"

            pathFoto.startsWith("/produk/") ->
                "/storage$pathFoto"

            pathFoto.startsWith("produk/") ->
                "/storage/$pathFoto"

            else ->
                "/storage/${pathFoto.trimStart('/')}"
        }

        return BASE_IMAGE_URL + pathAkhir
    }

    override fun getItemCount(): Int {
        return daftarProduk.size
    }

    fun updateData(dataBaru: List<ProdukUmkm>) {
        daftarProduk.clear()
        daftarProduk.addAll(dataBaru)
        notifyDataSetChanged()
    }

    private fun formatRupiah(nilai: Double): String {

        val format = NumberFormat.getCurrencyInstance(
            Locale("id", "ID")
        )

        format.maximumFractionDigits = 0
        format.minimumFractionDigits = 0

        return format.format(nilai)
    }
}
