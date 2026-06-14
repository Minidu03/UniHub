package com.minidu03.unihub.ui.screens.eduhub

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.minidu03.unihub.ui.theme.*

@Composable
fun BecomeTutorScreen(onBack: () -> Unit, onSuccess: () -> Unit) {
    var subjects by remember { mutableStateOf("") }
    var hourlyRate by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var availability by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    Box(modifier = Modifier.fillMaxSize().background(BackgroundWarm)) {
        Box(
            modifier = Modifier.fillMaxWidth().height(180.dp)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(Purple, NavyDark)
                    )
                )
        )
        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp).padding(top = 36.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = CardWhite)
                }
                Text("Become a tutor", color = CardWhite, fontSize = 20.sp,
                    fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp))
            }

            Spacer(modifier = Modifier.height(8.dp))

            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "👨‍🏫", fontSize = 32.sp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Tutor profile", fontSize = 18.sp,
                                fontWeight = FontWeight.Bold, color = TextPrimary)
                            Text("Share your knowledge and earn money",
                                fontSize = 12.sp, color = TextSecondary)
                        }
                    }

                    OutlinedTextField(
                        value = subjects, onValueChange = { subjects = it },
                        label = { Text("Subjects you teach") },
                        placeholder = { Text("e.g. Data Structures, Mathematics, Physics") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Purple, focusedLabelColor = Purple),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = hourlyRate, onValueChange = { hourlyRate = it },
                        label = { Text("Hourly rate (LKR)") },
                        leadingIcon = {
                            Icon(Icons.Default.AttachMoney,
                                contentDescription = null, tint = Purple)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Purple, focusedLabelColor = Purple),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = availability, onValueChange = { availability = it },
                        label = { Text("Availability") },
                        placeholder = { Text("e.g. Weekdays 6-9 PM, Weekends") },
                        leadingIcon = {
                            Icon(Icons.Default.CalendarToday,
                                contentDescription = null, tint = Purple)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Purple, focusedLabelColor = Purple),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = description, onValueChange = { description = it },
                        label = { Text("About yourself") },
                        placeholder = { Text("Your experience, teaching style, qualifications...") },
                        modifier = Modifier.fillMaxWidth().height(100.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Purple, focusedLabelColor = Purple),
                        maxLines = 4
                    )

                    if (errorMessage.isNotEmpty()) {
                        Text(text = errorMessage, color = ErrorRed, fontSize = 13.sp)
                    }

                    Button(
                        onClick = {
                            if (subjects.isEmpty() || hourlyRate.isEmpty()
                                || description.isEmpty()) {
                                errorMessage = "Please fill in all fields"
                                return@Button
                            }
                            isLoading = true
                            val uid = FirebaseAuth.getInstance().currentUser?.uid ?: ""
                            FirebaseFirestore.getInstance()
                                .collection("students").document(uid).get()
                                .addOnSuccessListener { doc ->
                                    val tutorName = doc.getString("fullName") ?: ""
                                    val university = doc.getString("university") ?: ""
                                    val subjectList = subjects.split(",")
                                        .map { it.trim() }.filter { it.isNotEmpty() }
                                    val data = hashMapOf(
                                        "tutorId" to uid,
                                        "tutorName" to tutorName,
                                        "university" to university,
                                        "subjects" to subjectList,
                                        "hourlyRate" to (hourlyRate.toDoubleOrNull() ?: 0.0),
                                        "description" to description,
                                        "availability" to availability,
                                        "rating" to 0.0,
                                        "totalSessions" to 0,
                                        "isActive" to true,
                                        "createdAt" to System.currentTimeMillis()
                                    )
                                    FirebaseFirestore.getInstance()
                                        .collection("tutorListings")
                                        .add(data)
                                        .addOnSuccessListener {
                                            isLoading = false; onSuccess()
                                        }
                                        .addOnFailureListener { e ->
                                            isLoading = false
                                            errorMessage = e.message ?: "Failed"
                                        }
                                }
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        enabled = !isLoading,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Purple, contentColor = CardWhite),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(color = CardWhite,
                                modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Default.School, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Register as tutor", fontSize = 16.sp,
                                fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}