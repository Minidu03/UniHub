package com.minidu03.unihub.data.model

data class Business(
    val id: String = "",
    val studentId: String = "",
    val studentName: String = "",
    val name: String = "",
    val category: String = "",
    val description: String = "",
    val university: String = "",
    val contactNumber: String = "",
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

data class Product(
    val id: String = "",
    val businessId: String = "",
    val name: String = "",
    val description: String = "",
    val price: Double = 0.0,
    val isAvailable: Boolean = true
)

data class Order(
    val id: String = "",
    val businessId: String = "",
    val businessName: String = "",
    val buyerId: String = "",
    val buyerName: String = "",
    val items: List<String> = emptyList(),
    val totalAmount: Double = 0.0,
    val status: String = "pending",
    val createdAt: Long = System.currentTimeMillis()
)