package com.pecouples.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.pecouples.app.data.local.entity.ScheduleOverride
import kotlinx.coroutines.flow.Flow

@Dao
interface ScheduleOverrideDao {

    @Query("SELECT * FROM schedule_overrides ORDER BY dateString ASC, pairNumber ASC")
    fun observeAll(): Flow<List<ScheduleOverride>>

    @Query("SELECT * FROM schedule_overrides ORDER BY dateString ASC, pairNumber ASC")
    suspend fun getAll(): List<ScheduleOverride>

    @Query(
        "SELECT * FROM schedule_overrides " +
            "WHERE dateString = :dateString ORDER BY pairNumber ASC"
    )
    fun observeForDate(dateString: String): Flow<List<ScheduleOverride>>

    @Query(
        "SELECT * FROM schedule_overrides " +
            "WHERE dateString = :dateString ORDER BY pairNumber ASC"
    )
    suspend fun getForDate(dateString: String): List<ScheduleOverride>

    @Query(
        "SELECT * FROM schedule_overrides " +
            "WHERE dateString = :dateString AND pairNumber = :pairNumber LIMIT 1"
    )
    suspend fun get(dateString: String, pairNumber: Int): ScheduleOverride?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(override: ScheduleOverride): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(overrides: List<ScheduleOverride>)

    @Update
    suspend fun update(override: ScheduleOverride)

    @Delete
    suspend fun delete(override: ScheduleOverride)

    @Query(
        "DELETE FROM schedule_overrides " +
            "WHERE dateString = :dateString AND pairNumber = :pairNumber"
    )
    suspend fun delete(dateString: String, pairNumber: Int)

    @Query("DELETE FROM schedule_overrides WHERE dateString = :dateString")
    suspend fun deleteForDate(dateString: String)

    @Query("DELETE FROM schedule_overrides")
    suspend fun deleteAll()
}
