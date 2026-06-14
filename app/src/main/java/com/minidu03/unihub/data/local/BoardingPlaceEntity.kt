package com.minidu03.unihub.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.minidu03.unihub.data.model.BoardingPlace

@Entity(tableName = "boarding_places")
data class BoardingPlaceEntity(
    @PrimaryKey
    val id: String,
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
    val isAvailable: Boolean = true,
    val university: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val lastSynced: Long = System.currentTimeMillis()
)

// Mapping functions between Entity (Room) and Model (UI/Firestore)
fun BoardingPlaceEntity.toModel(): BoardingPlace = BoardingPlace(
    id = id,
    ownerId = ownerId,
    ownerName = ownerName,
    title = title,
    description = description,
    type = type,
    price = price,
    address = address,
    latitude = latitude,
    longitude = longitude,
    contactNumber = contactNumber,
    isAvailable = isAvailable,
    university = university,
    createdAt = createdAt
)

fun BoardingPlace.toEntity(): BoardingPlaceEntity = BoardingPlaceEntity(
    id = id,
    ownerId = ownerId,
    ownerName = ownerName,
    title = title,
    description = description,
    type = type,
    price = price,
    address = address,
    latitude = latitude,
    longitude = longitude,
    contactNumber = contactNumber,
    isAvailable = isAvailable,
    university = university,
    createdAt = createdAt,
    lastSynced = System.currentTimeMillis()
)