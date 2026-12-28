package com.meina.polyhome

// Périphérique de la maison (volet, porte de garage, lumière)
data class DeviceData(
    val id: String,
    val type: String,
    val availableCommands: List<String>,
    val opening: Double?,
    val power: Double?
)