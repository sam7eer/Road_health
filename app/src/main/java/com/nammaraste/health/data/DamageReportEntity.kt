package com.nammaraste.health.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "damage_reports",
    foreignKeys = [
        ForeignKey(
            entity = RoadEntity::class,
            parentColumns = ["id"],
            childColumns = ["roadId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("roadId")]
)
data class DamageReportEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val roadId: String,
    val damageType: String,
    val description: String,
    val latitude: Double,
    val longitude: Double,
    val chainageKm: Double,
    val photoUri: String?,
    val createdAtMillis: Long,
    val aiSeverity: String,
    val status: String = "Open"
)
