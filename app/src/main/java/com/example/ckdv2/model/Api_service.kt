package com.example.ckdv2

import com.example.ckdv2.model.LabRequest
import retrofit2.http.Body
import retrofit2.http.POST
import com.example.ckdv2.model.ClinicalRequest

// Interface name matches the call in RetrofitClient
interface ApiService {
    // 1. Endpoint for Lab Results
    @POST("predict_lab")
    suspend fun getLabPrediction(
        @Body request: LabRequest
    ): PredictionResponse

    // 2. Endpoint for Clinical Assessments
    @POST("predict_clinical")
    suspend fun getClinicalPrediction(
        @Body request: ClinicalRequest
    ): PredictionResponse
}

// 3. Response model from your Render server
data class PredictionResponse(
    val prediction: Any,     // Changed to Any to handle String or Int from server
    val probability: Double? = null,
    val status: String? = null
)

// 4. Clinical data structure
data class ClinicalRequest(
    val Age: Float,
    val Gender: Float,
    val BMI: Float,
    val Smoking: Float,
    val AlcoholConsumption: Float,
    val PhysicalActivity: Float,
    val DietQuality: Float,
    val SleepQuality: Float,
    val FamilyHistoryKidneyDisease: Float,
    val FamilyHistoryHypertension: Float,
    val FamilyHistoryDiabetes: Float,
    val PreviousAcuteKidneyInjury: Float,
    val UrinaryTractInfections: Float,
    val Edema: Float,
    val FatigueLevels: Float,
    val NauseaVomiting: Float,
    val MuscleCramps: Float,
    val Itching: Float
)