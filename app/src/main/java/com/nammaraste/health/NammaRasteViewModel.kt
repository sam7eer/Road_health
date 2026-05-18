package com.nammaraste.health

import android.Manifest
import android.annotation.SuppressLint
import android.app.Application
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nammaraste.health.data.DamageReportEntity
import com.nammaraste.health.data.NammaRasteDatabase
import com.nammaraste.health.data.RoadEntity
import com.nammaraste.health.data.RoadRepository
import com.nammaraste.health.data.estimateChainageKm
import com.nammaraste.health.data.healthForRoad
import com.nammaraste.health.data.pointOnRoad
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

val availableDamageTypes = listOf(
    "Minor Crack",
    "Water Logging",
    "Clogged Drain",
    "Overloaded Truck Rut",
    "Pothole"
)

data class ReportDraft(
    val roadId: String = "",
    val damageType: String = availableDamageTypes.first(),
    val description: String = "",
    val latitude: Double? = null,
    val longitude: Double? = null,
    val photoUri: String? = null
)

data class DashboardMetrics(
    val talukaHealthScore: Int = 100,
    val activeReports: Int = 0,
    val urgentRoads: Int = 0,
    val warrantyRiskRoads: Int = 0,
    val bestMaintainedRoadName: String = "-"
)

data class NammaRasteUiState(
    val roads: List<RoadEntity> = emptyList(),
    val reports: List<DamageReportEntity> = emptyList(),
    val filteredRoads: List<RoadEntity> = emptyList(),
    val selectedRoad: RoadEntity? = null,
    val selectedReportRoad: RoadEntity? = null,
    val reportDraft: ReportDraft = ReportDraft(),
    val searchQuery: String = "",
    val damageTypes: List<String> = availableDamageTypes,
    val dashboard: DashboardMetrics = DashboardMetrics(),
    val lastSavedReportId: Long? = null,
    val isLoading: Boolean = true
)

class NammaRasteViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = RoadRepository(
        NammaRasteDatabase.getDatabase(application).roadDao()
    )

    private val searchQuery = MutableStateFlow("")
    private val selectedRoadId = MutableStateFlow<String?>(null)
    private val reportDraft = MutableStateFlow(ReportDraft())
    private val lastSavedReportId = MutableStateFlow<Long?>(null)

    private val roadState = combine(
        repository.roads,
        repository.reports,
        searchQuery,
        selectedRoadId,
        reportDraft
    ) { roads, reports, query, selectedId, draft ->
        val selectedRoad = roads.firstOrNull { it.id == selectedId } ?: roads.firstOrNull()
        val selectedReportRoad = roads.firstOrNull { it.id == draft.roadId } ?: selectedRoad
        val filtered = if (query.isBlank()) {
            roads
        } else {
            roads.filter { road ->
                road.name.contains(query, ignoreCase = true) ||
                    road.village.contains(query, ignoreCase = true) ||
                    road.contractorName.contains(query, ignoreCase = true)
            }
        }

        NammaRasteUiState(
            roads = roads,
            reports = reports,
            filteredRoads = filtered,
            selectedRoad = selectedRoad,
            selectedReportRoad = selectedReportRoad,
            reportDraft = draft,
            searchQuery = query,
            dashboard = dashboardMetrics(roads, reports),
            isLoading = false
        )
    }

    val uiState: StateFlow<NammaRasteUiState> = combine(
        roadState,
        lastSavedReportId
    ) { state, savedId ->
        state.copy(lastSavedReportId = savedId)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = NammaRasteUiState()
    )

    init {
        viewModelScope.launch {
            repository.seedIfEmpty()
        }
    }

    fun updateSearch(query: String) {
        searchQuery.value = query
    }

    fun selectRoad(roadId: String) {
        selectedRoadId.value = roadId
        reportDraft.update { draft ->
            if (draft.roadId.isBlank()) draft.copy(roadId = roadId) else draft
        }
    }

    fun selectReportRoad(roadId: String) {
        reportDraft.update { it.copy(roadId = roadId) }
    }

    fun updateDamageType(type: String) {
        reportDraft.update { it.copy(damageType = type) }
    }

    fun updateDescription(description: String) {
        reportDraft.update { it.copy(description = description) }
    }

    fun updatePhotoUri(photoUri: String?) {
        reportDraft.update { it.copy(photoUri = photoUri) }
    }

    fun clearSavedMessage() {
        lastSavedReportId.value = null
    }

    fun submitReport() {
        val state = uiState.value
        val road = state.selectedReportRoad ?: return
        val draft = state.reportDraft
        val latitude = draft.latitude ?: pointOnRoad(road, road.lengthKm / 2).first
        val longitude = draft.longitude ?: pointOnRoad(road, road.lengthKm / 2).second
        val report = DamageReportEntity(
            roadId = road.id,
            damageType = draft.damageType,
            description = draft.description.ifBlank { "Citizen report submitted from Namma-Raste Health." },
            latitude = latitude,
            longitude = longitude,
            chainageKm = estimateChainageKm(road, latitude, longitude),
            photoUri = draft.photoUri,
            createdAtMillis = System.currentTimeMillis(),
            aiSeverity = inferAiSeverity(draft.damageType, draft.description)
        )

        viewModelScope.launch {
            val savedId = repository.addReport(report)
            lastSavedReportId.value = savedId
            reportDraft.value = ReportDraft(roadId = road.id)
        }
    }

    @SuppressLint("MissingPermission")
    fun captureLocation(context: Context) {
        val state = uiState.value
        val road = state.selectedReportRoad ?: state.selectedRoad ?: return
        val hasFine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val location = if (hasFine || hasCoarse) findLastKnownLocation(context) else null
        val (latitude, longitude) = if (location != null) {
            location.latitude to location.longitude
        } else {
            val fraction = 0.15 + ((System.currentTimeMillis() / 137) % 70) / 100.0
            pointOnRoad(road, road.lengthKm * fraction.coerceIn(0.15, 0.85))
        }

        reportDraft.update {
            it.copy(
                roadId = road.id,
                latitude = latitude,
                longitude = longitude
            )
        }
    }

    @SuppressLint("MissingPermission")
    private fun findLastKnownLocation(context: Context): Location? {
        return try {
            val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
            listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
                .mapNotNull { provider ->
                    manager.getLastKnownLocation(provider)
                }
                .maxByOrNull { it.time }
        } catch (_: RuntimeException) {
            null
        } catch (_: SecurityException) {
            null
        }
    }

    private fun dashboardMetrics(
        roads: List<RoadEntity>,
        reports: List<DamageReportEntity>
    ): DashboardMetrics {
        if (roads.isEmpty()) return DashboardMetrics()
        val health = roads.associateWith { road -> healthForRoad(road, reports) }
        val average = health.values.map { it.score }.average().toInt()
        val todayEpochDay = LocalDate.now().toEpochDay()
        val warrantyRisk = roads.count { road ->
            val daysLeft = road.warrantyUntilEpochDay - todayEpochDay
            daysLeft in 0..365 && (health[road]?.openReports ?: 0) > 0
        }
        val bestRoad = health.maxByOrNull { it.value.score }?.key?.name ?: "-"
        return DashboardMetrics(
            talukaHealthScore = average,
            activeReports = reports.count { it.status != "Closed" },
            urgentRoads = health.values.count { it.score < 50 },
            warrantyRiskRoads = warrantyRisk,
            bestMaintainedRoadName = bestRoad
        )
    }

    private fun inferAiSeverity(type: String, description: String): String {
        val text = "$type $description".lowercase()
        return when {
            listOf("water", "clogged", "pothole", "overloaded", "truck", "deep").any { it in text } -> "High"
            listOf("widen", "rut", "edge", "crack").any { it in text } -> "Medium"
            else -> "Low"
        }
    }
}
