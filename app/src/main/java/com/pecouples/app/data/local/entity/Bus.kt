package com.pecouples.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * A bus departure.
 *
 * [departureTime] is stored as an "HH:mm" string, e.g. "07:45".
 */
@Entity(tableName = "buses")
data class Bus(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val departureTime: String
)
