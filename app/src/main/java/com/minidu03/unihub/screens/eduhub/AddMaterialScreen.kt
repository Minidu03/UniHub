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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMaterialScreen(onBack: () -> Unit, onSuccess: () -> Unit) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("") }
    var selectedCondition by remember { mutableStateOf("new") }
    var categoryExpanded by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var isFree by remember { mutableStateOf(false) }

    val categories = listOf("Books", "Electronics", "Notes", "Equipment", "Other")

    Box(modifier = Modifier.fillMaxSize().background(BackgroundWarm)) {
        Box(
            modifier = Modifier.fillMaxWidth().height(180.dp)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(NavyDark, NavyMedium)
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
                Text("Share material", color = CardWhite, fontSize = 20.sp,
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
                    Text("Material details", fontSize = 18.sp,
                        fontWeight = FontWeight.Bold, color = TextPrimary)

                    OutlinedTextField(
                        value = title, onValueChange = { title = it },
                        label = { Text("Title") },
                        placeholder = { Text("e.g. Arduino UNO R3, OS Lecture Notes") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NavyDark, focusedLabelColor = NavyDark),
                        singleLine = true
                    )

                    ExposedDropdownMenuBox(
                        expanded = categoryExpanded,
                        onExpandedChange = { categoryExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = selectedCategory, onValueChange = {},
                            readOnly = true, label = { Text("Category") },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded)
                            },
                            modifier = Modifier.fillMaxWidth().menuAnchor(),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NavyDark, focusedLabelColor = NavyDark)
                        )
                        ExposedDropdownMenu(
                            expanded = categoryExpanded,
                            onDismissRequest = { categoryExpanded = false }
                        ) {
                            categories.forEach { cat ->
                                DropdownMenuItem(
                                    text = { Text(cat) },
                                    onClick = { selectedCategory = cat; categoryExpanded = false }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = description, onValueChange = { description = it },
                        label = { Text("Description") },
                        modifier = Modifier.fillMaxWidth().height(90.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NavyDark, focusedLabelColor = NavyDark),
                        maxLines = 3
                    )

                    // Condition
                    Text("Condition", fontSize = 14.sp, color = TextSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        listOf("new", "used", "good").forEach { cond ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(
                                    selected = selectedCondition == cond,
                                    onClick = { selectedCondition = cond },
                                    colors = RadioButtonDefaults.colors(selectedColor = NavyDark)
                                )
                                Text(cond.replaceFirstChar { it.uppercase() },
                                    fontSize = 13.sp, color = TextPrimary)
                            }
                        }
                    }

                    // Free toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Share for free", fontSize = 14.sp, color = TextPrimary)
                        Switch(
                            checked = isFree,
                            onCheckedChange = { isFree = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = Gold,
                                checkedTrackColor = NavyDark)
                        )
                    }

                    if (!isFree) {
                        OutlinedTextField(
                            value = price, onValueChange = { price = it },
                            label = { Text("Price (LKR)") },
                            leadingIcon = {
                                Icon(Icons.Default.AttachMoney,
                                    contentDescription = null, tint = NavyDark)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NavyDark, focusedLabelColor = NavyDark),
                            singleLine = true
                        )
                    }

                    if (errorMessage.isNotEmpty()) {
                        Text(text = errorMessage, color = ErrorRed, fontSize = 13.sp)
                    }

                    Button(
                        onClick = {
                            if (title.isEmpty() || selectedCategory.isEmpty()
                                || description.isEmpty()) {
                                errorMessage = "Please fill in all fields"
                                return@Button
                            }
                            isLoading = true
                            val uid = FirebaseAuth.getInstance().currentUser?.uid ?: ""
                            FirebaseFirestore.getInstance()
                                .collection("students").document(uid).get()
                                .addOnSuccessListener { doc ->
                                    val sellerName = doc.getString("fullName") ?: ""
                                    val university = doc.getString("university") ?: ""
                                    val data = hashMapOf(
                                        "sellerId" to uid,
                                        "sellerName" to sellerName,
                                        "title" to title,
                                        "description" to description,
                                        "category" to selectedCategory,
                                        "price" to if (isFree) 0.0
                                        else (price.toDoubleOrNull() ?: 0.0),
                                        "condition" to selectedCondition,
                                        "university" to university,
                                        "isAvailable" to true,
                                        "createdAt" to System.currentTimeMillis()
                                    )
                                    FirebaseFirestore.getInstance()
                                        .collection("educationalMaterials")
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
                            containerColor = NavyDark, contentColor = Gold),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(color = Gold,
                                modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Default.Upload, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Share material", fontSize = 16.sp,
                                fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}