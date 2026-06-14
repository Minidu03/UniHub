package com.minidu03.unihub.ui.screens.profile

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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.minidu03.unihub.ui.theme.*

@Composable
fun ProfileScreen(
    onLogout: () -> Unit,
    onViewOrders: () -> Unit,
    onViewRideHistory: () -> Unit,
    onViewMyListings: () -> Unit
) {
    var studentName by remember { mutableStateOf("Student") }
    var university by remember { mutableStateOf("") }
    var faculty by remember { mutableStateOf("") }
    var year by remember { mutableStateOf("") }
    var studentId by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var isVerified by remember { mutableStateOf(false) }
    var totalOrders by remember { mutableIntStateOf(0) }
    var totalRides by remember { mutableIntStateOf(0) }
    var totalEarnings by remember { mutableDoubleStateOf(0.0) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    val uid = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    LaunchedEffect(uid) {
        FirebaseFirestore.getInstance()
            .collection("students").document(uid).get()
            .addOnSuccessListener { doc ->
                studentName = doc.getString("fullName") ?: "Student"
                university = doc.getString("university") ?: ""
                faculty = doc.getString("faculty") ?: ""
                year = doc.getString("year") ?: ""
                studentId = doc.getString("studentId") ?: ""
                email = doc.getString("email") ?: ""
                isVerified = doc.getBoolean("isVerified") ?: false
            }

        FirebaseFirestore.getInstance()
            .collection("orders")
            .whereEqualTo("buyerId", uid).get()
            .addOnSuccessListener { docs -> totalOrders = docs.size() }

        FirebaseFirestore.getInstance()
            .collection("rideBookings")
            .whereEqualTo("passengerId", uid).get()
            .addOnSuccessListener { docs -> totalRides = docs.size() }

        FirebaseFirestore.getInstance()
            .collection("rideBookings")
            .whereEqualTo("driverId", uid).get()
            .addOnSuccessListener { docs ->
                totalEarnings = docs.sumOf {
                    it.getDouble("driverEarnings") ?: 0.0
                }
            }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = {
                Text("Sign out", fontWeight = FontWeight.Bold)
            },
            text = {
                Text("Are you sure you want to sign out of UniHub?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        FirebaseAuth.getInstance().signOut()
                        onLogout()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed)
                ) {
                    Text("Sign out", color = CardWhite)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancel", color = NavyDark)
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundWarm)
            .verticalScroll(rememberScrollState())
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(NavyDark, NavyMedium)
                    )
                )
                .padding(20.dp)
                .padding(top = 40.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .background(Gold, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = studentName.take(2).uppercase(),
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = NavyDark
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = studentName,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = CardWhite
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Default.School, contentDescription = null,
                        tint = Gold, modifier = Modifier.size(14.dp))
                    Text(university, fontSize = 13.sp, color = Gold)
                }

                Spacer(modifier = Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .background(
                            color = if (isVerified) Teal.copy(alpha = 0.2f)
                            else Gold.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(20.dp)
                        )
                        .padding(horizontal = 14.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (isVerified) "✓ Verified student"
                        else "⏳ Verification pending",
                        fontSize = 12.sp,
                        color = if (isVerified) Teal else Gold,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // Stats
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ProfileStatCard(
                modifier = Modifier.weight(1f),
                value = totalOrders.toString(),
                label = "Orders",
                icon = "🛍️",
                color = Gold
            )
            ProfileStatCard(
                modifier = Modifier.weight(1f),
                value = totalRides.toString(),
                label = "Rides",
                icon = "🚗",
                color = Crimson
            )
            ProfileStatCard(
                modifier = Modifier.weight(1f),
                value = "LKR ${String.format("%,.0f", totalEarnings)}",
                label = "Earned",
                icon = "💰",
                color = Teal
            )
        }

        // Student info
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Student information", fontSize = 15.sp,
                    fontWeight = FontWeight.Bold, color = TextPrimary)
                InfoRow(icon = Icons.Default.Email, label = "Email", value = email)
                InfoRow(icon = Icons.Default.Badge, label = "Student ID", value = studentId)
                InfoRow(icon = Icons.Default.School, label = "Faculty", value = faculty)
                InfoRow(icon = Icons.Default.DateRange, label = "Year", value = year)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Menu
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column {
                ProfileMenuItem(
                    icon = Icons.Default.ShoppingBag,
                    title = "My orders",
                    subtitle = "$totalOrders orders placed",
                    iconColor = Gold,
                    onClick = onViewOrders
                )
                HorizontalDivider(color = DividerColor)
                ProfileMenuItem(
                    icon = Icons.Default.DirectionsCar,
                    title = "Ride history",
                    subtitle = "$totalRides rides booked",
                    iconColor = Crimson,
                    onClick = onViewRideHistory
                )
                HorizontalDivider(color = DividerColor)
                ProfileMenuItem(
                    icon = Icons.Default.Store,
                    title = "My listings",
                    subtitle = "Manage your boarding & business listings",
                    iconColor = Teal,
                    onClick = onViewMyListings
                )
                HorizontalDivider(color = DividerColor)
                ProfileMenuItem(
                    icon = Icons.Default.Security,
                    title = "Account security",
                    subtitle = "Biometric & password settings",
                    iconColor = Purple,
                    onClick = { }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Logout button
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showLogoutDialog = true }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(
                            color = ErrorRed.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(10.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Logout, contentDescription = null,
                        tint = ErrorRed, modifier = Modifier.size(20.dp))
                }
                Text("Sign out", fontSize = 15.sp,
                    fontWeight = FontWeight.Medium, color = ErrorRed)
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun ProfileStatCard(
    modifier: Modifier = Modifier,
    value: String,
    label: String,
    icon: String,
    color: androidx.compose.ui.graphics.Color
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = icon, fontSize = 20.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = value, fontSize = 12.sp,
                fontWeight = FontWeight.Bold, color = color,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            Text(text = label, fontSize = 10.sp, color = TextSecondary)
        }
    }
}

@Composable
fun InfoRow(
    icon: ImageVector,
    label: String,
    value: String
) {
    if (value.isEmpty()) return
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(icon, contentDescription = null,
            tint = NavyDark.copy(alpha = 0.5f),
            modifier = Modifier.size(16.dp))
        Column {
            Text(label, fontSize = 11.sp, color = TextHint)
            Text(value, fontSize = 13.sp, color = TextPrimary,
                fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun ProfileMenuItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    iconColor: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(
                    color = iconColor.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(10.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null,
                tint = iconColor, modifier = Modifier.size(20.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 14.sp,
                fontWeight = FontWeight.Medium, color = TextPrimary)
            Text(subtitle, fontSize = 12.sp, color = TextSecondary)
        }
        Icon(Icons.Default.ChevronRight, contentDescription = null,
            tint = TextHint, modifier = Modifier.size(18.dp))
    }
}