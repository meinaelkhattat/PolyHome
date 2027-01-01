package com.meina.polyhome

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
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

    // Périphériques affichés dans la liste
    private val devices: ArrayList<DeviceData> = ArrayList()

    private lateinit var adapter: DeviceAdapter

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

        initDevicesListView()
        loadHouses()
    }

    // Indique à la ListView quel adaptateur utiliser et avec quelles données
    private fun initDevicesListView() {
        adapter = DeviceAdapter(this, devices)
        findViewById<ListView>(R.id.listePeripheriques).adapter = adapter

        // Un clic sur un périphérique ouvre la liste de ses commandes
        findViewById<ListView>(R.id.listePeripheriques).setOnItemClickListener { _, _, position, _ ->
            showCommands(devices[position])
        }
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
                loadDevices()
            } else if (responseCode == 403) {
                sessionExpiree()
            } else {
                Toast.makeText(this, "Impossible de récupérer la maison", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Demande au serveur la liste des périphériques de la maison
    private fun loadDevices() {
        Api().get<DevicesData>(
            "https://polyhome.lesmoulinsdudev.com/api/houses/$houseId/devices",
            ::loadDevicesSuccess,
            token
        )
    }

    // Remplace la liste affichée par les périphériques reçus du serveur
    private fun loadDevicesSuccess(responseCode: Int, devicesData: DevicesData?) {
        runOnUiThread {
            if (responseCode == 200 && devicesData != null) {
                devices.clear()
                devices.addAll(devicesData.devices)
                adapter.notifyDataSetChanged()
            } else if (responseCode == 403) {
                sessionExpiree()
            } else {
                Toast.makeText(this, "Impossible de récupérer les périphériques", Toast.LENGTH_SHORT).show()
            }
            afficherMessageListeVide()
        }
    }

    // Affiche une boîte de dialogue avec les commandes disponibles du périphérique
    private fun showCommands(device: DeviceData) {
        val labels = ArrayList<String>()
        for (command in device.availableCommands) {
            labels.add(commandeEnFrancais(command))
        }

        AlertDialog.Builder(this)
            .setTitle(device.id)
            .setItems(labels.toTypedArray()) { _, which ->
                sendCommand(device.id, device.availableCommands[which])
            }
            .setNegativeButton("Annuler", null)
            .show()
    }

    // Traduit la commande renvoyée par le serveur pour l'afficher à l'utilisateur
    private fun commandeEnFrancais(command: String): String {
        return when (command) {
            "OPEN" -> "Ouvrir"
            "CLOSE" -> "Fermer"
            "STOP" -> "Arrêter"
            "TURN ON" -> "Allumer"
            "TURN OFF" -> "Éteindre"
            else -> command
        }
    }

    // Envoie la commande choisie au périphérique
    private fun sendCommand(deviceId: String, command: String) {
        // Une adresse web ne peut pas contenir d'espace : on le remplace par %20
        val deviceIdUrl = deviceId.replace(" ", "%20")
        Api().post<CommandData>(
            "https://polyhome.lesmoulinsdudev.com/api/houses/$houseId/devices/$deviceIdUrl/command",
            CommandData(command),
            ::sendCommandSuccess,
            token
        )
    }

    // Prévient l'utilisateur du résultat puis recharge la liste pour afficher le nouvel état
    private fun sendCommandSuccess(responseCode: Int) {
        runOnUiThread {
            if (responseCode == 200) {
                Toast.makeText(this, "Commande envoyée", Toast.LENGTH_SHORT).show()
                loadDevices()
            } else if (responseCode == 403) {
                sessionExpiree()
            } else {
                Toast.makeText(this, "La commande n'a pas pu être envoyée", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Affiche un message d'aide quand la maison n'a renvoyé aucun périphérique
    private fun afficherMessageListeVide() {
        val texteListeVide = findViewById<TextView>(R.id.texteListeVide)
        if (devices.isEmpty()) {
            texteListeVide.text = "Aucun périphérique trouvé. Ouvrez https://polyhome.lesmoulinsdudev.com?houseId=$houseId dans un navigateur, puis appuyez sur Actualiser."
            texteListeVide.visibility = View.VISIBLE
        } else {
            texteListeVide.visibility = View.GONE
        }
    }

    // Recharge la liste sans avoir à se reconnecter
    fun actualiser(view: View) {
        if (houseId == 0) {
            loadHouses()
        } else {
            loadDevices()
        }
    }

    // Le token n'est plus valable : on prévient l'utilisateur puis on le déconnecte
    private fun sessionExpiree() {
        Toast.makeText(this, "Session expirée, veuillez vous reconnecter", Toast.LENGTH_LONG).show()
        deconnexion(findViewById(R.id.boutonDeconnexion))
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