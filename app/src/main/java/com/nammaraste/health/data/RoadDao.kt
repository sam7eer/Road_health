package com.nammaraste.health.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface RoadDao {
    @Query("SELECT * FROM roads ORDER BY name")
    fun observeRoads(): Flow<List<RoadEntity>>

    @Query("SELECT * FROM damage_reports ORDER BY createdAtMillis DESC")
    fun observeReports(): Flow<List<DamageReportEntity>>

    @Query("SELECT COUNT(*) FROM roads")
    suspend fun roadCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoads(roads: List<RoadEntity>)

    @Insert
    suspend fun insertReports(reports: List<DamageReportEntity>)

    @Insert
    suspend fun insertReport(report: DamageReportEntity): Long
}
