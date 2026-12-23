package com.example.fishpreuner.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.fishpreuner.data.remote.api.ApiService
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions

class ScanQrKonsumenActivity : AppCompatActivity() {

    private val barcodeLauncher =
        registerForActivityResult(ScanContract()) { result ->

            val kodeQr = result.contents

            if (kodeQr.isNullOrBlank()) {
                Toast.makeText(
                    this,
                    "Pemindaian QR dibatalkan.",
                    Toast.LENGTH_SHORT
                ).show()
                finish()
                return@registerForActivityResult
            }

            val intent = Intent(
                this,
                HasilKetertelusuranActivity::class.java
            )

            intent.putExtra("kode_qr", kodeQr)
            startActivity(intent)
            finish()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        mulaiPemindaian()
    }

    private fun mulaiPemindaian() {
        val options = ScanOptions().apply {
            setDesiredBarcodeFormats(ScanOptions.QR_CODE)
            setPrompt("Arahkan kamera ke QR Code produk FISHPREUNER")
            setBeepEnabled(false)
            setOrientationLocked(false)
        }

        barcodeLauncher.launch(options)
    }
}
