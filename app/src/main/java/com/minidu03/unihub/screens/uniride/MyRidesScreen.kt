package com.minidu03.unihub.ui.screens.uniride

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.minidu03.unihub.data.model.RideBooking
import com.minidu03.unihub.ui.theme.*

@Composable
fun MyRidesScreen(onBack: () -> Unit) {
    var bookings by remember { mutableStateOf<List<RideBooking>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var totalEarnings by remember { mutableDoubleStateOf(0.0) }
    var selectedTab by remember { mutableIntStateOf(0) }

    val uid = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    LaunchedEffect(Unit) {
        // Get passenger bookings
        FirebaseFirestore.getInstance()
            .collection("rideBookings")
            .whereEqualTo("passengerId", uid)
            .get()
            .addOnSuccessListener { docs ->
                bookings = docs.map { doc ->
                    RideBooking(
                        id = doc.id,
                        rideId = doc.getString("rideId") ?: "",
                        driverName = doc.getString("driverName") ?: "",
                        passengerId = doc.getString("passengerId") ?: "",
                        passengerName = doc.getString("passengerName") ?: "",
                        seats = (doc.getLong("seats") ?: 1L).toInt(),
                        totalFare = doc.getDouble("totalFare") ?: 0.0,
                        appCommission = doc.getDouble("appCommission") ?: 0.0,
                        driverEarnings = doc.getDouble("driverEarnings") ?: 0.0,
                        status = doc.getString("status") ?: "pending",
                        pickupName = doc.getString("pickupName") ?: "",
                        dropoffName = doc.getString("dropoffName") ?: ""
                    )
                }
                isLoading = false
            }
            .addOnFailureListener { isLoading = false }

        // Get driver earnings
        FirebaseFirestore.getInstance()
            .collection("rideBookings")
            .whereEqualTo("driverId", uid)
            .get()
            .addOnSuccessListener { docs ->
                totalEarnings = docs.sumOf { doc ->
                    doc.getDouble("driverEarnings") ?: 0.0
                }
            }
    }

    Box(modifier = Modifier.fillMaxSize().background(BackgroundWarm)) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier.fillMaxWidth()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(Crimson,
                                androidx.compose.ui.graphics.Color(0xFF7A1520))
                        )
                    )
                    .padding(16.dp).padding(top = 36.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back",
                                tint = CardWhite)
                        }
                        Text("My rides", color = CardWhite, fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(start = 8.dp))
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Earnings card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = CardWhite.copy(alpha = 0.15f))
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Total earnings as driver",
                                    fontSize = 12.sp, color = CardWhite.copy(alpha = 0.8f))
                                Text("LKR ${String.format("%,.0f", totalEarnings)}",
                                    fontSize = 22.sp, fontWeight = FontWeight.Bold,
                                    color = Gold)
                            }
                            Text("💰", fontSize = 32.sp)
                        }
                    }
                }
            }

            if (isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Crimson)
                }
            } else if (bookings.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("🚗", fontSize = 48.sp)
                        Text("No ride bookings yet",
                            fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                        Text("Book a ride to get started",
                            fontSize = 13.sp, color = TextSecondary)
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(bookings) { booking ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = CardWhite),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${booking.pickupName} → ${booking.dropoffName}",
                                            fontSize = 14.sp, fontWeight = FontWeight.Bold,
                                            color = TextPrimary)
                                        Text("Driver: ${booking.driverName}",
                                            fontSize = 12.sp, color = TextSecondary)
                                        Text("${booking.seats} seat(s)",
                                            fontSize = 12.sp, color = TextHint)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("LKR ${String.format("%,.0f", booking.totalFare)}",
                                            fontSize = 15.sp, fontWeight = FontWeight.Bold,
                                            color = Gold)
                                        Box(
                                            modifier = Modifier
                                                .background(
                                                    color = when (booking.status) {
                                                        "confirmed" -> Teal.copy(alpha = 0.1f)
                                                        "pending" -> Gold.copy(alpha = 0.1f)
                                                        else -> TextHint.copy(alpha = 0.1f)
                                                    },
                                                    shape = RoundedCornerShape(6.dp)
                                                )
                                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = booking.status.replaceFirstChar {
                                                    it.uppercase()
                                                },
                                                fontSize = 11.sp,
                                                color = when (booking.status) {
                                                    "confirmed" -> Teal
                                                    "pending" -> Gold
                                                    else -> TextHint
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}