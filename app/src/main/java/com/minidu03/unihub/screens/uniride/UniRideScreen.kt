package com.minidu03.unihub.ui.screens.uniride

import android.location.Location
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.firestore.FirebaseFirestore
import com.minidu03.unihub.data.model.Ride
import com.minidu03.unihub.ui.theme.*
import kotlin.math.*
import androidx.compose.ui.graphics.Color

@Composable
fun UniRideScreen(
    onPostRide: () -> Unit,
    onViewRide: (Ride) -> Unit,
    onViewMyRides: () -> Unit
) {
    var rides by remember { mutableStateOf<List<Ride>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var selectedTab by remember { mutableIntStateOf(0) }
    var searchFrom by remember { mutableStateOf("") }
    var searchTo by remember { mutableStateOf("") }

    val tabs = listOf("🚗 Available rides", "📋 My rides")

    LaunchedEffect(Unit) {
        FirebaseFirestore.getInstance()
            .collection("rides")
            .whereEqualTo("status", "active")
            .get()
            .addOnSuccessListener { docs ->
                rides = docs.map { doc ->
                    Ride(
                        id = doc.id,
                        driverId = doc.getString("driverId") ?: "",
                        driverName = doc.getString("driverName") ?: "",
                        driverUniversity = doc.getString("driverUniversity") ?: "",
                        driverRating = doc.getDouble("driverRating") ?: 0.0,
                        pickupName = doc.getString("pickupName") ?: "",
                        dropoffName = doc.getString("dropoffName") ?: "",
                        pickupLat = doc.getDouble("pickupLat") ?: 0.0,
                        pickupLng = doc.getDouble("pickupLng") ?: 0.0,
                        dropoffLat = doc.getDouble("dropoffLat") ?: 0.0,
                        dropoffLng = doc.getDouble("dropoffLng") ?: 0.0,
                        vehicleType = doc.getString("vehicleType") ?: "",
                        vehicleNumber = doc.getString("vehicleNumber") ?: "",
                        availableSeats = (doc.getLong("availableSeats") ?: 1L).toInt(),
                        pricePerSeat = doc.getDouble("pricePerSeat") ?: 0.0,
                        departureTime = doc.getString("departureTime") ?: "",
                        departureDate = doc.getString("departureDate") ?: "",
                        totalDistance = doc.getDouble("totalDistance") ?: 0.0
                    )
                }
                isLoading = false
            }
            .addOnFailureListener { isLoading = false }
    }

    // Smart matching — filter by route
    val filteredRides = rides.filter { ride ->
        val matchFrom = searchFrom.isEmpty() ||
                ride.pickupName.contains(searchFrom, ignoreCase = true)
        val matchTo = searchTo.isEmpty() ||
                ride.dropoffName.contains(searchTo, ignoreCase = true)
        matchFrom && matchTo
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundWarm)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {

            // Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(Crimson, Color(0xFF7A1520))
                        )
                    )
                    .padding(16.dp)
                    .padding(top = 32.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "UniRide",
                                color = CardWhite,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Student ride-sharing · Sri Lanka",
                                color = CardWhite.copy(alpha = 0.8f),
                                fontSize = 12.sp
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IconButton(
                                onClick = onViewMyRides,
                                modifier = Modifier.background(
                                    color = CardWhite.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(10.dp)
                                )
                            ) {
                                Icon(Icons.Default.History,
                                    contentDescription = "My rides",
                                    tint = CardWhite)
                            }
                            IconButton(
                                onClick = onPostRide,
                                modifier = Modifier.background(
                                    color = Gold,
                                    shape = RoundedCornerShape(10.dp)
                                )
                            ) {
                                Icon(Icons.Default.Add,
                                    contentDescription = "Post ride",
                                    tint = NavyDark)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Route search
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = CardWhite.copy(alpha = 0.15f)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.TripOrigin,
                                    contentDescription = null,
                                    tint = Gold,
                                    modifier = Modifier.size(18.dp))
                                OutlinedTextField(
                                    value = searchFrom,
                                    onValueChange = { searchFrom = it },
                                    placeholder = {
                                        Text("From where?", fontSize = 13.sp,
                                            color = CardWhite.copy(alpha = 0.6f))
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(8.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Gold,
                                        unfocusedBorderColor = CardWhite.copy(alpha = 0.3f),
                                        focusedTextColor = CardWhite,
                                        unfocusedTextColor = CardWhite,
                                        cursorColor = Gold
                                    ),
                                    singleLine = true
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.LocationOn,
                                    contentDescription = null,
                                    tint = Crimson,
                                    modifier = Modifier.size(18.dp))
                                OutlinedTextField(
                                    value = searchTo,
                                    onValueChange = { searchTo = it },
                                    placeholder = {
                                        Text("To where?", fontSize = 13.sp,
                                            color = CardWhite.copy(alpha = 0.6f))
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(8.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Gold,
                                        unfocusedBorderColor = CardWhite.copy(alpha = 0.3f),
                                        focusedTextColor = CardWhite,
                                        unfocusedTextColor = CardWhite,
                                        cursorColor = Gold
                                    ),
                                    singleLine = true
                                )
                            }
                        }
                    }
                }
            }

            // Stats row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Crimson.copy(alpha = 0.08f))
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${filteredRides.size} rides available",
                    fontSize = 13.sp,
                    color = Crimson,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "💰 Earn by driving",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }

            // Content
            if (isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Crimson)
                }
            } else if (filteredRides.isEmpty()) {
                EmptyRideState(onPost = onPostRide)
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredRides) { ride ->
                        RideCard(
                            ride = ride,
                            onClick = { onViewRide(ride) }
                        )
                    }
                }
            }
        }
    }
}

fun calculateMatchScore(
    ride: Ride,
    userFromQuery: String,
    userToQuery: String
): Int {
    var score = 0
    if (ride.pickupName.contains(userFromQuery, ignoreCase = true)) score += 50
    if (ride.dropoffName.contains(userToQuery, ignoreCase = true)) score += 50
    if (ride.availableSeats > 0) score += 20
    if (ride.driverRating >= 4.0) score += 10
    return score
}

fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val R = 6371.0
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val a = sin(dLat / 2).pow(2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2).pow(2)
    return R * 2 * atan2(sqrt(a), sqrt(1 - a))
}

fun calculateFare(distanceKm: Double, baseFare: Double = 80.0, perKm: Double = 45.0): Double {
    return baseFare + (distanceKm * perKm)
}

@Composable
fun RideCard(ride: Ride, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Route
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.TripOrigin, contentDescription = null,
                            tint = Teal, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(ride.pickupName, fontSize = 14.sp,
                            fontWeight = FontWeight.Bold, color = TextPrimary,
                            maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Box(modifier = Modifier
                        .padding(start = 6.dp)
                        .width(2.dp)
                        .height(14.dp)
                        .background(DividerColor))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocationOn, contentDescription = null,
                            tint = Crimson, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(ride.dropoffName, fontSize = 14.sp,
                            fontWeight = FontWeight.Bold, color = TextPrimary,
                            maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "LKR ${String.format("%,.0f", ride.pricePerSeat)}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Gold
                    )
                    Text("per seat", fontSize = 10.sp, color = TextHint)
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp),
                color = DividerColor)

            // Driver info + details
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier.size(36.dp)
                            .background(Crimson.copy(alpha = 0.1f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(ride.driverName.take(2).uppercase(),
                            fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Crimson)
                    }
                    Column {
                        Text(ride.driverName, fontSize = 13.sp,
                            fontWeight = FontWeight.Medium, color = TextPrimary)
                        if (ride.driverRating > 0) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("⭐", fontSize = 11.sp)
                                Text(String.format("%.1f", ride.driverRating),
                                    fontSize = 11.sp, color = TextSecondary)
                            }
                        }
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.EventSeat, contentDescription = null,
                            tint = Teal, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("${ride.availableSeats} seats",
                            fontSize = 12.sp, color = Teal, fontWeight = FontWeight.Medium)
                    }
                    if (ride.departureTime.isNotEmpty()) {
                        Text("🕐 ${ride.departureTime}", fontSize = 11.sp, color = TextSecondary)
                    }
                }
            }

            if (ride.vehicleType.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .background(NavyDark.copy(alpha = 0.07f),
                                RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text("🚗 ${ride.vehicleType}",
                            fontSize = 11.sp, color = TextSecondary)
                    }
                    if (ride.departureDate.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .background(Gold.copy(alpha = 0.1f),
                                    RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text("📅 ${ride.departureDate}",
                                fontSize = 11.sp, color = Gold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = onClick,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Crimson,
                    contentColor = CardWhite
                ),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.DirectionsCar, contentDescription = null,
                    modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Book this ride", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun EmptyRideState(onPost: () -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(text = "🚗", fontSize = 56.sp)
            Text("No rides available", fontSize = 20.sp,
                fontWeight = FontWeight.Bold, color = TextPrimary)
            Text("Post a ride and earn money\nor wait for others to post",
                fontSize = 14.sp, color = TextSecondary,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            Button(
                onClick = onPost,
                colors = ButtonDefaults.buttonColors(containerColor = Crimson),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, tint = CardWhite)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Post a ride", color = CardWhite, fontWeight = FontWeight.Bold)
            }
        }
    }
}

private val Color = androidx.compose.ui.graphics.Color