package com.nammaraste.health.data

import java.time.LocalDate

object SampleData {
    fun roads(): List<RoadEntity> = listOf(
        RoadEntity(
            id = "road-kallur-hosur",
            name = "Kallur-Hosur Bande PMGSY Road",
            village = "Kallur",
            taluka = "Magadi",
            contractorName = "Sri Lakshmi Infra Works",
            contractorPhone = "+91 98765 14021",
            builtOnEpochDay = LocalDate.of(2024, 2, 12).toEpochDay(),
            warrantyUntilEpochDay = LocalDate.of(2029, 2, 11).toEpochDay(),
            lengthKm = 7.4,
            startLat = 12.9384,
            startLng = 77.2011,
            endLat = 12.9869,
            endLng = 77.2577,
            expectedDailyTonnes = 82
        ),
        RoadEntity(
            id = "road-byalakere-dairy",
            name = "Byalakere Dairy Link Road",
            village = "Byalakere",
            taluka = "Magadi",
            contractorName = "Kaveri Rural Roads Pvt Ltd",
            contractorPhone = "+91 98455 87210",
            builtOnEpochDay = LocalDate.of(2023, 7, 4).toEpochDay(),
            warrantyUntilEpochDay = LocalDate.of(2028, 7, 3).toEpochDay(),
            lengthKm = 4.1,
            startLat = 12.9301,
            startLng = 77.1711,
            endLat = 12.9632,
            endLng = 77.1988,
            expectedDailyTonnes = 46
        ),
        RoadEntity(
            id = "road-tavarekere-school",
            name = "Tavarekere School Approach",
            village = "Tavarekere",
            taluka = "Magadi",
            contractorName = "Nandi Civil Constructions",
            contractorPhone = "+91 99001 33445",
            builtOnEpochDay = LocalDate.of(2025, 1, 18).toEpochDay(),
            warrantyUntilEpochDay = LocalDate.of(2030, 1, 17).toEpochDay(),
            lengthKm = 2.8,
            startLat = 12.9182,
            startLng = 77.2266,
            endLat = 12.9412,
            endLng = 77.2385,
            expectedDailyTonnes = 31
        ),
        RoadEntity(
            id = "road-mudigere-market",
            name = "Mudigere Market Feeder Road",
            village = "Mudigere",
            taluka = "Magadi",
            contractorName = "Ramanagara Highway Services",
            contractorPhone = "+91 97318 45102",
            builtOnEpochDay = LocalDate.of(2022, 11, 28).toEpochDay(),
            warrantyUntilEpochDay = LocalDate.of(2027, 11, 27).toEpochDay(),
            lengthKm = 5.6,
            startLat = 12.8974,
            startLng = 77.1856,
            endLat = 12.9269,
            endLng = 77.2338,
            expectedDailyTonnes = 126
        ),
        RoadEntity(
            id = "road-gollarahatti-farm",
            name = "Gollarahatti Farm Access",
            village = "Gollarahatti",
            taluka = "Magadi",
            contractorName = "Basava Infrastructure",
            contractorPhone = "+91 94482 77116",
            builtOnEpochDay = LocalDate.of(2024, 9, 9).toEpochDay(),
            warrantyUntilEpochDay = LocalDate.of(2029, 9, 8).toEpochDay(),
            lengthKm = 3.6,
            startLat = 12.9564,
            startLng = 77.2292,
            endLat = 12.9758,
            endLng = 77.2838,
            expectedDailyTonnes = 58
        )
    )

    fun reports(roads: List<RoadEntity>): List<DamageReportEntity> {
        val byId = roads.associateBy { it.id }
        val now = System.currentTimeMillis()
        return listOfNotNull(
            byId["road-kallur-hosur"]?.let {
                report(
                    road = it,
                    chainageKm = 2.12,
                    damageType = "Water Logging",
                    description = "Standing water near culvert after rain",
                    hoursAgo = 18,
                    aiSeverity = "High",
                    now = now
                )
            },
            byId["road-kallur-hosur"]?.let {
                report(
                    road = it,
                    chainageKm = 2.43,
                    damageType = "Clogged Drain",
                    description = "Side drain blocked with silt",
                    hoursAgo = 30,
                    aiSeverity = "High",
                    now = now
                )
            },
            byId["road-kallur-hosur"]?.let {
                report(
                    road = it,
                    chainageKm = 2.78,
                    damageType = "Minor Crack",
                    description = "Hairline crack widening near bus stop",
                    hoursAgo = 46,
                    aiSeverity = "Medium",
                    now = now
                )
            },
            byId["road-mudigere-market"]?.let {
                report(
                    road = it,
                    chainageKm = 4.30,
                    damageType = "Overloaded Truck Rut",
                    description = "Rut marks after quarry lorry movement",
                    hoursAgo = 12,
                    aiSeverity = "High",
                    now = now
                )
            },
            byId["road-mudigere-market"]?.let {
                report(
                    road = it,
                    chainageKm = 4.86,
                    damageType = "Pothole",
                    description = "Small pothole at curve",
                    hoursAgo = 62,
                    aiSeverity = "Medium",
                    now = now
                )
            },
            byId["road-byalakere-dairy"]?.let {
                report(
                    road = it,
                    chainageKm = 1.34,
                    damageType = "Minor Crack",
                    description = "Thin edge crack beside shoulder",
                    hoursAgo = 96,
                    aiSeverity = "Low",
                    now = now
                )
            }
        )
    }

    private fun report(
        road: RoadEntity,
        chainageKm: Double,
        damageType: String,
        description: String,
        hoursAgo: Long,
        aiSeverity: String,
        now: Long
    ): DamageReportEntity {
        val (latitude, longitude) = pointOnRoad(road, chainageKm)
        return DamageReportEntity(
            roadId = road.id,
            damageType = damageType,
            description = description,
            latitude = latitude,
            longitude = longitude,
            chainageKm = chainageKm,
            photoUri = null,
            createdAtMillis = now - (hoursAgo * 60 * 60 * 1000),
            aiSeverity = aiSeverity
        )
    }
}
