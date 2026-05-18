package com.nammaraste.health

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.nammaraste.health.data.DamageReportEntity
import com.nammaraste.health.data.HealthBand
import com.nammaraste.health.data.RoadEntity
import com.nammaraste.health.data.healthForRoad
import java.io.File
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale
import kotlin.math.max
import kotlin.math.min

class MainActivity : ComponentActivity() {
    private val viewModel: NammaRasteViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            NammaRasteTheme {
                NammaRasteApp(viewModel = viewModel)
            }
        }
    }
}

private data class AppTab(
    val label: String,
    val icon: ImageVector
)

private val tabs = listOf(
    AppTab("Dashboard", Icons.Filled.Home),
    AppTab("Directory", Icons.Filled.Search),
    AppTab("Report", Icons.Filled.Add),
    AppTab("Map", Icons.Filled.Map),
    AppTab("Success", Icons.Filled.Star)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NammaRasteApp(viewModel: NammaRasteViewModel) {
    val state by viewModel.uiState.collectAsState()
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.lastSavedReportId) {
        state.lastSavedReportId?.let { id ->
            snackbarHostState.showSnackbar("Report #$id saved with timestamp")
            viewModel.clearSavedMessage()
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Namma-Raste Health",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Magadi Taluka",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    AssistChip(
                        onClick = {},
                        label = { Text("${state.dashboard.talukaHealthScore}") },
                        leadingIcon = {
                            Icon(
                                Icons.Filled.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    )
                    Spacer(Modifier.width(8.dp))
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        bottomBar = {
            NavigationBar {
                tabs.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label, maxLines = 1) }
                    )
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
        ) {
            when {
                state.isLoading -> LoadingScreen()
                selectedTab == 0 -> DashboardScreen(
                    state = state,
                    onSelectRoad = {
                        viewModel.selectRoad(it)
                        selectedTab = 1
                    }
                )

                selectedTab == 1 -> DirectoryScreen(
                    state = state,
                    onSearch = viewModel::updateSearch,
                    onSelectRoad = viewModel::selectRoad
                )

                selectedTab == 2 -> ReportScreen(
                    state = state,
                    onSelectRoad = viewModel::selectReportRoad,
                    onDamageType = viewModel::updateDamageType,
                    onDescription = viewModel::updateDescription,
                    onCaptureLocation = viewModel::captureLocation,
                    onPhoto = viewModel::updatePhotoUri,
                    onSubmit = viewModel::submitReport
                )

                selectedTab == 3 -> MapScreen(
                    state = state,
                    onSelectRoad = viewModel::selectRoad
                )

                else -> SuccessScreen(
                    state = state,
                    onSelectRoad = viewModel::selectRoad
                )
            }
        }
    }
}

@Composable
private fun LoadingScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text("Loading road life-books...")
    }
}

@Composable
private fun DashboardScreen(
    state: NammaRasteUiState,
    onSelectRoad: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                KpiCard(
                    title = "Taluka Health",
                    value = "${state.dashboard.talukaHealthScore}%",
                    detail = "${state.roads.size} roads tracked",
                    modifier = Modifier.weight(1f)
                )
                KpiCard(
                    title = "Active Reports",
                    value = "${state.dashboard.activeReports}",
                    detail = "${state.dashboard.urgentRoads} urgent roads",
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                KpiCard(
                    title = "Warranty Risk",
                    value = "${state.dashboard.warrantyRiskRoads}",
                    detail = "Open issues near expiry",
                    modifier = Modifier.weight(1f)
                )
                KpiCard(
                    title = "Best Road",
                    value = state.dashboard.bestMaintainedRoadName.substringBefore(" "),
                    detail = state.dashboard.bestMaintainedRoadName,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            HealthMapPanel(
                roads = state.roads,
                reports = state.reports,
                title = "Taluka Road Health Map"
            )
        }
        item {
            SectionTitle("Priority Roads")
        }
        items(
            state.roads.sortedBy { healthForRoad(it, state.reports).score }.take(3),
            key = { it.id }
        ) { road ->
            RoadCard(
                road = road,
                reports = state.reports,
                selected = state.selectedRoad?.id == road.id,
                onClick = { onSelectRoad(road.id) }
            )
        }
    }
}

@Composable
private fun DirectoryScreen(
    state: NammaRasteUiState,
    onSearch: (String) -> Unit,
    onSelectRoad: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = onSearch,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Search road, village, contractor") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true
            )
        }
        item {
            state.selectedRoad?.let { road ->
                ContractorPanel(road = road, reports = state.reports)
            }
        }
        items(state.filteredRoads, key = { it.id }) { road ->
            RoadCard(
                road = road,
                reports = state.reports,
                selected = state.selectedRoad?.id == road.id,
                onClick = { onSelectRoad(road.id) }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReportScreen(
    state: NammaRasteUiState,
    onSelectRoad: (String) -> Unit,
    onDamageType: (String) -> Unit,
    onDescription: (String) -> Unit,
    onCaptureLocation: (Context) -> Unit,
    onPhoto: (String?) -> Unit,
    onSubmit: () -> Unit
) {
    val context = LocalContext.current
    var pendingPhotoUri by rememberSaveable { mutableStateOf<String?>(null) }
    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { saved ->
        if (saved) onPhoto(pendingPhotoUri)
    }
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            pendingPhotoUri?.let { cameraLauncher.launch(Uri.parse(it)) }
        }
    }
    val locationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        onCaptureLocation(context)
    }

    fun startCamera() {
        val uri = createDamagePhotoUri(context)
        pendingPhotoUri = uri.toString()
        val hasCameraPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        if (hasCameraPermission) {
            cameraLauncher.launch(uri)
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    fun startLocationCapture() {
        val hasFine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (hasFine || hasCoarse) {
            onCaptureLocation(context)
        } else {
            locationLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionTitle("Damage Report")
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.roads, key = { it.id }) { road ->
                    FilterChip(
                        selected = state.selectedReportRoad?.id == road.id,
                        onClick = { onSelectRoad(road.id) },
                        label = {
                            Text(
                                road.name.substringBefore(" PMGSY"),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    )
                }
            }
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.damageTypes) { type ->
                    FilterChip(
                        selected = state.reportDraft.damageType == type,
                        onClick = { onDamageType(type) },
                        label = { Text(type) }
                    )
                }
            }
        }
        item {
            OutlinedTextField(
                value = state.reportDraft.description,
                onValueChange = onDescription,
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                label = { Text("Damage notes") }
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = ::startLocationCapture,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.MyLocation, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("GPS")
                }
                OutlinedButton(
                    onClick = ::startCamera,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.CameraAlt, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Photo")
                }
            }
        }
        item {
            ReportCapturePanel(state)
        }
        item {
            Button(
                onClick = onSubmit,
                enabled = state.selectedReportRoad != null,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Icon(Icons.Filled.Save, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Submit Timestamped Report")
            }
        }
        item {
            SectionTitle("Recent Reports")
        }
        items(
            state.reports.filter { it.roadId == state.selectedReportRoad?.id }.take(5),
            key = { it.id }
        ) { report ->
            ReportRow(report = report)
        }
    }
}

@Composable
private fun MapScreen(
    state: NammaRasteUiState,
    onSelectRoad: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            HealthMapPanel(
                roads = state.roads,
                reports = state.reports,
                title = "Road Segment Status"
            )
        }
        item {
            SectionTitle("Segments")
        }
        items(state.roads, key = { it.id }) { road ->
            RoadCard(
                road = road,
                reports = state.reports,
                selected = state.selectedRoad?.id == road.id,
                onClick = { onSelectRoad(road.id) }
            )
        }
    }
}

@Composable
private fun SuccessScreen(
    state: NammaRasteUiState,
    onSelectRoad: (String) -> Unit
) {
    val bestRoads = state.roads.sortedByDescending { healthForRoad(it, state.reports).score }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionTitle("Best Maintained Roads")
        }
        items(bestRoads, key = { it.id }) { road ->
            RoadCard(
                road = road,
                reports = state.reports,
                selected = state.selectedRoad?.id == road.id,
                onClick = { onSelectRoad(road.id) },
                showRanking = true,
                ranking = bestRoads.indexOf(road) + 1
            )
        }
    }
}

@Composable
private fun KpiCard(
    title: String,
    value: String,
    detail: String,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        modifier = modifier,
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = detail,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = 2.dp)
    )
}

@Composable
private fun ContractorPanel(
    road: RoadEntity,
    reports: List<DamageReportEntity>
) {
    val health = healthForRoad(road, reports)
    ElevatedCard(
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        road.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "${road.village}, ${road.taluka}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                HealthBadge(health.band, health.riskLabel)
            }
            MetricLine("Contractor", road.contractorName)
            MetricLine("Warranty", "${formatEpochDay(road.warrantyUntilEpochDay)} - ${warrantyText(road)}")
            MetricLine("Expected load", "${road.expectedDailyTonnes} tonnes/day")
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Filled.Phone,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(road.contractorPhone, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun RoadCard(
    road: RoadEntity,
    reports: List<DamageReportEntity>,
    selected: Boolean,
    onClick: () -> Unit,
    showRanking: Boolean = false,
    ranking: Int = 0
) {
    val health = healthForRoad(road, reports)
    ElevatedCard(
        onClick = onClick,
        colors = CardDefaults.elevatedCardColors(
            containerColor = if (selected) Color(0xFFE7F2EF) else MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (showRanking) {
                            Text(
                                "#$ranking",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.width(8.dp))
                        }
                        Text(
                            road.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        "${road.village} - ${road.lengthKm} km",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                HealthBadge(health.band, "${health.score}%")
            }
            LinearProgressIndicator(
                progress = { health.score / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(8.dp)),
                color = bandColor(health.band),
                trackColor = Color(0xFFE6ECE8)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                InfoPill("${health.openReports} open")
                InfoPill("${health.densestOneKmReports}/km")
                InfoPill(warrantyText(road))
            }
            Text(
                road.contractorName,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun HealthMapPanel(
    roads: List<RoadEntity>,
    reports: List<DamageReportEntity>,
    title: String
) {
    ElevatedCard(
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LegendDot("Good", Color(0xFF23855F))
                    LegendDot("Risk", Color(0xFFD28B19))
                    LegendDot("Urgent", Color(0xFFC73D33))
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.6f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFFF0F5F1))
            ) {
                RoadHealthCanvas(
                    roads = roads,
                    reports = reports,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
private fun RoadHealthCanvas(
    roads: List<RoadEntity>,
    reports: List<DamageReportEntity>,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.padding(18.dp)) {
        if (roads.isEmpty()) return@Canvas
        val minLat = roads.minOf { min(it.startLat, it.endLat) } - 0.01
        val maxLat = roads.maxOf { max(it.startLat, it.endLat) } + 0.01
        val minLng = roads.minOf { min(it.startLng, it.endLng) } - 0.01
        val maxLng = roads.maxOf { max(it.startLng, it.endLng) } + 0.01
        val latRange = (maxLat - minLat).takeIf { it > 0 } ?: 1.0
        val lngRange = (maxLng - minLng).takeIf { it > 0 } ?: 1.0

        fun project(latitude: Double, longitude: Double): Offset {
            val x = ((longitude - minLng) / lngRange).toFloat() * size.width
            val y = (1f - ((latitude - minLat) / latRange).toFloat()) * size.height
            return Offset(x, y)
        }

        roads.forEach { road ->
            val start = project(road.startLat, road.startLng)
            val end = project(road.endLat, road.endLng)
            val health = healthForRoad(road, reports)
            drawLine(
                color = Color(0xFFD9E1DC),
                start = start,
                end = end,
                strokeWidth = 24f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = bandColor(health.band),
                start = start,
                end = end,
                strokeWidth = 14f,
                cap = StrokeCap.Round
            )
        }

        reports.forEach { report ->
            drawCircle(
                color = severityColor(report.aiSeverity),
                radius = 8f,
                center = project(report.latitude, report.longitude)
            )
        }
    }
}

@Composable
private fun ReportCapturePanel(state: NammaRasteUiState) {
    val draft = state.reportDraft
    ElevatedCard(
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                InfoPill("Timestamp ${formatDateTime(System.currentTimeMillis())}")
                InfoPill("AI ${inferDraftSeverity(draft.damageType, draft.description)}")
            }
            MetricLine(
                label = "Road",
                value = state.selectedReportRoad?.name ?: "Select road"
            )
            MetricLine(
                label = "GPS",
                value = if (draft.latitude != null && draft.longitude != null) {
                    "%.5f, %.5f".format(Locale.getDefault(), draft.latitude, draft.longitude)
                } else {
                    "Waiting"
                }
            )
            PhotoPreview(photoUri = draft.photoUri)
        }
    }
}

@Composable
private fun PhotoPreview(photoUri: String?) {
    if (photoUri == null) return
    val context = LocalContext.current
    val bitmap = remember(photoUri) {
        runCatching {
            context.contentResolver.openInputStream(Uri.parse(photoUri)).use { stream ->
                BitmapFactory.decodeStream(stream)
            }
        }.getOrNull()
    }
    if (bitmap != null) {
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = "Captured road damage",
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .clip(RoundedCornerShape(8.dp)),
            contentScale = ContentScale.Crop
        )
    }
}

@Composable
private fun ReportRow(report: DamageReportEntity) {
    ElevatedCard(
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(report.damageType, fontWeight = FontWeight.Bold)
                HealthBadge(
                    band = when (report.aiSeverity) {
                        "High" -> HealthBand.Red
                        "Medium" -> HealthBand.Amber
                        else -> HealthBand.Green
                    },
                    text = report.aiSeverity
                )
            }
            Text(
                report.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                InfoPill("Km %.2f".format(Locale.getDefault(), report.chainageKm))
                InfoPill(formatDateTime(report.createdAtMillis))
                InfoPill(report.status)
            }
        }
    }
}

@Composable
private fun MetricLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(start = 16.dp)
        )
    }
}

@Composable
private fun HealthBadge(band: HealthBand, text: String) {
    Surface(
        color = bandColor(band).copy(alpha = 0.12f),
        contentColor = bandColor(band),
        shape = RoundedCornerShape(50)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (band == HealthBand.Green) Icons.Filled.CheckCircle else Icons.Filled.Warning,
                contentDescription = null,
                modifier = Modifier.size(15.dp)
            )
            Spacer(Modifier.width(5.dp))
            Text(text, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun InfoPill(text: String) {
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        shape = RoundedCornerShape(50)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(color)
        )
        Spacer(Modifier.width(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}

private fun createDamagePhotoUri(context: Context): Uri {
    val directory = File(context.cacheDir, "damage_photos").apply { mkdirs() }
    val file = File.createTempFile("damage_", ".jpg", directory)
    return FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        file
    )
}

private fun bandColor(band: HealthBand): Color {
    return when (band) {
        HealthBand.Green -> Color(0xFF23855F)
        HealthBand.Amber -> Color(0xFFD28B19)
        HealthBand.Red -> Color(0xFFC73D33)
    }
}

private fun severityColor(severity: String): Color {
    return when (severity) {
        "High" -> Color(0xFFC73D33)
        "Medium" -> Color(0xFFD28B19)
        else -> Color(0xFF23855F)
    }
}

private fun warrantyText(road: RoadEntity): String {
    val days = road.warrantyUntilEpochDay - LocalDate.now().toEpochDay()
    return when {
        days < 0 -> "Expired"
        days < 365 -> "${days / 30} mo left"
        else -> "${days / 365} yr left"
    }
}

private fun formatEpochDay(epochDay: Long): String {
    return LocalDate.ofEpochDay(epochDay)
        .format(DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.getDefault()))
}

private fun formatDateTime(millis: Long): String {
    return SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault()).format(Date(millis))
}

private fun inferDraftSeverity(type: String, description: String): String {
    val text = "$type $description".lowercase()
    return when {
        listOf("water", "clogged", "pothole", "overloaded", "truck", "deep").any { it in text } -> "High"
        listOf("widen", "rut", "edge", "crack").any { it in text } -> "Medium"
        else -> "Low"
    }
}

@Composable
private fun NammaRasteTheme(content: @Composable () -> Unit) {
    val colors = lightColorScheme(
        primary = Color(0xFF1F6B59),
        onPrimary = Color.White,
        secondary = Color(0xFF6F593A),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFECE1CF),
        onSecondaryContainer = Color(0xFF241A0D),
        tertiary = Color(0xFF2E5E8F),
        background = Color(0xFFF7FAF8),
        surface = Color.White,
        surfaceVariant = Color(0xFFE0E8E3),
        error = Color(0xFFB3261E)
    )
    MaterialTheme(
        colorScheme = colors,
        content = content
    )
}
