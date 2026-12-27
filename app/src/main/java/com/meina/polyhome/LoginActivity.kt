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
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    // Portée dans laquelle on lance la lecture et l'écriture du token
    private val mainScope = MainScope()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        verifierTokenEnregistre()
    }

    // Si un token est déjà enregistré, l'utilisateur est déjà connecté
    private fun verifierTokenEnregistre() {
        mainScope.launch {
            val token = TokenStorage(this@LoginActivity).read()
            if (token != null) {
                ouvrirAccueil(token)
            }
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

    // Enregistre le token et ouvre l'accueil si la connexion a réussi, sinon affiche l'erreur
    private fun loginSuccess(responseCode: Int, tokenData: TokenData?) {
        runOnUiThread {
            when (responseCode) {
                200 -> {
                    if (tokenData != null) {
                        mainScope.launch {
                            TokenStorage(this@LoginActivity).write(tokenData.token)
                            ouvrirAccueil(tokenData.token)
                        }
                    }
                }
                404 -> Toast.makeText(this, "Login ou mot de passe incorrect", Toast.LENGTH_SHORT).show()
                400 -> Toast.makeText(this, "Données incorrectes", Toast.LENGTH_SHORT).show()
                else -> Toast.makeText(this, "Erreur serveur, réessayez plus tard", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Ouvre l'écran d'accueil avec le token et ferme la connexion
    private fun ouvrirAccueil(token: String) {
        val intent = Intent(this, DevicesActivity::class.java)
        intent.putExtra("token", token)
        startActivity(intent)
        // On ferme la connexion pour que le bouton retour ne revienne pas dessus
        finish()
    }

    // Ouvre l'écran de création de compte
    fun ouvrirInscription(view: View) {
        val intent = Intent(this, RegisterActivity::class.java)
        startActivity(intent)
    }
}