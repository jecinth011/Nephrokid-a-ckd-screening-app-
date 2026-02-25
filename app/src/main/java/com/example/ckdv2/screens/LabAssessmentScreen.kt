package com.example.ckdv2.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ckdv2.AssessmentViewModel
import com.example.ckdv2.AuthViewModel
import com.example.ckdv2.model.LabQuestionData
import com.example.ckdv2.model.LabRequest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LabAssessmentScreen(
    onBackClick: () -> Unit,
    onSubmitClick: (Map<String, String>, String, String) -> Unit,
    assessmentViewModel: AssessmentViewModel = viewModel(),
    authViewModel: AuthViewModel
) {
    val predictionResponse by assessmentViewModel.predictionResult
    val isLoading by assessmentViewModel.isLoading

    val questions = LabQuestionData.questions
    var patientName by remember { mutableStateOf("") }
    var showNameDialog by remember { mutableStateOf(false) }
    val answers = remember { mutableStateMapOf<String, String>() }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = { Text("Enter Lab Results") },
                    navigationIcon = {
                        TextButton(onClick = onBackClick) { Text("Back") }
                    }
                )
            },
            bottomBar = {
                Button(
                    onClick = { showNameDialog = true },
                    enabled = answers.any { it.value.isNotBlank() },
                    modifier = Modifier.fillMaxWidth().padding(16.dp).height(50.dp)
                ) {
                    Text("Analyze Lab Data")
                }
            }
        ) { paddingValues ->
            LazyColumn(
                modifier = Modifier.padding(paddingValues).padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 16.dp)
            ) {
                items(questions) { question ->
                    val currentValue = answers[question.id] ?: ""
                    val isOutOfRange = currentValue.toFloatOrNull()?.let { value ->
                        (question.min != null && value < question.min) || (question.max != null && value > question.max)
                    } ?: false

                    val rangeText = when {
                        question.min != null && question.max != null -> "Normal: ${question.min} - ${question.max}"
                        question.min != null -> "Normal: > ${question.min}"
                        question.max != null -> "Normal: < ${question.max}"
                        else -> question.description
                    }

                    OutlinedTextField(
                        value = currentValue,
                        onValueChange = { answers[question.id] = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = {

                                // Define the most critical CKD indicators
                                val criticalFields = listOf("serum_creatinine", "blood_urea", "bp", "albumin", "blood_sugar")
                                val isCritical = question.id in criticalFields

                                Row {
                                    Text(question.name)
                                    if (isCritical) {
                                        Text(" *", color = Color.Red, fontWeight = FontWeight.Bold)
                                    }
                                }
                            },

                        supportingText = { Text(rangeText) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        isError = isOutOfRange,
                        trailingIcon = {
                            if (isOutOfRange) {
                                Icon(Icons.Filled.Warning, "Out of range", tint = MaterialTheme.colorScheme.error)
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = if (isOutOfRange) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = if (isOutOfRange) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                        )
                    )
                }
            }
        }

        // --- LOADING OVERLAY ---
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
                    Text("AI is analyzing lab results...", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }

        // --- AI RESULT DIALOG ---
        predictionResponse?.let { result ->
            val isHighRisk = result.prediction.toString().toDoubleOrNull() == 1.0

            val sc = answers["serum_creatinine"]?.toFloatOrNull() ?: 1.2f
            val stageInfo = when {
                sc > 5.0 -> "Stage 5: Kidney Failure"
                sc > 3.0 -> "Stage 4: Severe Damage"
                sc > 1.5 -> "Stage 3: Moderate Damage"
                else -> "Stage 1-2: Mild/Normal"
            }

            AlertDialog(
                onDismissRequest = { assessmentViewModel.predictionResult.value = null },
                containerColor = if (isHighRisk) Color(0xFFFFEBEE) else Color.White,
                title = {
                    Text(
                        "AI Analysis Result",
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isHighRisk) Color.Red else Color.Black
                    )
                },
                text = {
                    // --- 1. GENERATE SMART AI RECOMMENDATIONS FIRST ---
                    val recommendations = mutableListOf<String>()

                    if (isHighRisk) {
                        recommendations.add("Consult a nephrologist immediately for a formal diagnosis.")

                        // Check Blood Pressure
                        val bp = answers["bp"]?.toFloatOrNull() ?: 0f
                        if (bp > 130) recommendations.add("High Blood Pressure detected: Reduce sodium intake and avoid salty foods.")

                        // Check Serum Creatinine
                        val sc = answers["serum_creatinine"]?.toFloatOrNull() ?: 0f
                        if (sc > 1.3) recommendations.add("Elevated Serum Creatinine: Indicates struggling kidneys. Avoid NSAIDs (like Ibuprofen).")

                        // Check Blood Sugar
                        val bgr = answers["blood_sugar"]?.toFloatOrNull() ?: 0f
                        if (bgr > 140) recommendations.add("Elevated Blood Sugar: Monitor glucose levels to prevent further kidney stress.")
                    } else {
                        recommendations.add("AI suggests lab parameters are within a stable range.")
                        recommendations.add("Maintain a healthy lifestyle, drink plenty of water, and keep up with routine checkups.")
                    }

                    // Format into a nice bulleted list
                    val recommendationText = recommendations.joinToString("\n• ", prefix = "• ")
                    // ---------------------------------------------------

                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        // 1. ICON
                        Icon(
                            imageVector = if (isHighRisk) Icons.Default.Warning else Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = if (isHighRisk) Color.Red else Color(0xFF4CAF50),
                            modifier = Modifier.size(80.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        // 2. RISK LEVEL (The big alert)
                        Text(
                            text = if (isHighRisk) "HIGH RISK DETECTED" else "LOW RISK DETECTED",
                            style = MaterialTheme.typography.headlineSmall,
                            color = if (isHighRisk) Color.Red else Color(0xFF4CAF50),
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        // 3. STAGE DETECTED
                        Text(
                            text = "Detected $stageInfo",
                            fontWeight = FontWeight.Bold,
                            color = Color.DarkGray
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // 4. SMART RECOMMENDATIONS (Bulleted list aligned to the left)
                        Text(
                            text = "AI Recommendations:",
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
                    Button(
                        onClick = {
                            val nameToSave = if (patientName.isBlank()) "Anonymous" else patientName
                            val finalAnswers = answers.toMutableMap()

                            // 1. Define the risk level explicitly
                            val aiRiskResult = if (isHighRisk) "1.0" else "0.0"

                            // 2. Clear AI state
                            assessmentViewModel.predictionResult.value = null

                            // 3. Pass all THREE items up to MainActivity
                            onSubmitClick(finalAnswers, nameToSave, aiRiskResult)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isHighRisk) Color.Red else Color(0xFF673AB7)
                        )
                    ) { Text("Save & Return to Dashboard", color = Color.White) }

                }
            )
        }

        // --- NAME DIALOG ---
        if (showNameDialog) {
            AlertDialog(
                onDismissRequest = { showNameDialog = false },
                title = { Text("Identify Lab Record") },
                text = {
                    Column {
                        Text("Whose results are these?", style = MaterialTheme.typography.bodySmall)
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = patientName,
                            onValueChange = { patientName = it },
                            label = { Text("Patient Name") },
                            placeholder = { Text("e.g. Dad, Mom, Me") },
                            singleLine = true
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val stringMap = answers.toMap()
                            assessmentViewModel.submitLabData(mapToLabRequest(stringMap))
                            showNameDialog = false
                        }
                    ) { Text("Analyze Results") }
                },
                dismissButton = {
                    TextButton(onClick = { showNameDialog = false }) { Text("Cancel") }
                }
            )
        }
    } // Closes Box
} // Closes Composable

// Healthy Defaults so healthy users actually get "LOW RISK"
private fun mapToLabRequest(stringMap: Map<String, String>) = LabRequest(
    age = stringMap["age"]?.toFloatOrNull() ?: 50f,
    bp = stringMap["bp"]?.toFloatOrNull() ?: 80f,
    sg = 1.020f,
    al = stringMap["albumin"]?.toFloatOrNull() ?: 0f,
    su = 0f,
    rbc = 1f,
    pc = stringMap["pus_cells"]?.toFloatOrNull() ?: 1f,
    pcc = 0f,
    ba = 0f,
    bgr = stringMap["blood_sugar"]?.toFloatOrNull() ?: 100f,
    bu = stringMap["blood_urea"]?.toFloatOrNull() ?: 30f,
    sc = stringMap["serum_creatinine"]?.toFloatOrNull() ?: 1.2f,
    sod = stringMap["sodium"]?.toFloatOrNull() ?: 135f,
    pot = stringMap["potassium"]?.toFloatOrNull() ?: 4.0f,
    hemo = stringMap["hemoglobin"]?.toFloatOrNull() ?: 15f,
    pcv = 40f,
    wc = 8000f,
    rc = stringMap["red_blood_cells"]?.toFloatOrNull() ?: 5.0f,
    htn = stringMap["htn"]?.toFloatOrNull() ?: 0f,
    dm = stringMap["dm"]?.toFloatOrNull() ?: 0f,
    cad = 0f,
    appet = 1.0f,
    pe = 0f,
    ane = stringMap["ane"]?.toFloatOrNull() ?: 0f
)