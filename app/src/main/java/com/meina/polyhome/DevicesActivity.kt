package com.meina.polyhome

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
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

    // Numéro de la maison de l'utilisateur, connu après la réponse du serveur
    private var houseId: Int = 0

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

        loadHouses()
    }

    // Demande au serveur la liste des maisons de l'utilisateur
    private fun loadHouses() {
        Api().get<List<HouseData>>(
            "https://polyhome.lesmoulinsdudev.com/api/houses",
            ::loadHousesSuccess,
            token
        )
    }

    // Garde la maison dont l'utilisateur est propriétaire et affiche son numéro
    private fun loadHousesSuccess(responseCode: Int, houses: List<HouseData>?) {
        runOnUiThread {
            if (responseCode == 200 && houses != null) {
                for (house in houses) {
                    if (house.owner) {
                        houseId = house.houseId
                    }
                }
                findViewById<TextView>(R.id.texteMaison).text = "Maison n°$houseId"
            } else {
                Toast.makeText(this, "Impossible de récupérer la maison", Toast.LENGTH_SHORT).show()
            }
        }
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