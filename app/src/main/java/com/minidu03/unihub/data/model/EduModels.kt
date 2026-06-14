package com.minidu03.unihub.data.model

data class EduMaterial(
    val id: String = "",
    val sellerId: String = "",
    val sellerName: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "",
    val price: Double = 0.0,
    val condition: String = "new",
    val university: String = "",
    val isAvailable: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

data class TutorListing(
    val id: String = "",
    val tutorId: String = "",
    val tutorName: String = "",
    val university: String = "",
    val subjects: List<String> = emptyList(),
    val hourlyRate: Double = 0.0,
    val description: String = "",
    val availability: String = "",
    val rating: Double = 0.0,
    val totalSessions: Int = 0,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

data class TutoringSession(
    val id: String = "",
    val tutorId: String = "",
    val tutorName: String = "",
    val studentId: String = "",
    val studentName: String = "",
    val subject: String = "",
    val date: String = "",
    val time: String = "",
    val status: String = "pending",
    val price: Double = 0.0,
    val createdAt: Long = System.currentTimeMillis()
)