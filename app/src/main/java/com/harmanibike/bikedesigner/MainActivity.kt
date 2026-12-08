package com.harmanibike.bikedesigner

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
    var projectName by remember { mutableStateOf("Untitled bicycle") }
    Surface(Modifier.fillMaxSize(), color = Ink) {
        Column(Modifier.fillMaxSize().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.DirectionsBike, null, tint = Accent, modifier = Modifier.size(30.dp))
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("TATA BIKE DESIGNER", color = Color.White, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                    Text("3D Bicycle CAD Studio", color = Muted, fontSize = 12.sp)
                }
                IconButton(onClick = {}) { Icon(Icons.Default.Save, "Save", tint = Color.White) }
                IconButton(onClick = {}) { Icon(Icons.Default.MoreVert, "More", tint = Color.White) }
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
                            .background(Color(0xFF111A22), RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.ViewInAr, null, tint = Accent, modifier = Modifier.size(54.dp))
                            Spacer(Modifier.height(12.dp))
                            Text("3D VIEWPORT", color = Color.White, fontWeight = FontWeight.Bold)
                            Text("Parametric frame workspace", color = Muted, fontSize = 11.sp)
                            Spacer(Modifier.height(8.dp))
                            Text("3D engine foundation in progress", color = Accent, fontSize = 10.sp)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ToolButton("Orbit", Icons.Default.ThreeSixty) {}
                        ToolButton("Pan", Icons.Default.OpenWith) {}
                        ToolButton("Zoom", Icons.Default.ZoomIn) {}
                    }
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
                ParameterCard("Top tube", "560 mm", Modifier.weight(1f))
                ParameterCard("Seat tube", "480 mm", Modifier.weight(1f))
                ParameterCard("Wheelbase", "1,050 mm", Modifier.weight(1f))
            }
            Spacer(Modifier.height(8.dp))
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
