package com.minidu03.unihub.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface BoardingPlaceDao {

    @Query("SELECT * FROM boarding_places ORDER BY createdAt DESC")
    fun getAll(): Flow<List<BoardingPlaceEntity>>

    @Query("SELECT * FROM boarding_places WHERE id = :id")
    suspend fun getById(id: String): BoardingPlaceEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(place: BoardingPlaceEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(places: List<BoardingPlaceEntity>)

    @Update
    suspend fun update(place: BoardingPlaceEntity)

    @Delete
    suspend fun delete(place: BoardingPlaceEntity)

    @Query("DELETE FROM boarding_places WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM boarding_places")
    suspend fun clearAll()

    @Query("SELECT COUNT(*) FROM boarding_places")
    suspend fun count(): Int
}