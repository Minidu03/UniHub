package com.minidu03.unihub.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.School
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterStep2Screen(
    onNext: () -> Unit,
    onBack: () -> Unit
) {
    var selectedUniversity by remember { mutableStateOf("") }
    var faculty by remember { mutableStateOf("") }
    var studentId by remember { mutableStateOf("") }
    var selectedYear by remember { mutableStateOf("") }
    var universityExpanded by remember { mutableStateOf(false) }
    var yearExpanded by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    val universities = listOf(
        "University of Moratuwa",
        "University of Colombo",
        "University of Peradeniya",
        "University of Kelaniya",
        "University of Sri Jayewardenepura",
        "University of Ruhuna",
        "University of Jaffna",
        "Eastern University",
        "Sabaragamuwa University",
        "Wayamba University",
        "Uva Wellassa University",
        "SLIIT",
        "NSBM Green University",
        "IIT",
        "APIIT",
        "NIBM",
        "ICBT Campus",
        "Other"
    )

    val years = listOf("Year 1", "Year 2", "Year 3", "Year 4", "Postgraduate")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundWarm)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(NavyDark, NavyMedium)
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .padding(top = 40.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = CardWhite)
                }
                Text(
                    text = "University details",
                    color = CardWhite,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }

            StepIndicator(currentStep = 2, totalSteps = 3)

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "University info",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(text = "Step 2 of 3", fontSize = 13.sp, color = Gold)

                    // University dropdown
                    ExposedDropdownMenuBox(
                        expanded = universityExpanded,
                        onExpandedChange = { universityExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = selectedUniversity,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Select university") },
                            leadingIcon = {
                                Icon(Icons.Default.School, contentDescription = null, tint = NavyDark)
                            },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = universityExpanded)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NavyDark,
                                focusedLabelColor = NavyDark
                            )
                        )
                        ExposedDropdownMenu(
                            expanded = universityExpanded,
                            onDismissRequest = { universityExpanded = false }
                        ) {
                            universities.forEach { uni ->
                                DropdownMenuItem(
                                    text = { Text(uni) },
                                    onClick = {
                                        selectedUniversity = uni
                                        universityExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Faculty
                    OutlinedTextField(
                        value = faculty,
                        onValueChange = { faculty = it },
                        label = { Text("Faculty / Department") },
                        leadingIcon = {
                            Icon(Icons.Default.School, contentDescription = null, tint = NavyDark)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NavyDark,
                            focusedLabelColor = NavyDark
                        ),
                        singleLine = true
                    )

                    // Student ID
                    OutlinedTextField(
                        value = studentId,
                        onValueChange = { studentId = it },
                        label = { Text("Student ID") },
                        leadingIcon = {
                            Icon(Icons.Default.Badge, contentDescription = null, tint = NavyDark)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NavyDark,
                            focusedLabelColor = NavyDark
                        ),
                        singleLine = true
                    )

                    // Year dropdown
                    ExposedDropdownMenuBox(
                        expanded = yearExpanded,
                        onExpandedChange = { yearExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = selectedYear,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Academic year") },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = yearExpanded)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NavyDark,
                                focusedLabelColor = NavyDark
                            )
                        )
                        ExposedDropdownMenu(
                            expanded = yearExpanded,
                            onDismissRequest = { yearExpanded = false }
                        ) {
                            years.forEach { year ->
                                DropdownMenuItem(
                                    text = { Text(year) },
                                    onClick = {
                                        selectedYear = year
                                        yearExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    if (errorMessage.isNotEmpty()) {
                        Text(text = errorMessage, color = ErrorRed, fontSize = 13.sp)
                    }

                    Button(
                        onClick = {
                            if (selectedUniversity.isEmpty() || faculty.isEmpty()
                                || selectedYear.isEmpty()) {
                                errorMessage = "Please fill in all fields"
                                return@Button
                            }
                            // Save to global state
                            RegistrationData.university = selectedUniversity
                            RegistrationData.faculty = faculty
                            RegistrationData.studentId = studentId
                            RegistrationData.year = selectedYear

                            // Save to Firestore
                            val uid = FirebaseAuth.getInstance().currentUser?.uid ?: ""
                            val studentData = hashMapOf(
                                "uid" to uid,
                                "fullName" to RegistrationData.fullName,
                                "email" to RegistrationData.email,
                                "university" to selectedUniversity,
                                "faculty" to faculty,
                                "studentId" to studentId,
                                "year" to selectedYear,
                                "photoUrl" to "",
                                "isVerified" to false,
                                "rating" to 0.0,
                                "createdAt" to System.currentTimeMillis()
                            )
                            FirebaseFirestore.getInstance()
                                .collection("students")
                                .document(uid)
                                .set(studentData)
                                .addOnSuccessListener { onNext() }
                                .addOnFailureListener { onNext() }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NavyDark,
                            contentColor = Gold
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Continue →", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}