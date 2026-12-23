package com.example.fishpreuner.adapter

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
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

        val pembayaran = pesanan.pembayaran

        val metodePembayaran =
            pembayaran?.metode_pembayaran ?: "-"

        val statusPembayaran =
            pembayaran?.status_pembayaran ?: "belum_bayar"

        // NOMOR PESANAN
        holder.txtNomorPesanan.text =
            pesanan.nomor_pesanan

        // NAMA KONSUMEN
        holder.txtNamaKonsumen.text =
            "Konsumen: ${pesanan.pengguna?.nama ?: "Konsumen"}"

        // RINGKASAN PRODUK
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

        // METODE PENYERAHAN
        holder.txtMetodePenyerahan.text =
            when (pesanan.metode_penyerahan) {
                "pengiriman" -> "Pengiriman"
                "pengambilan" -> "Ambil Sendiri"
                else -> pesanan.metode_penyerahan ?: "-"
            }

        // FORMAT TOTAL HARGA
        val total =
            pesanan.total_harga.toDoubleOrNull() ?: 0.0

        val formatRupiah = NumberFormat.getCurrencyInstance(
            Locale("id", "ID")
        ).format(total)

        val namaMetodePembayaran =
            when (metodePembayaran.lowercase()) {
                "qris" -> "QRIS"
                "tunai" -> "Tunai"
                else -> metodePembayaran
            }

        holder.txtTotalPesanan.text =
            "$formatRupiah · $namaMetodePembayaran"

        // BADGE STATUS
        val status = pesanan.status_pesanan.lowercase()

        val teksBadge = when {
            status == "menunggu_konfirmasi" &&
                    metodePembayaran == "qris" &&
                    statusPembayaran != "dibayar" ->
                "Perlu Verifikasi QRIS"

            status == "menunggu_konfirmasi" &&
                    metodePembayaran == "tunai" ->
                "Pesanan Baru · Tunai"

            status == "menunggu_konfirmasi" ->
                "Pesanan Baru"

            status == "diproses" ->
                "Diproses"

            status == "siap_diterima" ->
                "Siap Diserahkan"

            status == "selesai" ->
                "Selesai"

            status == "dibatalkan" ->
                "Dibatalkan"

            else -> formatStatus(status)
        }

        holder.txtStatusPesanan.text = teksBadge

        aturWarnaBadge(
            holder.txtStatusPesanan,
            status,
            metodePembayaran,
            statusPembayaran
        )

        // STATUS PEMBAYARAN TIDAK DITAMPILKAN TERPISAH
        holder.txtStatusPembayaran.visibility = View.GONE

        // TOMBOL TINDAKAN
        holder.btnAksiPesanan.text = when {
            status == "menunggu_konfirmasi" &&
                    metodePembayaran == "qris" &&
                    statusPembayaran != "dibayar" ->
                "Periksa & Verifikasi"

            status == "menunggu_konfirmasi" ->
                "Periksa & Konfirmasi"

            status == "diproses" ->
                "Periksa Pesanan"

            status == "siap_diterima" ->
                "Periksa Pesanan"

            else -> "Lihat Detail"
        }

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

    private fun aturWarnaBadge(
        view: TextView,
        status: String,
        metodePembayaran: String,
        statusPembayaran: String
    ) {

        val warna = when {
            status == "menunggu_konfirmasi" &&
                    metodePembayaran == "qris" &&
                    statusPembayaran != "dibayar" ->
                Pair("#FFF3CD", "#805600")

            status == "menunggu_konfirmasi" ->
                Pair("#E2ECFA", "#174A7C")

            status == "diproses" ->
                Pair("#E3F2FD", "#1565C0")

            status == "siap_diterima" ->
                Pair("#E0F2F1", "#00796B")

            status == "selesai" ->
                Pair("#E8F5E9", "#2E7D32")

            status == "dibatalkan" ->
                Pair("#FCE4EC", "#C62828")

            else ->
                Pair("#EEEEEE", "#555555")
        }

        view.setTextColor(Color.parseColor(warna.second))

        view.background = GradientDrawable().apply {
            setColor(Color.parseColor(warna.first))
            cornerRadius = 30f
        }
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
