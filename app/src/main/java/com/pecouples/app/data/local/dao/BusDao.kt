package com.pecouples.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.pecouples.app.data.local.entity.Bus
import kotlinx.coroutines.flow.Flow

@Dao
interface BusDao {

    @Query("SELECT * FROM buses ORDER BY departureTime ASC")
    fun observeAll(): Flow<List<Bus>>

    @Query("SELECT * FROM buses ORDER BY departureTime ASC")
    suspend fun getAll(): List<Bus>

    @Query("SELECT * FROM buses WHERE id = :id")
    suspend fun getById(id: Long): Bus?

    @Query("SELECT * FROM buses WHERE departureTime = :departureTime LIMIT 1")
    suspend fun getByTime(departureTime: String): Bus?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(bus: Bus): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(buses: List<Bus>)

    @Update
    suspend fun update(bus: Bus)

    @Delete
    suspend fun delete(bus: Bus)

    @Query("DELETE FROM buses")
    suspend fun deleteAll()
}
