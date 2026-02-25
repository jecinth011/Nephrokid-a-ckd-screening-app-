package com.example.ckdv2.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ckdv2.AssessmentHistory
import com.example.ckdv2.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    authViewModel: AuthViewModel,
    onBackClick: () -> Unit
) {
    // 1. Observe the data from ViewModel
    val history by authViewModel.assessmentHistory

    // 2. Logic: Group items by type and status
    val clinicalList = history.filter { it.type == "Clinical" && it.status != "Archived" }
    val labList = history.filter { it.type == "Lab" && it.status != "Archived" }
    val archivedList = history.filter { it.status == "Archived" }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Recent History", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // --- SECTION: CLINICAL ---
            if (clinicalList.isNotEmpty()) {
                item { SectionHeader("Clinical Assessments") }
                items(clinicalList) { item ->
                    HistoryItemCard(item, authViewModel)
                }
            }

            // --- SECTION: LAB ---
            if (labList.isNotEmpty()) {
                item { SectionHeader("Lab Results") }
                items(labList) { item ->
                    HistoryItemCard(item, authViewModel)
                }
            }

            // --- SECTION: ARCHIVED ---
            if (archivedList.isNotEmpty()) {
                item { Spacer(modifier = Modifier.height(16.dp)) }
                item { SectionHeader("Archived (Hidden)", isArchive = true) }
                items(archivedList) { item ->
                    HistoryItemCard(item, authViewModel, isArchived = true)
                }
            }

            // Empty State
            if (history.isEmpty()) {
                item {
                    Box(Modifier.fillParentMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No records found", color = Color.Gray)
                    }
                }
            }
        }
    }
}

@Composable
fun SectionHeader(title: String, isArchive: Boolean = false) {
    Text(
        text = title.uppercase(),
        style = MaterialTheme.typography.labelLarge,
        color = if (isArchive) Color.Gray else MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(vertical = 8.dp)
    )
}
@Composable
fun HistoryItemCard(
    item: AssessmentHistory,
    authViewModel: AuthViewModel,
    isArchived: Boolean = false
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isArchived) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            else MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.patientName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = item.date?.toDate()?.toLocaleString() ?: "Unknown Date",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )

                // --- ADDED: SHOW THE RISK LEVEL BADGE! ---
                if (item.riskLevel.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    val isHighRisk = item.riskLevel.toDoubleOrNull() == 1.0

                    Surface(
                        color = if (isHighRisk) Color(0xFFFFEBEE) else Color(0xFFE8F5E9),
                        shape = MaterialTheme.shapes.small
                    ) {
                        Text(
                            text = if (isHighRisk) "High Risk" else "Low Risk",
                            color = if (isHighRisk) Color.Red else Color(0xFF2E7D32),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Action Buttons
            Row {
                // THE FIX: Toggle Archive Button!
                IconButton(onClick = {
                    authViewModel.toggleArchive(item.id, item.status)
                }) {
                    Icon(
                        imageVector = if (isArchived) Icons.Default.Unarchive else Icons.Default.Archive,
                        contentDescription = "Archive",
                        tint = if (isArchived) MaterialTheme.colorScheme.primary else Color.Gray
                    )
                }

                // Delete
                IconButton(onClick = { authViewModel.deleteAssessment(item.id) }) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}