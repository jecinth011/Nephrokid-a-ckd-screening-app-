package com.example.ckdv2.model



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