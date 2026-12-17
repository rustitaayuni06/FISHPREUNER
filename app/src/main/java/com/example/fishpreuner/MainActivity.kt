package com.example.fishpreuner

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.fishpreuner.core.network.ApiClient
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    // Menandai apakah aplikasi sedang memeriksa token.
    private var sedangMemeriksaSesi = false

    // Menyimpan referensi SharedPreferences.
    private val preferences by lazy {
        getSharedPreferences(
            "fishpreuner_session",
            MODE_PRIVATE
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Menampilkan halaman Splash.
        setContentView(R.layout.activity_main)

        // Menghubungkan tombol pada halaman Splash.
        val btnMulaiJelajahi =
            findViewById<Button>(R.id.btnMulaiJelajahi)

        val btnMasuk =
            findViewById<Button>(R.id.btnMasuk)

        // Tombol Mulai Jelajahi membuka halaman Intro.
        btnMulaiJelajahi.setOnClickListener {
            val intent = Intent(
                this,
                IntroActivity::class.java
            )
            startActivity(intent)
        }

        // Tombol Masuk membuka halaman Login.
        btnMasuk.setOnClickListener {
            val intent = Intent(
                this,
                LoginActivity::class.java
            )
            startActivity(intent)
        }

        // Memeriksa sesi login ketika aplikasi dibuka.
        periksaSesiLogin()
    }

    // Memeriksa token login yang tersimpan.
    private fun periksaSesiLogin() {

        // Mencegah pemeriksaan token dilakukan berulang.
        if (sedangMemeriksaSesi) return

        // Mengambil token dari penyimpanan lokal.
        val token = preferences.getString(
            "access_token",
            null
        )

        // Jika token belum tersedia, tetap tampilkan Splash.
        if (token.isNullOrBlank()) return

        sedangMemeriksaSesi = true

        lifecycleScope.launch {
            try {

                // Meminta Laravel memvalidasi token.
                val response = ApiClient.apiService.getMe(
                    "Bearer $token"
                )

                if (
                    response.isSuccessful &&
                    response.body()?.success == true
                ) {

                    // Mengambil informasi pengguna dari respons API.
                    val pengguna = response.body()?.data

                    // Mengambil peran pengguna.
                    val peran = pengguna?.peran?.lowercase()

                    // Menyimpan informasi pengguna terbaru.
                    preferences.edit()
                        .putString("peran", peran)
                        .putString("email", pengguna?.email)
                        .apply()

                    // Mengarahkan pengguna sesuai perannya.
                    when (peran) {

                        "umkm" -> {

                            // Membuka Dashboard UMKM.
                            val intent = Intent(
                                this@MainActivity,
                                DashboardUmkmActivity::class.java
                            )

                            // Menghapus halaman sebelumnya dari stack.
                            intent.flags =
                                Intent.FLAG_ACTIVITY_CLEAR_TASK or
                                        Intent.FLAG_ACTIVITY_NEW_TASK

                            startActivity(intent)
                            finish()
                        }

                        "konsumen" -> {

                            // Membuka Dashboard Konsumen.
                            val intent = Intent(
                                this@MainActivity,
                                DashboardKonsumenActivity::class.java
                            )

                            // Menghapus halaman sebelumnya dari stack.
                            intent.flags =
                                Intent.FLAG_ACTIVITY_CLEAR_TASK or
                                        Intent.FLAG_ACTIVITY_NEW_TASK

                            startActivity(intent)
                            finish()
                        }

                        else -> {

                            // Menghapus sesi jika peran tidak dikenali.
                            preferences.edit()
                                .clear()
                                .apply()

                            Toast.makeText(
                                this@MainActivity,
                                "Jenis akun tidak dikenali. Silakan login kembali.",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }

                } else {

                    // Token tidak valid atau sudah kedaluwarsa.
                    preferences.edit()
                        .clear()
                        .apply()

                    Toast.makeText(
                        this@MainActivity,
                        "Sesi login berakhir. Silakan login kembali.",
                        Toast.LENGTH_LONG
                    ).show()
                }

            } catch (e: Exception) {

                // Jika server tidak dapat dihubungi,
                // token tidak dihapus agar pengguna tidak perlu login ulang.
                Toast.makeText(
                    this@MainActivity,
                    "Tidak dapat memeriksa sesi. Periksa koneksi internet.",
                    Toast.LENGTH_LONG
                ).show()

            } finally {

                // Mengizinkan pemeriksaan berikutnya.
                sedangMemeriksaSesi = false
            }
        }
    }
}
