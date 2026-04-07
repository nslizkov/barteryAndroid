package com.example.bartery.core.auth

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking

private val Context.dataStore by preferencesDataStore(name = "bartery_prefs")

class TokenStore(
    private val context: Context,
) {
    private val tokenKey = stringPreferencesKey("auth_token")
    private val userIdKey = longPreferencesKey("user_id")

    val tokenFlow: Flow<String?> =
        context.dataStore.data.map { prefs -> prefs[tokenKey] }

    suspend fun setToken(token: String?) {
        context.dataStore.edit { prefs ->
            if (token.isNullOrBlank()) {
                prefs.remove(tokenKey)
            } else {
                prefs[tokenKey] = token
            }
        }
    }

    suspend fun setUserId(userId: Long) {
        context.dataStore.edit { prefs ->
            prefs[userIdKey] = userId
        }
    }

    fun getUserId(): Long? {
        return runBlocking {
            context.dataStore.data.map { prefs -> prefs[userIdKey] }.first()
        }
    }

    suspend fun clearToken() {
        context.dataStore.edit { prefs ->
            prefs.remove(tokenKey)
            prefs.remove(userIdKey)
        }
    }
}

