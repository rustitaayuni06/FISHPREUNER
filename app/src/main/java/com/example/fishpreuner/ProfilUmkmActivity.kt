package com.example.fishpreuner

import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.fishpreuner.core.network.ApiClient
import com.example.fishpreuner.data.remote.dto.ProfilUmkmDto
import com.example.fishpreuner.data.remote.dto.UpdateProfilUmkmRequest
import kotlinx.coroutines.launch

class ProfilUmkmActivity : AppCompatActivity() {

    private lateinit var txtNamaUsaha: TextView
    private lateinit var txtEmail: TextView
    private lateinit var txtAlamat: TextView
    private lateinit var btnEditProfil: Button

    private var profilSaatIni: ProfilUmkmDto? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profil_umkm)

        txtNamaUsaha = findViewById(R.id.txtNamaUsahaProfil)
        txtEmail = findViewById(R.id.txtEmailProfil)
        txtAlamat = findViewById(R.id.txtAlamatProfil)
        btnEditProfil = findViewById(R.id.btnEditProfil)

        aturNavigasi()
        aturLogout()
        aturPengaturanLokasi()
        aturPengaturanQris()
        aturPengaturanNotifikasi()
        aturInformasiAplikasi()

        btnEditProfil.setOnClickListener {
            tampilkanDialogEditProfil()
        }

        ambilProfilUmkm()
    }

    // Pengaturan lokasi UMKM
    private fun aturPengaturanLokasi() {
        findViewById<View>(R.id.btnPengaturanLokasi)
            .setOnClickListener {
                startActivity(
                    Intent(this, LokasiUmkmActivity::class.java)
                )
            }
    }

    // Pengaturan QRIS UMKM
    private fun aturPengaturanQris() {
        findViewById<View>(R.id.btnPengaturanQris)
            .setOnClickListener {
                startActivity(
                    Intent(this, PengaturanQrisActivity::class.java)
                )
            }
    }

    // Navigasi notifikasi UMKM
    private fun aturPengaturanNotifikasi() {
        findViewById<View>(R.id.btnPengaturanNotifikasi)
            .setOnClickListener {
                startActivity(
                    Intent(this, NotifikasiUmkmActivity::class.java)
                )
            }
    }

    // Navigasi informasi aplikasi
    private fun aturInformasiAplikasi() {

        findViewById<View>(R.id.btnTentangFishpreuner)
            .setOnClickListener {
                val intent = Intent(
                    this,
                    TentangFishpreunerActivity::class.java
                )
                startActivity(intent)
            }

        findViewById<View>(R.id.btnTimPengembang)
            .setOnClickListener {
                val intent = Intent(
                    this,
                    TimPengembangActivity::class.java
                )
                startActivity(intent)
            }
    }

    // Ambil profil UMKM
    private fun ambilProfilUmkm() {
        val preferences = getSharedPreferences(
            "fishpreuner_session",
            MODE_PRIVATE
        )

        val token = preferences.getString("access_token", null)

        if (token.isNullOrEmpty()) {
            tampilkanPesan("Silakan login kembali.")
            return
        }

        lifecycleScope.launch {
            try {
                val response = ApiClient.apiService.getProfilUmkm(
                    "Bearer $token"
                )

                if (response.isSuccessful && response.body()?.success == true) {
                    val profil = response.body()?.data

                    if (profil != null) {
                        profilSaatIni = profil
                        tampilkanDataProfil(profil)
                    }
                } else {
                    tampilkanPesan(
                        response.body()?.message
                            ?: "Gagal mengambil profil."
                    )
                }
            } catch (e: Exception) {
                tampilkanPesan(
                    "Gagal terhubung ke server: ${e.message}"
                )
            }
        }
    }

    // Tampilkan data profil
    private fun tampilkanDataProfil(profil: ProfilUmkmDto) {
        txtNamaUsaha.text = profil.nama_usaha
        txtEmail.text = profil.email ?: "-"
        txtAlamat.text = profil.alamat
    }

    // Edit profil UMKM
    private fun tampilkanDialogEditProfil() {
        val profil = profilSaatIni

        if (profil == null) {
            tampilkanPesan("Data profil belum tersedia.")
            return
        }

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 16, 48, 8)
        }

        val inputNama = EditText(this).apply {
            hint = "Nama usaha"
            setText(profil.nama_usaha)
            inputType = InputType.TYPE_CLASS_TEXT
        }

        val inputAlamat = EditText(this).apply {
            hint = "Alamat usaha"
            setText(profil.alamat)
            inputType = InputType.TYPE_CLASS_TEXT or
                    InputType.TYPE_TEXT_FLAG_MULTI_LINE
            minLines = 2
            gravity = Gravity.TOP
        }

        val inputDeskripsi = EditText(this).apply {
            hint = "Deskripsi usaha"
            setText(profil.deskripsi_usaha.orEmpty())
            inputType = InputType.TYPE_CLASS_TEXT or
                    InputType.TYPE_TEXT_FLAG_MULTI_LINE
            minLines = 3
            gravity = Gravity.TOP
        }

        fun tambahInput(editText: EditText) {
            container.addView(
                editText,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    bottomMargin = 16
                }
            )
        }

        tambahInput(inputNama)
        tambahInput(inputAlamat)
        tambahInput(inputDeskripsi)

        val dialog = AlertDialog.Builder(this)
            .setTitle("Edit Profil Usaha")
            .setView(container)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Simpan", null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener {

                    val nama = inputNama.text.toString().trim()
                    val alamat = inputAlamat.text.toString().trim()
                    val deskripsi = inputDeskripsi.text.toString().trim()

                    if (nama.isEmpty()) {
                        inputNama.error = "Nama usaha wajib diisi"
                        return@setOnClickListener
                    }

                    if (alamat.isEmpty()) {
                        inputAlamat.error = "Alamat usaha wajib diisi"
                        return@setOnClickListener
                    }

                    perbaruiProfil(
                        nama,
                        alamat,
                        deskripsi,
                        dialog
                    )
                }
        }

        dialog.show()
    }

    // Perbarui profil UMKM
    private fun perbaruiProfil(
        nama: String,
        alamat: String,
        deskripsi: String,
        dialog: AlertDialog
    ) {
        val preferences = getSharedPreferences(
            "fishpreuner_session",
            MODE_PRIVATE
        )

        val token = preferences.getString("access_token", null)

        if (token.isNullOrEmpty()) {
            tampilkanPesan("Sesi login tidak ditemukan.")
            return
        }

        btnEditProfil.isEnabled = false

        lifecycleScope.launch {
            try {
                val request = UpdateProfilUmkmRequest(
                    nama_usaha = nama,
                    alamat = alamat,
                    deskripsi_usaha = deskripsi.ifEmpty { null }
                )

                val response = ApiClient.apiService.updateProfilUmkm(
                    authorization = "Bearer $token",
                    request = request
                )

                if (response.isSuccessful && response.body()?.success == true) {
                    val profilBaru = response.body()?.data

                    if (profilBaru != null) {
                        val profilDenganEmail = profilBaru.copy(
                            email = profilSaatIni?.email
                        )

                        profilSaatIni = profilDenganEmail
                        tampilkanDataProfil(profilDenganEmail)
                    } else {
                        ambilProfilUmkm()
                    }

                    dialog.dismiss()
                    tampilkanPesan("Profil usaha berhasil diperbarui.")
                } else {
                    tampilkanPesan(
                        response.body()?.message
                            ?: "Profil gagal diperbarui."
                    )
                }

            } catch (e: Exception) {
                tampilkanPesan(
                    "Gagal memperbarui profil: ${e.message}"
                )
            } finally {
                btnEditProfil.isEnabled = true
            }
        }
    }

    // Navigasi halaman
    private fun aturNavigasi() {

        findViewById<View>(R.id.navBerandaProfil).setOnClickListener {
            startActivity(
                Intent(this, DashboardUmkmActivity::class.java)
            )
            finish()
        }

        findViewById<View>(R.id.navProdukProfil).setOnClickListener {
            startActivity(
                Intent(this, ProdukUmkmActivity::class.java)
            )
            finish()
        }

        findViewById<View>(R.id.navPesananProfil).setOnClickListener {
            startActivity(
                Intent(this, PesananUmkmActivity::class.java)
            )
            finish()
        }

        findViewById<View>(R.id.navStokProfil).setOnClickListener {
            startActivity(
                Intent(this, StokUmkmActivity::class.java)
            )
            finish()
        }
    }

    // Logout UMKM
    private fun aturLogout() {
        findViewById<View>(R.id.btnLogoutUmkm).setOnClickListener {

            getSharedPreferences(
                "fishpreuner_session",
                MODE_PRIVATE
            ).edit().clear().apply()

            val intent = Intent(this, LoginActivity::class.java)

            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK

            startActivity(intent)
            finish()
        }
    }

    // Tampilkan pesan
    private fun tampilkanPesan(pesan: String) {
        Toast.makeText(
            this,
            pesan,
            Toast.LENGTH_SHORT
        ).show()
    }
}
