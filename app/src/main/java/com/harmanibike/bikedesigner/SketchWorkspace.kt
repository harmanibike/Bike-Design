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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

data class SketchEntity(
    val type: String,
    val x1: Float, val y1: Float,
    val x2: Float, val y2: Float
)

@Composable
fun SketchWorkspace(
    entities: List<SketchEntity>,
    onEntitiesChange: (List<SketchEntity>) -> Unit,
    modifier: Modifier = Modifier
) {
    var tool by remember { mutableStateOf("Line") }
    var firstPoint by remember { mutableStateOf<Offset?>(null) }
    var selectedIndex by remember { mutableIntStateOf(-1) }
    var moveAnchor by remember { mutableStateOf<Offset?>(null) }
    var undoStack by remember { mutableStateOf(emptyList<List<SketchEntity>>()) }
    var redoStack by remember { mutableStateOf(emptyList<List<SketchEntity>>()) }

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
            listOf("Select", "Line", "Circle", "Erase").forEach { item ->
                val selected = tool == item
                FilledTonalButton(
                    onClick = { tool = item; firstPoint = null; moveAnchor = null; selectedIndex = -1 },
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
        Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
            TextButton(onClick = {
                if (entities.isNotEmpty()) applyChange(emptyList())
                firstPoint = null
            }, contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)) {
                Text("Clear all", color = Color(0xFFFF9B8F), fontSize = 10.sp)
            }
        }
        Text(
            when (tool) {
                "Line" -> if (firstPoint == null) "LINE • Tap titik awal, lalu titik akhir" else "LINE • Tap titik akhir"
                "Circle" -> if (firstPoint == null) "CIRCLE • Tap pusat, lalu radius" else "CIRCLE • Tap titik radius"
                "Erase" -> "ERASE • Tap objek (maks. jarak pilih 4% kanvas)"
                else -> if (moveAnchor == null) "SELECT • Tap objek untuk memilih" else "SELECT • Tap lokasi baru untuk memindahkan"
            },
            color = Color(0xFF9AA8B5), fontSize = 10.sp,
            modifier = Modifier.padding(vertical = 5.dp)
        )
        Canvas(
            Modifier.fillMaxWidth().weight(1f)
                .background(Color(0xFFF8FAFC), RoundedCornerShape(6.dp))
                .pointerInput(tool, entities, selectedIndex, moveAnchor) {
                    detectTapGestures { tap ->
                        val p = Offset((tap.x / size.width).coerceIn(0f, 1f), (tap.y / size.height).coerceIn(0f, 1f))
                        when (tool) {
                            "Line", "Circle" -> {
                                val start = firstPoint
                                if (start == null) firstPoint = p
                                else {
                                    applyChange(entities + SketchEntity(tool, start.x, start.y, p.x, p.y))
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
            val step = size.width / 24f
            for (x in 0..24) {
                val px = x * step
                drawLine(Color(0xFFE7EBEF), Offset(px, 0f), Offset(px, size.height), 1f)
            }
            val rowStep = size.height / 16f
            for (y in 0..16) {
                val py = y * rowStep
                drawLine(Color(0xFFE7EBEF), Offset(0f, py), Offset(size.width, py), 1f)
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
            firstPoint?.let {
                drawCircle(Color(0xFFE09B35), 7f, Offset(it.x * size.width, it.y * size.height))
            }
        }
        Text(
            "SKETCH 2D • Select/move • Undo/Redo • Grid masih visual, belum skala CAD mm",
            color = Color(0xFF9AA8B5), fontSize = 9.sp, modifier = Modifier.padding(top = 5.dp)
        )
    }
}
