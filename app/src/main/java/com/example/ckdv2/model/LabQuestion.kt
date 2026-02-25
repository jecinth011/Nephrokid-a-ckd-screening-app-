package com.example.ckdv2.model


// Data class to define the structure of a single lab question
data class LabQuestion(
    val id: String, // A unique ID like "eGFR", "serum_creatinine"
    val name: String, // The display name, e.g., "eGFR (ml/min)"
    val description: String, // A small helper text for the user
    val min: Float? = null, // The minimum normal value
    val max: Float? = null  // The maximum normal value
)

// An object to hold the complete list of all lab questions

    object LabQuestionData {
        val questions = listOf(
            LabQuestion("age", "Age", "Patient's age in years"),
            LabQuestion(
                "bp",
                "Blood Pressure (mm/Hg)",
                "Diastolic blood pressure",
                min = 60f,
                max = 90f
            ),
            LabQuestion(
                "serum_creatinine",
                "Serum Creatinine (mg/dL)",
                "Blood creatinine level",
                min = 0.6f,
                max = 1.3f
            ),
            LabQuestion(
                "hemoglobin",
                "Hemoglobin (g/dL)",
                "Blood hemoglobin level",
                min = 12.0f,
                max = 17.5f
            ),
            LabQuestion(
                "blood_urea",
                "Blood Urea (mg/dL)",
                "Blood urea level",
                min = 10f,
                max = 50f
            ),
            LabQuestion("albumin", "Albumin (g/dL)", "Blood albumin level", min = 3.4f, max = 5.4f),
            LabQuestion(
                "blood_sugar",
                "Blood Sugar (mg/dL)",
                "Random or fasting blood glucose",
                min = 70f,
                max = 140f
            ),
            LabQuestion(
                "potassium",
                "Potassium (mEq/L)",
                "Blood potassium level",
                min = 3.5f,
                max = 5.0f
            ),
            LabQuestion("sodium", "Sodium (mEq/L)", "Blood sodium level", min = 135f, max = 145f),
            LabQuestion(
                "red_blood_cells",
                "Red Blood Cells (million/mcL)",
                "Count of red blood cells",
                min = 4.2f,
                max = 6.1f
            ),
            LabQuestion(
                "pus_cells",
                "Pus Cells (cells/hpf)",
                "Pus cell count in urine",
                min = 0f,
                max = 5f
            ),

            // Categorical (Yes/No) questions
            LabQuestion(
                "htn",
                "Hypertension (1=Yes, 0=No)",
                "High blood pressure history",
                min = 0f,
                max = 1f
            ),
            LabQuestion("dm", "Diabetes (Yes, No)", "Diabetes history", min = 0f, max = 1f),
            LabQuestion("ane", "Anemia (Yes, No)", "Anemia history", min = 0f, max = 1f)
        )
    }


