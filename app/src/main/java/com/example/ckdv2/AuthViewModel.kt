package com.example.ckdv2

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.State
import androidx.lifecycle.ViewModel
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay
import com.example.ckdv2.model.LoadingManager
import kotlinx.coroutines.launch
import com.example.ckdv2.model.LabRequest
import com.example.ckdv2.model.ClinicalRequest
import android.util.Log
import androidx.lifecycle.viewModelScope

// 1. THIS IS WHAT WE ARE ADDING BACK:
sealed class AuthState {
    object Login : AuthState()
    object SignUp : AuthState()
    object Home : AuthState()
    object ForgotPassword : AuthState()
    object Questionnaire : AuthState()
    object LabAssessment : AuthState()
    object History : AuthState()
}

// 2. YOUR VIEW MODEL STARTS HERE:
class AuthViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()


    // --- SESSION STATE ---
    private val _currentPatientName = mutableStateOf("")
    val currentPatientName: State<String> get() = _currentPatientName

    fun saveCurrentPatientName(name: String) {
        _currentPatientName.value = name
    }

    // Initialize UI state
    private val _authState = mutableStateOf<AuthState>(
        if (auth.currentUser != null) AuthState.Home else AuthState.Login
    )
    val authState: State<AuthState> get() = _authState

    private val _editingAssessment = mutableStateOf<AssessmentHistory?>(null)
    val editingAssessment: State<AssessmentHistory?> get() = _editingAssessment

    // FEATURE: AI RESULTS STATE
    private val _predictionResult = mutableStateOf<PredictionResponse?>(null)
    val predictionResult: State<PredictionResponse?> get() = _predictionResult

    private val _isLoading = mutableStateOf(false)
    val isLoading: State<Boolean> get() = _isLoading

    private val _errorMessage = mutableStateOf<String?>(null)
    val errorMessage: State<String?> get() = _errorMessage

    private val _currentUserEmail = mutableStateOf<String?>(auth.currentUser?.email)
    val currentUserEmail: State<String?> get() = _currentUserEmail

    // State for the History List
    private val _assessmentHistory = mutableStateOf<List<AssessmentHistory>>(emptyList())
    val assessmentHistory: State<List<AssessmentHistory>> get() = _assessmentHistory

    // Listener to keep UI in sync with Firebase
    private val authStateListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        val user = firebaseAuth.currentUser
        _currentUserEmail.value = user?.email
        viewModelScope.launch {
            if (_authState.value != AuthState.Questionnaire) {
                if (user != null) {
                    _authState.value = AuthState.Home
                    fetchAssessmentHistory()
                } else {
                    _authState.value = AuthState.Login
                }
            }

            LoadingManager.showSplash {
                _isLoading.value = false
                _errorMessage.value = null
            }
        }
    }

    init {
        _isLoading.value = true
        auth.addAuthStateListener(authStateListener)
    }

    override fun onCleared() {
        super.onCleared()
        auth.removeAuthStateListener(authStateListener)
    }

    // --- Navigation Helper Functions ---
    fun clearError() {
        _errorMessage.value = null
    }

    fun switchToSignUp() {
        clearError()
        _authState.value = AuthState.SignUp
    }

    fun switchToLogin() {
        clearError()
        _authState.value = AuthState.Login
    }

    fun switchToForgotPassword() {
        clearError()
        _authState.value = AuthState.ForgotPassword
    }

    fun switchToQuestionnaire() {
        clearError()
        _authState.value = AuthState.Questionnaire
    }

    fun switchToHome() {
        clearError()
        fetchAssessmentHistory()
        _authState.value = AuthState.Home
    }
    fun clearPredictionState() {
        _predictionResult.value = null
    }

    fun switchToLabAssessment() {
        clearError()
        _authState.value = AuthState.LabAssessment
    }

    // --- AI PREDICTION LOGIC ---

    fun sendLabData(data: LabRequest) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response = RetrofitClient.instance.getLabPrediction(data)
                _predictionResult.value = response
                Log.d("API_SUCCESS", "Lab Prediction: ${response.prediction}")
            } catch (e: Exception) {
                Log.e("API_ERROR", "Lab prediction failed: ${e.message}")
                _errorMessage.value = "AI Server Error: ${e.localizedMessage}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun sendClinicalData(data: ClinicalRequest) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response = RetrofitClient.instance.getClinicalPrediction(data)
                _predictionResult.value = response
                Log.d("API_SUCCESS", "Clinical Prediction: ${response.prediction}")
            } catch (e: Exception) {
                Log.e("API_ERROR", "Clinical prediction failed: ${e.message}")
                _errorMessage.value = "AI Server Error: ${e.localizedMessage}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    // --- FIREBASE DATABASE FUNCTIONS ---
    // UPGRADE 1: Added riskLevel parameter
    fun submitLabAssessment(answers: Map<String, String>, patientName: String, riskLevel: String) {
        val userId = auth.currentUser?.uid ?: return
        _isLoading.value = true

        val labData = hashMapOf(
            "userId" to userId,
            "patientName" to patientName,
            "date" to Timestamp.now(),
            "answers" to answers,
            "status" to "Completed",
            "type" to "Lab",
            "riskLevel" to riskLevel
        )

        firestore.collection("assessments")
            .add(labData)
            .addOnSuccessListener {
                _isLoading.value = false
                fetchAssessmentHistory() // Refresh the list
                switchToHome()
            }
            .addOnFailureListener {
                _isLoading.value = false
                _errorMessage.value = "Failed to save lab results"
            }
    }

    // UPGRADE 2: Added riskLevel parameter here too
    fun submitAssessment(
        answers: Map<String, String>,
        totalQuestions: Int,
        patientName: String,
        type: String = "Clinical",
        riskLevel: String = "" // Added this
    ) {
        _isLoading.value = true
        val userId = auth.currentUser?.uid ?: return

        val isFinished = answers.size >= totalQuestions
        val assessmentStatus = if (isFinished) "Completed" else "Incomplete"

        val assessmentData = hashMapOf(
            "userId" to userId,
            "patientName" to patientName,
            "date" to Timestamp.now(),
            "answers" to answers,
            "status" to assessmentStatus,
            "type" to type,
            "riskLevel" to riskLevel // NOW WE ARE SAVING IT
        )

        firestore.collection("assessments")
            .add(assessmentData)
            .addOnSuccessListener {
                _isLoading.value = false
                fetchAssessmentHistory()
                if (isFinished) _authState.value = AuthState.LabAssessment else _authState.value = AuthState.Home
            }
    }

    fun fetchAssessmentHistory() {
        val userId = auth.currentUser?.uid ?: return

        firestore.collection("assessments")
            .whereEqualTo("userId", userId)
            .get()
            .addOnSuccessListener { result ->
                val list = result.documents.map { doc ->
                    AssessmentHistory(
                        id = doc.id,
                        date = doc.getTimestamp("date"),
                        status = doc.getString("status") ?: "Completed",
                        patientName = doc.getString("patientName") ?: "Anonymous",
                        type = doc.getString("type") ?: "Clinical",
                        riskLevel = doc.getString("riskLevel") ?: ""
                    )
                }
                _assessmentHistory.value = list.sortedByDescending { it.date }
            }
            .addOnFailureListener { e ->
                Log.e("FIRESTORE_ERROR", "Error fetching history: $e")
            }
    }

    // --- AUTH ACTIONS ---

    fun login(email: String, password: String) {
        clearError()
        if (email.isBlank() || password.isBlank()) {
            _errorMessage.value = "Please enter email and password"
            return
        }
        _isLoading.value = true
        auth.signInWithEmailAndPassword(email.trim(), password)
            .addOnCompleteListener { task ->
                if (!task.isSuccessful) {
                    _isLoading.value = false
                    _errorMessage.value =
                        task.exception?.localizedMessage ?: "Authentication failed"
                    return@addOnCompleteListener
                }

                val uid = auth.currentUser?.uid
                val authEmail = auth.currentUser?.email

                if (uid != null) {
                    checkOrCreateUserProfile(uid, authEmail ?: email)
                } else {
                    _isLoading.value = false
                    _errorMessage.value = "Error getting user ID"
                }
            }
    }

    private fun checkOrCreateUserProfile(uid: String, email: String) {
        val userDocRef = firestore.collection("users").document(uid)
        userDocRef.get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    _currentUserEmail.value = doc.getString("email") ?: email
                    _isLoading.value = false
                    _authState.value = AuthState.Home
                    fetchAssessmentHistory()
                } else {
                    val userMap = hashMapOf(
                        "fullName" to (auth.currentUser?.displayName ?: ""),
                        "email" to email,
                        "createdAt" to Timestamp.now()
                    )
                    userDocRef.set(userMap).addOnSuccessListener {
                        _currentUserEmail.value = email
                        _isLoading.value = false
                        _authState.value = AuthState.Home
                        fetchAssessmentHistory()
                    }
                }
            }
            .addOnFailureListener {
                _isLoading.value = false
                _errorMessage.value = "Database error: ${it.localizedMessage}"
            }
    }

    fun signUp(email: String, password: String, confirmPassword: String, fullName: String) {
        clearError()
        if (email.isBlank() || password.isBlank() || fullName.isBlank()) {
            _errorMessage.value = "Please fill all fields"
            return
        }

        val passwordPattern = "^(?=.*[0-9])(?=.*[a-zA-Z])(?=.*[@#$%^&+=!._-]).{6,}$".toRegex()
        if (!password.matches(passwordPattern)) {
            _errorMessage.value =
                "Password must be at least 6 digits and include letters, numbers, and a symbol"
            return
        }

        if (password != confirmPassword) {
            _errorMessage.value = "Passwords do not match"
            return
        }
        _isLoading.value = true
        auth.createUserWithEmailAndPassword(email.trim(), password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val userId = auth.currentUser?.uid
                    if (userId != null) {
                        val userMap = hashMapOf(
                            "fullName" to fullName,
                            "email" to email.trim(),
                            "createdAt" to Timestamp.now()
                        )
                        firestore.collection("users").document(userId).set(userMap)
                            .addOnSuccessListener { _isLoading.value = false }
                            .addOnFailureListener {
                                _isLoading.value = false
                                _errorMessage.value = "Failed to save data"
                            }
                    }
                } else {
                    _isLoading.value = false
                    _errorMessage.value = task.exception?.localizedMessage ?: "Sign up failed"
                }
            }
    }

    fun resetPassword(email: String) {
        clearError()
        if (email.isBlank()) {
            _errorMessage.value = "Enter email to reset password"
            return
        }
        _isLoading.value = true
        auth.sendPasswordResetEmail(email.trim())
            .addOnCompleteListener { task ->
                _isLoading.value = false
                if (task.isSuccessful) {
                    _errorMessage.value = "Reset email sent to $email"
                } else {
                    _errorMessage.value = task.exception?.localizedMessage ?: "Failed to send email"
                }
            }
    }

    // --- HOME SCREEN ACTIONS ---

    fun logout() {
        auth.signOut()
        _currentUserEmail.value = null
        _assessmentHistory.value = emptyList()
        _authState.value = AuthState.Login
    }

    fun deleteAssessment(id: String) {
        firestore.collection("assessments").document(id).delete()
            .addOnSuccessListener {
                fetchAssessmentHistory()
            }
    }

    fun startEditing(item: AssessmentHistory) {
        _editingAssessment.value = item
        _authState.value = AuthState.Questionnaire
    }

    fun clearEditingState() {
        _editingAssessment.value = null
    }

    // --- ARCHIVE & DRAFT FUNCTIONS ---

    // 1. Toggles existing records between "Completed" and "Archived" in the History screen
    fun toggleArchive(id: String, currentStatus: String) {
        val newStatus = if (currentStatus == "Archived") "Completed" else "Archived"

        _isLoading.value = true

        firestore.collection("assessments").document(id)
            .update("status", newStatus)
            .addOnSuccessListener {
                _isLoading.value = false
                fetchAssessmentHistory() // Refresh the list so it moves to the new section!
            }
            .addOnFailureListener { e ->
                _isLoading.value = false
                _errorMessage.value = "Failed to update archive status: ${e.localizedMessage}"
            }
    }
    // Inside AuthViewModel.kt


    // 2. Saves a brand new incomplete assessment from the Questionnaire Exit Dialog
    fun saveDraftToArchive(answers: Map<String, String>, patientName: String) {
        val userId = auth.currentUser?.uid ?: return
        _isLoading.value = true

        val archiveData = hashMapOf(
            "userId" to userId,
            "patientName" to patientName,
            "date" to Timestamp.now(),
            "answers" to answers,
            "status" to "Archived", // Saves it directly into the hidden section
            "type" to "Clinical",
            "riskLevel" to ""
        )

        firestore.collection("assessments")
            .add(archiveData)
            .addOnSuccessListener {
                _isLoading.value = false
                fetchAssessmentHistory()
            }
            .addOnFailureListener { e ->
                _isLoading.value = false
                _errorMessage.value = "Failed to save draft: ${e.localizedMessage}"
            }
    }
}