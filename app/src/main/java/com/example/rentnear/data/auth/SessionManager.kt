package com.example.rentnear.data.auth

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.rentnear.ui.states.ProfileState
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_session_prefs")

@Singleton
class SessionManager @Inject constructor(
    @ApplicationContext private val context: Context) {

    companion object {
        private val KEY_IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        private val KEY_USER_EMAIL = stringPreferencesKey("user_email")
        private val KEY_USER_NAME = stringPreferencesKey("user_name")
    }

    // save login state
    suspend fun saveSession(userEmail: String?, userName: String?) {
        context.dataStore.edit { preferences ->
            preferences[KEY_IS_LOGGED_IN] = true
            preferences[KEY_USER_EMAIL] = userEmail as String
            preferences[KEY_USER_NAME] = userName as String
        }
    }

    // check for current sign in session
    val isLoggedIn: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[KEY_IS_LOGGED_IN] ?: false
        }

    val profileState: Flow<ProfileState> = context.dataStore.data.map {
        preferences ->
        ProfileState(
            email = preferences[KEY_USER_EMAIL] ?: "",
            name = preferences[KEY_USER_NAME] ?: ""
        )
    }

    // delete login state
   suspend fun deleteLoginState(){
       context.dataStore.edit {
            preference->
           preference.clear()
       }
   }
}