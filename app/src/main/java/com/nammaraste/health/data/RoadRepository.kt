package com.nammaraste.health.data

class RoadRepository(
    private val dao: RoadDao
) {
    val roads = dao.observeRoads()
    val reports = dao.observeReports()

    suspend fun seedIfEmpty() {
        if (dao.roadCount() == 0) {
            val roads = SampleData.roads()
            dao.insertRoads(roads)
            dao.insertReports(SampleData.reports(roads))
        }
    }

    suspend fun addReport(report: DamageReportEntity): Long {
        return dao.insertReport(report)
    }
}
