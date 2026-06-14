package com.minidu03.unihub.ui.screens.marketplace

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.firestore.FirebaseFirestore
import com.minidu03.unihub.data.model.Business
import com.minidu03.unihub.ui.theme.*

@Composable
fun MarketplaceScreen(
    onAddBusiness: () -> Unit,
    onViewBusiness: (Business) -> Unit
) {
    var businesses by remember { mutableStateOf<List<Business>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var selectedCategory by remember { mutableStateOf("All") }
    var searchQuery by remember { mutableStateOf("") }

    val categories = listOf("All", "Gifts", "Food", "Art", "Electronics", "Clothing", "Other")

    val categoryEmojis = mapOf(
        "All" to "🛍️", "Gifts" to "🎁", "Food" to "🍕",
        "Art" to "🎨", "Electronics" to "💻",
        "Clothing" to "👕", "Other" to "📦"
    )

    LaunchedEffect(Unit) {
        FirebaseFirestore.getInstance()
            .collection("businesses")
            .whereEqualTo("isActive", true)
            .get()
            .addOnSuccessListener { docs ->
                businesses = docs.map { doc ->
                    Business(
                        id = doc.id,
                        studentId = doc.getString("studentId") ?: "",
                        studentName = doc.getString("studentName") ?: "",
                        name = doc.getString("name") ?: "",
                        category = doc.getString("category") ?: "",
                        description = doc.getString("description") ?: "",
                        university = doc.getString("university") ?: "",
                        contactNumber = doc.getString("contactNumber") ?: "",
                        isActive = doc.getBoolean("isActive") ?: true
                    )
                }
                isLoading = false
            }
            .addOnFailureListener { isLoading = false }
    }

    val filtered = businesses.filter { biz ->
        val matchesCat = selectedCategory == "All" ||
                biz.category == selectedCategory
        val matchesSearch = searchQuery.isEmpty() ||
                biz.name.contains(searchQuery, ignoreCase = true) ||
                biz.description.contains(searchQuery, ignoreCase = true)
        matchesCat && matchesSearch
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
                                text = "Student Marketplace",
                                color = CardWhite,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Support fellow student businesses",
                                color = Gold.copy(alpha = 0.8f),
                                fontSize = 12.sp
                            )
                        }
                        IconButton(
                            onClick = onAddBusiness,
                            modifier = Modifier.background(
                                color = Gold,
                                shape = RoundedCornerShape(10.dp)
                            )
                        ) {
                            Icon(
                                Icons.Default.Add,
                                contentDescription = "Register business",
                                tint = NavyDark
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                            Text(
                                "Search businesses...",
                                fontSize = 13.sp
                            )
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Search,
                                contentDescription = null,
                                tint = CardWhite.copy(alpha = 0.7f)
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Gold,
                            unfocusedBorderColor = CardWhite.copy(alpha = 0.3f),
                            focusedTextColor = CardWhite,
                            unfocusedTextColor = CardWhite,
                            cursorColor = Gold,
                            focusedPlaceholderColor = CardWhite.copy(alpha = 0.5f),
                            unfocusedPlaceholderColor = CardWhite.copy(alpha = 0.5f)
                        ),
                        singleLine = true
                    )
                }
            }

            // Category chips
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = { selectedCategory = category },
                        label = {
                            Text(
                                "${categoryEmojis[category]} $category",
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

            // Content
            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = NavyDark)
                }
            } else if (filtered.isEmpty()) {
                EmptyMarketplaceState(onAdd = onAddBusiness)
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filtered) { business ->
                        BusinessCard(
                            business = business,
                            onClick = { onViewBusiness(business) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BusinessCard(
    business: Business,
    onClick: () -> Unit
) {
    val categoryColors = mapOf(
        "Gifts" to Gold,
        "Food" to Crimson,
        "Art" to Purple,
        "Electronics" to Teal,
        "Clothing" to NavyLight,
        "Other" to TextSecondary
    )
    val cardColor = categoryColors[business.category] ?: Gold

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column {
            // Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                NavyDark,
                                cardColor.copy(alpha = 0.8f)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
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
                        fontSize = 36.sp
                    )
                    Column {
                        Text(
                            text = business.name,
                            color = CardWhite,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = business.category,
                            color = Gold,
                            fontSize = 12.sp
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                        .background(
                            color = Teal,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "● Open",
                        color = CardWhite,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Details
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = business.description,
                    fontSize = 13.sp,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Person,
                            contentDescription = null,
                            tint = TextHint,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = business.studentName,
                            fontSize = 11.sp,
                            color = TextHint
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.School,
                            contentDescription = null,
                            tint = Teal,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = business.university,
                            fontSize = 11.sp,
                            color = Teal,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = onClick,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NavyDark,
                        contentColor = Gold
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(
                        Icons.Default.Store,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "View shop",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyMarketplaceState(onAdd: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(text = "🛍️", fontSize = 56.sp)
            Text(
                text = "No businesses yet",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Text(
                text = "Be the first to register your\nstudent business!",
                fontSize = 14.sp,
                color = TextSecondary,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Button(
                onClick = onAdd,
                colors = ButtonDefaults.buttonColors(containerColor = NavyDark),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, tint = Gold)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "Register your business",
                    color = Gold,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}