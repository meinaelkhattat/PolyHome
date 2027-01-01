package com.meina.polyhome

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView

// Fait le lien entre la liste des périphériques et le layout d'une ligne de la ListView
class DeviceAdapter(
    context: Context,
    private val dataSource: ArrayList<DeviceData>
) : BaseAdapter() {

    private val inflater: LayoutInflater =
        context.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater

    override fun getCount(): Int {
        return dataSource.size
    }

    override fun getItem(position: Int): Any {
        return dataSource[position]
    }

    override fun getItemId(position: Int): Long {
        return position.toLong()
    }

    // Remplit une ligne de la liste avec les informations du périphérique
    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        // On réutilise la ligne fournie par Android si elle existe, sinon on en crée une
        val rowView = convertView ?: inflater.inflate(R.layout.device_list_item, parent, false)
        val device = dataSource[position]

        rowView.findViewById<TextView>(R.id.texteNomPeripherique).text = device.id
        rowView.findViewById<TextView>(R.id.texteTypePeripherique).text = typeEnFrancais(device.type)
        rowView.findViewById<TextView>(R.id.texteEtatPeripherique).text = etat(device)

        return rowView
    }

    // Traduit le type renvoyé par le serveur
    private fun typeEnFrancais(type: String): String {
        return when (type) {
            "light" -> "Lumière"
            "rolling shutter" -> "Volet roulant"
            "garage door" -> "Porte de garage"
            else -> type
        }
    }

    // Décrit l'état actuel : ouverture pour un volet ou une porte, allumé ou éteint pour une lumière
    private fun etat(device: DeviceData): String {
        val opening = device.opening
        if (opening != null) {
            // Le serveur donne l'ouverture entre 0 (fermé) et 1 (ouvert)
            return "Ouverture : ${(opening * 100).toInt()} %"
        }
        val power = device.power
        if (power != null) {
            if (power > 0) {
                return "Allumé"
            }
            return "Éteint"
        }
        return ""
    }
}