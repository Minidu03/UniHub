package com.minidu03.unihub.ui.screens.eduhub

import androidx.compose.foundation.background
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.minidu03.unihub.data.model.TutorListing
import com.minidu03.unihub.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookTutorScreen(
    tutor: TutorListing,
    onBack: () -> Unit,
    onSuccess: () -> Unit
) {
    var selectedSubject by remember { mutableStateOf("") }
    var sessionDate by remember { mutableStateOf("") }
    var sessionTime by remember { mutableStateOf("") }
    var subjectExpanded by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var bookingSuccess by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize().background(BackgroundWarm)) {
        Box(
            modifier = Modifier.fillMaxWidth().height(200.dp)
                .background(
                    brush = Brush.verticalGradient(colors = listOf(Purple, NavyDark))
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
                Text("Book a session", color = CardWhite, fontSize = 20.sp,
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
                    // Tutor info
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier.size(52.dp)
                                .background(Purple.copy(alpha = 0.15f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(tutor.tutorName.take(2).uppercase(),
                                fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Purple)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(tutor.tutorName, fontSize = 16.sp,
                                fontWeight = FontWeight.Bold, color = TextPrimary)
                            Text(tutor.university, fontSize = 12.sp, color = Teal)
                        }
                        Text("LKR ${String.format("%,.0f", tutor.hourlyRate)}/hr",
                            fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Gold)
                    }

                    HorizontalDivider(color = DividerColor)

                    if (bookingSuccess) {
                        Box(
                            modifier = Modifier.fillMaxWidth()
                                .background(Purple.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                                .padding(20.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(text = "✅", fontSize = 36.sp)
                                Text("Session booked!", color = Purple,
                                    fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text("${tutor.tutorName} will confirm your session.",
                                    color = TextSecondary, fontSize = 12.sp)
                            }
                        }
                    } else {
                        // Subject selector
                        if (tutor.subjects.isNotEmpty()) {
                            ExposedDropdownMenuBox(
                                expanded = subjectExpanded,
                                onExpandedChange = { subjectExpanded = it }
                            ) {
                                OutlinedTextField(
                                    value = selectedSubject, onValueChange = {},
                                    readOnly = true, label = { Text("Select subject") },
                                    trailingIcon = {
                                        ExposedDropdownMenuDefaults.TrailingIcon(
                                            expanded = subjectExpanded)
                                    },
                                    modifier = Modifier.fillMaxWidth().menuAnchor(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Purple, focusedLabelColor = Purple)
                                )
                                ExposedDropdownMenu(
                                    expanded = subjectExpanded,
                                    onDismissRequest = { subjectExpanded = false }
                                ) {
                                    tutor.subjects.forEach { sub ->
                                        DropdownMenuItem(
                                            text = { Text(sub) },
                                            onClick = {
                                                selectedSubject = sub
                                                subjectExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        OutlinedTextField(
                            value = sessionDate, onValueChange = { sessionDate = it },
                            label = { Text("Session date (e.g. 2026-07-25)") },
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
                            value = sessionTime, onValueChange = { sessionTime = it },
                            label = { Text("Session time (e.g. 6:00 PM)") },
                            leadingIcon = {
                                Icon(Icons.Default.AccessTime,
                                    contentDescription = null, tint = Purple)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Purple, focusedLabelColor = Purple),
                            singleLine = true
                        )

                        if (errorMessage.isNotEmpty()) {
                            Text(text = errorMessage, color = ErrorRed, fontSize = 13.sp)
                        }

                        Button(
                            onClick = {
                                if (sessionDate.isEmpty() || sessionTime.isEmpty()) {
                                    errorMessage = "Please enter date and time"
                                    return@Button
                                }
                                isLoading = true
                                val uid = FirebaseAuth.getInstance().currentUser?.uid ?: ""
                                FirebaseFirestore.getInstance()
                                    .collection("students").document(uid).get()
                                    .addOnSuccessListener { doc ->
                                        val studentName = doc.getString("fullName") ?: ""
                                        val session = hashMapOf(
                                            "tutorId" to tutor.tutorId,
                                            "tutorName" to tutor.tutorName,
                                            "studentId" to uid,
                                            "studentName" to studentName,
                                            "subject" to (selectedSubject.ifEmpty {
                                                tutor.subjects.firstOrNull() ?: ""
                                            }),
                                            "date" to sessionDate,
                                            "time" to sessionTime,
                                            "status" to "pending",
                                            "price" to tutor.hourlyRate,
                                            "createdAt" to System.currentTimeMillis()
                                        )
                                        FirebaseFirestore.getInstance()
                                            .collection("tutoringSessions")
                                            .add(session)
                                            .addOnSuccessListener {
                                                isLoading = false
                                                bookingSuccess = true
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
                                Icon(Icons.Default.CheckCircle, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Confirm booking", fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}