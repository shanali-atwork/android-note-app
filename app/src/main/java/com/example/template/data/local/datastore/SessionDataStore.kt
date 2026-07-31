package com.example.template.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.template.domain.model.Session
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "session_preferences"
)

@Singleton
class SessionDataStore @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val dataStore: DataStore<Preferences> = context.sessionDataStore

    private object Keys {
        val AUTH_TOKEN = stringPreferencesKey("auth_token")
        val USER_EMAIL = stringPreferencesKey("user_email")
        val USER_NAME = stringPreferencesKey("user_name")
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
    }

    val sessionFlow: Flow<Session> = dataStore.data.map { prefs ->
        Session(
            token = prefs[Keys.AUTH_TOKEN].orEmpty(),
            email = prefs[Keys.USER_EMAIL].orEmpty(),
            name = prefs[Keys.USER_NAME].orEmpty(),
            isLoggedIn = prefs[Keys.IS_LOGGED_IN] ?: false,
        )
    }

    suspend fun getSession(): Session = sessionFlow.first()

    suspend fun saveSession(token: String, email: String, name: String) {
        dataStore.edit { prefs ->
            prefs[Keys.AUTH_TOKEN] = token
            prefs[Keys.USER_EMAIL] = email
            prefs[Keys.USER_NAME] = name
            prefs[Keys.IS_LOGGED_IN] = true
        }
    }

    suspend fun clearSession() {
        dataStore.edit { prefs ->
            prefs.clear()
        }
    }
}

/** Test-friendly DataStore wrapper that accepts an injected DataStore. */
class SessionPreferencesStore(
    private val dataStore: DataStore<Preferences>,
) {
    private object Keys {
        val AUTH_TOKEN = stringPreferencesKey("auth_token")
        val USER_EMAIL = stringPreferencesKey("user_email")
        val USER_NAME = stringPreferencesKey("user_name")
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
    }

    val sessionFlow: Flow<Session> = dataStore.data.map { prefs ->
        Session(
            token = prefs[Keys.AUTH_TOKEN].orEmpty(),
            email = prefs[Keys.USER_EMAIL].orEmpty(),
            name = prefs[Keys.USER_NAME].orEmpty(),
            isLoggedIn = prefs[Keys.IS_LOGGED_IN] ?: false,
        )
    }

    suspend fun getSession(): Session = sessionFlow.first()

    suspend fun saveSession(token: String, email: String, name: String) {
        dataStore.edit { prefs ->
            prefs[Keys.AUTH_TOKEN] = token
            prefs[Keys.USER_EMAIL] = email
            prefs[Keys.USER_NAME] = name
            prefs[Keys.IS_LOGGED_IN] = true
        }
    }

    suspend fun clearSession() {
        dataStore.edit { it.clear() }
    }
}
