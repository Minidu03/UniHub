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
import com.minidu03.unihub.data.model.EduMaterial
import com.minidu03.unihub.ui.theme.*

@Composable
fun MaterialDetailScreen(
    material: EduMaterial,
    onBack: () -> Unit
) {
    var requestSent by remember { mutableStateOf(false) }
    var isSending by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize().background(BackgroundWarm)) {
        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            // Banner
            Box(
                modifier = Modifier.fillMaxWidth().height(160.dp)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(NavyDark, Purple.copy(alpha = 0.8f))
                        )
                    )
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.padding(16.dp).padding(top = 28.dp)
                ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = CardWhite)
                }
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = when (material.category) {
                            "Books" -> "📖"
                            "Electronics" -> "🔌"
                            "Notes" -> "📝"
                            "Equipment" -> "🔧"
                            else -> "📦"
                        },
                        fontSize = 44.sp
                    )
                    Text(material.category, color = Gold, fontSize = 13.sp)
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(material.title, fontSize = 18.sp,
                            fontWeight = FontWeight.Bold, color = TextPrimary,
                            modifier = Modifier.weight(1f))
                        Text(
                            text = if (material.price == 0.0) "Free"
                            else "LKR ${String.format("%,.0f", material.price)}",
                            fontSize = 16.sp, fontWeight = FontWeight.Bold,
                            color = if (material.price == 0.0) Teal else Gold
                        )
                    }

                    Text(material.description, fontSize = 14.sp,
                        color = TextSecondary, lineHeight = 20.sp)

                    HorizontalDivider(color = DividerColor)

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Person, contentDescription = null,
                            tint = Gold, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Seller: ${material.sellerName}",
                            fontSize = 13.sp, color = TextSecondary)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.School, contentDescription = null,
                            tint = Teal, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(material.university, fontSize = 13.sp, color = Teal)
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .background(
                                    color = if (material.condition == "new")
                                        Teal.copy(alpha = 0.1f) else Gold.copy(alpha = 0.1f),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "Condition: ${material.condition}",
                                fontSize = 12.sp,
                                color = if (material.condition == "new") Teal else Gold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    if (requestSent) {
                        Box(
                            modifier = Modifier.fillMaxWidth()
                                .background(Teal.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("✅ Request sent! The seller will contact you.",
                                color = Teal, fontWeight = FontWeight.Medium)
                        }
                    } else {
                        Button(
                            onClick = {
                                isSending = true
                                val uid = FirebaseAuth.getInstance().currentUser?.uid ?: ""
                                val request = hashMapOf(
                                    "materialId" to material.id,
                                    "materialTitle" to material.title,
                                    "sellerId" to material.sellerId,
                                    "buyerId" to uid,
                                    "status" to "pending",
                                    "createdAt" to System.currentTimeMillis()
                                )
                                FirebaseFirestore.getInstance()
                                    .collection("materialRequests")
                                    .add(request)
                                    .addOnSuccessListener {
                                        isSending = false; requestSent = true
                                    }
                                    .addOnFailureListener { isSending = false }
                            },
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                            enabled = !isSending,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NavyDark, contentColor = Gold),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            if (isSending) {
                                CircularProgressIndicator(color = Gold,
                                    modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Default.ShoppingCart, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    if (material.price == 0.0) "Request this material"
                                    else "Buy this material",
                                    fontSize = 16.sp, fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}