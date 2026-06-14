package com.minidu03.unihub.data.repository

import com.minidu03.unihub.data.local.AppDatabase
import com.minidu03.unihub.data.local.toEntity
import com.minidu03.unihub.data.local.toModel
import com.minidu03.unihub.data.model.BoardingPlace
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class BoardingRepository(private val db: AppDatabase) {

    private val dao = db.boardingPlaceDao()
    private val firestore = FirebaseFirestore.getInstance()

    // Always read from Room — works offline
    fun getAllListings(): Flow<List<BoardingPlace>> {
        return dao.getAll().map { entities ->
            entities.map { it.toModel() }
        }
    }

    // Call this when online to refresh local cache from Firestore
    suspend fun syncFromFirestore(): Result<Int> {
        return try {
            val snapshot = firestore.collection("boardingPlaces").get().await2()
            val places = snapshot.documents.map { doc ->
                BoardingPlace(
                    id = doc.id,
                    ownerId = doc.getString("ownerId") ?: "",
                    ownerName = doc.getString("ownerName") ?: "",
                    title = doc.getString("title") ?: "",
                    description = doc.getString("description") ?: "",
                    type = doc.getString("type") ?: "rent",
                    price = doc.getDouble("price") ?: 0.0,
                    address = doc.getString("address") ?: "",
                    latitude = doc.getDouble("latitude") ?: 0.0,
                    longitude = doc.getDouble("longitude") ?: 0.0,
                    contactNumber = doc.getString("contactNumber") ?: "",
                    isAvailable = doc.getBoolean("isAvailable") ?: true,
                    university = doc.getString("university") ?: "",
                    createdAt = doc.getLong("createdAt") ?: System.currentTimeMillis()
                )
            }
            dao.insertAll(places.map { it.toEntity() })
            Result.success(places.size)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Add a new listing — saves locally immediately, then to Firestore
    suspend fun addListing(place: BoardingPlace, firestoreData: Map<String, Any>): Result<String> {
        return try {
            // Push to Firestore first to get a real document ID
            val docRef = firestore.collection("boardingPlaces").add(firestoreData).await2()
            val newPlace = place.copy(id = docRef.id)
            // Cache locally
            dao.insert(newPlace.toEntity())
            Result.success(docRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getCachedCount(): Int = dao.count()
}

// Small helper to await Firebase Tasks without extra dependency
suspend fun <T> com.google.android.gms.tasks.Task<T>.await2(): T =
    kotlinx.coroutines.suspendCancellableCoroutine { cont ->
        addOnSuccessListener { cont.resume(it) {} }
        addOnFailureListener { cont.resumeWithException(it) }
    }