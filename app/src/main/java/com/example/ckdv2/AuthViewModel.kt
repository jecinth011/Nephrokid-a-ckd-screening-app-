package com.example.ckdv2

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel

// Very small UI-only auth state for navigation between screens.
// No backend calls; screens call these methods to switch UI state.
sealed class AuthState {
    object Login : AuthState()
    object SignUp : AuthState()
    object Home : AuthState()
}

class AuthViewModel : ViewModel() {
    private val _authState = mutableStateOf<AuthState>(AuthState.Login)
    val authState: State<AuthState> get() = _authState

    fun switchToSignUp() {
        _authState.value = AuthState.SignUp
    }

    fun switchToLogin() {
        _authState.value = AuthState.Login
    }

    // Basic UI-only validation: require non-empty fields to proceed to Home.
    // Keeps things simple for now (no backend).
    fun login(email: String, password: String) {
        if (email.isNotBlank() && password.isNotBlank()) {
            _authState.value = AuthState.Home
        } else {
            _authState.value = AuthState.Login
        }
    }

    fun signUp(email: String, password: String, confirmPassword: String) {
        if (email.isNotBlank() && password.isNotBlank() && password == confirmPassword) {
            _authState.value = AuthState.Home
        } else {
            _authState.value = AuthState.SignUp
        }
    }

    fun logout() {
        _authState.value = AuthState.Login
    }
}

