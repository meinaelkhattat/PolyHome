package com.meina.polyhome

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class LoginActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    // Envoie les identifiants au serveur pour récupérer un token
    fun login(view: View) {
        val login = findViewById<EditText>(R.id.champLogin).text.toString()
        val motDePasse = findViewById<EditText>(R.id.champMotDePasse).text.toString()

        if (login.isEmpty() || motDePasse.isEmpty()) {
            Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show()
            return
        }

        val donnees = LoginData(login, motDePasse)

        Api().post<LoginData, TokenData>(
            "https://polyhome.lesmoulinsdudev.com/api/users/auth",
            donnees,
            ::loginSuccess
        )
    }

    // Ouvre l'écran d'accueil si la connexion a réussi, sinon affiche l'erreur
    private fun loginSuccess(responseCode: Int, tokenData: TokenData?) {
        runOnUiThread {
            if (responseCode == 200 && tokenData != null) {
                val intent = Intent(this, DevicesActivity::class.java)
                intent.putExtra("token", tokenData.token)
                startActivity(intent)
                // On ferme la connexion pour que le bouton retour ne revienne pas dessus
                finish()
            } else if (responseCode == 404) {
                Toast.makeText(this, "Login ou mot de passe incorrect", Toast.LENGTH_SHORT).show()
            } else if (responseCode == 400) {
                Toast.makeText(this, "Données incorrectes", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Erreur serveur, réessayez plus tard", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Ouvre l'écran de création de compte
    fun ouvrirInscription(view: View) {
        val intent = Intent(this, RegisterActivity::class.java)
        startActivity(intent)
    }
}