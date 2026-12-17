package com.example.fishpreuner

import android.Manifest
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.example.fishpreuner.core.network.ApiClient
import com.example.fishpreuner.data.remote.dto.ProfilUmkmDto
import com.example.fishpreuner.data.remote.dto.UpdateLokasiUmkmRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.launch
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Overlay
import java.util.Locale

class LokasiUmkmActivity : AppCompatActivity() {

    private lateinit var edtNamaUsaha: EditText
    private lateinit var edtAlamatUsaha: EditText
    private lateinit var edtDeskripsiUsaha: EditText
    private lateinit var edtLatitude: EditText
    private lateinit var edtLongitude: EditText
    private lateinit var btnAmbilLokasi: Button
    private lateinit var btnSimpanLokasi: Button
    private lateinit var mapLokasi: MapView

    private var lokasiTerpilih: GeoPoint? = null
    private var markerLokasi: Marker? = null
    private var profilSaatIni: ProfilUmkmDto? = null

    private val fusedLocationClient by lazy {
        LocationServices.getFusedLocationProviderClient(this)
    }

    private val izinLokasiLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { izin ->

            val diizinkan =
                izin[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                        izin[Manifest.permission.ACCESS_COARSE_LOCATION] == true

            if (diizinkan) {
                ambilLokasiGPS()
            } else {
                tampilkanPesan(
                    "Izin lokasi diperlukan untuk menggunakan GPS."
                )
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Configuration.getInstance().apply {
            userAgentValue =
                "FISHPREUNER/1.0 (com.example.fishpreuner)"
        }

        setContentView(R.layout.activity_lokasi_umkm)

        edtNamaUsaha = findViewById(R.id.edtNamaUsahaLokasi)
        edtAlamatUsaha = findViewById(R.id.edtAlamatUsahaLokasi)
        edtDeskripsiUsaha = findViewById(R.id.edtDeskripsiUsahaLokasi)
        edtLatitude = findViewById(R.id.edtLatitudeLokasi)
        edtLongitude = findViewById(R.id.edtLongitudeLokasi)
        btnAmbilLokasi = findViewById(R.id.btnAmbilLokasiGPS)
        btnSimpanLokasi = findViewById(R.id.btnSimpanLokasi)
        mapLokasi = findViewById(R.id.mapLokasiUmkm)

        aturPeta()
        aturNavigasi()

        findViewById<ImageView>(R.id.btnKembaliLokasi)
            .setOnClickListener {
                finish()
            }

        btnAmbilLokasi.setOnClickListener {
            periksaIzinLokasi()
        }

        btnSimpanLokasi.setOnClickListener {
            simpanLokasi()
        }

        ambilProfilUmkm()
    }

    // Atur navigasi menu bawah
    private fun aturNavigasi() {
        findViewById<View>(R.id.navBeranda).setOnClickListener {
            bukaHalaman(DashboardUmkmActivity::class.java)
        }

        findViewById<View>(R.id.navProduk).setOnClickListener {
            bukaHalaman(ProdukUmkmActivity::class.java)
        }

        findViewById<View>(R.id.navPesanan).setOnClickListener {
            bukaHalaman(PesananUmkmActivity::class.java)
        }

        findViewById<View>(R.id.navStok).setOnClickListener {
            bukaHalaman(StokUmkmActivity::class.java)
        }

        findViewById<View>(R.id.navProfil).setOnClickListener {
            finish()
        }
    }

    // Pindah ke halaman menu
    private fun bukaHalaman(halaman: Class<*>) {
        val intent = Intent(this, halaman)
        startActivity(intent)
        finish()
    }

    // Atur tampilan OpenStreetMap
    private fun aturPeta() {
        mapLokasi.setTileSource(TileSourceFactory.MAPNIK)
        mapLokasi.setMultiTouchControls(true)
        mapLokasi.controller.setZoom(5.0)
        mapLokasi.controller.setCenter(
            GeoPoint(-2.5489, 118.0149)
        )

        mapLokasi.overlays.add(
            object : Overlay() {
                override fun onSingleTapConfirmed(
                    e: MotionEvent,
                    mapView: MapView
                ): Boolean {

                    val geoPoint = mapView.projection.fromPixels(
                        e.x.toInt(),
                        e.y.toInt()
                    ) as GeoPoint

                    lokasiTerpilih = geoPoint

                    edtLatitude.setText(
                        String.format(
                            Locale.US,
                            "%.6f",
                            geoPoint.latitude
                        )
                    )

                    edtLongitude.setText(
                        String.format(
                            Locale.US,
                            "%.6f",
                            geoPoint.longitude
                        )
                    )

                    tampilkanMarker(geoPoint)
                    return true
                }
            }
        )
    }

    // Ambil profil UMKM
    private fun ambilProfilUmkm() {
        val token = getSharedPreferences(
            "fishpreuner_session",
            MODE_PRIVATE
        ).getString("access_token", null)

        if (token.isNullOrEmpty()) {
            tampilkanPesan("Sesi login tidak ditemukan.")
            return
        }

        lifecycleScope.launch {
            try {
                val response = ApiClient.apiService.getProfilUmkm(
                    "Bearer $token"
                )

                if (
                    response.isSuccessful &&
                    response.body()?.success == true
                ) {
                    val profil = response.body()?.data

                    if (profil != null) {
                        profilSaatIni = profil

                        edtNamaUsaha.setText(profil.nama_usaha)
                        edtAlamatUsaha.setText(profil.alamat)
                        edtDeskripsiUsaha.setText(
                            profil.deskripsi_usaha.orEmpty()
                        )

                        if (
                            profil.garis_lintang != null &&
                            profil.garis_bujur != null
                        ) {
                            val lokasi = GeoPoint(
                                profil.garis_lintang,
                                profil.garis_bujur
                            )

                            lokasiTerpilih = lokasi

                            edtLatitude.setText(
                                profil.garis_lintang.toString()
                            )

                            edtLongitude.setText(
                                profil.garis_bujur.toString()
                            )

                            tampilkanMarker(lokasi)
                        }
                    }
                } else {
                    tampilkanPesan(
                        response.body()?.message
                            ?: "Gagal mengambil profil UMKM."
                    )
                }
            } catch (e: Exception) {
                tampilkanPesan(
                    "Gagal terhubung ke server: ${e.message}"
                )
            }
        }
    }

    // Tampilkan marker lokasi
    private fun tampilkanMarker(lokasi: GeoPoint) {
        markerLokasi?.let {
            mapLokasi.overlays.remove(it)
        }

        val marker = Marker(mapLokasi).apply {
            position = lokasi
            title = "Lokasi Usaha UMKM"
            snippet = "Titik lokasi usaha yang dipilih"
            setAnchor(
                Marker.ANCHOR_CENTER,
                Marker.ANCHOR_BOTTOM
            )
        }

        markerLokasi = marker
        mapLokasi.overlays.add(marker)

        mapLokasi.controller.setZoom(17.0)
        mapLokasi.controller.animateTo(lokasi)
        mapLokasi.invalidate()
    }

    // Periksa izin GPS
    private fun periksaIzinLokasi() {
        val izinFine = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val izinCoarse = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (izinFine || izinCoarse) {
            ambilLokasiGPS()
        } else {
            izinLokasiLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    // Ambil lokasi GPS
    private fun ambilLokasiGPS() {
        val izinFine = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val izinCoarse = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!izinFine && !izinCoarse) {
            tampilkanPesan("Izin lokasi belum diberikan.")
            return
        }

        btnAmbilLokasi.isEnabled = false

        try {
            fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                null
            ).addOnSuccessListener { location: Location? ->

                btnAmbilLokasi.isEnabled = true

                if (location != null) {
                    val lokasi = GeoPoint(
                        location.latitude,
                        location.longitude
                    )

                    tampilkanDialogLokasi(lokasi)

                } else {
                    tampilkanPesan(
                        "Lokasi belum ditemukan. Pastikan GPS aktif."
                    )
                }

            }.addOnFailureListener {
                btnAmbilLokasi.isEnabled = true

                tampilkanPesan(
                    "Gagal mengambil lokasi GPS: ${it.message}"
                )
            }

        } catch (e: SecurityException) {
            btnAmbilLokasi.isEnabled = true
            tampilkanPesan("Izin lokasi tidak tersedia.")
        }
    }

    // Tampilkan pop-up konfirmasi lokasi GPS
    private fun tampilkanDialogLokasi(lokasi: GeoPoint) {
        val dialogView = LayoutInflater.from(this)
            .inflate(R.layout.dialog_konfirmasi_lokasi, null)

        val txtLatitude = dialogView.findViewById<TextView>(
            R.id.txtLatitudeDialog
        )

        val txtLongitude = dialogView.findViewById<TextView>(
            R.id.txtLongitudeDialog
        )

        val txtAlamat = dialogView.findViewById<TextView>(
            R.id.txtAlamatDialog
        )

        txtLatitude.text = String.format(
            Locale.US,
            "%.6f",
            lokasi.latitude
        )

        txtLongitude.text = String.format(
            Locale.US,
            "%.6f",
            lokasi.longitude
        )

        txtAlamat.text = edtAlamatUsaha.text.toString().ifBlank {
            "Alamat usaha belum tersedia"
        }

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(false)
            .create()

        dialogView.findViewById<TextView>(
            R.id.btnBatalLokasiDialog
        ).setOnClickListener {
            dialog.dismiss()
        }

        dialogView.findViewById<Button>(
            R.id.btnGunakanLokasiDialog
        ).setOnClickListener {

            lokasiTerpilih = lokasi

            edtLatitude.setText(
                String.format(
                    Locale.US,
                    "%.6f",
                    lokasi.latitude
                )
            )

            edtLongitude.setText(
                String.format(
                    Locale.US,
                    "%.6f",
                    lokasi.longitude
                )
            )

            tampilkanMarker(lokasi)

            dialog.dismiss()
            tampilkanPesan("Lokasi GPS berhasil dipilih.")
        }

        dialog.show()

        dialog.window?.setBackgroundDrawableResource(
            android.R.color.transparent
        )
    }

    // Tampilkan pop-up lokasi berhasil disimpan
    private fun tampilkanDialogSuksesLokasi(
        latitude: Double,
        longitude: Double
    ) {
        val dialogView = LayoutInflater.from(this)
            .inflate(R.layout.dialog_sukses_lokasi, null)

        val txtLatitude = dialogView.findViewById<TextView>(
            R.id.txtLatitudeSukses
        )

        val txtLongitude = dialogView.findViewById<TextView>(
            R.id.txtLongitudeSukses
        )

        val txtAlamat = dialogView.findViewById<TextView>(
            R.id.txtAlamatSukses
        )

        txtLatitude.text = String.format(
            Locale.US,
            "%.6f",
            latitude
        )

        txtLongitude.text = String.format(
            Locale.US,
            "%.6f",
            longitude
        )

        txtAlamat.text = edtAlamatUsaha.text.toString().ifBlank {
            "Alamat usaha belum tersedia"
        }

        val namaUsaha = edtNamaUsaha.text.toString().ifBlank {
            "Usaha UMKM"
        }

        val txtKeterangan = dialogView.findViewById<TextView>(
            R.id.txtKeteranganSukses
        )

        txtKeterangan.text =
            "Koordinat lokasi $namaUsaha telah berhasil diperbarui."

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(false)
            .create()

        dialogView.findViewById<TextView>(
            R.id.btnKembaliProfilLokasi
        ).setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()

        dialog.window?.setBackgroundDrawableResource(
            android.R.color.transparent
        )

        dialog.window?.setDimAmount(0.5f)
    }

    // Simpan lokasi UMKM
    private fun simpanLokasi() {
        val latitude = edtLatitude.text.toString()
            .trim()
            .replace(",", ".")
            .toDoubleOrNull()

        val longitude = edtLongitude.text.toString()
            .trim()
            .replace(",", ".")
            .toDoubleOrNull()

        if (latitude == null || latitude !in -90.0..90.0) {
            edtLatitude.error = "Latitude harus antara -90 dan 90"
            return
        }

        if (longitude == null || longitude !in -180.0..180.0) {
            edtLongitude.error = "Longitude harus antara -180 dan 180"
            return
        }

        val token = getSharedPreferences(
            "fishpreuner_session",
            MODE_PRIVATE
        ).getString("access_token", null)

        if (token.isNullOrEmpty()) {
            tampilkanPesan("Sesi login tidak ditemukan.")
            return
        }

        btnSimpanLokasi.isEnabled = false

        lifecycleScope.launch {
            try {
                val request = UpdateLokasiUmkmRequest(
                    garis_lintang = latitude,
                    garis_bujur = longitude
                )

                val response = ApiClient.apiService.updateLokasiUmkm(
                    authorization = "Bearer $token",
                    request = request
                )

                if (
                    response.isSuccessful &&
                    response.body()?.success == true
                ) {
                    val lokasi = GeoPoint(latitude, longitude)
                    lokasiTerpilih = lokasi

                    tampilkanMarker(lokasi)

                    tampilkanDialogSuksesLokasi(
                        latitude,
                        longitude
                    )

                } else {
                    tampilkanPesan(
                        response.body()?.message
                            ?: response.errorBody()?.string()
                            ?: "Gagal menyimpan lokasi."
                    )
                }

            } catch (e: Exception) {
                tampilkanPesan(
                    "Gagal menyimpan lokasi: ${e.message}"
                )
            } finally {
                btnSimpanLokasi.isEnabled = true
            }
        }
    }

    // Kelola siklus hidup peta
    override fun onResume() {
        super.onResume()

        if (::mapLokasi.isInitialized) {
            mapLokasi.onResume()
        }
    }

    override fun onPause() {
        if (::mapLokasi.isInitialized) {
            mapLokasi.onPause()
        }

        super.onPause()
    }

    override fun onDestroy() {
        if (::mapLokasi.isInitialized) {
            mapLokasi.onDetach()
        }

        super.onDestroy()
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
