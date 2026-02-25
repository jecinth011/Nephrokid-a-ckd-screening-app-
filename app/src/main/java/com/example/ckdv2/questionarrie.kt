package com.example.ckdv2

enum class QuestionType {
    NUMERIC,
    BINARY,
    SINGLE_CHOICE,
    READ_ONLY,
    AGE_RANGE,
    CHECKBOX,
    BMI_CALC
}

data class ClinicalQuestion(
    val id: Int,
    val text: String,
    val type: QuestionType,
    val options: List<String> = emptyList(),
    val section: String,
    val required: Boolean = false,
    val min: Float? = null,
    val max: Float? = null
)

object CkdQuestionnaireData {
    // --- MODE 1: CLINICAL ASSESSMENT (18 FEATURES) ---
    val clinicalQuestions = listOf(
        ClinicalQuestion(1, "What is your Age?", QuestionType.NUMERIC, section = "Demographics"),
        ClinicalQuestion(2, "Gender (1 for Male, 0 for Female)", QuestionType.BINARY, section = "Demographics"),
        ClinicalQuestion(3, "Body Mass Index (BMI)", QuestionType.NUMERIC, section = "Vitals"),
        ClinicalQuestion(4, "Do you smoke? (1/0)", QuestionType.BINARY, section = "Lifestyle"),
        ClinicalQuestion(5, "Alcohol Consumption? (1/0)", QuestionType.BINARY, section = "Lifestyle"),
        ClinicalQuestion(6, "Physical Activity Level (1-10)", QuestionType.NUMERIC, section = "Lifestyle"),
        ClinicalQuestion(7, "Diet Quality Score (1-10)", QuestionType.NUMERIC, section = "Lifestyle"),
        ClinicalQuestion(8, "Sleep Quality Score (1-10)", QuestionType.NUMERIC, section = "Lifestyle"),
        ClinicalQuestion(9, "Family History of Kidney Disease? (1/0)", QuestionType.BINARY, section = "History"),
        ClinicalQuestion(10, "Family History of Hypertension? (1/0)", QuestionType.BINARY, section = "History"),
        ClinicalQuestion(11, "Family History of Diabetes? (1/0)", QuestionType.BINARY, section = "History"),
        ClinicalQuestion(12, "Previous Acute Kidney Injury? (1/0)", QuestionType.BINARY, section = "History"),
        ClinicalQuestion(13, "Frequent UTI? (1/0)", QuestionType.BINARY, section = "History"),
        ClinicalQuestion(14, "Experiencing Edema (Swelling)? (1/0)", QuestionType.BINARY, section = "Symptoms"),
        ClinicalQuestion(15, "Fatigue Levels (1-10)", QuestionType.NUMERIC, section = "Symptoms"),
        ClinicalQuestion(16, "Nausea or Vomiting? (1/0)", QuestionType.BINARY, section = "Symptoms"),
        ClinicalQuestion(17, "Muscle Cramps? (1/0)", QuestionType.BINARY, section = "Symptoms"),
        ClinicalQuestion(18, "Persistent Skin Itching? (1/0)", QuestionType.BINARY, section = "Symptoms")
    )

    // --- MODE 2: LAB ASSESSMENT (THE "STRONG 12" BASED ON KDIGO) ---
    val labQuestions = listOf(
        ClinicalQuestion(1, "What is your Age?", QuestionType.NUMERIC, section = "Demographics"),
        ClinicalQuestion(2, "Blood Pressure (systolic)?", QuestionType.NUMERIC, section = "Vitals"),
        ClinicalQuestion(3, "Albumin (0 to 5)", QuestionType.NUMERIC, section = "Lab Results"),
        ClinicalQuestion(4, "Serum Creatinine (sc)", QuestionType.NUMERIC, section = "Lab Results"),
        ClinicalQuestion(5, "Hemoglobin (hemo)", QuestionType.NUMERIC, section = "Lab Results"),
        ClinicalQuestion(6, "Blood Glucose Random (bgr)", QuestionType.NUMERIC, section = "Lab Results"),
        ClinicalQuestion(7, "Specific Gravity (sg)", QuestionType.NUMERIC, section = "Urinalysis"),
        ClinicalQuestion(8, "Urinary Sugar (su)", QuestionType.NUMERIC, section = "Urinalysis"),
        ClinicalQuestion(9, "Sodium (sod)", QuestionType.NUMERIC, section = "Electrolytes"),
        ClinicalQuestion(10, "Potassium (pot)", QuestionType.NUMERIC, section = "Electrolytes"),
        ClinicalQuestion(11, "Hypertension? (1/0)", QuestionType.BINARY, section = "Medical History"),
        ClinicalQuestion(12, "Diabetes Mellitus? (1/0)", QuestionType.BINARY, section = "Medical History")
    )

    // Keeps original property name to prevent screen crashes
    var questions = clinicalQuestions
}

data class UserResponse(
    val questionId: Int,
    val answer: String
)