package com.nammaraste.health.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "roads")
data class RoadEntity(
    @PrimaryKey val id: String,
    val name: String,
    val village: String,
    val taluka: String,
    val contractorName: String,
    val contractorPhone: String,
    val warrantyUntilEpochDay: Long,
    val builtOnEpochDay: Long,
    val lengthKm: Double,
    val startLat: Double,
    val startLng: Double,
    val endLat: Double,
    val endLng: Double,
    val expectedDailyTonnes: Int
)
