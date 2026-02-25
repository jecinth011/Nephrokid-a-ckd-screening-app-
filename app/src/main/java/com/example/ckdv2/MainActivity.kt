package com.example.ckdv2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.ckdv2.screens.ForgotPasswordScreen
import com.example.ckdv2.screens.HomeScreen
import com.example.ckdv2.screens.LoginScreen
import com.example.ckdv2.screens.QuestionnaireScreen
import com.example.ckdv2.screens.SignUpScreen
import com.example.ckdv2.ui.theme.CKDV2Theme
import com.example.ckdv2.screens.LabAssessmentScreen
import com.example.ckdv2.screens.loadingScreen
import com.example.ckdv2.screens.HistoryScreen
import com.google.firebase.FirebaseApp

class MainActivity : ComponentActivity() {

    // 1. Declare AuthViewModel
    private val authViewModel: AuthViewModel by viewModels()

    // 2. Declare AssessmentViewModel so we can pass it to the screens!
    private val assessmentViewModel: AssessmentViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FirebaseApp.initializeApp(this)

        setContent {
            CKDV2Theme {
                val authState by authViewModel.authState
                val isLoading by authViewModel.isLoading
                val errorMessage by authViewModel.errorMessage
                val userEmail by authViewModel.currentUserEmail
                val historyList by authViewModel.assessmentHistory

                // --- NEW: THIS TRACKS WHICH OF THE 3 PATHS THE USER CHOSE ---
                var currentPath by remember { mutableStateOf("None") }

                if (isLoading) {
                    loadingScreen()
                } else {
                    when (authState) {
                        is AuthState.Login -> {
                            LoginScreen(
                                onSignUpClick = { authViewModel.switchToSignUp() },
                                onLoginClick = { email, password ->
                                    authViewModel.login(email, password)
                                },
                                onForgotPasswordClick = { authViewModel.switchToForgotPassword() },
                                errorMessage = errorMessage,
                                isLoading = isLoading
                            )
                        }

                        is AuthState.SignUp -> {
                            SignUpScreen(
                                onLoginClick = { authViewModel.switchToLogin() },
                                onSignUpClick = { email, password, confirmPassword, fullName ->
                                    authViewModel.signUp(email, password, confirmPassword, fullName)
                                },
                                errorMessage = errorMessage,
                                isLoading = isLoading
                            )
                        }

                        is AuthState.ForgotPassword -> {
                            ForgotPasswordScreen(
                                onBackClick = { authViewModel.switchToLogin() },
                                onResetClick = { email -> authViewModel.resetPassword(email) },
                                errorMessage = errorMessage,
                                isLoading = isLoading
                            )
                        }

                        is AuthState.Home -> {
                            HomeScreen(
                                userEmail = userEmail ?: "User",
                                historyList = historyList,
                                // Path 1: Symptoms Only
                                onStartAssessmentClick = {
                                    currentPath = "SymptomsOnly"
                                    authViewModel.switchToQuestionnaire()
                                },
                                // Path 2: Lab Only
                                onStartLabClick = {
                                    currentPath = "LabOnly"
                                    authViewModel.switchToLabAssessment()
                                },
                                // Path 3: Daily Combined (The new 3rd button)
                                onStartCombinedClick = {
                                    currentPath = "DailyCombined"
                                    authViewModel.switchToQuestionnaire()
                                },
                                onLogoutClick = { authViewModel.logout() },
                                authViewModel = authViewModel
                            )
                        }

                        is AuthState.Questionnaire -> {
                            QuestionnaireScreen(
                                onBackClick = { authViewModel.switchToHome() },
                                onNextClick = { clinicalData ->
                                    // NEW: Smart routing based on what they clicked on the Home screen!
                                    if (currentPath == "DailyCombined") {
                                        assessmentViewModel.updateClinicalData(clinicalData)
                                        authViewModel.switchToLabAssessment()
                                    } else {
                                        authViewModel.switchToHome()
                                    }
                                },
                                // Passes the mode down to change the "Next" button text!
                                isCombinedMode = (currentPath == "DailyCombined"),
                                authViewModel = authViewModel,
                                assessmentViewModel = assessmentViewModel,
                                isClinicalModel = true
                            )
                        }

                        is AuthState.LabAssessment -> {
                            LabAssessmentScreen(
                                onBackClick = { authViewModel.switchToHome() },
                                onSubmitClick = { labAnswers, name, detectedrisk ->
                                    authViewModel.submitLabAssessment(labAnswers, name, riskLevel = detectedrisk)
                                    // Forces the app to go back home after saving
                                    authViewModel.switchToHome()
                                },
                                assessmentViewModel = assessmentViewModel,
                                authViewModel = authViewModel
                            )
                        }

                        is AuthState.History -> {
                            HistoryScreen(
                                authViewModel = authViewModel,
                                onBackClick = { authViewModel.switchToHome() }
                            )
                        }
                    }
                }
            }
        }
    }
}