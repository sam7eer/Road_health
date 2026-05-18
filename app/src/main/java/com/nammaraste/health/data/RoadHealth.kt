package com.nammaraste.health.data

import kotlin.math.ceil
import kotlin.math.max

enum class HealthBand {
    Green,
    Amber,
    Red
}

data class RoadHealth(
    val score: Int,
    val band: HealthBand,
    val openReports: Int,
    val densestOneKmReports: Int,
    val riskLabel: String
)

fun healthForRoad(
    road: RoadEntity,
    reports: List<DamageReportEntity>
): RoadHealth {
    val roadReports = reports.filter { it.roadId == road.id && it.status != "Closed" }
    val severeReports = roadReports.count { it.aiSeverity == "High" }
    val densestStretch = densestOneKmReportCount(road.lengthKm, roadReports)
    val rawScore = 100 - (densestStretch * 16) - (severeReports * 8) - (roadReports.size * 2)
    val score = rawScore.coerceIn(18, 100)
    val band = when {
        score >= 75 -> HealthBand.Green
        score >= 50 -> HealthBand.Amber
        else -> HealthBand.Red
    }
    val risk = when (band) {
        HealthBand.Green -> "Healthy"
        HealthBand.Amber -> "Watch"
        HealthBand.Red -> "Urgent"
    }
    return RoadHealth(
        score = score,
        band = band,
        openReports = roadReports.size,
        densestOneKmReports = densestStretch,
        riskLabel = risk
    )
}

private fun densestOneKmReportCount(
    roadLengthKm: Double,
    reports: List<DamageReportEntity>
): Int {
    if (reports.isEmpty()) return 0

    var maxCount = 0
    val lastStart = max(0, ceil(roadLengthKm).toInt() - 1)
    for (startKm in 0..lastStart) {
        val endKm = startKm + 1.0
        val count = reports.count { it.chainageKm >= startKm && it.chainageKm < endKm }
        maxCount = max(maxCount, count)
    }

    reports.forEach { anchor ->
        val start = (anchor.chainageKm - 0.5).coerceAtLeast(0.0)
        val end = (start + 1.0).coerceAtMost(roadLengthKm)
        val count = reports.count { it.chainageKm >= start && it.chainageKm <= end }
        maxCount = max(maxCount, count)
    }

    return maxCount
}

fun estimateChainageKm(
    road: RoadEntity,
    latitude: Double,
    longitude: Double
): Double {
    val dx = road.endLng - road.startLng
    val dy = road.endLat - road.startLat
    val denominator = dx * dx + dy * dy
    if (denominator == 0.0) return 0.0

    val t = (((longitude - road.startLng) * dx) + ((latitude - road.startLat) * dy)) / denominator
    return (t.coerceIn(0.0, 1.0) * road.lengthKm)
}

fun pointOnRoad(
    road: RoadEntity,
    chainageKm: Double
): Pair<Double, Double> {
    val fraction = (chainageKm / road.lengthKm).coerceIn(0.0, 1.0)
    val latitude = road.startLat + ((road.endLat - road.startLat) * fraction)
    val longitude = road.startLng + ((road.endLng - road.startLng) * fraction)
    return latitude to longitude
}
