package com.example.gamevault.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.first

private val Context.sessionDataStore by preferencesDataStore(name = "gamevault_session")

class SessionManager(private val context: Context) {
    private val crypto = TokenCryptoManager()

    companion object {
        private val KEY_ACCESS_TOKEN = stringPreferencesKey("enc_access_token")
        private val KEY_REFRESH_TOKEN = stringPreferencesKey("enc_refresh_token")

        private val _sessionExpiredEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
        val sessionExpiredEvents: SharedFlow<Unit> = _sessionExpiredEvents.asSharedFlow()

        fun notifySessionExpired() {
            _sessionExpiredEvents.tryEmit(Unit)
        }
    }

    suspend fun saveTokens(accessToken: String, refreshToken: String) {
        val encAccess = crypto.encrypt(accessToken)
        val encRefresh = crypto.encrypt(refreshToken)
        context.sessionDataStore.edit { prefs ->
            prefs[KEY_ACCESS_TOKEN] = encAccess
            prefs[KEY_REFRESH_TOKEN] = encRefresh
        }
    }

    suspend fun getAccessToken(): String? {
        val prefs = context.sessionDataStore.data.first()
        val encrypted = prefs[KEY_ACCESS_TOKEN] ?: return null
        val decrypted = crypto.decrypt(encrypted)
        if (decrypted == null) {
            clearSession()
        }
        return decrypted
    }

    suspend fun getRefreshToken(): String? {
        val prefs = context.sessionDataStore.data.first()
        val encrypted = prefs[KEY_REFRESH_TOKEN] ?: return null
        val decrypted = crypto.decrypt(encrypted)
        if (decrypted == null) {
            clearSession()
        }
        return decrypted
    }

    suspend fun clearSession() {
        context.sessionDataStore.edit { prefs -> prefs.clear() }
    }
}