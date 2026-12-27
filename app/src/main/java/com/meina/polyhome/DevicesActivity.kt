package com.meina.polyhome

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch

class DevicesActivity : AppCompatActivity() {

    private val mainScope = MainScope()

    // Token reçu depuis l'écran de connexion, nécessaire pour chaque appel à l'API
    private var token: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_devices)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        token = intent.getStringExtra("token") ?: ""
    }

    // Supprime le token enregistré puis revient à l'écran de connexion
    fun deconnexion(view: View) {
        mainScope.launch {
            TokenStorage(this@DevicesActivity).delete()
            val intent = Intent(this@DevicesActivity, LoginActivity::class.java)
            startActivity(intent)
            finish()
        }
    }
}