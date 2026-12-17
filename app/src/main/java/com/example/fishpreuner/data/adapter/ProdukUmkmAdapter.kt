package com.example.fishpreuner.data.adapter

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

    class ProdukViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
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

        val btnDetail: TextView =
            itemView.findViewById(R.id.btnDetailProduk)

        val btnEdit: TextView =
            itemView.findViewById(R.id.btnEditProduk)

        val btnHapus: TextView =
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

        holder.txtNamaProduk.text = produk.namaProduk
        holder.txtKategoriProduk.text = produk.kategori

        // Format harga Rupiah
        val rupiah = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
        rupiah.maximumFractionDigits = 0
        rupiah.minimumFractionDigits = 0
        holder.txtHargaProduk.text = rupiah.format(produk.harga)

        // Muat foto produk dari Laravel
        val foto = produk.foto

        if (foto.isNullOrBlank()) {
            holder.imgFotoProduk.setImageResource(
                R.drawable.ic_launcher_background
            )
        } else {
            val alamatFoto = if (
                foto.startsWith("http", ignoreCase = true)
            ) {
                foto
            } else {
                "http://172.16.63.42:8000/storage/${foto.trimStart('/')}"
            }

            Glide.with(holder.itemView.context)
                .load(alamatFoto)
                .centerCrop()
                .placeholder(R.drawable.ic_launcher_background)
                .error(R.drawable.ic_launcher_background)
                .into(holder.imgFotoProduk)
        }

        // Status ketersediaan
        val tersedia = produk.stokTersedia > 0

        holder.txtStatusProduk.text =
            if (tersedia) "Tersedia" else "Habis"

        if (tersedia) {
            holder.txtStatusProduk.setTextColor(0xFF087443.toInt())
            holder.txtStatusProduk.setBackgroundColor(0xFFDDF7E8.toInt())
        } else {
            holder.txtStatusProduk.setTextColor(0xFF64748B.toInt())
            holder.txtStatusProduk.setBackgroundColor(0xFFEEEEF0.toInt())
        }

        // Informasi stok
        holder.txtStokFisik.text = "${produk.stokFisik} unit"
        holder.txtStokTersedia.text = "${produk.stokTersedia} unit"
        holder.txtStokKedaluwarsa.text = "${produk.stokKedaluwarsa} unit"

        // Tombol tindakan
        holder.btnDetail.setOnClickListener {
            onDetailClick(produk)
        }

        holder.btnEdit.setOnClickListener {
            onEditClick(produk)
        }

        holder.btnHapus.setOnClickListener {
            onDeleteClick(produk)
        }
    }

    override fun getItemCount(): Int = daftarProduk.size

    fun updateData(dataBaru: List<ProdukUmkm>) {
        daftarProduk.clear()
        daftarProduk.addAll(dataBaru)
        notifyDataSetChanged()
    }
}
