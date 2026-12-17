package com.example.fishpreuner

import android.app.Dialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.Window
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.fishpreuner.core.network.ApiClient
import com.example.fishpreuner.data.remote.dto.RegisterRequest
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {

    // Komponen input halaman register.
    private lateinit var edtNama: EditText
    private lateinit var edtEmail: EditText
    private lateinit var edtTelepon: EditText
    private lateinit var edtPassword: EditText
    private lateinit var edtKonfirmasi: EditText

    // Komponen khusus UMKM.
    private lateinit var layoutDataUmkm: LinearLayout
    private lateinit var edtNamaUsaha: EditText
    private lateinit var edtAlamatUsaha: EditText
    private lateinit var edtDeskripsiUsaha: EditText

    // Komponen pilihan jenis akun dan tombol.
    private lateinit var rgJenisAkun: RadioGroup
    private lateinit var btnDaftar: Button
    private lateinit var btnMasukAtas: TextView
    private lateinit var btnMasukBawah: TextView

    // Konsumen menjadi pilihan awal.
    private var jenisAkun = "konsumen"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        // Menghubungkan komponen Kotlin dengan ID XML.
        edtNama = findViewById(R.id.edtNamaRegister)
        edtEmail = findViewById(R.id.edtEmailRegister)
        edtTelepon = findViewById(R.id.edtTeleponRegister)
        edtPassword = findViewById(R.id.edtPasswordRegister)
        edtKonfirmasi = findViewById(R.id.edtKonfirmasiRegister)

        layoutDataUmkm = findViewById(R.id.layoutDataUmkm)
        edtNamaUsaha = findViewById(R.id.edtNamaUsaha)
        edtAlamatUsaha = findViewById(R.id.edtAlamatUsaha)
        edtDeskripsiUsaha = findViewById(R.id.edtDeskripsiUsaha)

        rgJenisAkun = findViewById(R.id.rgJenisAkun)
        btnDaftar = findViewById(R.id.btnDaftarRegister)
        btnMasukAtas = findViewById(R.id.btnMasukAtas)
        btnMasukBawah = findViewById(R.id.btnMasukBawah)

        // Mengatur tampilan berdasarkan jenis akun.
        rgJenisAkun.setOnCheckedChangeListener { _, checkedId ->
            if (checkedId == R.id.rbUmkmRegister) {
                jenisAkun = "umkm"
                layoutDataUmkm.visibility = View.VISIBLE
            } else {
                jenisAkun = "konsumen"
                layoutDataUmkm.visibility = View.GONE
            }
        }

        // Menjalankan proses pendaftaran.
        btnDaftar.setOnClickListener {
            prosesPendaftaran()
        }

        // Kembali ke halaman login.
        btnMasukAtas.setOnClickListener {
            bukaLogin()
        }

        btnMasukBawah.setOnClickListener {
            bukaLogin()
        }
    }

    // Memeriksa input sebelum mengirim data ke Laravel.
    private fun prosesPendaftaran() {

        val nama = edtNama.text.toString().trim()
        val email = edtEmail.text.toString().trim()
        val telepon = edtTelepon.text.toString().trim()
        val password = edtPassword.text.toString()
        val konfirmasi = edtKonfirmasi.text.toString()

        if (nama.isEmpty()) {
            edtNama.error = "Nama lengkap wajib diisi"
            edtNama.requestFocus()
            return
        }

        if (email.isEmpty()) {
            edtEmail.error = "Email wajib diisi"
            edtEmail.requestFocus()
            return
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            edtEmail.error = "Format email tidak valid"
            edtEmail.requestFocus()
            return
        }

        if (password.length < 8) {
            edtPassword.error = "Kata sandi minimal 8 karakter"
            edtPassword.requestFocus()
            return
        }

        if (password != konfirmasi) {
            edtKonfirmasi.error = "Konfirmasi kata sandi tidak cocok"
            edtKonfirmasi.requestFocus()
            return
        }

        // Memeriksa kelengkapan data khusus UMKM.
        if (jenisAkun == "umkm") {
            if (edtNamaUsaha.text.toString().trim().isEmpty()) {
                edtNamaUsaha.error = "Nama usaha wajib diisi"
                edtNamaUsaha.requestFocus()
                return
            }

            if (edtAlamatUsaha.text.toString().trim().isEmpty()) {
                edtAlamatUsaha.error = "Alamat usaha wajib diisi"
                edtAlamatUsaha.requestFocus()
                return
            }
        }

        // Menyiapkan data sesuai format API Laravel.
        val request = RegisterRequest(
            nama = nama,
            email = email,
            kata_sandi = password,
            kata_sandi_confirmation = konfirmasi,
            peran = jenisAkun,
            nomor_telepon = telepon.ifBlank { null },
            nama_perangkat = "Android",
            nama_usaha = if (jenisAkun == "umkm") {
                edtNamaUsaha.text.toString().trim()
            } else null,
            alamat = if (jenisAkun == "umkm") {
                edtAlamatUsaha.text.toString().trim()
            } else null,
            deskripsi_usaha = if (jenisAkun == "umkm") {
                edtDeskripsiUsaha.text.toString().trim().ifBlank { null }
            } else null
        )

        kirimPendaftaran(request)
    }

    // Mengirim permintaan register ke server Laravel.
    private fun kirimPendaftaran(request: RegisterRequest) {

        btnDaftar.isEnabled = false
        btnDaftar.text = "Memproses..."

        lifecycleScope.launch {
            try {
                val response = ApiClient.apiService.register(request)

                if (response.isSuccessful && response.body()?.success == true) {
                    tampilkanPopupBerhasil()
                } else {
                    val pesan = response.body()?.message
                        ?: response.errorBody()?.string()
                        ?: "Pendaftaran gagal."

                    Toast.makeText(
                        this@RegisterActivity,
                        pesan,
                        Toast.LENGTH_LONG
                    ).show()
                }

            } catch (e: Exception) {
                Toast.makeText(
                    this@RegisterActivity,
                    "Gagal terhubung ke server: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()

            } finally {
                btnDaftar.isEnabled = true
                btnDaftar.text = "Daftar"
            }
        }
    }

    // Menampilkan popup hanya setelah server menyatakan pendaftaran berhasil.
    private fun tampilkanPopupBerhasil() {

        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.dialog_register_success)
        dialog.setCancelable(false)

        val btnTutup = dialog.findViewById<TextView>(R.id.btnTutupPopup)
        val btnLoginSekarang =
            dialog.findViewById<Button>(R.id.btnLoginSekarang)

        btnTutup.setOnClickListener {
            dialog.dismiss()
            bukaLogin()
        }

        btnLoginSekarang.setOnClickListener {
            dialog.dismiss()
            bukaLogin()
        }

        dialog.show()

        dialog.window?.setBackgroundDrawableResource(
            android.R.color.transparent
        )

        dialog.window?.setLayout(
            (resources.displayMetrics.widthPixels * 0.88).toInt(),
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
    }

    // Membuka halaman login.
    private fun bukaLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        startActivity(intent)
        finish()
    }
}
