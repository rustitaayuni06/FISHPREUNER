package com.example.fishpreuner

import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.example.fishpreuner.core.network.ApiClient
import com.example.fishpreuner.data.remote.dto.UpdateLokasiKonsumenRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.launch
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.events.MapEventsReceiver
import java.util.Locale

class LokasiKonsumenActivity : AppCompatActivity() {

    private lateinit var mapView: MapView
    private lateinit var edtLatitude: EditText
    private lateinit var edtLongitude: EditText

    private lateinit var fusedLocationClient:
            com.google.android.gms.location.FusedLocationProviderClient

    private var accessToken = ""
    private var markerLokasi: Marker? = null

    private val izinLokasi = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { hasil ->

        val diizinkan =
            hasil[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                    hasil[Manifest.permission.ACCESS_COARSE_LOCATION] == true

        if (diizinkan) {
            ambilLokasiGPS()
        } else {
            Toast.makeText(
                this,
                "Izin lokasi diperlukan untuk menggunakan GPS.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Konfigurasi OSMDroid
        Configuration.getInstance().load(
            applicationContext,
            getSharedPreferences("osmdroid", MODE_PRIVATE)
        )

        // Identitas aplikasi untuk permintaan tile peta
        Configuration.getInstance().userAgentValue =
            "FISHPREUNER/1.0 (id.fishpreuner.app)"

        setContentView(R.layout.activity_lokasi_konsumen)

        val prefs = getSharedPreferences(
            "fishpreuner_session",
            MODE_PRIVATE
        )

        accessToken = prefs.getString("access_token", "") ?: ""

        if (accessToken.isBlank()) {
            Toast.makeText(
                this,
                "Sesi login tidak ditemukan.",
                Toast.LENGTH_SHORT
            ).show()

            finish()
            return
        }

        edtLatitude = findViewById(R.id.edtLatitudeKonsumen)
        edtLongitude = findViewById(R.id.edtLongitudeKonsumen)
        mapView = findViewById(R.id.mapLokasiKonsumen)

        fusedLocationClient =
            LocationServices.getFusedLocationProviderClient(this)

        aturPeta()
        ambilProfilKonsumen()

        findViewById<Button>(R.id.btnAmbilGPSKonsumen)
            .setOnClickListener {
                periksaIzinLokasi()
            }

        findViewById<Button>(R.id.btnSimpanLokasiKonsumen)
            .setOnClickListener {
                simpanLokasi()
            }

        findViewById<View>(R.id.btnKembaliLokasiKonsumen)
            .setOnClickListener {
                finish()
            }
    }

    private fun aturPeta() {
        mapView.setTileSource(TileSourceFactory.MAPNIK)
        mapView.setMultiTouchControls(true)

        val lokasiAwal = GeoPoint(-2.5, 118.0)

        mapView.controller.setZoom(5.0)
        mapView.controller.setCenter(lokasiAwal)

        val penerimaEvent = object : MapEventsReceiver {

            override fun singleTapConfirmedHelper(
                p: GeoPoint
            ): Boolean {

                tampilkanMarker(p)
                isiKoordinat(p.latitude, p.longitude)

                return true
            }

            override fun longPressHelper(
                p: GeoPoint
            ): Boolean {
                return false
            }
        }

        mapView.overlays.add(
            0,
            MapEventsOverlay(penerimaEvent)
        )
    }

    private fun tampilkanMarker(lokasi: GeoPoint) {

        markerLokasi?.let {
            mapView.overlays.remove(it)
        }

        markerLokasi = Marker(mapView).apply {
            position = lokasi
            title = "Lokasi Konsumen"

            setAnchor(
                Marker.ANCHOR_CENTER,
                Marker.ANCHOR_BOTTOM
            )
        }

        markerLokasi?.let {
            mapView.overlays.add(it)
        }

        mapView.invalidate()
    }

    private fun isiKoordinat(
        latitude: Double,
        longitude: Double
    ) {

        edtLatitude.setText(
            String.format(Locale.US, "%.7f", latitude)
        )

        edtLongitude.setText(
            String.format(Locale.US, "%.7f", longitude)
        )
    }

    private fun ambilProfilKonsumen() {

        lifecycleScope.launch {
            try {

                val response =
                    ApiClient.apiService.getProfilKonsumen(
                        "Bearer $accessToken"
                    )

                if (response.isSuccessful) {

                    val profil = response.body()?.data

                    if (
                        profil?.garis_lintang != null &&
                        profil.garis_bujur != null
                    ) {

                        val latitude = profil.garis_lintang
                        val longitude = profil.garis_bujur

                        isiKoordinat(latitude, longitude)

                        val lokasi = GeoPoint(
                            latitude,
                            longitude
                        )

                        tampilkanMarker(lokasi)

                        mapView.controller.setZoom(15.0)
                        mapView.controller.setCenter(lokasi)
                    }

                } else {

                    Toast.makeText(
                        this@LokasiKonsumenActivity,
                        "Gagal mengambil profil: ${response.code()}",
                        Toast.LENGTH_SHORT
                    ).show()
                }

            } catch (e: Exception) {

                Toast.makeText(
                    this@LokasiKonsumenActivity,
                    "Gagal memuat lokasi: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun periksaIzinLokasi() {

        val fine = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val coarse = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (fine || coarse) {

            ambilLokasiGPS()

        } else {

            izinLokasi.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    private fun ambilLokasiGPS() {

        val fine = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val coarse = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!fine && !coarse) {
            periksaIzinLokasi()
            return
        }

        fusedLocationClient.getCurrentLocation(
            Priority.PRIORITY_HIGH_ACCURACY,
            null
        ).addOnSuccessListener { location: Location? ->

            if (location != null) {

                isiKoordinat(
                    location.latitude,
                    location.longitude
                )

                val lokasi = GeoPoint(
                    location.latitude,
                    location.longitude
                )

                tampilkanMarker(lokasi)

                mapView.controller.setZoom(16.0)
                mapView.controller.setCenter(lokasi)

                Toast.makeText(
                    this,
                    "Lokasi GPS berhasil diperoleh.",
                    Toast.LENGTH_SHORT
                ).show()

            } else {

                Toast.makeText(
                    this,
                    "Lokasi tidak ditemukan. Pastikan GPS aktif.",
                    Toast.LENGTH_LONG
                ).show()
            }

        }.addOnFailureListener {

            Toast.makeText(
                this,
                "Gagal mengambil lokasi GPS: ${it.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun simpanLokasi() {

        val latitude =
            edtLatitude.text.toString().toDoubleOrNull()

        val longitude =
            edtLongitude.text.toString().toDoubleOrNull()

        if (latitude == null || longitude == null) {

            Toast.makeText(
                this,
                "Ambil lokasi GPS atau pilih titik pada peta.",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        if (
            latitude !in -90.0..90.0 ||
            longitude !in -180.0..180.0
        ) {

            Toast.makeText(
                this,
                "Koordinat lokasi tidak valid.",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        lifecycleScope.launch {
            try {

                val request = UpdateLokasiKonsumenRequest(
                    latitude = latitude,
                    longitude = longitude
                )

                val response =
                    ApiClient.apiService.updateLokasiKonsumen(
                        authorization = "Bearer $accessToken",
                        request = request
                    )

                if (
                    response.isSuccessful &&
                    response.body()?.success == true
                ) {

                    Toast.makeText(
                        this@LokasiKonsumenActivity,
                        "Lokasi berhasil disimpan.",
                        Toast.LENGTH_LONG
                    ).show()

                    finish()

                } else {

                    Toast.makeText(
                        this@LokasiKonsumenActivity,
                        "Gagal menyimpan lokasi: ${response.code()}",
                        Toast.LENGTH_LONG
                    ).show()
                }

            } catch (e: Exception) {

                Toast.makeText(
                    this@LokasiKonsumenActivity,
                    "Kesalahan menyimpan lokasi: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    override fun onResume() {
        super.onResume()

        if (::mapView.isInitialized) {
            mapView.onResume()
        }
    }

    override fun onPause() {

        if (::mapView.isInitialized) {
            mapView.onPause()
        }

        super.onPause()
    }

    override fun onDestroy() {

        if (::mapView.isInitialized) {
            mapView.onDetach()
        }

        super.onDestroy()
    }
}
