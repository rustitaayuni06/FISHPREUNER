package com.example.fishpreuner

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.fishpreuner.core.network.ApiClient
import com.example.fishpreuner.data.remote.dto.LoginRequest
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    // Menyimpan jenis akun yang dipilih.
    private var jenisAkun = "konsumen"

    // Deklarasi komponen halaman Login.
    private lateinit var edtEmail: EditText
    private lateinit var edtPassword: EditText
    private lateinit var btnKonsumen: Button
    private lateinit var btnUmkm: Button
    private lateinit var btnLogin: Button
    private lateinit var btnDaftar: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        // Menghubungkan komponen XML dengan Kotlin.
        edtEmail = findViewById(R.id.edtEmailLogin)
        edtPassword = findViewById(R.id.edtPasswordLogin)
        btnKonsumen = findViewById(R.id.btnKonsumen)
        btnUmkm = findViewById(R.id.btnUmkm)
        btnLogin = findViewById(R.id.btnLogin)
        btnDaftar = findViewById(R.id.btnDaftarSekarang)

        // Mengatur pilihan awal sebagai Konsumen.
        perbaruiPilihanAkun()

        // Mengatur tombol pilihan Konsumen.
        btnKonsumen.setOnClickListener {
            jenisAkun = "konsumen"
            perbaruiPilihanAkun()
        }

        // Mengatur tombol pilihan UMKM.
        btnUmkm.setOnClickListener {
            jenisAkun = "umkm"
            perbaruiPilihanAkun()
        }

        // Menangani tombol Login.
        btnLogin.setOnClickListener {
            prosesLogin()
        }

        // Mengarahkan pengguna ke halaman Register.
        btnDaftar.setOnClickListener {
            val intent = Intent(this, RegisterActivity::class.java)
            startActivity(intent)
        }
    }

    // Memperbarui tampilan tombol sesuai pilihan akun.
    private fun perbaruiPilihanAkun() {
        val warnaAktif = android.graphics.Color.WHITE
        val warnaTidakAktif = android.graphics.Color.rgb(233, 238, 242)

        btnKonsumen.backgroundTintList = ColorStateList.valueOf(
            if (jenisAkun == "konsumen") warnaAktif else warnaTidakAktif
        )

        btnUmkm.backgroundTintList = ColorStateList.valueOf(
            if (jenisAkun == "umkm") warnaAktif else warnaTidakAktif
        )
    }

    // Memeriksa input sebelum mengirim permintaan login.
    private fun prosesLogin() {
        val email = edtEmail.text.toString().trim()
        val password = edtPassword.text.toString()

        if (email.isEmpty()) {
            edtEmail.error = "Email wajib diisi"
            edtEmail.requestFocus()
            return
        }

        if (password.isEmpty()) {
            edtPassword.error = "Kata sandi wajib diisi"
            edtPassword.requestFocus()
            return
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            edtEmail.error = "Format email tidak valid"
            edtEmail.requestFocus()
            return
        }

        // Menyiapkan data sesuai format API Laravel.
        val request = LoginRequest(
            email = email,
            kata_sandi = password,
            nama_perangkat = "Android"
        )

        kirimLogin(request)
    }

    // Mengirim permintaan login ke server Laravel.
    private fun kirimLogin(request: LoginRequest) {
        btnLogin.isEnabled = false
        btnLogin.text = "Memproses..."

        lifecycleScope.launch {
            try {
                val response = ApiClient.apiService.login(request)

                if (response.isSuccessful && response.body()?.success == true) {
                    val hasil = response.body()!!

                    // Menyimpan token untuk autentikasi berikutnya.
                    val preferences = getSharedPreferences(
                        "fishpreuner_session",
                        MODE_PRIVATE
                    )

                    preferences.edit()
                        .putString("access_token", hasil.access_token)
                        .putString("token_type", hasil.token_type)
                        .putString("email", request.email)
                        .putString("peran", hasil.data?.peran)
                        .apply()

                    Toast.makeText(
                        this@LoginActivity,
                        "Login berhasil!",
                        Toast.LENGTH_SHORT
                    ).show()

                    // Mengambil jenis akun dari respons Laravel.
                    val peranPengguna = hasil.data?.peran?.lowercase()

                // Mengarahkan pengguna sesuai jenis akun.
                    val halamanTujuan = when (peranPengguna) {
                        "umkm" -> DashboardUmkmActivity::class.java
                        "konsumen" -> MainActivity::class.java
                        else -> {
                            Toast.makeText(
                                this@LoginActivity,
                                "Jenis akun tidak dikenali: $peranPengguna",
                                Toast.LENGTH_LONG
                            ).show()
                            return@launch
                        }
                    }

                // Membuka halaman sesuai peran pengguna.
                    val intent = Intent(this@LoginActivity, halamanTujuan)
                    intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or
                            Intent.FLAG_ACTIVITY_NEW_TASK

                    startActivity(intent)
                    finish()

                } else {
                    val pesan = try {
                        response.errorBody()?.string()
                            ?.let { org.json.JSONObject(it).optString("message") }
                            ?.takeIf { it.isNotBlank() }
                            ?: response.body()?.message
                            ?: "Login gagal. Periksa email dan kata sandi."
                    } catch (e: Exception) {
                        "Login gagal. Periksa email dan kata sandi."
                    }

                    Toast.makeText(
                        this@LoginActivity,
                        pesan,
                        Toast.LENGTH_LONG
                    ).show()
                }

            } catch (e: Exception) {
                Toast.makeText(
                    this@LoginActivity,
                    "Gagal terhubung ke server: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()

            } finally {
                btnLogin.isEnabled = true
                btnLogin.text = "Masuk"
            }
        }
    }
}
