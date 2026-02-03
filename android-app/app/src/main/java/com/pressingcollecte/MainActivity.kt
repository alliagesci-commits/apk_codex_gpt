package com.pressingcollecte

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.snackbar.Snackbar

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        Snackbar.make(findViewById(android.R.id.content),
            "Bienvenue dans l'application de collecte Pressing",
            Snackbar.LENGTH_LONG
        ).show()
    }
}
