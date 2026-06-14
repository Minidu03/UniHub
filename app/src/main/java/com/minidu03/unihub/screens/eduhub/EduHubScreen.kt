package com.minidu03.unihub.ui.screens.eduhub

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import com.minidu03.unihub.data.model.EduMaterial
import com.minidu03.unihub.data.model.TutorListing
import com.minidu03.unihub.ui.theme.*

@Composable
fun EduHubScreen(
    onAddMaterial: () -> Unit,
    onBecomeTutor: () -> Unit,
    onViewMaterial: (EduMaterial) -> Unit,
    onViewTutor: (TutorListing) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("📚 Materials", "👨‍🏫 Tutoring")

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
                            colors = listOf(NavyDark, NavyMedium)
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
                                text = "EduHub",
                                color = CardWhite,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Learn, share and grow together",
                                color = Gold.copy(alpha = 0.8f),
                                fontSize = 12.sp
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IconButton(
                                onClick = onAddMaterial,
                                modifier = Modifier.background(
                                    color = Gold.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(10.dp)
                                )
                            ) {
                                Icon(Icons.Default.Upload,
                                    contentDescription = "Add material",
                                    tint = Gold)
                            }
                            IconButton(
                                onClick = onBecomeTutor,
                                modifier = Modifier.background(
                                    color = Gold,
                                    shape = RoundedCornerShape(10.dp)
                                )
                            ) {
                                Icon(Icons.Default.School,
                                    contentDescription = "Become tutor",
                                    tint = NavyDark)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Tab row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        tabs.forEachIndexed { index, tab ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(
                                        color = if (selectedTab == index)
                                            Gold else CardWhite.copy(alpha = 0.15f),
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .clickable { selectedTab = index }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = tab,
                                    color = if (selectedTab == index) NavyDark else CardWhite,
                                    fontSize = 13.sp,
                                    fontWeight = if (selectedTab == index)
                                        FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }
            }

            // Tab content
            when (selectedTab) {
                0 -> MaterialsTab(
                    onAddMaterial = onAddMaterial,
                    onViewMaterial = onViewMaterial
                )
                1 -> TutoringTab(
                    onBecomeTutor = onBecomeTutor,
                    onViewTutor = onViewTutor
                )
            }
        }
    }
}

@Composable
fun MaterialsTab(
    onAddMaterial: () -> Unit,
    onViewMaterial: (EduMaterial) -> Unit
) {
    var materials by remember { mutableStateOf<List<EduMaterial>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var selectedCategory by remember { mutableStateOf("All") }

    val categories = listOf("All", "Books", "Electronics", "Notes", "Equipment", "Other")
    val categoryEmojis = mapOf(
        "All" to "📦",
        "Books" to "📖",
        "Electronics" to "🔌",
        "Notes" to "📝",
        "Equipment" to "🔧",
        "Other" to "📦"
    )

    LaunchedEffect(Unit) {
        FirebaseFirestore.getInstance()
            .collection("educationalMaterials")
            .whereEqualTo("isAvailable", true)
            .get()
            .addOnSuccessListener { docs ->
                materials = docs.map { doc ->
                    EduMaterial(
                        id = doc.id,
                        sellerId = doc.getString("sellerId") ?: "",
                        sellerName = doc.getString("sellerName") ?: "",
                        title = doc.getString("title") ?: "",
                        description = doc.getString("description") ?: "",
                        category = doc.getString("category") ?: "",
                        price = doc.getDouble("price") ?: 0.0,
                        condition = doc.getString("condition") ?: "new",
                        university = doc.getString("university") ?: "",
                        isAvailable = doc.getBoolean("isAvailable") ?: true
                    )
                }
                isLoading = false
            }
            .addOnFailureListener { isLoading = false }
    }

    val filtered = if (selectedCategory == "All") materials
    else materials.filter { it.category == selectedCategory }

    Column(modifier = Modifier.fillMaxSize()) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categories) { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    label = {
                        Text(
                            "${categoryEmojis[cat]} $cat",
                            fontSize = 12.sp
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NavyDark,
                        selectedLabelColor = Gold,
                        containerColor = CardWhite,
                        labelColor = TextSecondary
                    )
                )
            }
        }

        if (isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = NavyDark)
            }
        } else if (filtered.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(text = "📚", fontSize = 48.sp)
                    Text("No materials yet", fontSize = 18.sp,
                        fontWeight = FontWeight.Bold, color = TextPrimary)
                    Text("Share your study materials\nwith fellow students",
                        fontSize = 13.sp, color = TextSecondary,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    Button(
                        onClick = onAddMaterial,
                        colors = ButtonDefaults.buttonColors(containerColor = NavyDark),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Share material", color = Gold)
                    }
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered) { material ->
                    MaterialCard(
                        material = material,
                        onClick = { onViewMaterial(material) }
                    )
                }
            }
        }
    }
}

@Composable
fun MaterialCard(material: EduMaterial, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Icon
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(
                        color = Purple.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = when (material.category) {
                        "Books" -> "📖"
                        "Electronics" -> "🔌"
                        "Notes" -> "📝"
                        "Equipment" -> "🔧"
                        else -> "📦"
                    },
                    fontSize = 24.sp
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = material.title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (material.price == 0.0) "Free"
                        else "LKR ${String.format("%,.0f", material.price)}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (material.price == 0.0) Teal else Gold
                    )
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = material.description,
                    fontSize = 12.sp,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .background(
                                color = if (material.condition == "new")
                                    Teal.copy(alpha = 0.1f)
                                else Gold.copy(alpha = 0.1f),
                                shape = RoundedCornerShape(6.dp)
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = material.condition.replaceFirstChar { it.uppercase() },
                            fontSize = 10.sp,
                            color = if (material.condition == "new") Teal else Gold
                        )
                    }
                    Text(
                        text = "by ${material.sellerName}",
                        fontSize = 10.sp,
                        color = TextHint
                    )
                }
            }
        }
    }
}

@Composable
fun TutoringTab(
    onBecomeTutor: () -> Unit,
    onViewTutor: (TutorListing) -> Unit
) {
    var tutors by remember { mutableStateOf<List<TutorListing>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        FirebaseFirestore.getInstance()
            .collection("tutorListings")
            .whereEqualTo("isActive", true)
            .get()
            .addOnSuccessListener { docs ->
                tutors = docs.map { doc ->
                    TutorListing(
                        id = doc.id,
                        tutorId = doc.getString("tutorId") ?: "",
                        tutorName = doc.getString("tutorName") ?: "",
                        university = doc.getString("university") ?: "",
                        subjects = doc.get("subjects") as? List<String> ?: emptyList(),
                        hourlyRate = doc.getDouble("hourlyRate") ?: 0.0,
                        description = doc.getString("description") ?: "",
                        availability = doc.getString("availability") ?: "",
                        rating = doc.getDouble("rating") ?: 0.0,
                        totalSessions = (doc.getLong("totalSessions") ?: 0L).toInt()
                    )
                }
                isLoading = false
            }
            .addOnFailureListener { isLoading = false }
    }

    if (isLoading) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = NavyDark)
        }
    } else if (tutors.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(text = "👨‍🏫", fontSize = 48.sp)
                Text("No tutors yet", fontSize = 18.sp,
                    fontWeight = FontWeight.Bold, color = TextPrimary)
                Text("Senior students — share your\nknowledge and earn money!",
                    fontSize = 13.sp, color = TextSecondary,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                Button(
                    onClick = onBecomeTutor,
                    colors = ButtonDefaults.buttonColors(containerColor = NavyDark),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Become a tutor", color = Gold)
                }
            }
        }
    } else {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(tutors) { tutor ->
                TutorCard(tutor = tutor, onClick = { onViewTutor(tutor) })
            }
        }
    }
}

@Composable
fun TutorCard(tutor: TutorListing, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Avatar
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .background(
                            color = Purple.copy(alpha = 0.15f),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tutor.tutorName.take(2).uppercase(),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Purple
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tutor.tutorName,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = tutor.university,
                        fontSize = 12.sp,
                        color = Teal
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "LKR ${String.format("%,.0f", tutor.hourlyRate)}/hr",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Gold
                    )
                    if (tutor.rating > 0) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "⭐", fontSize = 11.sp)
                            Text(
                                text = String.format("%.1f", tutor.rating),
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Subjects
            if (tutor.subjects.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    tutor.subjects.take(3).forEach { subject ->
                        Box(
                            modifier = Modifier
                                .background(
                                    color = Purple.copy(alpha = 0.1f),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = subject,
                                fontSize = 11.sp,
                                color = Purple
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            Text(
                text = tutor.description,
                fontSize = 12.sp,
                color = TextSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (tutor.totalSessions > 0) {
                    Text(
                        text = "${tutor.totalSessions} sessions",
                        fontSize = 11.sp,
                        color = TextHint
                    )
                }
                if (tutor.availability.isNotEmpty()) {
                    Text(
                        text = "📅 ${tutor.availability}",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = onClick,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Purple,
                    contentColor = CardWhite
                ),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.CalendarToday,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Book a session", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}