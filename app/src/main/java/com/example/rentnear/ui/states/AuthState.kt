package com.example.rentnear.ui.states

data class AuthState(
    val signedIn: Boolean = false,
    val message: String? = "",
    val registering: Boolean = false,
    val isLoading: Boolean = false,
    val success: Boolean = false,
    val nameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
)
