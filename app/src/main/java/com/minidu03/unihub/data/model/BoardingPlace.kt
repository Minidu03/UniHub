package com.minidu03.unihub.data.model

data class BoardingPlace(
    val id: String = "",
    val ownerId: String = "",
    val ownerName: String = "",
    val title: String = "",
    val description: String = "",
    val type: String = "rent",
    val price: Double = 0.0,
    val address: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val contactNumber: String = "",
    val amenities: List<String> = emptyList(),
    val isAvailable: Boolean = true,
    val university: String = "",
    val createdAt: Long = System.currentTimeMillis()
)