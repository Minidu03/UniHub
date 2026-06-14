package com.minidu03.unihub.ui.screens.boarding

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddBoardingScreen(onBack: () -> Unit, onSuccess: () -> Unit) {
    val context = LocalContext.current
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var contact by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf("rent") }
    var gpsStatus by remember { mutableStateOf("📍 Tap to capture GPS location") }
    var currentLat by remember { mutableDoubleStateOf(0.0) }
    var currentLng by remember { mutableDoubleStateOf(0.0) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var photoUri by remember { mutableStateOf<Uri?>(null) }

    val fusedLocationClient = remember {
        LocationServices.getFusedLocationProviderClient(context)
    }

    val locationPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            gpsStatus = "📍 Getting location..."
            fusedLocationClient.lastLocation.addOnSuccessListener { loc ->
                if (loc != null) {
                    currentLat = loc.latitude
                    currentLng = loc.longitude
                    gpsStatus = "📍 Location: ${String.format("%.4f", loc.latitude)}, ${String.format("%.4f", loc.longitude)}"
                } else {
                    gpsStatus = "📍 Location unavailable — try again"
                }
            }
        } else {
            gpsStatus = "📍 Location permission denied"
        }
    }

    val imagePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri -> photoUri = uri }

    fun getLocation() {
        if (ContextCompat.checkSelfPermission(context,
                Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED) {
            gpsStatus = "📍 Getting location..."
            fusedLocationClient.lastLocation.addOnSuccessListener { loc ->
                if (loc != null) {
                    currentLat = loc.latitude
                    currentLng = loc.longitude
                    gpsStatus = "📍 ${String.format("%.4f", loc.latitude)}, ${String.format("%.4f", loc.longitude)} ✓"
                } else {
                    gpsStatus = "📍 Could not get location"
                }
            }
        } else {
            locationPermLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundWarm)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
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
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .padding(top = 36.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back",
                        tint = CardWhite)
                }
                Text(
                    text = "Post a listing",
                    color = CardWhite,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Listing details",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )

                    // Photo picker
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .background(
                                color = NavyDark.copy(alpha = 0.05f),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .border(
                                1.dp,
                                NavyDark.copy(alpha = 0.2f),
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { imagePicker.launch("image/*") },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.CameraAlt,
                                contentDescription = null,
                                tint = NavyDark.copy(alpha = 0.5f),
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (photoUri != null) "Photo selected ✓"
                                else "Tap to add photo",
                                fontSize = 13.sp,
                                color = if (photoUri != null) Teal else TextSecondary
                            )
                        }
                    }

                    // GPS status
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                color = if (currentLat != 0.0) Teal.copy(alpha = 0.1f)
                                else NavyDark.copy(alpha = 0.05f),
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable { getLocation() }
                            .padding(12.dp)
                    ) {
                        Text(
                            text = gpsStatus,
                            fontSize = 13.sp,
                            color = if (currentLat != 0.0) Teal else TextSecondary
                        )
                    }

                    // Title
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Listing title") },
                        placeholder = { Text("e.g. Cozy room near UoM") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NavyDark,
                            focusedLabelColor = NavyDark
                        ),
                        singleLine = true
                    )

                    // Address
                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it },
                        label = { Text("Address") },
                        leadingIcon = {
                            Icon(Icons.Default.LocationOn,
                                contentDescription = null, tint = NavyDark)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NavyDark,
                            focusedLabelColor = NavyDark
                        ),
                        singleLine = true
                    )

                    // Price
                    OutlinedTextField(
                        value = price,
                        onValueChange = { price = it },
                        label = { Text("Monthly price (LKR)") },
                        leadingIcon = {
                            Icon(Icons.Default.AttachMoney,
                                contentDescription = null, tint = NavyDark)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NavyDark,
                            focusedLabelColor = NavyDark
                        ),
                        singleLine = true
                    )

                    // Contact
                    OutlinedTextField(
                        value = contact,
                        onValueChange = { contact = it },
                        label = { Text("Contact number") },
                        leadingIcon = {
                            Icon(Icons.Default.Phone,
                                contentDescription = null, tint = NavyDark)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NavyDark,
                            focusedLabelColor = NavyDark
                        ),
                        singleLine = true
                    )

                    // Description
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Description") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NavyDark,
                            focusedLabelColor = NavyDark
                        ),
                        maxLines = 4
                    )

                    // Type selector
                    Text(
                        text = "Listing type",
                        fontSize = 14.sp,
                        color = TextSecondary
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        listOf("rent", "buy").forEach { type ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.clickable { selectedType = type }
                            ) {
                                RadioButton(
                                    selected = selectedType == type,
                                    onClick = { selectedType = type },
                                    colors = RadioButtonDefaults.colors(
                                        selectedColor = NavyDark
                                    )
                                )
                                Text(
                                    text = type.replaceFirstChar { it.uppercase() },
                                    color = TextPrimary,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }

                    if (errorMessage.isNotEmpty()) {
                        Text(text = errorMessage, color = ErrorRed, fontSize = 13.sp)
                    }

                    // Submit button
                    Button(
                        onClick = {
                            if (title.isEmpty() || address.isEmpty() ||
                                price.isEmpty() || contact.isEmpty()) {
                                errorMessage = "Please fill in all required fields"
                                return@Button
                            }
                            isLoading = true
                            val uid = FirebaseAuth.getInstance().currentUser?.uid ?: ""

                            FirebaseFirestore.getInstance()
                                .collection("students").document(uid).get()
                                .addOnSuccessListener { doc ->
                                    val ownerName = doc.getString("fullName") ?: "Unknown"
                                    val university = doc.getString("university") ?: ""

                                    val data = hashMapOf(
                                        "ownerId" to uid,
                                        "ownerName" to ownerName,
                                        "title" to title,
                                        "description" to description,
                                        "type" to selectedType,
                                        "price" to (price.toDoubleOrNull() ?: 0.0),
                                        "address" to address,
                                        "latitude" to currentLat,
                                        "longitude" to currentLng,
                                        "contactNumber" to contact,
                                        "university" to university,
                                        "isAvailable" to true,
                                        "amenities" to emptyList<String>(),
                                        "createdAt" to System.currentTimeMillis()
                                    )

                                    FirebaseFirestore.getInstance()
                                        .collection("boardingPlaces")
                                        .add(data)
                                        .addOnSuccessListener { docRef ->
                                            // Cache the new listing locally for offline access
                                            kotlinx.coroutines.MainScope().launch {
                                                val entity = com.minidu03.unihub.data.local.BoardingPlaceEntity(
                                                    id = docRef.id,
                                                    ownerId = uid,
                                                    ownerName = ownerName,
                                                    title = title,
                                                    description = description,
                                                    type = selectedType,
                                                    price = price.toDoubleOrNull() ?: 0.0,
                                                    address = address,
                                                    latitude = currentLat,
                                                    longitude = currentLng,
                                                    contactNumber = contact,
                                                    isAvailable = true,
                                                    university = university,
                                                    createdAt = System.currentTimeMillis(),
                                                    lastSynced = System.currentTimeMillis()
                                                )
                                                com.minidu03.unihub.data.local.AppDatabase
                                                    .getDatabase(context)
                                                    .boardingPlaceDao()
                                                    .insert(entity)
                                            }
                                            isLoading = false
                                            onSuccess()
                                        }
                                        .addOnFailureListener { e ->
                                            isLoading = false
                                            errorMessage = e.message ?: "Failed to post"
                                        }
                                }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        enabled = !isLoading,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NavyDark,
                            contentColor = Gold
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                color = Gold,
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(Icons.Default.Upload, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Post listing",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}