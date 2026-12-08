package com.harmanibike.bikedesigner

import android.os.Bundle
import android.app.Activity
import android.view.View
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.platform.LocalContext
import android.widget.Toast
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF17212B)
private val Panel = Color(0xFF202C38)
private val Accent = Color(0xFF55C58A)
private val Muted = Color(0xFF9AA8B5)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme(colorScheme = darkColorScheme(
            primary = Accent, background = Ink, surface = Panel
        )) { DesignerHome() } }
    }
}

@Composable
private fun DesignerHome() {
    // Geometry parameters are shared with the dedicated CAD frame solver.
    var activeTab by remember { mutableStateOf("Frame") }
    var blueprintMode by remember { mutableStateOf("3D") }
    var workspaceMode by remember { mutableStateOf("3D Model") }
    var sketchEntities by remember { mutableStateOf(emptyList<SketchEntity>()) }
    var projectName by remember { mutableStateOf("Untitled bicycle") }
    var topTube by remember { mutableFloatStateOf(560f) }
    var seatTube by remember { mutableFloatStateOf(480f) }
    var wheelbase by remember { mutableFloatStateOf(1050f) }
    var chainstay by remember { mutableFloatStateOf(430f) }
    var headTube by remember { mutableFloatStateOf(160f) }
    var bbDrop by remember { mutableFloatStateOf(70f) }
    var seatAngle by remember { mutableFloatStateOf(73f) }
    var headAngle by remember { mutableFloatStateOf(73f) }
    var tubeDiameter by remember { mutableFloatStateOf(32f) }
    var wheelDiameter by remember { mutableFloatStateOf(700f) }
    var tireWidth by remember { mutableFloatStateOf(35f) }
    var forkRake by remember { mutableFloatStateOf(45f) }
    var handlebarWidth by remember { mutableFloatStateOf(720f) }
    var stemLength by remember { mutableFloatStateOf(90f) }
    var crankLength by remember { mutableFloatStateOf(170f) }
    var chainringTeeth by remember { mutableFloatStateOf(42f) }
    var brakeRotor by remember { mutableFloatStateOf(160f) }
    var frameMaterial by remember { mutableStateOf("Aluminum") }
    var materialMenu by remember { mutableStateOf(false) }
    var menuExpanded by remember { mutableStateOf(false) }
    var showProjectManager by remember { mutableStateOf(false) }
    var isPreviewFullScreen by remember { mutableStateOf(false) }
    var previewViewMode by remember { mutableStateOf("3D") }
    var previewSurface by remember { mutableStateOf<BikeGLSurfaceView?>(null) }
    var currentProjectId by remember { mutableStateOf("") }
    var projectIds by remember { mutableStateOf(emptyList<String>()) }
    val context = LocalContext.current
    val preferences = remember(context) { context.getSharedPreferences("bike_designer_projects", android.content.Context.MODE_PRIVATE) }

    fun projectSnapshot() = org.json.JSONObject().apply {
        put("sketchCoordinateVersion", 2)
        put("name", projectName); put("topTube", topTube); put("seatTube", seatTube)
        put("wheelbase", wheelbase); put("chainstay", chainstay); put("headTube", headTube); put("bbDrop", bbDrop)
        put("seatAngle", seatAngle); put("headAngle", headAngle)
        put("tubeDiameter", tubeDiameter); put("wheelDiameter", wheelDiameter); put("tireWidth", tireWidth)
        put("forkRake", forkRake); put("handlebarWidth", handlebarWidth); put("stemLength", stemLength)
        put("crankLength", crankLength); put("chainringTeeth", chainringTeeth)
        put("brakeRotor", brakeRotor); put("frameMaterial", frameMaterial)
        put("sketchEntities", org.json.JSONArray().apply {
            sketchEntities.forEach { e ->
                put(org.json.JSONObject().apply {
                    put("type", e.type); put("x1", e.x1); put("y1", e.y1)
                    put("x2", e.x2); put("y2", e.y2)
                })
            }
        })
    }
    fun refreshProjects() {
        projectIds = preferences.getStringSet("project_ids", emptySet())?.toList()?.sorted() ?: emptyList()
    }
    fun saveProject(id: String) {
        preferences.edit().putString("project_$id", projectSnapshot().toString())
            .putStringSet("project_ids", (preferences.getStringSet("project_ids", emptySet()) ?: emptySet()) + id)
            .putBoolean("has_project", true).putString("project_name", projectName).apply()
        currentProjectId = id
        refreshProjects()
        Toast.makeText(context, "Project saved offline", Toast.LENGTH_SHORT).show()
    }
    fun loadProject(id: String) {
        val p = org.json.JSONObject(preferences.getString("project_$id", "{}") ?: "{}")
        projectName = p.optString("name", "Untitled bicycle")
        topTube = p.optDouble("topTube", 560.0).toFloat()
        seatTube = p.optDouble("seatTube", 480.0).toFloat()
        wheelbase = p.optDouble("wheelbase", 1050.0).toFloat()
        chainstay = p.optDouble("chainstay", 430.0).toFloat()
        headTube = p.optDouble("headTube", 160.0).toFloat()
        bbDrop = p.optDouble("bbDrop", 70.0).toFloat()
        seatAngle = p.optDouble("seatAngle", 73.0).toFloat()
        headAngle = p.optDouble("headAngle", 73.0).toFloat()
        tubeDiameter = p.optDouble("tubeDiameter", 32.0).toFloat()
        wheelDiameter = p.optDouble("wheelDiameter", 700.0).toFloat()
        tireWidth = p.optDouble("tireWidth", 35.0).toFloat()
        forkRake = p.optDouble("forkRake", 45.0).toFloat()
        handlebarWidth = p.optDouble("handlebarWidth", 720.0).toFloat()
        stemLength = p.optDouble("stemLength", 90.0).toFloat()
        crankLength = p.optDouble("crankLength", 170.0).toFloat()
        chainringTeeth = p.optDouble("chainringTeeth", 42.0).toFloat()
        brakeRotor = p.optDouble("brakeRotor", 160.0).toFloat()
        frameMaterial = p.optString("frameMaterial", "Aluminum")
        val savedSketch = p.optJSONArray("sketchEntities")
        val sketchVersion = p.optInt("sketchCoordinateVersion", 1)
        sketchEntities = if (savedSketch == null) emptyList() else
            (0 until savedSketch.length()).mapNotNull { index ->
                runCatching {
                    val e = savedSketch.getJSONObject(index)
                    val x1 = e.optDouble("x1").toFloat()
                    val y1 = e.optDouble("y1").toFloat()
                    val x2 = e.optDouble("x2").toFloat()
                    val y2 = e.optDouble("y2").toFloat()
                    if (sketchVersion < 2) SketchEntity(e.optString("type", "Line"),
                        x1 * 1200f, y1 * 800f, x2 * 1200f, y2 * 800f)
                    else SketchEntity(e.optString("type", "Line"), x1, y1, x2, y2)
                }.getOrNull()
            }
        currentProjectId = id
        Toast.makeText(context, "Project opened", Toast.LENGTH_SHORT).show()
    }
    LaunchedEffect(preferences) {
        if (preferences.getBoolean("has_project", false)) {
            projectName = preferences.getString("project_name", projectName) ?: projectName
            topTube = preferences.getFloat("top_tube", topTube)
            seatTube = preferences.getFloat("seat_tube", seatTube)
            wheelbase = preferences.getFloat("wheelbase", wheelbase)
            chainstay = preferences.getFloat("chainstay", chainstay)
            headTube = preferences.getFloat("head_tube", headTube)
            bbDrop = preferences.getFloat("bb_drop", bbDrop)
            seatAngle = preferences.getFloat("seat_angle", seatAngle)
            headAngle = preferences.getFloat("head_angle", headAngle)
            tubeDiameter = preferences.getFloat("tube_diameter", tubeDiameter)
            wheelDiameter = preferences.getFloat("wheel_diameter", wheelDiameter)
            tireWidth = preferences.getFloat("tire_width", tireWidth)
            forkRake = preferences.getFloat("fork_rake", forkRake)
            handlebarWidth = preferences.getFloat("handlebar_width", handlebarWidth)
            stemLength = preferences.getFloat("stem_length", stemLength)
            crankLength = preferences.getFloat("crank_length", crankLength)
            chainringTeeth = preferences.getFloat("chainring_teeth", chainringTeeth)
            brakeRotor = preferences.getFloat("brake_rotor", brakeRotor)
            frameMaterial = preferences.getString("frame_material", frameMaterial) ?: frameMaterial
            // Migrate the legacy single-project save into the multi-project library once.
            val existingIds = preferences.getStringSet("project_ids", emptySet()) ?: emptySet()
            if (existingIds.isEmpty()) {
                val migratedId = java.util.UUID.randomUUID().toString()
                preferences.edit()
                    .putString("project_$migratedId", projectSnapshot().toString())
                    .putStringSet("project_ids", setOf(migratedId))
                    .apply()
                currentProjectId = migratedId
                refreshProjects()
            }
        }
    }
    DisposableEffect(isPreviewFullScreen) {
        val activity = context as? Activity
        val decor = activity?.window?.decorView
        if (isPreviewFullScreen) {
            decor?.systemUiVisibility = (
                View.SYSTEM_UI_FLAG_FULLSCREEN or
                View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
                View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
                View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
            )
        } else {
            decor?.systemUiVisibility = View.SYSTEM_UI_FLAG_VISIBLE
        }
        onDispose {
            decor?.systemUiVisibility = View.SYSTEM_UI_FLAG_VISIBLE
        }
    }

    Surface(Modifier.fillMaxSize(), color = Ink) {
        if (isPreviewFullScreen) {
            Box(Modifier.fillMaxSize().background(Color(0xFF080D12))) {
                AndroidView(
                    factory = { ctx -> BikeGLSurfaceView(ctx).also { previewSurface = it } },
                    update = { view ->
                        view.setDimensions(topTube, seatTube, wheelbase, seatAngle, headAngle,
                            tubeDiameter, frameMaterial, wheelDiameter, tireWidth, forkRake,
                            handlebarWidth, stemLength, crankLength, chainringTeeth, brakeRotor,
                            chainstay, headTube, bbDrop)
                        view.setViewMode(previewViewMode)
                    },
                    modifier = Modifier.fillMaxSize()
                )
                Surface(
                    onClick = { isPreviewFullScreen = false },
                    color = Color(0xCC17212B),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.align(Alignment.TopEnd).padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.FullscreenExit, null, tint = Color.White)
                        Spacer(Modifier.width(7.dp))
                        Text("Keluar preview", color = Color.White, fontSize = 12.sp)
                    }
                }
                Column(
                    modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf("3D", "Side", "Front", "Top").forEach { mode ->
                            Surface(
                                onClick = { previewViewMode = mode },
                                color = if (previewViewMode == mode) Accent else Color(0xDD17212B),
                                shape = RoundedCornerShape(9.dp),
                                modifier = Modifier.padding(horizontal = 3.dp)
                            ) {
                                Text(mode, color = if (previewViewMode == mode) Ink else Color.White,
                                    fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 15.dp, vertical = 10.dp))
                            }
                        }
                        Surface(
                            onClick = { previewSurface?.resetCamera() },
                            color = Color(0xDD17212B),
                            shape = RoundedCornerShape(9.dp),
                            modifier = Modifier.padding(start = 5.dp)
                        ) {
                            Icon(Icons.Default.CenterFocusStrong, "Reset camera", tint = Color.White,
                                modifier = Modifier.padding(10.dp).size(18.dp))
                        }
                    }
                    Surface(
                        color = Color(0xAA111A22),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("DRAG: PUTAR MODEL   •   PINCH: ZOOM",
                            color = Accent, fontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp))
                    }
                }
            }
        } else {
        Column(Modifier.fillMaxSize().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.DirectionsBike, null, tint = Accent, modifier = Modifier.size(30.dp))
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("TATA BIKE DESIGNER", color = Color.White, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                    Text("3D Bicycle CAD Studio", color = Muted, fontSize = 12.sp)
                }
                IconButton(onClick = {
                    saveProject(if (currentProjectId.isBlank()) java.util.UUID.randomUUID().toString() else currentProjectId)
                }) { Icon(Icons.Default.Save, "Save project", tint = Color.White) }
                Box {
                    IconButton(onClick = { menuExpanded = true }) {
                        Icon(Icons.Default.MoreVert, "Project menu", tint = Color.White)
                    }
                    DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                        DropdownMenuItem(text = { Text("Project manager") }, onClick = {
                            refreshProjects(); showProjectManager = true; menuExpanded = false
                        })
                        DropdownMenuItem(text = { Text("New blank project") }, onClick = {
                            currentProjectId = ""; projectName = "Untitled bicycle"
                            topTube = 560f; seatTube = 480f; wheelbase = 1050f
                            chainstay = 430f; headTube = 160f; bbDrop = 70f
                            seatAngle = 73f; headAngle = 73f; tubeDiameter = 32f
                            wheelDiameter = 700f; tireWidth = 35f; forkRake = 45f
                            handlebarWidth = 720f; stemLength = 90f; crankLength = 170f
                            chainringTeeth = 42f; brakeRotor = 160f; frameMaterial = "Aluminum"
                            menuExpanded = false
                        })
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
            OutlinedTextField(
                value = projectName, onValueChange = { projectName = it },
                label = { Text("Project name") }, singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                    focusedBorderColor = Accent, unfocusedBorderColor = Muted,
                    focusedLabelColor = Accent, unfocusedLabelColor = Muted
                )
            )
            Spacer(Modifier.height(14.dp))
            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(Modifier.weight(1f)) {
                    Text("WORKSPACE", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Box(
                        Modifier.weight(1f).fillMaxWidth()
                            .background(Color(0xFF111A22), RoundedCornerShape(14.dp))
                    ) {
                        if (workspaceMode == "Sketch 2D") {
                            SketchWorkspace(
                                entities = sketchEntities,
                                onEntitiesChange = { sketchEntities = it },
                                modifier = Modifier.fillMaxSize(),
                                topTubeMm = topTube,
                                seatTubeMm = seatTube,
                                wheelbaseMm = wheelbase,
                                seatAngleDeg = seatAngle,
                                headAngleDeg = headAngle,
                                wheelDiameterMm = wheelDiameter,
                                tubeDiameterMm = tubeDiameter,
                                crankLengthMm = crankLength,
                                forkRakeMm = forkRake,
                                chainstayMm = chainstay,
                                headTubeMm = headTube,
                                bbDropMm = bbDrop,
                                chainringTeeth = chainringTeeth
                            )
                        } else {
                            AndroidView(
                                factory = { context -> BikeGLSurfaceView(context) },
                                update = { view ->
                                    view.setDimensions(topTube, seatTube, wheelbase, seatAngle, headAngle, tubeDiameter, frameMaterial, wheelDiameter, tireWidth, forkRake, handlebarWidth, stemLength, crankLength, chainringTeeth, brakeRotor, chainstay, headTube, bbDrop)
                                    view.setViewMode(blueprintMode)
                                },
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        if (blueprintMode != "3D") {
                            Column(
                                modifier = Modifier.align(Alignment.BottomStart)
                                    .padding(10.dp)
                                    .background(Color(0xCC111A22), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text("DIMENSION • mm / degree", color = Accent, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                when (blueprintMode) {
                                    "Side" -> {
                                        Text("Wheelbase  ${wheelbase.toInt()} mm", color = Color.White, fontSize = 11.sp)
                                        Text("Top tube  ${topTube.toInt()} mm", color = Color.White, fontSize = 11.sp)
                                        Text("Chainstay  ${chainstay.toInt()} mm", color = Color.White, fontSize = 11.sp)
                                        Text("Head tube  ${headTube.toInt()} mm", color = Color.White, fontSize = 11.sp)
                                        Text("BB drop  ${bbDrop.toInt()} mm", color = Color.White, fontSize = 11.sp)
                                        Text("Wheel Ø  ${wheelDiameter.toInt()} mm", color = Color.White, fontSize = 11.sp)
                                        Text("Tire width  ${tireWidth.toInt()} mm", color = Color.White, fontSize = 11.sp)
                                    }
                                    "Front" -> {
                                        Text("Wheel Ø  ${wheelDiameter.toInt()} mm", color = Color.White, fontSize = 11.sp)
                                        Text("Tire width  ${tireWidth.toInt()} mm", color = Color.White, fontSize = 11.sp)
                                        Text("Handlebar  ${handlebarWidth.toInt()} mm", color = Color.White, fontSize = 11.sp)
                                    }
                                    "Top" -> {
                                        Text("Top tube  ${topTube.toInt()} mm", color = Color.White, fontSize = 11.sp)
                                        Text("Stem  ${stemLength.toInt()} mm", color = Color.White, fontSize = 11.sp)
                                        Text("Handlebar  ${handlebarWidth.toInt()} mm", color = Color.White, fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                        Surface(
                            onClick = { isPreviewFullScreen = true },
                            color = Color(0xCC17212B),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Fullscreen, null, tint = Color.White,
                                    modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("Preview", color = Color.White, fontSize = 10.sp)
                            }
                        }
                        Surface(
                            color = Color(0xAA111A22),
                            shape = RoundedCornerShape(bottomEnd = 9.dp),
                            modifier = Modifier.align(Alignment.TopStart)
                        ) {
                            Text("3D MODEL  ·  DRAG TO ORBIT  ·  PINCH TO ZOOM",
                                color = Accent, fontSize = 9.sp,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp))
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("3D", "Side", "Front", "Top", "Sketch 2D").forEach { mode ->
                            val selected = if (mode == "Sketch 2D") workspaceMode == mode else workspaceMode == "3D Model" && blueprintMode == mode
                            FilledTonalButton(onClick = {
                                if (mode == "Sketch 2D") workspaceMode = mode
                                else { workspaceMode = "3D Model"; blueprintMode = mode }
                            },
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = if (selected) Color(0xFF28543F) else Panel,
                                    contentColor = if (selected) Accent else Color.White
                                ), contentPadding = PaddingValues(horizontal = 10.dp, vertical = 5.dp)) {
                                Text(mode, fontSize = 10.sp)
                            }
                        }
                    }
                    Spacer(Modifier.height(5.dp))
                    Text(if (workspaceMode == "Sketch 2D") "2D SKETCH  •  LINE / CIRCLE / ERASE" else when (blueprintMode) {
                        "Side" -> "SIDE ELEVATION  •  TOP TUBE " + topTube.toInt() + " mm  •  WHEELBASE " + wheelbase.toInt() + " mm"
                        "Front" -> "FRONT ELEVATION  •  FRAME TUBE Ø " + tubeDiameter.toInt() + " mm"
                        "Top" -> "TOP PLAN  •  SEAT ANGLE " + seatAngle.toInt() + "°  •  HEAD ANGLE " + headAngle.toInt() + "°"
                        else -> "3D MODEL  •  DRAG TO ORBIT  •  PINCH TO ZOOM"
                    }, color = Accent, fontSize = 9.sp)
                }
                Column(Modifier.width(112.dp)) {
                    Text("DESIGN", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    listOf("Frame", "Wheels", "Fork", "Cockpit", "Drivetrain", "Brakes").forEach { item ->
                        val selected = activeTab == item
                        Surface(
                            onClick = { activeTab = item },
                            color = if (selected) Color(0xFF254C3B) else Panel,
                            shape = RoundedCornerShape(9.dp),
                            modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)
                        ) {
                            Text(item, color = if (selected) Accent else Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
                                fontSize = 12.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Text("PARAMETERS  ·  $activeTab", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ParameterCard("Top tube", topTube.toInt().toString() + " mm", Modifier.weight(1f))
                ParameterCard("Seat tube", seatTube.toInt().toString() + " mm", Modifier.weight(1f))
                ParameterCard("Wheelbase", wheelbase.toInt().toString() + " mm", Modifier.weight(1f))
            }
            when (activeTab) {
                "Frame" -> {
                    CompactDimensionSlider("Top tube", topTube, 480f..640f) { topTube = it }
                    CompactDimensionSlider("Seat tube", seatTube, 400f..560f) { seatTube = it }
                    CompactDimensionSlider("Wheelbase", wheelbase, 900f..1200f) { wheelbase = it }
                    CompactDimensionSlider("Chainstay", chainstay, 390f..470f) { chainstay = it }
                    CompactDimensionSlider("Head tube", headTube, 100f..220f) { headTube = it }
                    CompactDimensionSlider("BB drop", bbDrop, 50f..90f) { bbDrop = it }
                    CompactDimensionSlider("Seat angle", seatAngle, 68f..78f, "°") { seatAngle = it }
                    CompactDimensionSlider("Head angle", headAngle, 68f..78f, "°") { headAngle = it }
                    CompactDimensionSlider("Tube Ø", tubeDiameter, 25f..45f) { tubeDiameter = it }
                }
                "Wheels" -> {
                    CompactDimensionSlider("Wheel Ø", wheelDiameter, 600f..740f, " mm") { wheelDiameter = it }
                    CompactDimensionSlider("Tire width", tireWidth, 20f..65f, " mm") { tireWidth = it }
                }
                "Fork" -> CompactDimensionSlider("Fork rake", forkRake, 35f..65f) { forkRake = it }
                "Cockpit" -> {
                    CompactDimensionSlider("Handlebar width", handlebarWidth, 600f..820f) { handlebarWidth = it }
                    CompactDimensionSlider("Stem length", stemLength, 40f..140f) { stemLength = it }
                }
                "Drivetrain" -> {
                    CompactDimensionSlider("Crank length", crankLength, 150f..180f) { crankLength = it }
                    CompactDimensionSlider("Chainring teeth", chainringTeeth, 30f..54f, "T") { chainringTeeth = it }
                }
                "Brakes" -> CompactDimensionSlider("Rotor diameter", brakeRotor, 140f..203f) { brakeRotor = it }
            }
            Box {
                OutlinedButton(onClick = { materialMenu = true }) {
                    Text("Frame material: $frameMaterial", color = Accent, fontSize = 11.sp)
                }
                DropdownMenu(expanded = materialMenu, onDismissRequest = { materialMenu = false }) {
                    listOf("Hi-ten steel", "Chromoly", "Aluminum", "Carbon fiber", "Titanium").forEach { material ->
                        DropdownMenuItem(text = { Text(material) }, onClick = {
                            frameMaterial = material
                            materialMenu = false
                        })
                    }
                }
            }

            if (showProjectManager) {
                AlertDialog(
                    onDismissRequest = { showProjectManager = false },
                    title = { Text("Project manager") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (projectIds.isEmpty()) Text("Belum ada proyek tersimpan. Simpan desain pertama dengan tombol Save.")
                            projectIds.forEach { id ->
                                val savedName = runCatching {
                                    org.json.JSONObject(preferences.getString("project_$id", "{}") ?: "{}").optString("name", "Untitled bicycle")
                                }.getOrDefault("Untitled bicycle")
                                Surface(color = Panel, shape = RoundedCornerShape(8.dp)) {
                                    Column(Modifier.fillMaxWidth().padding(8.dp)) {
                                        Text(savedName, color = Color.White, fontWeight = FontWeight.SemiBold)
                                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            TextButton(onClick = { loadProject(id); showProjectManager = false }) { Text("Open") }
                                            TextButton(onClick = {
                                                val newId = java.util.UUID.randomUUID().toString()
                                                val copy = org.json.JSONObject(preferences.getString("project_$id", "{}") ?: "{}")
                                                copy.put("name", copy.optString("name", "Bicycle") + " Copy")
                                                preferences.edit().putString("project_$newId", copy.toString())
                                                    .putStringSet("project_ids", (preferences.getStringSet("project_ids", emptySet()) ?: emptySet()) + newId).apply()
                                                refreshProjects()
                                            }) { Text("Duplicate") }
                                            TextButton(onClick = {
                                                val ids = (preferences.getStringSet("project_ids", emptySet()) ?: emptySet()) - id
                                                preferences.edit().remove("project_$id").putStringSet("project_ids", ids).apply()
                                                if (currentProjectId == id) currentProjectId = ""
                                                refreshProjects()
                                            }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
                                        }
                                    }
                                }
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            saveProject(if (currentProjectId.isBlank()) java.util.UUID.randomUUID().toString() else currentProjectId)
                            showProjectManager = false
                        }) { Text("Save current") }
                    },
                    dismissButton = { TextButton(onClick = { showProjectManager = false }) { Text("Close") } }
                )
            }
            Spacer(Modifier.height(4.dp))
            Text("Offline-first • Metric units • Project v0.1.0", color = Muted, fontSize = 10.sp)
        }
        }
    }
}

@Composable
private fun ToolButton(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    FilledTonalButton(onClick = onClick, contentPadding = PaddingValues(horizontal = 9.dp, vertical = 6.dp)) {
        Icon(icon, null, modifier = Modifier.size(15.dp))
        Spacer(Modifier.width(4.dp))
        Text(label, fontSize = 10.sp)
    }
}

@Composable
private fun ParameterCard(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(modifier, color = Panel, shape = RoundedCornerShape(9.dp)) {
        Column(Modifier.padding(10.dp)) {
            Text(label, color = Muted, fontSize = 10.sp)
            Text(value, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
        }
    }
}

@Composable
private fun CompactDimensionSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    unit: String = " mm",
    onValueChange: (Float) -> Unit
) {
    var showExactEditor by remember(label) { mutableStateOf(false) }
    var exactValue by remember(label, value) { mutableStateOf(value.toString()) }
    var exactError by remember(label) { mutableStateOf<String?>(null) }

    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().height(34.dp)) {
        Text(label, color = Muted, fontSize = 10.sp, modifier = Modifier.width(76.dp))
        Slider(value = value, onValueChange = onValueChange, valueRange = range,
            modifier = Modifier.weight(1f).height(28.dp))
        TextButton(
            onClick = {
                exactValue = value.toString()
                exactError = null
                showExactEditor = true
            },
            contentPadding = PaddingValues(horizontal = 3.dp, vertical = 0.dp),
            modifier = Modifier.width(66.dp)
        ) {
            Text(value.toInt().toString() + unit, color = Color.White, fontSize = 10.sp)
        }
    }
    if (showExactEditor) {
        AlertDialog(
            onDismissRequest = { showExactEditor = false },
            title = { Text("Atur $label") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = exactValue,
                        onValueChange = { entered ->
                            exactValue = entered.filter { it.isDigit() || it == '.' || it == ',' }
                            exactError = null
                        },
                        label = { Text("Nilai$unit") },
                        singleLine = true
                    )
                    Text("Rentang: ${range.start.toInt()}–${range.endInclusive.toInt()}$unit",
                        color = Muted, fontSize = 11.sp)
                    exactError?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val parsed = exactValue.replace(',', '.').toFloatOrNull()
                    if (parsed == null) {
                        exactError = "Masukkan angka yang valid."
                    } else if (parsed !in range) {
                        exactError = "Nilai harus berada dalam rentang yang tersedia."
                    } else {
                        onValueChange(parsed)
                        showExactEditor = false
                    }
                }) { Text("Terapkan") }
            },
            dismissButton = {
                TextButton(onClick = { showExactEditor = false }) { Text("Batal") }
            }
        )
    }
}
