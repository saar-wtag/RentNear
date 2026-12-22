package com.example.rentnear.ui.viewModels

import android.util.Log
import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rentnear.data.auth.AuthRepository
import com.example.rentnear.data.auth.SessionManager
import com.example.rentnear.ui.states.AuthState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okio.IOException
import javax.inject.Inject

@HiltViewModel
class AuthviewModel
    @Inject
    constructor(
        private val authRepository: AuthRepository,
        private val sessionManager: SessionManager,
    ) : ViewModel() {
        private val _authState = MutableStateFlow(AuthState())
        val authState = _authState.asStateFlow()

        val isLoggedIn = sessionManager.isLoggedIn
        val currentSesssion = sessionManager.currentSession
        val sessionRestorationStatus = sessionManager.sessionRestorationStatus

        init {
            viewModelScope.launch {
                sessionManager.restoreSession()
            }
        }

        fun showRegistration(registering: Boolean) {
            _authState.update {
                it.copy(
                    registering = registering,
                    message = null,
                    nameError = null,
                    emailError = null,
                    passwordError = null,
                    success = false,
                )
            }
        }

        fun register(
            name: String,
            email: String,
            password: String,
            isRemembered: Boolean = false,
        ) {
            if (_authState.value.isLoading) {
                return
            }
            val cleanName = name.trim()
            val cleanEmail = email.trim()
            val cleanPassword = password.trim()

            val nameError =
                if (_authState.value.registering && cleanName.isEmpty()) {
                    "Name cannot be empty"
                } else {
                    null
                }
            var emailError =
                if (cleanEmail.isEmpty()) {
                    "Email cannot be empty"
                } else if (!isValidEmail(cleanEmail)) {
                    "Invalid Email"
                } else {
                    null
                }
            val passwordError =
                if (cleanPassword.isEmpty()) {
                    "Password cannot be empty"
                } else {
                    null
                }

            _authState.update {
                it.copy(
                    nameError = nameError,
                    emailError = emailError,
                    passwordError = passwordError,
                )
            }

            if (nameError != null || emailError != null || passwordError != null) {
                return
            }

            _authState.update {
                it.copy(isLoading = true, message = null)
            }

            // Sign iIn / Register
            viewModelScope.launch {
                try {
                    val success =
                        if (_authState.value.registering) {
                            authRepository.register(
                                name = cleanName,
                                email = cleanEmail,
                                password = cleanPassword,
                            )
                        } else {
                            Log.d("authViewModel", "email: $cleanEmail, password: $cleanPassword, isRemembered: $isRemembered")
                            authRepository.singIn(
                                email = cleanEmail,
                                password = cleanPassword,
                                isRemembered = isRemembered,
                            )
                        }

                    _authState.update {
                        it.copy(
                            isLoading = false,
                            success = success,
                            signedIn = success && !it.registering,
                            message =
                                if (success) {
                                    if (it.registering) "Registration Successful" else "Sign In Successful"
                                } else {
                                    if (it.registering) "Email Already registered" else "Invalid Email or Password"
                                },
                        )
                    }
                } catch (e: IOException) {
                    _authState.update {
                        it.copy(
                            isLoading = false,
                            message = "Network Error",
                        )
                    }
                } finally {
                    _authState.update {
                        it.copy(
                            isLoading = false,
                        )
                    }
                }
            }
        }

        private fun isValidEmail(email: String): Boolean =
            email.length <= 254 &&
                Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }
