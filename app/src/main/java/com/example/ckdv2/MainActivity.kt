package com.example.ckdv2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import com.example.ckdv2.screens.HomeScreen
import com.example.ckdv2.screens.LoginScreen
import com.example.ckdv2.screens.SignUpScreen
import com.example.ckdv2.ui.theme.CKDV2Theme

class MainActivity : ComponentActivity() {
    // Use activity-scoped ViewModel to avoid Compose viewModel() issues
    private val authViewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CKDV2Theme {
                val authState = authViewModel.authState.value

                when (authState) {
                    is AuthState.Login -> {
                        LoginScreen(
                            onSignUpClick = { authViewModel.switchToSignUp() },
                            onLoginClick = { email, password ->
                                authViewModel.login(email, password)
                            }
                        )
                    }
                    is AuthState.SignUp -> {
                        SignUpScreen(
                            onLoginClick = { authViewModel.switchToLogin() },
                            onSignUpClick = { email, password, confirmPassword ->
                                authViewModel.signUp(email, password, confirmPassword)
                            }
                        )
                    }
                    is AuthState.Home -> {
                        HomeScreen(
                            onLogoutClick = { authViewModel.logout() }
                        )
                    }
                }
            }
        }
    }
}