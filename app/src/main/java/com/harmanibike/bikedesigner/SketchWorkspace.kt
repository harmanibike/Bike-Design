package com.harmanibike.bikedesigner

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.hypot

data class SketchEntity(
    val type: String,
    val x1: Float, val y1: Float,
    val x2: Float, val y2: Float
)

@Composable
fun SketchWorkspace(
    entities: List<SketchEntity>,
    onEntitiesChange: (List<SketchEntity>) -> Unit,
    modifier: Modifier = Modifier,
    topTubeMm: Float = 560f,
    seatTubeMm: Float = 480f,
    wheelbaseMm: Float = 1050f,
    seatAngleDeg: Float = 73f,
    headAngleDeg: Float = 73f,
    wheelDiameterMm: Float = 700f,
    tubeDiameterMm: Float = 32f,
    crankLengthMm: Float = 170f,
    forkRakeMm: Float = 45f,
    chainringTeeth: Float = 42f
) {
    var tool by remember { mutableStateOf("Line") }
    var firstPoint by remember { mutableStateOf<Offset?>(null) }
    var selectedIndex by remember { mutableIntStateOf(-1) }
    var moveAnchor by remember { mutableStateOf<Offset?>(null) }
    var undoStack by remember { mutableStateOf(emptyList<List<SketchEntity>>()) }
    var redoStack by remember { mutableStateOf(emptyList<List<SketchEntity>>()) }
    var gridStepMm by remember { mutableIntStateOf(25) }
    var dimensionResult by remember { mutableStateOf<String?>(null) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    var showDimensionEditor by remember { mutableStateOf(false) }
    var dimensionInput by remember { mutableStateOf("") }
    var dimensionError by remember { mutableStateOf<String?>(null) }
    var showParametricFrame by remember { mutableStateOf(true) }

    fun applyChange(next: List<SketchEntity>) {
        if (next == entities) return
        undoStack = undoStack + listOf(entities)
        if (undoStack.size > 40) undoStack = undoStack.drop(1)
        redoStack = emptyList()
        onEntitiesChange(next)
        selectedIndex = -1
        moveAnchor = null
    }

    fun distanceToEntity(e: SketchEntity, p: Offset): Float {
        if (e.type == "Circle") {
            val radius = hypot(e.x2 - e.x1, e.y2 - e.y1)
            return kotlin.math.abs(hypot(p.x - e.x1, p.y - e.y1) - radius)
        }
        val dx = e.x2 - e.x1
        val dy = e.y2 - e.y1
        val lengthSquared = dx * dx + dy * dy
        if (lengthSquared < 0.000001f) return hypot(p.x - e.x1, p.y - e.y1)
        val t = ((p.x - e.x1) * dx + (p.y - e.y1) * dy) / lengthSquared
        val clamped = t.coerceIn(0f, 1f)
        return hypot(p.x - (e.x1 + clamped * dx), p.y - (e.y1 + clamped * dy))
    }

    Column(modifier.background(Color(0xFF111A22), RoundedCornerShape(12.dp)).padding(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            listOf("Select", "Line", "Circle", "Dimension", "Erase").forEach { item ->
                val selected = tool == item
                FilledTonalButton(
                    onClick = { tool = item; firstPoint = null; moveAnchor = null; selectedIndex = -1; dimensionResult = null },
                    contentPadding = PaddingValues(horizontal = 7.dp, vertical = 4.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = if (selected) Color(0xFF28543F) else Color(0xFF202C38),
                        contentColor = if (selected) Color(0xFF55C58A) else Color.White
                    )
                ) { Text(item, fontSize = 10.sp) }
            }
            Spacer(Modifier.weight(1f))
            TextButton(
                enabled = undoStack.isNotEmpty(),
                onClick = {
                    val previous = undoStack.last()
                    redoStack = redoStack + listOf(entities)
                    undoStack = undoStack.dropLast(1)
                    onEntitiesChange(previous)
                    selectedIndex = -1
                    firstPoint = null
                },
                contentPadding = PaddingValues(horizontal = 3.dp)
            ) { Text("Undo", color = if (undoStack.isNotEmpty()) Color.White else Color.Gray, fontSize = 10.sp) }
            TextButton(
                enabled = redoStack.isNotEmpty(),
                onClick = {
                    val next = redoStack.last()
                    undoStack = undoStack + listOf(entities)
                    redoStack = redoStack.dropLast(1)
                    onEntitiesChange(next)
                    selectedIndex = -1
                    firstPoint = null
                },
                contentPadding = PaddingValues(horizontal = 3.dp)
            ) { Text("Redo", color = if (redoStack.isNotEmpty()) Color.White else Color.Gray, fontSize = 10.sp) }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ) {
            TextButton(
                onClick = {
                    val rearAxle = Offset(0.18f, 0.72f)
                    val frontAxle = Offset(0.82f, 0.72f)
                    val bottomBracket = Offset(0.43f, 0.72f)
                    val seatTop = Offset(0.34f, 0.25f)
                    val headTop = Offset(0.68f, 0.32f)
                    val headBottom = Offset(0.65f, 0.49f)
                    val frameLines = listOf(
                        seatTop to bottomBracket,
                        seatTop to headTop,
                        headBottom to bottomBracket,
                        headTop to headBottom,
                        bottomBracket to rearAxle,
                        seatTop to rearAxle,
                        headBottom to frontAxle
                    ).map { (a, b) -> SketchEntity("Line", a.x, a.y, b.x, b.y) }
                    val wheelRadius = 0.12f
                    val wheels = listOf(rearAxle, frontAxle).map { center ->
                        SketchEntity("Circle", center.x, center.y, center.x + wheelRadius, center.y)
                    }
                    applyChange(entities + frameLines + wheels)
                    tool = "Select"
                    firstPoint = null
                    dimensionResult = "PRESET • Rangka sepeda samping ditambahkan"
                },
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
            ) { Text("Insert bicycle", color = Color(0xFF55C58A), fontSize = 10.sp) }
            TextButton(onClick = { showParametricFrame = !showParametricFrame },
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)) {
                Text(if (showParametricFrame) "Frame: ON" else "Frame: OFF",
                    color = Color(0xFF55C58A), fontSize = 10.sp)
            }
            TextButton(onClick = {
                if (entities.isNotEmpty()) applyChange(emptyList())
                firstPoint = null
                dimensionResult = null
            }, contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)) {
                Text("Clear all", color = Color(0xFFFF9B8F), fontSize = 10.sp)
            }
        }
        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            Text("GRID", color = Color(0xFF9AA8B5), fontSize = 9.sp)
            listOf(5, 10, 25, 50).forEach { step ->
                FilterChip(
                    selected = gridStepMm == step,
                    onClick = { gridStepMm = step },
                    label = { Text("$step mm", fontSize = 9.sp) },
                    modifier = Modifier.height(28.dp)
                )
            }
        }
        Text(
            when (tool) {
                "Line" -> if (firstPoint == null) "LINE • Tap titik awal, lalu titik akhir" else "LINE • Tap titik akhir"
                "Circle" -> if (firstPoint == null) "CIRCLE • Tap pusat, lalu radius" else "CIRCLE • Tap titik radius"
                "Erase" -> "ERASE • Tap objek (maks. jarak pilih 4% kanvas)"
                "Dimension" -> if (firstPoint == null) "DIMENSION • Tap titik pertama lalu titik kedua" else "DIMENSION • Tap titik kedua"
                else -> if (moveAnchor == null) "SELECT • Tap objek untuk memilih" else "SELECT • Tap lokasi baru untuk memindahkan"
            },
            color = Color(0xFF9AA8B5), fontSize = 10.sp,
            modifier = Modifier.padding(vertical = 5.dp)
        )
        Canvas(
            Modifier.fillMaxWidth().weight(1f)
                .onSizeChanged { canvasSize = it }
                .background(Color(0xFFF8FAFC), RoundedCornerShape(6.dp))
                .pointerInput(tool, entities, selectedIndex, moveAnchor, gridStepMm) {
                    detectTapGestures { tap ->
                        val raw = Offset((tap.x / size.width).coerceIn(0f, 1f), (tap.y / size.height).coerceIn(0f, 1f))
                        val endpoints = entities.flatMap { listOf(Offset(it.x1, it.y1), Offset(it.x2, it.y2)) }
                        val nearestEndpoint = endpoints.minByOrNull { hypot(it.x - raw.x, it.y - raw.y) }
                        val p = if (nearestEndpoint != null && hypot(nearestEndpoint.x - raw.x, nearestEndpoint.y - raw.y) <= 0.025f) nearestEndpoint else raw
                        when (tool) {
                            "Line", "Circle" -> {
                                val start = firstPoint
                                if (start == null) { firstPoint = p; dimensionResult = null }
                                else {
                                    applyChange(entities + SketchEntity(tool, start.x, start.y, p.x, p.y))
                                    firstPoint = null
                                }
                            }
                            "Dimension" -> {
                                val start = firstPoint
                                if (start == null) { firstPoint = p; dimensionResult = null }
                                else {
                                    val dxPx = (p.x - start.x) * size.width
                                    val dyPx = (p.y - start.y) * size.height
                                    val mm = hypot(dxPx, dyPx) / (size.width / 24f) * gridStepMm
                                    dimensionResult = "DIMENSION • " + String.format(java.util.Locale.US, "%.1f mm", mm)
                                    firstPoint = null
                                }
                            }
                            "Erase" -> {
                                val nearest = entities.indices.minByOrNull { distanceToEntity(entities[it], p) }
                                if (nearest != null && distanceToEntity(entities[nearest], p) <= 0.04f) {
                                    applyChange(entities.filterIndexed { index, _ -> index != nearest })
                                }
                            }
                            "Select" -> {
                                if (selectedIndex >= 0 && moveAnchor != null) {
                                    val anchor = moveAnchor!!
                                    val dx = p.x - anchor.x
                                    val dy = p.y - anchor.y
                                    val moved = entities.mapIndexed { index, entity ->
                                        if (index == selectedIndex) entity.copy(
                                            x1 = (entity.x1 + dx).coerceIn(0f, 1f),
                                            y1 = (entity.y1 + dy).coerceIn(0f, 1f),
                                            x2 = (entity.x2 + dx).coerceIn(0f, 1f),
                                            y2 = (entity.y2 + dy).coerceIn(0f, 1f)
                                        ) else entity
                                    }
                                    applyChange(moved)
                                } else {
                                    val nearest = entities.indices.minByOrNull { distanceToEntity(entities[it], p) }
                                    if (nearest != null && distanceToEntity(entities[nearest], p) <= 0.04f) {
                                        selectedIndex = nearest
                                        moveAnchor = p
                                    } else {
                                        selectedIndex = -1
                                        moveAnchor = null
                                    }
                                }
                            }
                        }
                    }
                }
        ) {
            val cellPx = size.width / 24f
            var x = 0f
            while (x <= size.width) {
                drawLine(Color(0xFFE7EBEF), Offset(x, 0f), Offset(x, size.height), 1f)
                x += cellPx
            }
            var y = 0f
            while (y <= size.height) {
                drawLine(Color(0xFFE7EBEF), Offset(0f, y), Offset(size.width, y), 1f)
                y += cellPx
            }
            entities.forEachIndexed { index, e ->
                val a = Offset(e.x1 * size.width, e.y1 * size.height)
                val b = Offset(e.x2 * size.width, e.y2 * size.height)
                val color = if (index == selectedIndex) Color(0xFFE09B35) else Color(0xFF176B4A)
                if (e.type == "Line") {
                    drawLine(color, a, b, strokeWidth = if (index == selectedIndex) 6f else 4f, cap = StrokeCap.Round)
                    drawCircle(color, 5f, a)
                    drawCircle(color, 5f, b)
                } else {
                    drawCircle(color, hypot(b.x-a.x, b.y-a.y), a,
                        style = Stroke(width = if (index == selectedIndex) 6f else 4f))
                    drawCircle(color, 4f, a)
                }
            }
            if (showParametricFrame) {
                val frontX = wheelbaseMm.coerceAtLeast(500f)
                val bbX = frontX * 0.42f
                val seatRad = Math.toRadians(seatAngleDeg.toDouble())
                val headRad = Math.toRadians(headAngleDeg.toDouble())
                // Bottom bracket sits 70 mm below the axle line.
                val bbY = -70f
                val seatTopX = bbX - seatTubeMm * kotlin.math.cos(seatRad).toFloat()
                val seatTopY = bbY + seatTubeMm * kotlin.math.sin(seatRad).toFloat()
                val headTopX = seatTopX + topTubeMm
                val headTopY = seatTopY
                val headLength = 160f
                val headBottomX = headTopX + headLength * kotlin.math.cos(headRad).toFloat()
                val headBottomY = headTopY - headLength * kotlin.math.sin(headRad).toFloat()
                val wheelR = wheelDiameterMm.coerceAtLeast(300f) / 2f
                val minX = -wheelR - 35f
                val maxX = frontX + wheelR + 35f
                val minY = -wheelR - 35f
                val maxY = maxOf(seatTopY, headTopY) + 55f
                val scale = minOf(size.width / (maxX - minX), size.height / (maxY - minY)) * 0.90f
                val offsetX = (size.width - (maxX - minX) * scale) / 2f
                val offsetY = (size.height - (maxY - minY) * scale) / 2f
                fun mapPoint(x: Float, y: Float) = Offset(offsetX + (x - minX) * scale, offsetY + (maxY - y) * scale)
                val rear = mapPoint(0f, 0f)
                val front = mapPoint(frontX, 0f)
                val bb = mapPoint(bbX, bbY)
                val seatTop = mapPoint(seatTopX, seatTopY)
                val headTop = mapPoint(headTopX, headTopY)
                val headBottom = mapPoint(headBottomX, headBottomY)
                val frameColor = Color(0xFF087FBD)
                val mainTubeWidth = (tubeDiameterMm.coerceIn(18f, 55f) * scale * 0.72f).coerceIn(4f, 15f)
                val stayWidth = (mainTubeWidth * 0.48f).coerceAtLeast(2.5f)
                drawLine(frameColor, seatTop, bb, mainTubeWidth, cap = StrokeCap.Round)
                drawLine(frameColor, seatTop, headTop, mainTubeWidth, cap = StrokeCap.Round)
                drawLine(frameColor, headBottom, bb, mainTubeWidth, cap = StrokeCap.Round)
                drawLine(frameColor, headTop, headBottom, mainTubeWidth * 1.12f, cap = StrokeCap.Round)
                drawLine(frameColor, bb, rear, stayWidth, cap = StrokeCap.Round)
                drawLine(frameColor, seatTop, rear, stayWidth, cap = StrokeCap.Round)
                // Fork blade uses a perpendicular rake offset while the wheel axle stays fixed.
                val rakeOffsetX = forkRakeMm.coerceIn(20f, 80f) * kotlin.math.sin(headRad).toFloat()
                val rakeOffsetY = forkRakeMm.coerceIn(20f, 80f) * kotlin.math.cos(headRad).toFloat()
                val forkBend = mapPoint(frontX - rakeOffsetX, -rakeOffsetY)
                drawLine(frameColor, headBottom, forkBend, mainTubeWidth * 0.78f, cap = StrokeCap.Round)
                drawLine(frameColor, forkBend, front, mainTubeWidth * 0.68f, cap = StrokeCap.Round)
                drawCircle(frameColor, wheelR * scale, rear, style = Stroke(width = 3f))
                drawCircle(frameColor, wheelR * scale, front, style = Stroke(width = 3f))
                drawCircle(Color(0xFF536779), 5f, rear)
                drawCircle(Color(0xFF536779), 5f, front)
                drawCircle(Color(0xFFE09B35), (tubeDiameterMm * 0.65f * scale).coerceIn(5f, 12f), bb,
                    style = Stroke(width = 3f))
                // Drivetrain: chainring, rear sprocket, chain runs and angled crank.
                val ringTeeth = chainringTeeth.coerceIn(24f, 60f)
                val chainringRadius = 12.7f / (2f * kotlin.math.sin(Math.PI.toFloat() / ringTeeth))
                val rearSprocketRadius = 34f
                val ringCenter = mapPoint(bbX, bbY)
                val rearCogCenter = mapPoint(0f, 0f)
                drawCircle(Color(0xFFB66B31), chainringRadius * scale, ringCenter, style = Stroke(width = 3f))
                drawCircle(Color(0xFF7A8791), chainringRadius * 0.58f * scale, ringCenter, style = Stroke(width = 1.5f))
                drawCircle(Color(0xFF7A8791), rearSprocketRadius * scale, rearCogCenter, style = Stroke(width = 2f))
                val chainTopStart = mapPoint(bbX, bbY + chainringRadius)
                val chainTopEnd = mapPoint(0f, rearSprocketRadius)
                val chainBottomStart = mapPoint(bbX, bbY - chainringRadius)
                val chainBottomEnd = mapPoint(0f, -rearSprocketRadius)
                drawLine(Color(0xFFB8A477), chainTopStart, chainTopEnd, 2f, cap = StrokeCap.Round)
                drawLine(Color(0xFFB8A477), chainBottomStart, chainBottomEnd, 2f, cap = StrokeCap.Round)
                val crankAngle = Math.toRadians(-48.0)
                val crankTip = mapPoint(
                    bbX + crankLengthMm * kotlin.math.cos(crankAngle).toFloat(),
                    bbY + crankLengthMm * kotlin.math.sin(crankAngle).toFloat()
                )
                drawLine(Color(0xFFB66B31), bb, crankTip, 4f, cap = StrokeCap.Round)
                drawCircle(Color(0xFFB66B31), 4f, crankTip)
            }
            firstPoint?.let {
                drawCircle(Color(0xFFE09B35), 7f, Offset(it.x * size.width, it.y * size.height))
            }
        }
        val selectedEntity = entities.getOrNull(selectedIndex)
        val selectedMeasure = selectedEntity?.takeIf { canvasSize.width > 0 && canvasSize.height > 0 }?.let { entity ->
            val dxPx = (entity.x2 - entity.x1) * canvasSize.width
            val dyPx = (entity.y2 - entity.y1) * canvasSize.height
            val measuredMm = hypot(dxPx, dyPx) / (canvasSize.width / 24f) * gridStepMm
            if (entity.type == "Circle") {
                "Ø " + String.format(java.util.Locale.US, "%.1f", measuredMm * 2f) + " mm"
            } else {
                "Panjang " + String.format(java.util.Locale.US, "%.1f", measuredMm) + " mm"
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 5.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ) {
            Text(
                dimensionResult ?: selectedMeasure?.let { "SELECTED • " + it + " • Grid " + gridStepMm + " mm" }
                    ?: ("SKETCH 2D • Grid " + gridStepMm + " mm/kotak • Snap endpoint aktif"),
                color = Color(0xFF9AA8B5), fontSize = 9.sp
            )
            if (selectedEntity != null && selectedEntity.type == "Line" && canvasSize.width > 0) {
                TextButton(
                    onClick = {
                        dimensionInput = selectedMeasure?.substringAfter("Panjang ")?.substringBefore(" mm") ?: ""
                        dimensionError = null
                        showDimensionEditor = true
                    },
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                ) { Text("Set length", color = Color(0xFF55C58A), fontSize = 10.sp) }
            }
        }
        if (showDimensionEditor && selectedEntity != null) {
            AlertDialog(
                onDismissRequest = { showDimensionEditor = false },
                title = { Text("Edit panjang garis") },
                text = {
                    Column {
                        OutlinedTextField(
                            value = dimensionInput,
                            onValueChange = { value ->
                                dimensionInput = value.filter { it.isDigit() || it == '.' || it == ',' }
                                dimensionError = null
                            },
                            label = { Text("Panjang (mm)") },
                            singleLine = true
                        )
                        dimensionError?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
                        Text("Arah garis dipertahankan. Grid: $gridStepMm mm/kotak.", fontSize = 11.sp, color = Color.Gray)
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        val targetMm = dimensionInput.replace(',', '.').toFloatOrNull()
                        if (targetMm == null || targetMm <= 0f) {
                            dimensionError = "Masukkan ukuran lebih besar dari 0."
                        } else {
                            val current = entities.getOrNull(selectedIndex)
                            if (current != null && canvasSize.width > 0 && canvasSize.height > 0) {
                                val dxPx = (current.x2 - current.x1) * canvasSize.width
                                val dyPx = (current.y2 - current.y1) * canvasSize.height
                                val currentPx = hypot(dxPx, dyPx)
                                if (currentPx < 0.001f) {
                                    dimensionError = "Garis terlalu pendek untuk menentukan arah."
                                } else {
                                    val targetPx = targetMm / gridStepMm * (canvasSize.width / 24f)
                                    val ux = dxPx / currentPx
                                    val uy = dyPx / currentPx
                                    val nextEntity = current.copy(
                                        x2 = current.x1 + (ux * targetPx / canvasSize.width),
                                        y2 = current.y1 + (uy * targetPx / canvasSize.height)
                                    )
                                    val next = entities.toMutableList().also { it[selectedIndex] = nextEntity }
                                    applyChange(next)
                                    showDimensionEditor = false
                                }
                            }
                        }
                    }) { Text("Terapkan") }
                },
                dismissButton = {
                    TextButton(onClick = { showDimensionEditor = false }) { Text("Batal") }
                }
            )
        }
    }
}
