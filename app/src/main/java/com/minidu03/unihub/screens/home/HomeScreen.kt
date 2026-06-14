package com.minidu03.unihub.ui.screens.home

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.minidu03.unihub.navigation.Routes
import com.minidu03.unihub.ui.theme.*
import java.util.Calendar

data class ServiceItem(
    val icon: String,
    val title: String,
    val subtitle: String,
    val color: Color,
    val route: String
)

@Composable
fun HomeScreen(navController: NavController) {
    var studentName by remember { mutableStateOf("Student") }
    var university by remember { mutableStateOf("") }
    var year by remember { mutableStateOf("") }
    var faculty by remember { mutableStateOf("") }
    var isVerified by remember { mutableStateOf(false) }

    val uid = FirebaseAuth.getInstance().currentUser?.uid

    LaunchedEffect(uid) {
        uid?.let {
            FirebaseFirestore.getInstance()
                .collection("students")
                .document(it)
                .get()
                .addOnSuccessListener { doc ->
                    studentName = doc.getString("fullName")
                        ?.split(" ")?.firstOrNull() ?: "Student"
                    university = doc.getString("university") ?: ""
                    year = doc.getString("year") ?: ""
                    faculty = doc.getString("faculty") ?: ""
                    isVerified = doc.getBoolean("isVerified") ?: false
                }
        }
    }

    val services = listOf(
        ServiceItem("🏪", "Student\nMarketplace", "Buy & sell services",
            Gold, Routes.MARKETPLACE),
        ServiceItem("🏠", "Boarding\nPlaces", "Find rooms nearby",
            Teal, Routes.BOARDING),
        ServiceItem("📚", "Educational\nResources", "Materials & electronics",
            Purple, Routes.EDU_HUB),
        ServiceItem("👥", "Peer\nTutoring", "Learn from seniors",
            Color(0xFF2196F3), Routes.EDU_HUB),
        ServiceItem("🚗", "UniRide", "Share rides safely",
            Crimson, Routes.UNI_RIDE),
        ServiceItem("⭐", "My Profile", "Manage account",
            NavyLight, Routes.PROFILE)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundWarm)
            .verticalScroll(rememberScrollState())
    ) {
        // Top header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(NavyDark, NavyMedium)
                    )
                )
                .padding(20.dp)
                .padding(top = 32.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
                    val greeting = when {
                        hour < 12 -> "Good morning,"
                        hour < 17 -> "Good afternoon,"
                        else -> "Good evening,"
                    }
                    Text(text = greeting, color = Gold.copy(alpha = 0.8f), fontSize = 14.sp)
                    Text(
                        text = studentName,
                        color = CardWhite,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (university.isNotEmpty()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            Icon(Icons.Default.School, contentDescription = null,
                                tint = Gold, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = university, color = Gold, fontSize = 12.sp)
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .background(Gold, CircleShape)
                        .clickable { navController.navigate(Routes.PROFILE) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = studentName.take(2).uppercase(),
                        color = NavyDark,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Stats row
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatCard(Modifier.weight(1f), if (isVerified) "Verified" else "Pending",
                "Status", if (isVerified) "✓" else "⏳",
                if (isVerified) Teal else Gold)
            StatCard(Modifier.weight(1f), year.ifEmpty { "—" }, "Year", "🎓", NavyDark)
            StatCard(Modifier.weight(1f),
                if (faculty.length > 8) faculty.take(8) + "..." else faculty.ifEmpty { "—" },
                "Faculty", "🏛", Purple)
        }

        Text("Services", fontSize = 20.sp, fontWeight = FontWeight.Bold,
            color = TextPrimary,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))

        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ServiceCard(services[0], Modifier.weight(1f)) {
                    navController.navigate(services[0].route)
                }
                ServiceCard(services[1], Modifier.weight(1f)) {
                    navController.navigate(services[1].route)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ServiceCard(services[2], Modifier.weight(1f)) {
                    navController.navigate(services[2].route)
                }
                ServiceCard(services[3], Modifier.weight(1f)) {
                    navController.navigate(services[3].route)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ServiceCard(services[4], Modifier.weight(1f)) {
                    navController.navigate(services[4].route)
                }
                ServiceCard(services[5], Modifier.weight(1f)) {
                    navController.navigate(services[5].route)
                }
            }
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .clickable { navController.navigate(Routes.UNI_RIDE) },
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Crimson)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "🚗", fontSize = 32.sp)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("UniRide", color = CardWhite, fontSize = 18.sp,
                        fontWeight = FontWeight.Bold)
                    Text("Share rides · Earn money · Travel safely",
                        color = CardWhite.copy(alpha = 0.8f), fontSize = 12.sp)
                }
                Icon(Icons.Default.ArrowForward, contentDescription = null, tint = CardWhite)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun StatCard(
    modifier: Modifier = Modifier,
    value: String,
    label: String,
    icon: String,
    color: Color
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
            Text(text = value, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = color)
            Text(text = label, fontSize = 10.sp, color = TextSecondary)
        }
    }
}

@Composable
fun ServiceCard(
    service: ServiceItem,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.height(110.dp).clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(
                        color = service.color.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(10.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(text = service.icon, fontSize = 18.sp)
            }
            Column {
                Text(text = service.title, fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold, color = TextPrimary, lineHeight = 17.sp)
                Text(text = service.subtitle, fontSize = 10.sp, color = TextSecondary)
            }
        }
    }
}