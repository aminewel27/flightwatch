package com.flightwatch.app.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface FlightDao {

    @Query("SELECT * FROM flights WHERE isArchived = 0 ORDER BY createdAt DESC")
    fun observeActive(): Flow<List<FlightEntity>>

    @Query("SELECT * FROM flights WHERE isArchived = 1 ORDER BY flightDate DESC")
    fun observeHistory(): Flow<List<FlightEntity>>

    @Query("SELECT * FROM flights WHERE id = :id")
    suspend fun getById(id: Long): FlightEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(flight: FlightEntity): Long

    @Update
    suspend fun update(flight: FlightEntity)

    @Delete
    suspend fun delete(flight: FlightEntity)

    @Query("SELECT * FROM flights WHERE isArchived = 0")
    suspend fun getActiveOnce(): List<FlightEntity>
}
