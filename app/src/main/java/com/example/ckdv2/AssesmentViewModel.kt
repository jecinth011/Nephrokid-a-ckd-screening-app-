package com.example.ckdv2

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import androidx.compose.runtime.mutableStateOf
import android.util.Log
import com.example.ckdv2.model.LabRequest
import com.example.ckdv2.model.ClinicalRequest

class AssessmentViewModel : ViewModel() {
    var predictionResult = mutableStateOf<PredictionResponse?>(null)


    var isLoading = mutableStateOf(false)


    // --- NEW CODE: Hold clinical data temporarily ---
    private var temporaryClinicalData: ClinicalRequest? = null
    // --- CENTRAL MAPPING LOGIC ---

    // This handles Descriptive IDs from LabAssessmentScreen ("age", "bp", etc.)
    fun mapLabScreenToRequest(stringMap: Map<String, String>) = LabRequest(
        age = stringMap["age"]?.toFloatOrNull() ?: 50f,
        bp = stringMap["bp"]?.toFloatOrNull() ?: 80f,
        sg = 1.020f,
        al = stringMap["albumin"]?.toFloatOrNull() ?: 0f,
        su = 0f,
        rbc = 1f,    // 1.0 = Normal (Fixes False High Risk)
        pc = stringMap["pus_cells"]?.toFloatOrNull() ?: 1f, // Normal
        pcc = 0f,
        ba = 0f,
        bgr = stringMap["blood_sugar"]?.toFloatOrNull() ?: 100f,
        bu = stringMap["blood_urea"]?.toFloatOrNull() ?: 30f,
        sc = stringMap["serum_creatinine"]?.toFloatOrNull() ?: 1.1f,
        sod = 138f,  // Healthy Default
        pot = 4.5f,  // Healthy Default
        hemo = stringMap["hemoglobin"]?.toFloatOrNull() ?: 15f,
        pcv = 44f,   // Healthy Default
        wc = 8000f,  // Healthy Default
        rc = stringMap["red_blood_cells"]?.toFloatOrNull() ?: 5.0f, // Healthy Default
        htn = stringMap["htn"]?.toFloatOrNull() ?: 0f,
        dm = stringMap["dm"]?.toFloatOrNull() ?: 0f,
        cad = 0f,
        appet = 1.0f,
        pe = 0f,
        ane = stringMap["ane"]?.toFloatOrNull() ?: 0f
    )

    // This handles Numerical IDs from QuestionnaireScreen ("1", "2", etc.)
    fun mapQuestionnaireToRequest(stringMap: Map<String, String>) = LabRequest(
        age = stringMap["1"]?.toFloatOrNull() ?: 45f,
        bp = stringMap["2"]?.toFloatOrNull() ?: 80f,
        al = stringMap["3"]?.toFloatOrNull() ?: 0f,
        sc = stringMap["4"]?.toFloatOrNull() ?: 1.1f,
        hemo = stringMap["5"]?.toFloatOrNull() ?: 15f,
        bgr = stringMap["6"]?.toFloatOrNull() ?: 100f,
        sg = stringMap["7"]?.toFloatOrNull() ?: 1.020f,
        su = stringMap["8"]?.toFloatOrNull() ?: 0f,
        sod = stringMap["9"]?.toFloatOrNull() ?: 138f,
        pot = stringMap["10"]?.toFloatOrNull() ?: 4.5f,
        htn = stringMap["11"]?.toFloatOrNull() ?: 0f,
        dm = stringMap["12"]?.toFloatOrNull() ?: 0f,
        // Fill the remaining 12 slots with healthy defaults to prevent "False High Risk"
        rbc = 1f, pc = 1f, pcc = 0f, ba = 0f, bu = 30f, pcv = 44f, wc = 8000f, rc = 5.0f, cad = 0f, appet = 1.0f, pe = 0f, ane = 0f
    )

    fun updateClinicalData(data: ClinicalRequest) {
        temporaryClinicalData = data
    }

    fun getClinicalData(): ClinicalRequest? {
        return temporaryClinicalData
    }
    // ------------------------------------------------

    // This handles the 18 clinical features you just updated
    fun wakeUpServer() {
        viewModelScope.launch {
            try {
                // This is ONLY for waking up the server.
                // It has NO IMPACT on the final result the user sees.
                val dummyRequest = ClinicalRequest(
                    Age = 0f, Gender = 0f, BMI = 0f, Smoking = 0f,
                    AlcoholConsumption = 0f, PhysicalActivity = 0f,
                    DietQuality = 0f, SleepQuality = 0f,
                    FamilyHistoryKidneyDisease = 0f, FamilyHistoryHypertension = 0f,
                    FamilyHistoryDiabetes = 0f, PreviousAcuteKidneyInjury = 0f,
                    UrinaryTractInfections = 0f, Edema = 0f, FatigueLevels = 0f,
                    NauseaVomiting = 0f, MuscleCramps = 0f, Itching = 0f
                )

                RetrofitClient.instance.getClinicalPrediction(dummyRequest)
            } catch (e: Exception) {
                // We ignore this because we just wanted the server to wake up!
            }
        }
    }

    fun submitClinicalData(data: ClinicalRequest) {
        viewModelScope.launch {
            // Set loading to true BEFORE the try block to ensure it triggers immediately
            isLoading.value = true
            try {
                // Retrofit call to Render
                val response = RetrofitClient.instance.getClinicalPrediction(data)
                predictionResult.value = response
                Log.d("API_SUCCESS", "Clinical Response: ${response.prediction}")
            } catch (e: Exception) {
                Log.e("API_ERROR", "Clinical prediction failed: ${e.message}")
                // Optional: You could set a custom error message in the predictionResult here
            } finally {
                // This ensures the loading spinner disappears even if the app crashes or times out
                isLoading.value = false
            }
        }
    }

    fun submitLabData(data: LabRequest) {
        viewModelScope.launch {
            isLoading.value = true
            try {
                val response = RetrofitClient.instance.getLabPrediction(data)
                predictionResult.value = response
                Log.d("API_SUCCESS", "Lab Response: ${response.prediction}")
            } catch (e: Exception) {
                if (e is retrofit2.HttpException) {
                    val errorBody = e.response()?.errorBody()?.string()
                    Log.e("API_ERROR", "Lab prediction failed: ${e.code()}- Details: $errorBody")
                } else {
                    Log.e("API_ERROR", "Lab prediction failed: ${e.message}")
                }
            } finally {
                isLoading.value = false
            }
        }
    }
}

