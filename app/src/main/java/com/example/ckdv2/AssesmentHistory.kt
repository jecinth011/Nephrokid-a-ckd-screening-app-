//package com.example.ckdv2
//
//
//import com.google.firebase.Timestamp
//import java.text.SimpleDateFormat
//import java.util.Locale
//
//data class AssessmentHistory(
//    val id: String = "",
//    val date: Timestamp? = null,
//    val status: String = "",
//    // IMPROVISATION: Added "Anonymous" as default to prevent crashes if data is missing
//    val patientName: String = "Anonymous",
//    val type: String = "Clinical"
//) {
//    // Helper to format the date nicely (e.g., "Oct 25, 2023")
//
//    fun getFormattedDate(): String {
//        if (date == null) return "Unknown Date"
//        val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
//        return sdf.format(date.toDate())
//    }
//
//    // IMPROVISATION: Helper to format the Title for the Dashboard cards
//    // This turns "Dad" into "Dad's Assessment" automatically
//
//    fun getDisplayTitle(): String {
//        return if (patientName.lowercase() == "anonymous") {
//            "Clinical Assessment"
//        } else {
//            "$patientName's Assessment"
//        }
//    }
//}



// mathi ko code original change at 9:25


package com.example.ckdv2

import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Locale

data class AssessmentHistory(
    val id: String = "",
    val date: Timestamp? = null,
    val status: String = "",
    val patientName: String = "Anonymous",
    val type: String = "Clinical",
    // NEW: This bucket holds the AI prediction result from Render
    val riskLevel: String = "Pending"
) {
    fun getFormattedDate(): String {
        if (date == null) return "Unknown Date"
        val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        return sdf.format(date.toDate())
    }

    fun getDisplayTitle(): String {
        return if (patientName.lowercase() == "anonymous") {
            "Clinical Assessment"
        } else {
            "$patientName's Assessment"
        }
    }
}
