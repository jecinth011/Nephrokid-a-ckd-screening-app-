package com.example.ckdv2.ui.theme

// ADD THESE IMPORTS
import com.example.ckdv2.ClinicalQuestion
import com.example.ckdv2.QuestionType

object CkdQuestionnaireData {
    val questions = listOf(
        // SECTION 1: DEMOGRAPHICS
        ClinicalQuestion(1, "What is your Age?", QuestionType.NUMERIC, section = "Demographics", required = true, min = 18f, max = 100f),
        ClinicalQuestion(2, "What is your Gender?", QuestionType.SINGLE_CHOICE, listOf("Male", "Female", "Other"), "Demographics", required = true),
        ClinicalQuestion(16, "Height (cm)", QuestionType.NUMERIC, section = "Demographics", required = true, min = 100f, max = 250f),
        ClinicalQuestion(17, "Weight (kg)", QuestionType.NUMERIC, section = "Demographics", required = true, min = 30f, max = 200f),
        ClinicalQuestion(3, "What is your BMI?", QuestionType.READ_ONLY, section = "Demographics", required = true, min = 18.5f, max = 24.9f),

        // SECTION 2: MEDICAL HISTORY
        ClinicalQuestion(4, "Family History of Diabetes?", QuestionType.BINARY, section = "History", required = true),
        ClinicalQuestion(5, "Family History of Hypertension?", QuestionType.BINARY, section = "History", required = true),
        ClinicalQuestion(6, "Family History of Kidney Disease?", QuestionType.BINARY, section = "History", required = true),
        ClinicalQuestion(7, "History of Acute Kidney Injury?", QuestionType.BINARY, section = "History", required = true),
        ClinicalQuestion(8, "Do you have frequent Urinary Tract Infections?", QuestionType.BINARY, section = "History", required = true),
        ClinicalQuestion(9, "Smoking Status", QuestionType.SINGLE_CHOICE, listOf("Never", "Former", "Current"), "History", required = true),

        // SECTION 3: SYMPTOMS
        ClinicalQuestion(10, "Have you noticed Edema (Swelling in legs/face)?", QuestionType.SINGLE_CHOICE, listOf("None", "Mild", "Severe"), "Symptoms"),
        ClinicalQuestion(11, "Fatigue Levels", QuestionType.SINGLE_CHOICE, listOf("None", "Mild", "Moderate", "Severe"), "Symptoms"),
        ClinicalQuestion(12, "Experience Nausea or Vomiting?", QuestionType.SINGLE_CHOICE, listOf("None", "Occasional", "Frequent"), "Symptoms"),
        ClinicalQuestion(13, "Experience Itching?", QuestionType.SINGLE_CHOICE, listOf("None", "Mild", "Severe"), "Symptoms"),
        ClinicalQuestion(14, "Muscle Cramps?", QuestionType.SINGLE_CHOICE, listOf("None", "Occasional", "Frequent"), "Symptoms"),
        ClinicalQuestion(15, "Medication Adherence", QuestionType.SINGLE_CHOICE, listOf("Good", "Fair", "Poor"), "Symptoms")
    )
}
