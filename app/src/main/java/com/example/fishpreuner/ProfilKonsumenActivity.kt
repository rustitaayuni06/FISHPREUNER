package com.example.fishpreuner

import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.fishpreuner.core.network.ApiClient
import com.example.fishpreuner.data.remote.dto.ProfilKonsumenDto
import com.example.fishpreuner.data.remote.dto.UpdateProfilKonsumenRequest
import com.example.fishpreuner.ui.ScanQrKonsumenActivity
import kotlinx.coroutines.launch

class ProfilKonsumenActivity : AppCompatActivity() {

    private lateinit var tvInisial: TextView
    private lateinit var tvNama: TextView
    private lateinit var tvEmail: TextView
    private lateinit var tvTelepon: TextView
    private lateinit var tvAlamat: TextView

    private var accessToken: String = ""
    private var profilSaatIni: ProfilKonsumenDto? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profil_konsumen)

        val prefs = getSharedPreferences(
            "fishpreuner_session",
            MODE_PRIVATE
        )

        accessToken = prefs.getString("access_token", "") ?: ""

        tvInisial = findViewById(R.id.tvInisialKonsumen)
        tvNama = findViewById(R.id.tvNamaKonsumen)
        tvEmail = findViewById(R.id.tvEmailKonsumen)
        tvTelepon = findViewById(R.id.tvTeleponKonsumen)
        tvAlamat = findViewById(R.id.tvAlamatKonsumen)

        if (accessToken.isBlank()) {
            Toast.makeText(
                this,
                "Sesi login tidak ditemukan. Silakan login kembali.",
                Toast.LENGTH_LONG
            ).show()

            kembaliKeLogin()
            return
        }

        // TOMBOL UBAH PROFIL
        findViewById<TextView>(R.id.btnUbahProfil)
            .setOnClickListener {
                tampilkanDialogUbahProfil()
            }

        // TOMBOL LOGOUT
        findViewById<TextView>(R.id.btnLogoutKonsumen)
            .setOnClickListener {
                konfirmasiLogout()
            }

        // MENU NOTIFIKASI
        findViewById<LinearLayout>(R.id.menuNotifikasiKonsumen)
            .setOnClickListener {
                startActivity(
                    Intent(
                        this,
                        NotifikasiPesananActivity::class.java
                    )
                )
            }

        // MENU PENGATURAN LOKASI GPS
        findViewById<LinearLayout>(R.id.menuLokasiKonsumen)
            .setOnClickListener {
                startActivity(
                    Intent(
                        this,
                        LokasiKonsumenActivity::class.java
                    )
                )
            }

        // MENU PINDAI QR KETERTELUSURAN
        findViewById<LinearLayout>(R.id.menuPindaiQrKonsumen)
            .setOnClickListener {
                startActivity(
                    Intent(
                        this,
                        ScanQrKonsumenActivity::class.java
                    )
                )
            }

        // NAVIGASI BAWAH
        findViewById<TextView>(R.id.navBerandaProfil)
            .setOnClickListener {
                finish()
            }

        findViewById<TextView>(R.id.navProfilAktif)
            .setOnClickListener {
                ambilProfilKonsumen()
            }

        findViewById<TextView>(R.id.navJelajahiProfil)
            .setOnClickListener {
                Toast.makeText(
                    this,
                    "Menu Jelajahi belum dihubungkan.",
                    Toast.LENGTH_SHORT
                ).show()
            }

        findViewById<TextView>(R.id.navKeranjangProfil)
            .setOnClickListener {
                Toast.makeText(
                    this,
                    "Menu Keranjang belum dihubungkan.",
                    Toast.LENGTH_SHORT
                ).show()
            }

        findViewById<TextView>(R.id.navPesananProfil)
            .setOnClickListener {
                Toast.makeText(
                    this,
                    "Menu Pesanan belum dihubungkan.",
                    Toast.LENGTH_SHORT
                ).show()
            }

        ambilProfilKonsumen()
    }

    // MENGAMBIL DATA PROFIL DARI LARAVEL
    private fun ambilProfilKonsumen() {
        lifecycleScope.launch {
            try {
                val response =
                    ApiClient.apiService.getProfilKonsumen(
                        "Bearer $accessToken"
                    )

                if (response.isSuccessful) {
                    val profil = response.body()?.data

                    if (profil != null) {
                        profilSaatIni = profil
                        tampilkanProfil(profil)
                    } else {
                        Toast.makeText(
                            this@ProfilKonsumenActivity,
                            "Data profil tidak ditemukan.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } else {
                    val pesan = when (response.code()) {
                        401 -> "Sesi login berakhir. Silakan login kembali."
                        403 -> "Akun tidak memiliki akses profil konsumen."
                        else -> "Gagal mengambil profil: ${response.code()}"
                    }

                    Toast.makeText(
                        this@ProfilKonsumenActivity,
                        pesan,
                        Toast.LENGTH_LONG
                    ).show()

                    if (response.code() == 401) {
                        kembaliKeLogin()
                    }
                }

            } catch (e: Exception) {
                Toast.makeText(
                    this@ProfilKonsumenActivity,
                    "Koneksi profil gagal: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    // MENAMPILKAN DATA PROFIL
    private fun tampilkanProfil(profil: ProfilKonsumenDto) {

        tvNama.text = profil.nama
        tvEmail.text = profil.email

        tvTelepon.text = profil.nomor_telepon
            ?.takeIf { it.isNotBlank() }
            ?: "Nomor telepon belum diisi"

        tvAlamat.text = profil.alamat
            ?.takeIf { it.isNotBlank() }
            ?: "Alamat belum diisi"

        tvInisial.text = profil.nama
            .trim()
            .firstOrNull()
            ?.uppercase()
            ?: "K"
    }

    // DIALOG EDIT PROFIL
    private fun tampilkanDialogUbahProfil() {

        val profil = profilSaatIni

        if (profil == null) {
            Toast.makeText(
                this,
                "Data profil belum tersedia.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 12, 48, 0)
        }

        val inputNama = EditText(this).apply {
            hint = "Nama lengkap"
            setText(profil.nama)
            maxLines = 1
        }

        val inputTelepon = EditText(this).apply {
            hint = "Nomor telepon"
            setText(profil.nomor_telepon ?: "")
            inputType = InputType.TYPE_CLASS_PHONE
            maxLines = 1
        }

        val inputAlamat = EditText(this).apply {
            hint = "Alamat"
            setText(profil.alamat ?: "")
            minLines = 2
            maxLines = 4
            inputType = InputType.TYPE_CLASS_TEXT or
                    InputType.TYPE_TEXT_FLAG_MULTI_LINE
        }

        container.addView(inputNama)
        container.addView(inputTelepon)
        container.addView(inputAlamat)

        val dialog = AlertDialog.Builder(this)
            .setTitle("Ubah Profil")
            .setView(container)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Simpan", null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener {

                    val nama =
                        inputNama.text.toString().trim()

                    val telepon =
                        inputTelepon.text.toString().trim()

                    val alamat =
                        inputAlamat.text.toString().trim()

                    if (nama.isBlank()) {
                        inputNama.error =
                            "Nama tidak boleh kosong"
                        return@setOnClickListener
                    }

                    if (
                        telepon.isNotBlank() &&
                        !telepon.matches(
                            Regex("^[0-9+\\-\\s]{8,20}$")
                        )
                    ) {
                        inputTelepon.error =
                            "Format nomor telepon tidak valid"
                        return@setOnClickListener
                    }

                    dialog.dismiss()

                    simpanPerubahanProfil(
                        nama,
                        telepon,
                        alamat
                    )
                }
        }

        dialog.show()
    }

    // MENYIMPAN PERUBAHAN PROFIL
    private fun simpanPerubahanProfil(
        nama: String,
        telepon: String,
        alamat: String
    ) {
        lifecycleScope.launch {
            try {
                val request = UpdateProfilKonsumenRequest(
                    nama = nama,
                    nomor_telepon = telepon.ifBlank { null },
                    alamat = alamat.ifBlank { null }
                )

                val response =
                    ApiClient.apiService.updateProfilKonsumen(
                        authorization = "Bearer $accessToken",
                        request = request
                    )

                if (response.isSuccessful) {
                    val profilBaru = response.body()?.data

                    if (profilBaru != null) {
                        profilSaatIni = profilBaru
                        tampilkanProfil(profilBaru)
                    } else {
                        ambilProfilKonsumen()
                    }

                    Toast.makeText(
                        this@ProfilKonsumenActivity,
                        "Profil berhasil diperbarui.",
                        Toast.LENGTH_SHORT
                    ).show()

                } else {
                    Toast.makeText(
                        this@ProfilKonsumenActivity,
                        "Gagal memperbarui profil: ${response.code()}",
                        Toast.LENGTH_LONG
                    ).show()
                }

            } catch (e: Exception) {
                Toast.makeText(
                    this@ProfilKonsumenActivity,
                    "Gagal menyimpan profil: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    // KONFIRMASI LOGOUT
    private fun konfirmasiLogout() {
        AlertDialog.Builder(this)
            .setTitle("Logout")
            .setMessage(
                "Apakah kamu yakin ingin keluar dari akun konsumen?"
            )
            .setNegativeButton("Batal", null)
            .setPositiveButton("Logout") { _, _ ->
                prosesLogout()
            }
            .show()
    }

    // PROSES LOGOUT
    private fun prosesLogout() {
        lifecycleScope.launch {
            try {
                val response =
                    ApiClient.apiService.logout(
                        "Bearer $accessToken"
                    )

                if (
                    response.isSuccessful &&
                    response.body()?.success == true
                ) {
                    getSharedPreferences(
                        "fishpreuner_session",
                        MODE_PRIVATE
                    ).edit().clear().apply()

                    Toast.makeText(
                        this@ProfilKonsumenActivity,
                        "Logout berhasil.",
                        Toast.LENGTH_SHORT
                    ).show()

                    kembaliKeLogin()

                } else {
                    Toast.makeText(
                        this@ProfilKonsumenActivity,
                        "Logout gagal: ${response.code()}. Silakan coba lagi.",
                        Toast.LENGTH_LONG
                    ).show()
                }

            } catch (e: Exception) {
                Toast.makeText(
                    this@ProfilKonsumenActivity,
                    "Koneksi logout gagal: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    // KEMBALI KE HALAMAN LOGIN
    private fun kembaliKeLogin() {
        val intent = Intent(
            this,
            LoginActivity::class.java
        ).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        startActivity(intent)
        finish()
    }
}
