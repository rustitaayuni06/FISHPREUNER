package com.example.fishpreuner.data.adapter

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.fishpreuner.DetailProdukKonsumenActivity
import com.example.fishpreuner.R
import com.example.fishpreuner.data.remote.dto.ProdukDto
import com.example.fishpreuner.data.remote.dto.UmkmTerdekatDto

class ProdukKonsumenAdapter(
    private val daftarProduk: List<ProdukDto>
) : RecyclerView.Adapter<ProdukKonsumenAdapter.ProdukViewHolder>() {

    private var daftarUmkm: List<UmkmTerdekatDto> = emptyList()

    class ProdukViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val imgFoto: ImageView =
            itemView.findViewById(R.id.imgFotoProdukKonsumen)

        val tvStok: TextView =
            itemView.findViewById(R.id.tvStokProdukKonsumen)

        val tvNama: TextView =
            itemView.findViewById(R.id.tvNamaProdukKonsumen)

        val tvKategori: TextView =
            itemView.findViewById(R.id.tvKategoriProdukKonsumen)

        val tvHarga: TextView =
            itemView.findViewById(R.id.tvHargaProdukKonsumen)

        val tvJumlahStok: TextView =
            itemView.findViewById(R.id.tvJumlahStokKonsumen)

        val btnDetail: TextView =
            itemView.findViewById(R.id.btnDetailProdukKonsumen)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ProdukViewHolder {

        val view = LayoutInflater.from(parent.context).inflate(
            R.layout.item_produk_konsumen,
            parent,
            false
        )

        return ProdukViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: ProdukViewHolder,
        position: Int
    ) {
        val produk = daftarProduk[position]

        holder.tvNama.text = produk.nama_produk

        val umkm = daftarUmkm.firstOrNull {
            it.id_umkm == produk.id_umkm
        }

        holder.tvKategori.text = if (umkm != null) {
            "${umkm.nama_usaha} • ${umkm.jarak_km} km"
        } else {
            "UMKM belum tersedia"
        }

        holder.tvHarga.text = "Rp ${produk.harga}"
        holder.tvJumlahStok.text = "${produk.stok_tersedia} stok"

        holder.tvStok.text = if (produk.stok_tersedia > 0) {
            "Tersedia"
        } else {
            "Habis"
        }

        val foto = produk.foto.orEmpty().trim()

        val alamatFoto = when {
            foto.isBlank() -> null

            foto.startsWith("http://", ignoreCase = true) ||
                    foto.startsWith("https://", ignoreCase = true) -> foto

            else -> {
                val pathFoto = foto
                    .replace("\\", "/")
                    .removePrefix("/")
                    .removePrefix("public/")
                    .removePrefix("storage/")

                "http://192.168.100.10:8000/storage/$pathFoto"
            }
        }

        Glide.with(holder.itemView.context)
            .load(alamatFoto)
            .placeholder(R.drawable.ic_launcher_background)
            .error(R.drawable.ic_launcher_background)
            .centerCrop()
            .into(holder.imgFoto)

        // Membuka halaman detail produk berdasarkan ID produk.
        holder.btnDetail.setOnClickListener {
            val intent = Intent(
                holder.itemView.context,
                DetailProdukKonsumenActivity::class.java
            )

            intent.putExtra("id_produk", produk.id_produk)

            holder.itemView.context.startActivity(intent)
        }

        // Seluruh kartu juga dapat dibuka melalui klik.
        holder.itemView.setOnClickListener {
            val intent = Intent(
                holder.itemView.context,
                DetailProdukKonsumenActivity::class.java
            )

            intent.putExtra("id_produk", produk.id_produk)

            holder.itemView.context.startActivity(intent)
        }
    }

    fun updateUmkm(data: List<UmkmTerdekatDto>) {
        daftarUmkm = data
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int {
        return daftarProduk.size
    }
}
