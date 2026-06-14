package com.minidu03.unihub.ui.screens.uniride

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.minidu03.unihub.ui.theme.*
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostRideScreen(onBack: () -> Unit, onSuccess: () -> Unit) {
    val context = LocalContext.current
    var pickupName by remember { mutableStateOf("") }
    var dropoffName by remember { mutableStateOf("") }
    var vehicleType by remember { mutableStateOf("") }
    var vehicleNumber by remember { mutableStateOf("") }
    var seats by remember { mutableStateOf("1") }
    var pricePerSeat by remember { mutableStateOf("") }
    var departureDate by remember { mutableStateOf("") }
    var departureTime by remember { mutableStateOf("") }
    var vehicleExpanded by remember { mutableStateOf(false) }
    var pickupLat by remember { mutableDoubleStateOf(0.0) }
    var pickupLng by remember { mutableDoubleStateOf(0.0) }
    var gpsStatus by remember { mutableStateOf("📍 Tap to capture pickup location") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    val vehicleTypes = listOf("Car", "Van", "Motorbike", "Three-wheeler", "Bus")
    val fusedLocationClient = remember {
        LocationServices.getFusedLocationProviderClient(context)
    }

    val locationPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            try {
                fusedLocationClient.lastLocation.addOnSuccessListener { loc ->
                    if (loc != null) {
                        pickupLat = loc.latitude
                        pickupLng = loc.longitude
                        gpsStatus = "📍 ${String.format(Locale.US, "%.4f", loc.latitude)}, " +
                                String.format(Locale.US, "%.4f", loc.longitude) + " ✓"
                    }
                }
            } catch (e: SecurityException) {
                gpsStatus = "📍 Permission denied"
            }
        }
    }

    fun getPickupLocation() {
        if (ContextCompat.checkSelfPermission(context,
                Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED) {
            gpsStatus = "📍 Getting location..."
            try {
                fusedLocationClient.lastLocation.addOnSuccessListener { loc ->
                    if (loc != null) {
                        pickupLat = loc.latitude
                        pickupLng = loc.longitude
                        gpsStatus = "📍 ${String.format(Locale.US, "%.4f", loc.latitude)}, " +
                                String.format(Locale.US, "%.4f", loc.longitude) + " ✓"
                    } else {
                        gpsStatus = "📍 Could not get location"
                    }
                }
            } catch (e: SecurityException) {
                gpsStatus = "📍 Location error"
            }
        } else {
            locationPermLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(BackgroundWarm)) {
        Box(
            modifier = Modifier.fillMaxWidth().height(180.dp)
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
                Text("Post a ride", color = CardWhite, fontSize = 20.sp,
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
                    Text("Ride details", fontSize = 18.sp,
                        fontWeight = FontWeight.Bold, color = TextPrimary)

                    // Commission info box
                    Box(
                        modifier = Modifier.fillMaxWidth()
                            .background(Gold.copy(alpha = 0.1f), RoundedCornerShape(10.dp))
                            .padding(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("💰", fontSize = 20.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("Earn money from your rides",
                                    fontSize = 13.sp, fontWeight = FontWeight.Bold, color = NavyDark)
                                Text("UniHub takes 10% commission per booking",
                                    fontSize = 11.sp, color = TextSecondary)
                            }
                        }
                    }

                    // GPS pickup
                    Surface(
                        modifier = Modifier.fillMaxWidth().clickable { getPickupLocation() },
                        shape = RoundedCornerShape(12.dp),
                        color = if (pickupLat != 0.0) Teal.copy(alpha = 0.1f) else NavyDark.copy(alpha = 0.05f)
                    ) {
                        Text(gpsStatus, modifier = Modifier.padding(12.dp),
                            fontSize = 13.sp,
                            color = if (pickupLat != 0.0) Teal else TextSecondary)
                    }

                    OutlinedTextField(
                        value = pickupName, onValueChange = { pickupName = it },
                        label = { Text("Pickup location name") },
                        placeholder = { Text("e.g. University of Moratuwa gate") },
                        leadingIcon = {
                            Icon(Icons.Default.TripOrigin,
                                contentDescription = null, tint = Teal)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Crimson, focusedLabelColor = Crimson),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = dropoffName, onValueChange = { dropoffName = it },
                        label = { Text("Dropoff location name") },
                        placeholder = { Text("e.g. Colombo Fort") },
                        leadingIcon = {
                            Icon(Icons.Default.LocationOn,
                                contentDescription = null, tint = Crimson)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Crimson, focusedLabelColor = Crimson),
                        singleLine = true
                    )

                    // Vehicle type selection
                    ExposedDropdownMenuBox(
                        expanded = vehicleExpanded,
                        onExpandedChange = { vehicleExpanded = it },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = vehicleType, onValueChange = {},
                            readOnly = true, label = { Text("Vehicle type") },
                            leadingIcon = {
                                Icon(Icons.Default.DirectionsCar,
                                    contentDescription = null, tint = Crimson)
                            },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = vehicleExpanded)
                            },
                            modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable, true),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Crimson, focusedLabelColor = Crimson)
                        )
                        ExposedDropdownMenu(
                            expanded = vehicleExpanded,
                            onDismissRequest = { vehicleExpanded = false }
                        ) {
                            vehicleTypes.forEach { type ->
                                DropdownMenuItem(
                                    text = { Text(type) },
                                    onClick = {
                                        vehicleType = type
                                        vehicleExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = vehicleNumber, onValueChange = { vehicleNumber = it },
                        label = { Text("Vehicle number plate") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Crimson, focusedLabelColor = Crimson),
                        singleLine = true
                    )

                    // Seats + Price row
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = seats, onValueChange = { seats = it },
                            label = { Text("Seats") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Crimson, focusedLabelColor = Crimson),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = pricePerSeat, onValueChange = { pricePerSeat = it },
                            label = { Text("Price/seat (LKR)") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Crimson, focusedLabelColor = Crimson),
                            singleLine = true
                        )
                    }

                    // Date + Time row
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = departureDate, onValueChange = { departureDate = it },
                            label = { Text("Date") },
                            placeholder = { Text("2026-07-20") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Crimson, focusedLabelColor = Crimson),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = departureTime, onValueChange = { departureTime = it },
                            label = { Text("Time") },
                            placeholder = { Text("8:00 AM") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Crimson, focusedLabelColor = Crimson),
                            singleLine = true
                        )
                    }

                    // Fare preview
                    if (pricePerSeat.isNotEmpty()) {
                        val price = pricePerSeat.toDoubleOrNull() ?: 0.0
                        val commission = price * 0.10
                        val earnings = price - commission
                        Box(
                            modifier = Modifier.fillMaxWidth()
                                .background(Teal.copy(alpha = 0.08f), RoundedCornerShape(10.dp))
                                .padding(12.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("💰 Fare breakdown (per passenger)",
                                    fontSize = 13.sp, fontWeight = FontWeight.Bold, color = NavyDark)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Passenger pays:", fontSize = 12.sp, color = TextSecondary)
                                    Text("LKR ${String.format(Locale.US, "%.0f", price)}",
                                        fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("UniHub commission (10%):", fontSize = 12.sp, color = TextSecondary)
                                    Text("LKR ${String.format(Locale.US, "%.0f", commission)}",
                                        fontSize = 12.sp, color = Crimson)
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Your earnings:", fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold, color = Teal)
                                    Text("LKR ${String.format(Locale.US, "%.0f", earnings)}",
                                        fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Teal)
                                }
                            }
                        }
                    }

                    if (errorMessage.isNotEmpty()) {
                        Text(text = errorMessage, color = ErrorRed, fontSize = 13.sp)
                    }

                    Button(
                        onClick = {
                            if (pickupName.isEmpty() || dropoffName.isEmpty() ||
                                vehicleType.isEmpty() || pricePerSeat.isEmpty() ||
                                departureDate.isEmpty() || departureTime.isEmpty()) {
                                errorMessage = "Please fill in all required fields"
                                return@Button
                            }
                            isLoading = true
                            val uid = FirebaseAuth.getInstance().currentUser?.uid ?: ""
                            FirebaseFirestore.getInstance()
                                .collection("students").document(uid).get()
                                .addOnSuccessListener { doc ->
                                    val driverName = doc.getString("fullName") ?: ""
                                    val driverUniversity = doc.getString("university") ?: ""
                                    val price = pricePerSeat.toDoubleOrNull() ?: 0.0

                                    val data = hashMapOf(
                                        "driverId" to uid,
                                        "driverName" to driverName,
                                        "driverUniversity" to driverUniversity,
                                        "driverRating" to 0.0,
                                        "pickupName" to pickupName,
                                        "dropoffName" to dropoffName,
                                        "pickupLat" to pickupLat,
                                        "pickupLng" to pickupLng,
                                        "dropoffLat" to 0.0,
                                        "dropoffLng" to 0.0,
                                        "vehicleType" to vehicleType,
                                        "vehicleNumber" to vehicleNumber,
                                        "availableSeats" to (seats.toIntOrNull() ?: 1),
                                        "pricePerSeat" to price,
                                        "departureDate" to departureDate,
                                        "departureTime" to departureTime,
                                        "status" to "active",
                                        "totalDistance" to 0.0,
                                        "commissionRate" to 0.10,
                                        "createdAt" to System.currentTimeMillis()
                                    )
                                    FirebaseFirestore.getInstance()
                                        .collection("rides")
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
                            containerColor = Crimson, contentColor = CardWhite),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(color = CardWhite,
                                modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Default.DirectionsCar, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Post ride", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}