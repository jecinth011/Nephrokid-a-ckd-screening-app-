package com.example.ckdv2.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.ckdv2.CkdQuestionnaireData
import com.example.ckdv2.ClinicalQuestion
import com.example.ckdv2.QuestionType

@Composable
fun ClinicalQuestionRenderer(
    question: com.example.ckdv2.ClinicalQuestion,
    answer: String,
    onAnswerChanged: (String) -> Unit,
    allAnswers: Map<Int, String> = emptyMap()
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Red Asterisk for Required Questions
            val titleText = buildAnnotatedString {
                append(question.text)
                if (question.required) {
                    withStyle(style = SpanStyle(color = Color.Red)) {
                        append(" *")
                    }
                }
            }

            Text(
                text = titleText,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                modifier = Modifier.padding(bottom = 12.dp)
            )

            when (question.type) {
                QuestionType.AGE_RANGE -> {
                    val currentAge = answer.toFloatOrNull() ?: 18f
                    Column {
                        Slider(
                            value = currentAge,
                            onValueChange = { newValue ->
                                onAnswerChanged(newValue.toInt().toString())
                            },
                            valueRange = 18f..100f
                        )
                        Text(
                            text = "Selected Age: ${currentAge.toInt()} years",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                QuestionType.CHECKBOX -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = answer == "Yes",
                            onCheckedChange = { checked -> onAnswerChanged(if (checked) "Yes" else "No") }
                        )
                        Text("Yes / Present")
                    }
                }

                QuestionType.BMI_CALC -> {
                    val h = allAnswers[3]?.toFloatOrNull() ?: 0f
                    val w = allAnswers[4]?.toFloatOrNull() ?: 0f

                    // CLINICAL GUARDRAIL: Range check
                    val isHeightValid = h in 100f..250f
                    val isWeightValid = w in 30f..350f

                    val bmi = if (isHeightValid && isWeightValid) {
                        w / ((h / 100) * (h / 100))
                    } else 0f

                    val category = when {
                        (h > 0 || w > 0) && (!isHeightValid || !isWeightValid) -> "Invalid Data"
                        bmi == 0f -> "Awaiting Measurements"
                        bmi < 18.5 -> "Underweight"
                        bmi < 25.0 -> "Normal weight"
                        bmi < 30.0 -> "Overweight"
                        else -> "Obese"
                    }

                    // IMPROVISATION: Suffix for BMI Normal Range
                    val bmiDisplay = if (bmi > 0) "%.1f ($category)".format(bmi) else category

                    OutlinedTextField(
                        value = bmiDisplay,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("BMI Status (Normal: 18.5-24.9)") },
                        modifier = Modifier.fillMaxWidth(),
                        isError = (h > 0 || w > 0) && (!isHeightValid || !isWeightValid),
                        suffix = { Text("kg/m²") },
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedContainerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.2f)
                        )
                    )

                    LaunchedEffect(bmi) {
                        if (bmi > 0) onAnswerChanged("%.1f".format(bmi))
                    }
                }

                QuestionType.NUMERIC -> {
                    val isHeight = question.text.contains("Height", ignoreCase = true)
                    val isWeight = question.text.contains("Weight", ignoreCase = true)
                    val unit = if (isHeight) "cm" else if (isWeight) "kg" else ""

                    // IMPROVISATION: Defining "Normal" ranges for display purposes
                    val normalRangeText = when {
                        isHeight -> " (Normal: 150-190)"
                        isWeight -> " (Normal: 50-90)"
                        else -> ""
                    }

                    val numValue = answer.toFloatOrNull()
                    val isInvalid = numValue != null && question.min != null && question.max != null &&
                            (numValue < question.min || numValue > question.max)

                    // Combining Unit + Absolute Limit for Suffix
                    val rangeSuffix = if (question.min != null && question.max != null) {
                        "$unit [Limit: ${question.min.toInt()}-${question.max.toInt()}]"
                    } else unit

                    OutlinedTextField(
                        value = answer,
                        onValueChange = { input ->
                            if (input.all { it.isDigit() || it == '.' } && input.length <= 5) {
                                onAnswerChanged(input)
                            }
                        },
                        isError = isInvalid,
                        label = { Text(question.text + normalRangeText) },
                        suffix = { if (rangeSuffix.isNotEmpty()) Text(rangeSuffix) },
                        supportingText = {
                            if (isInvalid) {
                                Text("Value outside clinical limits!", color = MaterialTheme.colorScheme.error)
                            }
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal,
                            imeAction = ImeAction.Next
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                else -> {
                    SingleChoiceInput(
                        options = if(question.type == QuestionType.BINARY) listOf("Yes", "No") else question.options,
                        selectedOption = answer,
                        onOptionSelected = onAnswerChanged
                    )
                }
            }
        }
    }
}

@Composable
fun SingleChoiceInput(
    options: List<String>,
    selectedOption: String,
    onOptionSelected: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { text ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectable(
                        selected = (text == selectedOption),
                        onClick = { onOptionSelected(text) },
                        role = Role.RadioButton
                    ),
                shape = MaterialTheme.shapes.medium,
                color = if (text == selectedOption)
                    MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surface,
                border = if (text == selectedOption) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = (text == selectedOption), onClick = null)
                    Text(
                        text = text,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(start = 12.dp)
                    )
                }
            }
        }
    }
}