package com.harmanibike.bikedesigner

import android.os.Bundle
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
    var activeTab by remember { mutableStateOf("Frame") }
    var blueprintMode by remember { mutableStateOf("3D") }
    var projectName by remember { mutableStateOf("Untitled bicycle") }
    var topTube by remember { mutableFloatStateOf(560f) }
    var seatTube by remember { mutableFloatStateOf(480f) }
    var wheelbase by remember { mutableFloatStateOf(1050f) }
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
    val context = LocalContext.current
    val preferences = remember(context) { context.getSharedPreferences("bike_designer_projects", android.content.Context.MODE_PRIVATE) }
    LaunchedEffect(preferences) {
        if (preferences.getBoolean("has_project", false)) {
            projectName = preferences.getString("project_name", projectName) ?: projectName
            topTube = preferences.getFloat("top_tube", topTube)
            seatTube = preferences.getFloat("seat_tube", seatTube)
            wheelbase = preferences.getFloat("wheelbase", wheelbase)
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
        }
    }
    Surface(Modifier.fillMaxSize(), color = Ink) {
        Column(Modifier.fillMaxSize().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.DirectionsBike, null, tint = Accent, modifier = Modifier.size(30.dp))
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("TATA BIKE DESIGNER", color = Color.White, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                    Text("3D Bicycle CAD Studio", color = Muted, fontSize = 12.sp)
                }
                IconButton(onClick = {
                    preferences.edit()
                        .putBoolean("has_project", true)
                        .putString("project_name", projectName)
                        .putFloat("top_tube", topTube)
                        .putFloat("seat_tube", seatTube)
                        .putFloat("wheelbase", wheelbase)
                        .putFloat("seat_angle", seatAngle)
                        .putFloat("head_angle", headAngle)
                        .putFloat("tube_diameter", tubeDiameter)
                        .putFloat("wheel_diameter", wheelDiameter)
                        .putFloat("tire_width", tireWidth)
                        .putFloat("fork_rake", forkRake)
                        .putFloat("handlebar_width", handlebarWidth)
                        .putFloat("stem_length", stemLength)
                        .putFloat("crank_length", crankLength)
                        .putFloat("chainring_teeth", chainringTeeth)
                        .putFloat("brake_rotor", brakeRotor)
                        .putString("frame_material", frameMaterial)
                        .apply()
                    Toast.makeText(context, "Project saved offline", Toast.LENGTH_SHORT).show()
                }) { Icon(Icons.Default.Save, "Save project", tint = Color.White) }
                Box {
                    IconButton(onClick = { menuExpanded = true }) {
                        Icon(Icons.Default.MoreVert, "Project menu", tint = Color.White)
                    }
                    DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                        DropdownMenuItem(
                            text = { Text("Open saved project") },
                            onClick = {
                                projectName = preferences.getString("project_name", projectName) ?: projectName
                                topTube = preferences.getFloat("top_tube", topTube)
                                seatTube = preferences.getFloat("seat_tube", seatTube)
                                wheelbase = preferences.getFloat("wheelbase", wheelbase)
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
                                menuExpanded = false
                                Toast.makeText(context, "Project loaded", Toast.LENGTH_SHORT).show()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("New blank project") },
                            onClick = {
                                projectName = "Untitled bicycle"
                                topTube = 560f
                                seatTube = 480f
                                wheelbase = 1050f
                                seatAngle = 73f
                                headAngle = 73f
                                tubeDiameter = 32f
                                wheelDiameter = 700f
                                tireWidth = 35f
                                forkRake = 45f
                                handlebarWidth = 720f
                                stemLength = 90f
                                crankLength = 170f
                                chainringTeeth = 42f
                                brakeRotor = 160f
                                frameMaterial = "Aluminum"
                                menuExpanded = false
                            }
                        )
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
                        AndroidView(
                            factory = { context -> BikeGLSurfaceView(context) },
                            update = { view ->
                                view.setDimensions(topTube, seatTube, wheelbase, seatAngle, headAngle, tubeDiameter, frameMaterial, wheelDiameter, tireWidth, forkRake, handlebarWidth, stemLength, crankLength, chainringTeeth, brakeRotor)
                                view.setViewMode(blueprintMode)
                            },
                            modifier = Modifier.fillMaxSize()
                        )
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
                        listOf("3D", "Side", "Front", "Top").forEach { mode ->
                            val selected = blueprintMode == mode
                            FilledTonalButton(onClick = { blueprintMode = mode },
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = if (selected) Color(0xFF28543F) else Panel,
                                    contentColor = if (selected) Accent else Color.White
                                ), contentPadding = PaddingValues(horizontal = 10.dp, vertical = 5.dp)) {
                                Text(mode, fontSize = 10.sp)
                            }
                        }
                    }
                    Spacer(Modifier.height(5.dp))
                    Text(when (blueprintMode) {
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
            Spacer(Modifier.height(4.dp))
            Text("Offline-first • Metric units • Project v0.1.0", color = Muted, fontSize = 10.sp)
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
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().height(30.dp)) {
        Text(label, color = Muted, fontSize = 10.sp, modifier = Modifier.width(76.dp))
        Slider(value = value, onValueChange = onValueChange, valueRange = range,
            modifier = Modifier.weight(1f).height(28.dp))
        Text(value.toInt().toString() + unit, color = Color.White, fontSize = 10.sp,
            modifier = Modifier.width(58.dp))
    }
}
