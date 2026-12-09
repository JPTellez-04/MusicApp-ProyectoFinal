package com.jptellez.musicapp.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "session")

class TokenManager(context: Context) {
    private val appContext = context.applicationContext

    private val tokenKey = stringPreferencesKey("access_token")
    private val userIdKey = intPreferencesKey("user_id")

    val token: Flow<String?> =
        appContext.dataStore.data
            .map { preferences -> preferences[tokenKey] }
            .distinctUntilChanged()

    val userId: Flow<Int?> =
        appContext.dataStore.data
            .map { preferences -> preferences[userIdKey] }
            .distinctUntilChanged()

    val isLoggedIn: Flow<Boolean> =
        token.map { !it.isNullOrBlank() }
            .distinctUntilChanged()

    suspend fun saveSession(token: String, userId: Int) {
        appContext.dataStore.edit { preferences ->
            preferences[tokenKey] = token
            preferences[userIdKey] = userId
        }
    }

    suspend fun clearSession() {
        appContext.dataStore.edit { preferences ->
            preferences.remove(tokenKey)
            preferences.remove(userIdKey)
        }
    }
}