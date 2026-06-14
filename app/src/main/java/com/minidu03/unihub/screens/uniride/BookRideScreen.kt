package com.minidu03.unihub.ui.screens.uniride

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
import com.minidu03.unihub.data.model.Ride
import com.minidu03.unihub.ui.theme.*

@Composable
fun BookRideScreen(
    ride: Ride,
    onBack: () -> Unit,
    onSuccess: () -> Unit
) {
    var seatsToBook by remember { mutableIntStateOf(1) }
    var isLoading by remember { mutableStateOf(false) }
    var bookingSuccess by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    val totalFare = ride.pricePerSeat * seatsToBook
    val commission = totalFare * 0.10
    val driverEarnings = totalFare - commission

    Box(modifier = Modifier.fillMaxSize().background(BackgroundWarm)) {
        Box(
            modifier = Modifier.fillMaxWidth().height(200.dp)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(Crimson, androidx.compose.ui.graphics.Color(0xFF7A1520))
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
                Text("Book ride", color = CardWhite, fontSize = 20.sp,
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
                    if (bookingSuccess) {
                        Box(
                            modifier = Modifier.fillMaxWidth()
                                .background(Teal.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                                .padding(20.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("🎉", fontSize = 40.sp)
                                Text("Ride booked!", color = Teal,
                                    fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                Text("${ride.driverName} will pick you up at\n${ride.pickupName}",
                                    color = TextSecondary, fontSize = 13.sp,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                                Text("Total paid: LKR ${String.format("%,.0f", totalFare)}",
                                    color = NavyDark, fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        // Route summary
                        Box(
                            modifier = Modifier.fillMaxWidth()
                                .background(Crimson.copy(alpha = 0.06f), RoundedCornerShape(12.dp))
                                .padding(14.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.TripOrigin, contentDescription = null,
                                        tint = Teal, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(ride.pickupName, fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold, color = TextPrimary)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.LocationOn, contentDescription = null,
                                        tint = Crimson, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(ride.dropoffName, fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold, color = TextPrimary)
                                }
                            }
                        }

                        // Driver info
                        Row(verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Box(
                                modifier = Modifier.size(48.dp)
                                    .background(Crimson.copy(alpha = 0.1f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(ride.driverName.take(2).uppercase(),
                                    fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Crimson)
                            }
                            Column {
                                Text(ride.driverName, fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold, color = TextPrimary)
                                Text("${ride.vehicleType} · ${ride.departureDate} ${ride.departureTime}",
                                    fontSize = 12.sp, color = TextSecondary)
                            }
                        }

                        HorizontalDivider(color = DividerColor)

                        // Seats selector
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Number of seats", fontSize = 14.sp, color = TextPrimary)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                IconButton(
                                    onClick = { if (seatsToBook > 1) seatsToBook-- },
                                    modifier = Modifier.size(36.dp)
                                        .background(NavyDark.copy(alpha = 0.1f), CircleShape)
                                ) {
                                    Icon(Icons.Default.Remove, contentDescription = null,
                                        tint = NavyDark, modifier = Modifier.size(18.dp))
                                }
                                Text("$seatsToBook", fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold, color = NavyDark)
                                IconButton(
                                    onClick = {
                                        if (seatsToBook < ride.availableSeats) seatsToBook++
                                    },
                                    modifier = Modifier.size(36.dp)
                                        .background(NavyDark, CircleShape)
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null,
                                        tint = Gold, modifier = Modifier.size(18.dp))
                                }
                            }
                        }

                        Text("${ride.availableSeats} seats available",
                            fontSize = 12.sp, color = TextHint)

                        // Fare breakdown
                        Box(
                            modifier = Modifier.fillMaxWidth()
                                .background(Gold.copy(alpha = 0.08f), RoundedCornerShape(10.dp))
                                .padding(14.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Fare breakdown",
                                    fontSize = 13.sp, fontWeight = FontWeight.Bold, color = NavyDark)
                                Row(Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${seatsToBook} seat(s) × LKR ${String.format("%.0f", ride.pricePerSeat)}",
                                        fontSize = 13.sp, color = TextSecondary)
                                    Text("LKR ${String.format("%,.0f", totalFare)}",
                                        fontSize = 13.sp, color = TextPrimary)
                                }
                                HorizontalDivider(color = DividerColor)
                                Row(Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Total", fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold, color = NavyDark)
                                    Text("LKR ${String.format("%,.0f", totalFare)}",
                                        fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Gold)
                                }
                            }
                        }

                        if (errorMessage.isNotEmpty()) {
                            Text(text = errorMessage, color = ErrorRed, fontSize = 13.sp)
                        }

                        Button(
                            onClick = {
                                isLoading = true
                                val uid = FirebaseAuth.getInstance().currentUser?.uid ?: ""
                                FirebaseFirestore.getInstance()
                                    .collection("students").document(uid).get()
                                    .addOnSuccessListener { doc ->
                                        val passengerName = doc.getString("fullName") ?: ""
                                        val booking = hashMapOf(
                                            "rideId" to ride.id,
                                            "driverName" to ride.driverName,
                                            "driverId" to ride.driverId,
                                            "passengerId" to uid,
                                            "passengerName" to passengerName,
                                            "seats" to seatsToBook,
                                            "totalFare" to totalFare,
                                            "appCommission" to commission,
                                            "driverEarnings" to driverEarnings,
                                            "status" to "confirmed",
                                            "pickupName" to ride.pickupName,
                                            "dropoffName" to ride.dropoffName,
                                            "createdAt" to System.currentTimeMillis()
                                        )
                                        FirebaseFirestore.getInstance()
                                            .collection("rideBookings")
                                            .add(booking)
                                            .addOnSuccessListener {
                                                // Update available seats
                                                FirebaseFirestore.getInstance()
                                                    .collection("rides")
                                                    .document(ride.id)
                                                    .update("availableSeats",
                                                        ride.availableSeats - seatsToBook)
                                                    .addOnSuccessListener {
                                                        isLoading = false
                                                        bookingSuccess = true
                                                    }
                                            }
                                            .addOnFailureListener { e ->
                                                isLoading = false
                                                errorMessage = e.message ?: "Booking failed"
                                            }
                                    }
                            },
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                            enabled = !isLoading,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Crimson, contentColor = CardWhite),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(color = CardWhite,
                                    modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Default.DirectionsCar, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Confirm booking · LKR ${String.format("%,.0f", totalFare)}",
                                    fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}