package com.meina.polyhome

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.firstOrNull

// Fichier de préférences créé une seule fois pour toute l'application
private val Context.tokenStore by preferencesDataStore(name = "token")

// Enregistre, lit et supprime le token sur le téléphone
class TokenStorage(private val context: Context) {

    private val tokenKey = stringPreferencesKey("token")

    suspend fun write(token: String) {
        context.tokenStore.edit { preferences ->
            preferences[tokenKey] = token
        }
    }

    // Renvoie null si aucun token n'est enregistré
    suspend fun read(): String? {
        return context.tokenStore.data.firstOrNull()?.get(tokenKey)
    }

    // Sert à la déconnexion
    suspend fun delete() {
        context.tokenStore.edit { preferences ->
            preferences.remove(tokenKey)
        }
    }
}