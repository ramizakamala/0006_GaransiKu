package com.example.garansiku.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(name = "garansiku_session")

class TokenStore(private val context: Context) {
    private val accessKey = stringPreferencesKey("access_token")
    private val refreshKey = stringPreferencesKey("refresh_token")
    private val roleKey = stringPreferencesKey("role")

    val loggedIn: Flow<Boolean> = context.sessionDataStore.data.map { !it[accessKey].isNullOrEmpty() }

    val role: Flow<String> = context.sessionDataStore.data.map { it[roleKey] ?: "" }

    suspend fun accessToken(): String? = context.sessionDataStore.data.first()[accessKey]

    suspend fun refreshToken(): String? = context.sessionDataStore.data.first()[refreshKey]

    suspend fun save(accessToken: String, refreshToken: String, role: String) {
        context.sessionDataStore.edit {
            it[accessKey] = accessToken
            it[refreshKey] = refreshToken
            it[roleKey] = role
        }
    }

    suspend fun saveAccessToken(accessToken: String) {
        context.sessionDataStore.edit { it[accessKey] = accessToken }
    }

    suspend fun clear() {
        context.sessionDataStore.edit { it.clear() }
    }
}
