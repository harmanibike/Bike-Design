package com.harmanibike.bikedesigner

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.gestures.detectTapGestures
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
    modifier: Modifier = Modifier
) {
    var tool by remember { mutableStateOf("Line") }
    var firstPoint by remember { mutableStateOf<Offset?>(null) }
    Column(modifier.background(Color(0xFF111A22), RoundedCornerShape(12.dp)).padding(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            listOf("Select", "Line", "Circle", "Erase").forEach { item ->
                val selected = tool == item
                FilledTonalButton(
                    onClick = { tool = item; firstPoint = null },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = if (selected) Color(0xFF28543F) else Color(0xFF202C38),
                        contentColor = if (selected) Color(0xFF55C58A) else Color.White
                    )
                ) { Text(item, fontSize = 10.sp) }
            }
            Spacer(Modifier.weight(1f))
            TextButton(onClick = { onEntitiesChange(emptyList()); firstPoint = null }) {
                Text("Clear", color = Color(0xFFFF9B8F), fontSize = 10.sp)
            }
        }
        Text(
            when (tool) {
                "Line" -> if (firstPoint == null) "LINE • Tap titik awal, lalu titik akhir" else "LINE • Tap titik akhir"
                "Circle" -> if (firstPoint == null) "CIRCLE • Tap pusat, lalu radius" else "CIRCLE • Tap titik radius"
                "Erase" -> "ERASE • Tap objek untuk menghapus"
                else -> "SELECT • Pilih alat gambar untuk mulai"
            },
            color = Color(0xFF9AA8B5), fontSize = 10.sp,
            modifier = Modifier.padding(vertical = 5.dp)
        )
        Canvas(
            Modifier.fillMaxWidth().weight(1f)
                .background(Color(0xFFF8FAFC), RoundedCornerShape(6.dp))
                .pointerInput(tool, entities) {
                    detectTapGestures { tap ->
                        val nx = (tap.x / size.width).coerceIn(0f, 1f)
                        val ny = (tap.y / size.height).coerceIn(0f, 1f)
                        when (tool) {
                            "Line", "Circle" -> {
                                val start = firstPoint
                                if (start == null) firstPoint = Offset(nx, ny)
                                else {
                                    onEntitiesChange(entities + SketchEntity(tool, start.x, start.y, nx, ny))
                                    firstPoint = null
                                }
                            }
                            "Erase" -> {
                                val nearest = entities.indices.minByOrNull { i ->
                                    val e = entities[i]
                                    hypot((e.x1 - nx).toDouble(), (e.y1 - ny).toDouble()).toFloat()
                                }
                                if (nearest != null) onEntitiesChange(entities.filterIndexed { i, _ -> i != nearest })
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
            entities.forEach { e ->
                val a = Offset(e.x1 * size.width, e.y1 * size.height)
                val b = Offset(e.x2 * size.width, e.y2 * size.height)
                if (e.type == "Line") {
                    drawLine(Color(0xFF176B4A), a, b, strokeWidth = 4f, cap = StrokeCap.Round)
                    drawCircle(Color(0xFF176B4A), 5f, a)
                    drawCircle(Color(0xFF176B4A), 5f, b)
                } else {
                    drawCircle(Color(0xFF176B4A), hypot(b.x-a.x, b.y-a.y), a, style = Stroke(width = 4f))
                }
            }
            firstPoint?.let {
                drawCircle(Color(0xFFE09B35), 7f, Offset(it.x * size.width, it.y * size.height))
            }
        }
        Text("SKETCH 2D • Grid visual • Ukuran masih berbasis kanvas, belum skala CAD mm",
            color = Color(0xFF9AA8B5), fontSize = 9.sp, modifier = Modifier.padding(top = 5.dp))
    }
}
