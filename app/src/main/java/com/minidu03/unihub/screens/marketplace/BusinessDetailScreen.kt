package com.minidu03.unihub.ui.screens.marketplace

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
import com.minidu03.unihub.data.model.Business
import com.minidu03.unihub.ui.theme.*

@Composable
fun BusinessDetailScreen(
    business: Business,
    onBack: () -> Unit,
    onOrderPlaced: () -> Unit
) {
    var orderNote by remember { mutableStateOf("") }
    var isOrdering by remember { mutableStateOf(false) }
    var orderSuccess by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundWarm)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(NavyDark, NavyMedium)
                        )
                    )
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .padding(16.dp)
                        .padding(top = 28.dp)
                ) {
                    Icon(
                        Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = CardWhite
                    )
                }
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(top = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = when (business.category) {
                            "Gifts" -> "🎁"
                            "Food" -> "🍕"
                            "Art" -> "🎨"
                            "Electronics" -> "💻"
                            "Clothing" -> "👕"
                            else -> "🛍️"
                        },
                        fontSize = 48.sp
                    )
                    Text(
                        text = business.name,
                        color = CardWhite,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = business.category,
                        color = Gold,
                        fontSize = 14.sp
                    )
                }
            }

            // Info card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "About this business",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = business.description,
                        fontSize = 14.sp,
                        color = TextSecondary,
                        lineHeight = 20.sp
                    )
                    HorizontalDivider(color = DividerColor)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Person, contentDescription = null,
                            tint = Gold, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Owner: ${business.studentName}",
                            fontSize = 13.sp, color = TextSecondary)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.School, contentDescription = null,
                            tint = Teal, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(business.university,
                            fontSize = 13.sp, color = Teal)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Phone, contentDescription = null,
                            tint = NavyDark, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(business.contactNumber,
                            fontSize = 13.sp, color = NavyDark,
                            fontWeight = FontWeight.Medium)
                    }
                }
            }

            // Order card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Place an order",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )

                    if (orderSuccess) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    color = Teal.copy(alpha = 0.1f),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(text = "✅", fontSize = 32.sp)
                                Text(
                                    text = "Order placed successfully!",
                                    color = Teal,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                                Text(
                                    text = "The business owner will contact you soon.",
                                    color = TextSecondary,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    } else {
                        OutlinedTextField(
                            value = orderNote,
                            onValueChange = { orderNote = it },
                            label = { Text("What would you like to order?") },
                            placeholder = {
                                Text("e.g. 2x custom keychains, name: Chamod")
                            },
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

                        Button(
                            onClick = {
                                if (orderNote.isEmpty()) return@Button
                                isOrdering = true
                                val uid = FirebaseAuth.getInstance()
                                    .currentUser?.uid ?: ""

                                FirebaseFirestore.getInstance()
                                    .collection("students").document(uid).get()
                                    .addOnSuccessListener { doc ->
                                        val buyerName = doc.getString("fullName") ?: ""
                                        val order = hashMapOf(
                                            "businessId" to business.id,
                                            "businessName" to business.name,
                                            "buyerId" to uid,
                                            "buyerName" to buyerName,
                                            "items" to listOf(orderNote),
                                            "totalAmount" to 0.0,
                                            "status" to "pending",
                                            "createdAt" to System.currentTimeMillis()
                                        )
                                        FirebaseFirestore.getInstance()
                                            .collection("orders")
                                            .add(order)
                                            .addOnSuccessListener {
                                                isOrdering = false
                                                orderSuccess = true
                                            }
                                            .addOnFailureListener {
                                                isOrdering = false
                                            }
                                    }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            enabled = !isOrdering && orderNote.isNotEmpty(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NavyDark,
                                contentColor = Gold
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            if (isOrdering) {
                                CircularProgressIndicator(
                                    color = Gold,
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    Icons.Default.ShoppingCart,
                                    contentDescription = null
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    "Place order",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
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