package com.example.fishpreuner.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.fishpreuner.R
import com.example.fishpreuner.data.remote.dto.PesananUmkmDto
import java.text.NumberFormat
import java.util.Locale

class PesananUmkmAdapter(
    private val daftarPesanan: MutableList<PesananUmkmDto>,
    private val onDetailClick: (PesananUmkmDto) -> Unit
) : RecyclerView.Adapter<PesananUmkmAdapter.PesananViewHolder>() {

    inner class PesananViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val txtNomorPesanan: TextView =
            itemView.findViewById(R.id.txtNomorPesanan)

        val txtTanggalPesanan: TextView =
            itemView.findViewById(R.id.txtTanggalPesanan)

        val txtNamaKonsumen: TextView =
            itemView.findViewById(R.id.txtNamaKonsumen)

        val txtRingkasanProduk: TextView =
            itemView.findViewById(R.id.txtRingkasanProduk)

        val txtMetodePenyerahan: TextView =
            itemView.findViewById(R.id.txtMetodePenyerahan)

        val txtTotalPesanan: TextView =
            itemView.findViewById(R.id.txtTotalPesanan)

        val txtStatusPesanan: TextView =
            itemView.findViewById(R.id.txtStatusPesanan)

        val txtStatusPembayaran: TextView =
            itemView.findViewById(R.id.txtStatusPembayaran)

        val btnAksiPesanan: Button =
            itemView.findViewById(R.id.btnAksiPesanan)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): PesananViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_pesanan_umkm, parent, false)

        return PesananViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: PesananViewHolder,
        position: Int
    ) {

        val pesanan = daftarPesanan[position]

        holder.txtNomorPesanan.text =
            pesanan.nomor_pesanan

        holder.txtTanggalPesanan.text =
            pesanan.tanggal_pesanan ?: "-"

        holder.txtNamaKonsumen.text =
            pesanan.pengguna?.nama ?: "Konsumen"

        // Menampilkan ringkasan produk.
        val ringkasanProduk = pesanan.detail_pesanan
            .orEmpty()
            .joinToString(", ") { detail ->
                val namaProduk =
                    detail.produk?.nama_produk ?: "Produk"

                "$namaProduk (${detail.jumlah})"
            }

        holder.txtRingkasanProduk.text =
            if (ringkasanProduk.isBlank()) {
                "Tidak ada detail produk"
            } else {
                ringkasanProduk
            }

        // Metode penyerahan.
        holder.txtMetodePenyerahan.text =
            "Metode: ${pesanan.metode_penyerahan ?: "-"}"

        // Format total harga.
        val total = pesanan.total_harga.toDoubleOrNull() ?: 0.0

        val formatRupiah = NumberFormat.getCurrencyInstance(
            Locale("id", "ID")
        ).format(total)

        holder.txtTotalPesanan.text =
            "Total: $formatRupiah"

        // Status pesanan.
        holder.txtStatusPesanan.text =
            formatStatus(pesanan.status_pesanan)

        // Status pembayaran.
        holder.txtStatusPembayaran.text =
            formatStatus(
                pesanan.pembayaran?.status_pembayaran
                    ?: "belum_dibayar"
            )

        // Tombol detail.
        holder.btnAksiPesanan.text = "Lihat Detail"

        holder.btnAksiPesanan.setOnClickListener {
            onDetailClick(pesanan)
        }

        holder.itemView.setOnClickListener {
            onDetailClick(pesanan)
        }
    }

    override fun getItemCount(): Int =
        daftarPesanan.size

    fun updateData(dataBaru: List<PesananUmkmDto>) {
        daftarPesanan.clear()
        daftarPesanan.addAll(dataBaru)
        notifyDataSetChanged()
    }

    private fun formatStatus(status: String): String {
        return status
            .replace("_", " ")
            .split(" ")
            .joinToString(" ") { kata ->
                kata.replaceFirstChar { huruf ->
                    huruf.uppercase()
                }
            }
    }
}
