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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_session_prefs")

@Singleton
class SessionManager
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
    ) {
        companion object {
            private val KEY_IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
            private val KEY_USER_EMAIL = stringPreferencesKey("user_email")
            private val KEY_USER_NAME = stringPreferencesKey("user_name")
        }

        private val _currentSession = MutableStateFlow<ProfileState?>(null)
        val currentSession = _currentSession.asStateFlow()
        private var isRemembered = false
        private val _sessionRestorationStatus = MutableStateFlow<Boolean>(true)
        val sessionRestorationStatus = _sessionRestorationStatus.asStateFlow()

        // check for current sign in session
        val isLoggedIn: Flow<Boolean> = currentSession.map { session -> session != null }

        // profile state using Stateflow
        val profileState: Flow<ProfileState> =
            currentSession.map { session ->
                session ?: ProfileState("", "")
            }
        // Using preferences DataStore
        //    val profileState: Flow<ProfileState> = context.dataStore.data.map {
        //            preferences ->
        //        ProfileState(
        //            email = preferences[KEY_USER_EMAIL] ?: "",
        //            name = preferences[KEY_USER_NAME] ?: ""
        //        )
        //    }
        // save login state

        suspend fun saveSession(
            userEmail: String?,
            userName: String?,
            rememberMe: Boolean,
        ) {
            context.dataStore.edit { preferences ->
                if (rememberMe) {
                    preferences[KEY_IS_LOGGED_IN] = true
                    preferences[KEY_USER_EMAIL] = userEmail as String
                    preferences[KEY_USER_NAME] = userName as String
                } else {
                    preferences.clear()
                }
            }
            isRemembered = rememberMe
            _currentSession.value =
                ProfileState(
                    email = userEmail as String,
                    name = userName as String,
                )
        }

        // restore the remmber session
        suspend fun restoreSession() {
            if (!sessionRestorationStatus.value) {
                return
            }
            // restiore the current session from the preferences
            val isLoggedIn = context.dataStore.data.first()[KEY_IS_LOGGED_IN] ?: false

            if (isLoggedIn) {
                context.dataStore.data.map { preferences ->
                    val userEmail = preferences[KEY_USER_EMAIL] ?: ""
                    val userName = preferences[KEY_USER_NAME] ?: ""
                    _currentSession.value =
                        ProfileState(
                            email = userEmail,
                            name = userName,
                        )
                    isRemembered = true
                }
            } else {
                isRemembered = false
                _currentSession.value = null
            }
            _sessionRestorationStatus.value = false
        }

        // clear the temp session
        fun clearTempSession() {
            if (!isRemembered) {
                _currentSession.value = null
            }
        }

        // delete login state
        suspend fun deleteLoginState() {
            context.dataStore.edit { preference ->
                preference.clear()
            }
            isRemembered = false
            _currentSession.value = null
        }
    }
