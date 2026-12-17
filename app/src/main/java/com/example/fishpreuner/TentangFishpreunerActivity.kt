package com.example.fishpreuner

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class TentangFishpreunerActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tentang_fishpreuner)

        findViewById<View>(R.id.btnKembaliTentang).setOnClickListener {
            finish()
        }
    }
}
