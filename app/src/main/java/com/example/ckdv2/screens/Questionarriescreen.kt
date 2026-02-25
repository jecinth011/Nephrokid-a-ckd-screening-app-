package com.example.ckdv2.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ckdv2.AssessmentViewModel
import com.example.ckdv2.AuthViewModel
import com.example.ckdv2.CkdQuestionnaireData
import com.example.ckdv2.model.ClinicalRequest
import com.example.ckdv2.model.LabRequest

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun QuestionnaireScreen(
    onBackClick: () -> Unit,
    onNextClick: (ClinicalRequest) -> Unit,
    isClinicalModel: Boolean,
    isCombinedMode: Boolean = false,
    authViewModel: AuthViewModel,
    assessmentViewModel: AssessmentViewModel = viewModel()
) {
    // FIXED: The screen now properly watches AuthViewModel for the AI result
    val predictionResponse by authViewModel.predictionResult
    val isLoading by authViewModel.isLoading
    val errorMessage by authViewModel.errorMessage

    val questions = CkdQuestionnaireData.questions
    var answers by remember { mutableStateOf(mapOf<Int, String>()) }
    var showExitDialog by remember { mutableStateOf(false) }
    var showSaveDialog by remember { mutableStateOf(false) }
    var personNameInput by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        assessmentViewModel.wakeUpServer()
    }

    val isClinicalMode = isClinicalModel || questions.any { it.section.contains("Symptoms", ignoreCase = true) }
    val groupedQuestions = questions.groupBy { it.section }
    val answeredCount = answers.filter { it.value.isNotEmpty() }.size
    val currentProgressFloat = if (questions.isNotEmpty()) answeredCount.toFloat() / questions.size.toFloat() else 0f

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                Surface(shadowElevation = 4.dp) {
                    Column {
                        CenterAlignedTopAppBar(
                            title = { Text(if (isCombinedMode) "Daily Assessment (1/2)" else if (isClinicalMode) "AI Symptom Checker" else "Assessment") },
                            navigationIcon = {
                                TextButton(onClick = {
                                    if (answers.isNotEmpty()) showExitDialog = true else onBackClick()
                                }) { Text("Exit") }
                            }
                        )
                        LinearProgressIndicator(
                            progress = { currentProgressFloat },
                            modifier = Modifier.fillMaxWidth(),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    }
                }
            },
            bottomBar = {
                Surface(shadowElevation = 8.dp) {
                    Button(
                        onClick = {
                            val stringMap = answers.mapKeys { it.key.toString() }

                            if (isCombinedMode) {
                                // FIXED AMBIGUITY: Renamed to buildClinicalRequest
                                onNextClick(buildClinicalRequest(stringMap))
                            } else {
                                val sessionName = authViewModel.currentPatientName.value
                                if (sessionName.isNotEmpty()) {
                                    if (isClinicalMode) {
                                        authViewModel.sendClinicalData(buildClinicalRequest(stringMap))
                                    } else {
                                        authViewModel.sendLabData(buildLabRequest(stringMap))
                                    }
                                } else {
                                    showSaveDialog = true
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        enabled = answeredCount >= (questions.size - 1)
                    ) {
                        Text(if (isCombinedMode) "Next: Diagnostic Lab Test" else if (isClinicalMode) "Analyze Symptoms" else "Submit Results")
                    }
                }
            }
        ) { paddingValues ->
            LazyColumn(modifier = Modifier.padding(paddingValues).padding(horizontal = 16.dp).fillMaxSize()) {
                groupedQuestions.forEach { (section, sectionQuestions) ->
                    item { SectionHeader(title = section) }
                    items(sectionQuestions, key = { it.id }) { question ->
                        ClinicalQuestionRenderer(
                            question = question,
                            answer = answers[question.id] ?: "",
                            onAnswerChanged = { newValue -> answers = answers + (question.id to newValue) },
                            allAnswers = answers
                        )
                    }
                }
                item { Spacer(modifier = Modifier.height(120.dp)) }
            }
        }

        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.6f))
                    .pointerInput(Unit) { detectTapGestures { } },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = Color.White)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("AI is analyzing data...", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }

        // --- AI RESULT DIALOG WITH 'PROCEED TO LAB' BUTTON ---
        predictionResponse?.let { result ->
            AlertDialog(
                onDismissRequest = { /* Block dismiss */ },
                title = { Text("AI Analysis Result", fontWeight = FontWeight.Bold) },
                text = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        val predictionValue = result.prediction.toString().toDoubleOrNull() ?: 0.0
                        val isHighRisk = predictionValue >= 0.5

                        Icon(
                            imageVector = if (isHighRisk) Icons.Default.Warning else Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = if (isHighRisk) Color.Red else Color(0xFF4CAF50),
                            modifier = Modifier.size(72.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = if (isHighRisk) "HIGH RISK DETECTED" else "LOW RISK DETECTED",
                            style = MaterialTheme.typography.headlineSmall,
                            color = if (isHighRisk) Color.Red else Color(0xFF4CAF50),
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        val recommendationText = if (isHighRisk) {
                            "• Reduce daily sodium intake.\n• Limit heavily processed foods.\n• Stay hydrated.\n\nNote: Please proceed to the Diagnostic Lab Test to confirm these results with your bloodwork."
                        } else {
                            "• Maintain a balanced diet.\n• Drink plenty of water.\n• Keep up the good work! Your symptom profile looks great.\n\nYou can still proceed to the Lab Test for a comprehensive check."
                        }

                        Text(
                            text = "Recommendations:",
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.align(Alignment.Start)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = recommendationText,
                            textAlign = TextAlign.Start,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = {
                                val sessionName = authViewModel.currentPatientName.value.ifBlank { "Anonymous" }
                                val stringMap = answers.mapKeys { it.key.toString() }
                                val aiResult = result.prediction.toString()

                                authViewModel.submitAssessment(stringMap, questions.size, sessionName, "Clinical", aiResult)
                                authViewModel.clearPredictionState()
                                onNextClick(buildClinicalRequest(stringMap)) // THIS JUMPS TO THE LAB
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Proceed to Lab Test")
                        }

                        TextButton(
                            onClick = {
                                val sessionName = authViewModel.currentPatientName.value.ifBlank { "Anonymous" }
                                val stringMap = answers.mapKeys { it.key.toString() }
                                val aiResult = result.prediction.toString()

                                authViewModel.submitAssessment(stringMap, questions.size, sessionName, "Clinical", aiResult)
                                authViewModel.clearPredictionState()
                                onBackClick()
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Save & Return Home")
                        }
                    }
                }
            )
        }

        errorMessage?.let { error ->
            if (error.contains("AI Server Error")) {
                AlertDialog(
                    onDismissRequest = { authViewModel.clearError() },
                    title = { Text("Prediction Failed", color = Color.Red, fontWeight = FontWeight.Bold) },
                    text = { Text(error) },
                    confirmButton = {
                        Button(onClick = { authViewModel.clearError() }) { Text("Okay") }
                    }
                )
            }
        }
    }

    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text("Patient Name") },
            text = {
                Column {
                    Text("Please enter the patient's name:")
                    OutlinedTextField(
                        value = personNameInput,
                        onValueChange = { personNameInput = it },
                        label = { Text("Full Name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val finalName = personNameInput.ifBlank { "Anonymous" }
                    val stringMap = answers.mapKeys { it.key.toString() }
                    authViewModel.saveCurrentPatientName(finalName)

                    if (isClinicalMode) {
                        authViewModel.sendClinicalData(buildClinicalRequest(stringMap))
                    } else {
                        authViewModel.sendLabData(buildLabRequest(stringMap))
                    }
                    showSaveDialog = false
                }) { Text("Analyze Symptoms") }
            }
        )
    }

    if (showExitDialog) {
        // FIXED AMBIGUITY: Bypassed the Material 3 'dismissButton' glitch entirely
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = { Text("Save Progress?") },
            text = { Text("Would you like to archive your progress?") },
            confirmButton = {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = { onBackClick() }) { Text("Discard", color = MaterialTheme.colorScheme.error) }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(onClick = {
                        authViewModel.saveDraftToArchive(
                            answers = answers.mapKeys { it.key.toString() },
                            patientName = personNameInput.ifBlank { "Draft" }
                        )
                        onBackClick()
                    }) { Text("Archive") }
                }
            }
        )
    }
}

// FIXED AMBIGUITY: Renamed these helper functions
private fun buildClinicalRequest(stringMap: Map<String, String>) = ClinicalRequest(
    Age = stringMap["1"]?.toFloatOrNull() ?: 0f, Gender = stringMap["2"]?.toFloatOrNull() ?: 0f,
    BMI = stringMap["3"]?.toFloatOrNull() ?: 0f, Smoking = stringMap["4"]?.toFloatOrNull() ?: 0f,
    AlcoholConsumption = stringMap["5"]?.toFloatOrNull() ?: 0f, PhysicalActivity = stringMap["6"]?.toFloatOrNull() ?: 0f,
    DietQuality = stringMap["7"]?.toFloatOrNull() ?: 0f, SleepQuality = stringMap["8"]?.toFloatOrNull() ?: 0f,
    FamilyHistoryKidneyDisease = stringMap["9"]?.toFloatOrNull() ?: 0f, FamilyHistoryHypertension = stringMap["10"]?.toFloatOrNull() ?: 0f,
    FamilyHistoryDiabetes = stringMap["11"]?.toFloatOrNull() ?: 0f, PreviousAcuteKidneyInjury = stringMap["12"]?.toFloatOrNull() ?: 0f,
    UrinaryTractInfections = stringMap["13"]?.toFloatOrNull() ?: 0f, Edema = stringMap["14"]?.toFloatOrNull() ?: 0f,
    FatigueLevels = stringMap["15"]?.toFloatOrNull() ?: 0f, NauseaVomiting = stringMap["16"]?.toFloatOrNull() ?: 0f,
    MuscleCramps = stringMap["17"]?.toFloatOrNull() ?: 0f, Itching = stringMap["18"]?.toFloatOrNull() ?: 0f
)

private fun buildLabRequest(stringMap: Map<String, String>) = LabRequest(
    age = stringMap["1"]?.toFloatOrNull() ?: 0f, bp = stringMap["2"]?.toFloatOrNull() ?: 80f,
    al = stringMap["3"]?.toFloatOrNull() ?: 0f, sc = stringMap["4"]?.toFloatOrNull() ?: 1.2f,
    hemo = stringMap["5"]?.toFloatOrNull() ?: 15f, bgr = stringMap["6"]?.toFloatOrNull() ?: 100f,
    sg = stringMap["7"]?.toFloatOrNull() ?: 1.020f, su = stringMap["8"]?.toFloatOrNull() ?: 0f,
    sod = stringMap["9"]?.toFloatOrNull() ?: 135f, pot = stringMap["10"]?.toFloatOrNull() ?: 4.0f,
    htn = stringMap["11"]?.toFloatOrNull() ?: 0f, dm = stringMap["12"]?.toFloatOrNull() ?: 0f,
    rbc = 1f, pc = 1f, pcc = 0f, ba = 0f, bu = 30f, pcv = 44f, wc = 8000f,
    rc = 5.0f,
    cad = 0f, appet = 1.0f, pe = 0f, ane = 0f
)

@Composable
fun SectionHeader(title: String) {
    Box(modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)).padding(16.dp, 8.dp)) {
        Text(title.uppercase(), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
    }
}