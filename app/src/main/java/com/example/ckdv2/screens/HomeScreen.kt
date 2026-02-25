package com.example.ckdv2.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ckdv2.AssessmentHistory
import com.example.ckdv2.AuthViewModel

@Composable
fun HomeScreen(
    userEmail: String,
    historyList: List<AssessmentHistory>,
    onStartAssessmentClick: () -> Unit,
    onStartLabClick: () -> Unit,
    onStartCombinedClick: () -> Unit, // NEW: The 3rd Path!
    onLogoutClick: () -> Unit,
    authViewModel: AuthViewModel
) {
    // --- DIALOG STATES ---
    val showDeleteDialog = remember { mutableStateOf(false) }
    val itemToDelete = remember { mutableStateOf<AssessmentHistory?>(null) }
    val selectedItemForView = remember { mutableStateOf<AssessmentHistory?>(null) }

    // NEW: Education & Disclaimer States
    val showEducationDialog = remember { mutableStateOf(false) }
    val showDisclaimerDialog = remember { mutableStateOf(false) }

    // NEW: History Filter State
    var selectedFilter by remember { mutableStateOf("All") } // "All", "Clinical", "Lab"

    // --- DYNAMIC RISK LEVEL LOGIC ---
    val latestCompletedAssessment = historyList.firstOrNull { it.status != "Archived" }

    val rawRisk = latestCompletedAssessment?.riskLevel ?: ""
    val displayRiskLevel = when {
        rawRisk.contains("1.0") || rawRisk.contains("High", ignoreCase = true) -> "HIGH RISK"
        rawRisk.contains("0.0") || rawRisk.contains("Low", ignoreCase = true) -> "LOW RISK"
        else -> "PENDING"
    }

    val riskColor = when (displayRiskLevel) {
        "HIGH RISK" -> Color(0xFFFF5252)
        "LOW RISK" -> Color(0xFF4CAF50)
        else -> Color.White.copy(alpha = 0.7f)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F7FA))
    ) {
        // 1. Top Section (Greeting Header)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF667EEA), Color(0xFF764BA2))
                    )
                )
                .padding(24.dp)
        ) {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Profile",
                        tint = Color.White,
                        modifier = Modifier
                            .size(48.dp)
                            .background(Color.White.copy(alpha = 0.2f), CircleShape)
                            .padding(8.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Welcome Back,",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 14.sp
                        )
                        Text(
                            text = userEmail.substringBefore("@"),
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(onClick = onLogoutClick) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Logout", tint = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    StatusItem(label = "Total Checks", value = "${historyList.size}")
                    StatusItem(label = "Risk Level", value = displayRiskLevel, valueColor = riskColor)
                    StatusItem(label = "Streak", value = "Active")
                }
            }
        }

        // 2. Main Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Patient Education Card
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFEDE7F6)), // Light purple
                elevation = CardDefaults.cardElevation(0.dp),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
                    .clickable { showEducationDialog.value = true }
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Info, contentDescription = "Info", tint = Color(0xFF764BA2))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Understanding CKD", fontWeight = FontWeight.Bold, color = Color(0xFF5E35B1))
                        Text("Learn about risk factors and stages.", fontSize = 12.sp, color = Color.DarkGray)
                    }
                }
            }

            Text(
                text = "Assessments",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // --- 1. NEW: DAILY ASSESSMENT BUTTON ---
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(4.dp),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().clickable { onStartCombinedClick() }
            ) {
                Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(50.dp).background(Color(0xFFFFF3E0), CircleShape), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Assessment, contentDescription = null, tint = Color(0xFFE65100))
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(text = "Daily Assessment", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text(text = "Complete clinical & lab screening", fontSize = 12.sp, color = Color.Gray)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // --- 2. CLINICAL BUTTON (AI Symptom Checker) ---
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(4.dp),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().clickable { showDisclaimerDialog.value = true }
            ) {
                Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(50.dp).background(Color(0xFFE8F5E9), CircleShape), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Favorite, contentDescription = null, tint = Color(0xFF2E7D32))
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(text = "AI Symptom Checker", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text(text = "Screen for early lifestyle risks", fontSize = 12.sp, color = Color.Gray)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // --- 3. LAB BUTTON (Diagnostic Lab Test) ---
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(4.dp),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().clickable { onStartLabClick() }
            ) {
                Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(50.dp).background(Color(0xFFE3F2FD), CircleShape), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Science, contentDescription = null, tint = Color(0xFF1565C0))
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(text = "Diagnostic Lab Test", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text(text = "Log clinical bloodwork", fontSize = 12.sp, color = Color.Gray)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Filterable History Section
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recent History",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )

                // Mini Filter Tabs
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("All", "Clinical", "Lab").forEach { filterType ->
                        Text(
                            text = filterType,
                            fontSize = 12.sp,
                            fontWeight = if (selectedFilter == filterType) FontWeight.Bold else FontWeight.Normal,
                            color = if (selectedFilter == filterType) Color.White else Color.Gray,
                            modifier = Modifier
                                .background(
                                    color = if (selectedFilter == filterType) Color(0xFF667EEA) else Color.Transparent,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { selectedFilter = filterType }
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Apply the filter to the history list
            val filteredHistory = historyList.filter {
                when (selectedFilter) {
                    "Clinical" -> it.type.contains("Clinical", ignoreCase = true)
                    "Lab" -> it.type.contains("Lab", ignoreCase = true)
                    else -> true
                }
            }

            if (filteredHistory.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxWidth().height(100.dp).background(Color.White, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No $selectedFilter records found", color = Color.Gray)
                }
            } else {
                val groupedByPerson = filteredHistory.filter { it.status != "Archived" }.groupBy { it.patientName.trim().lowercase() }
                val archiveList = filteredHistory.filter { it.status == "Archived" }

                if (groupedByPerson.isNotEmpty()) {
                    groupedByPerson.forEach { (_, entries) ->
                        val latestEntry = entries.first()
                        HistoryCard(
                            item = latestEntry,
                            onDeleteClick = { itemToDelete.value = latestEntry; showDeleteDialog.value = true },
                            modifier = Modifier.clickable { selectedItemForView.value = latestEntry }
                        )
                    }
                }

                if (archiveList.isNotEmpty()) {
                    SectionHeader("Drafts & Archives", Color(0xFF764BA2))
                    archiveList.forEach { item ->
                        HistoryCard(
                            item = item,
                            onDeleteClick = { itemToDelete.value = item; showDeleteDialog.value = true },
                            onEditClick = { authViewModel.startEditing(item) },
                            modifier = Modifier.clickable { selectedItemForView.value = item }
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }

    // --- MEDICAL DISCLAIMER DIALOG ---
    if (showDisclaimerDialog.value) {
        AlertDialog(
            onDismissRequest = { showDisclaimerDialog.value = false },
            title = { Text("Medical Disclaimer", fontWeight = FontWeight.Bold) },
            text = {
                Text("This AI Symptom Checker assesses potential risk factors based on lifestyle and physical symptoms. It does NOT provide a medical diagnosis.\n\nChronic Kidney Disease (CKD) can only be definitively diagnosed through clinical bloodwork. This tool is for early-screening purposes only.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDisclaimerDialog.value = false
                        onStartAssessmentClick() // Triggers the clinical flow
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF667EEA))
                ) {
                    Text("I Understand & Continue", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDisclaimerDialog.value = false }) {
                    Text("Cancel", color = Color.Gray)
                }
            }
        )
    }

    // --- PATIENT EDUCATION DIALOG ---
    if (showEducationDialog.value) {
        AlertDialog(
            onDismissRequest = { showEducationDialog.value = false },
            title = { Text("Understanding CKD", fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text("Chronic Kidney Disease (CKD) progresses in 5 stages, determined by your eGFR (estimated Glomerular Filtration Rate).", fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Key Lab Markers:", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("• Serum Creatinine: A waste product. High levels indicate kidneys are struggling to filter blood.", fontSize = 13.sp)
                    Text("• Urine Albumin: Protein in the urine is an early sign of kidney damage.", fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Risk Factors:", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("Unmanaged Diabetes and High Blood Pressure are the leading causes of kidney decline.", fontSize = 13.sp)
                }
            },
            confirmButton = {
                TextButton(onClick = { showEducationDialog.value = false }) { Text("Got it") }
            }
        )
    }

    // --- DELETE CONFIRMATION DIALOG ---
    if (showDeleteDialog.value) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog.value = false },
            title = { Text("Confirm Delete") },
            text = { Text("Are you sure you want to delete this record?") },
            confirmButton = {
                TextButton(onClick = {
                    itemToDelete.value?.let { authViewModel.deleteAssessment(it.id) }
                    showDeleteDialog.value = false
                }) { Text("Delete", color = Color.Red) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog.value = false }) { Text("Cancel") }
            }
        )
    }

    // --- DETAILS DIALOG ---
    if (selectedItemForView.value != null) {
        val item = selectedItemForView.value!!
        AlertDialog(
            onDismissRequest = { selectedItemForView.value = null },
            title = { Text(text = "Assessment Details") },
            text = {
                Column(modifier = Modifier.padding(8.dp)) {
                    Text(text = "Patient: ${item.patientName}", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "Type: ${item.type} Assessment")
                    Text(text = "Status: ${item.status}")
                    Text(text = "Date: ${item.getFormattedDate()}")
                    Text(text = "Result: ${item.riskLevel.ifEmpty { "Pending" }}")
                    Divider(modifier = Modifier.padding(vertical = 12.dp))
                    Text(text = "Note: Data is saved to the database.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedItemForView.value = null }) { Text("Close") }
            }
        )
    }
}

@Composable
fun SectionHeader(text: String, color: Color) {
    Text(text = text, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 16.dp, bottom = 8.dp), color = color)
}

@Composable
fun StatusItem(label: String, value: String, valueColor: Color = Color.White) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, fontWeight = FontWeight.ExtraBold, color = valueColor, fontSize = 16.sp)
        Text(text = label, color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
    }
}

@Composable
fun HistoryCard(
    item: AssessmentHistory,
    onDeleteClick: () -> Unit,
    onEditClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.fillMaxWidth().padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = item.getDisplayTitle(), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(text = item.getFormattedDate(), color = Color.Gray, fontSize = 12.sp)
                // Add tiny indicator to show if it's Clinical or Lab on the card
                Text(text = item.type, color = Color(0xFF667EEA), fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }

            if (item.status == "Archived") {
                IconButton(onClick = { onEditClick?.invoke() }) {
                    Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit", tint = Color(0xFF667EEA))
                }
            }

            IconButton(onClick = onDeleteClick) {
                Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red.copy(alpha = 0.6f))
            }

            Text(
                text = item.status,
                color = if(item.status == "Archived") Color(0xFFFBC02D) else Color(0xFF4CAF50),
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }
    }
}