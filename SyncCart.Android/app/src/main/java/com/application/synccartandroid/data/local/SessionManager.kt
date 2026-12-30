package com.application.synccartandroid.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore by preferencesDataStore(name = "synccart_session")

data class UserSession(
    val userId: Int,
    val userEmail: String,
    val houseId: Int?
)

class SessionManager(private val context: Context) {

    private companion object {
        val USER_ID_KEY = intPreferencesKey("user_id")
        val USER_EMAIL_KEY = stringPreferencesKey("user_email")
        val HOUSE_ID_KEY = intPreferencesKey("house_id")
    }

    val sessionFlow: Flow<UserSession?> = context.sessionDataStore.data.map { prefs ->
        val userId = prefs[USER_ID_KEY]
        val userEmail = prefs[USER_EMAIL_KEY]
        val houseId = prefs[HOUSE_ID_KEY]

        if (userId != null && !userEmail.isNullOrBlank()) {
            UserSession(
                userId = userId,
                userEmail = userEmail,
                houseId = houseId
            )
        } else {
            null
        }
    }

    suspend fun saveSession(userId: Int, email: String, houseId: Int?) {
        context.sessionDataStore.edit { prefs ->
            prefs[USER_ID_KEY] = userId
            prefs[USER_EMAIL_KEY] = email
            if (houseId != null) {
                prefs[HOUSE_ID_KEY] = houseId
            } else {
                prefs.remove(HOUSE_ID_KEY)
            }
        }
    }

    suspend fun updateHouseId(houseId: Int) {
        context.sessionDataStore.edit { prefs ->
            prefs[HOUSE_ID_KEY] = houseId
        }
    }

    suspend fun clearSession() {
        context.sessionDataStore.edit { prefs ->
            prefs.clear()
        }
    }
}