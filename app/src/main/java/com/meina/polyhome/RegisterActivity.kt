package com.meina.polyhome

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class RegisterActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_register)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    // Envoie le login et le mot de passe saisis au serveur pour créer le compte
    fun register(view: View) {
        val login = findViewById<EditText>(R.id.champLogin).text.toString()
        val motDePasse = findViewById<EditText>(R.id.champMotDePasse).text.toString()

        // Inutile d'appeler le serveur si un champ est vide
        if (login.isEmpty() || motDePasse.isEmpty()) {
            Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show()
            return
        }

        val donnees = RegisterData(login, motDePasse)

        Api().post<RegisterData>(
            "https://polyhome.lesmoulinsdudev.com/api/users/register",
            donnees,
            ::registerSuccess
        )
    }

    // Affiche le résultat de la création de compte selon le code renvoyé par le serveur
    private fun registerSuccess(responseCode: Int) {
        // La réponse arrive hors du thread principal, or seul lui peut modifier l'écran
        runOnUiThread {
            if (responseCode == 200) {
                Toast.makeText(this, "Compte créé !", Toast.LENGTH_SHORT).show()
                finish()
            } else if (responseCode == 409) {
                Toast.makeText(this, "Ce login est déjà utilisé", Toast.LENGTH_SHORT).show()
            } else if (responseCode == 400) {
                Toast.makeText(this, "Données incorrectes", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Erreur serveur, réessayez plus tard", Toast.LENGTH_SHORT).show()
            }
        }
    }
}