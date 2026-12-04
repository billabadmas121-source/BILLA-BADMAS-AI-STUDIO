package com.billabadmas.aistudio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Black = Color(0xFF090909)
private val Panel = Color(0xFF191919)
private val Gold = Color(0xFFFFC928)
private val Red = Color(0xFFE32636)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { StudioHome() }
    }
}

@Composable
fun StudioHome() {
    var selected by remember { mutableStateOf("Home") }
    var language by remember { mutableStateOf("हिन्दी") }
    val tools = listOf("AI Video", "AI Photo", "AI Voice", "Script Writer", "AI Characters", "Lip Sync", "AI Editing", "Templates", "My Projects", "Quality Enhance")
    MaterialTheme(colorScheme = darkColorScheme(primary = Gold, background = Black, surface = Panel)) {
        Scaffold(containerColor = Black, bottomBar = {
            NavigationBar(containerColor = Panel) {
                listOf("Home", "Create", "Projects", "Profile").forEach { item ->
                    NavigationBarItem(selected = selected == item, onClick = { selected = item },
                        icon = { Text(when(item) { "Home" -> "⌂"; "Create" -> "✦"; "Projects" -> "▣"; else -> "●" }) },
                        label = { Text(item) }, colors = NavigationBarItemDefaults.colors(selectedIconColor = Gold, selectedTextColor = Gold, indicatorColor = Red.copy(alpha = .2f)))
                }
            }
        }) { padding ->
            Column(Modifier.fillMaxSize().background(Black).padding(padding).padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Column {
                        Text("BILLA BADMAS", color = Gold, fontSize = 25.sp, fontWeight = FontWeight.Black)
                        Text("AI STUDIO  •  CREATE WITHOUT LIMITS", color = Color.LightGray, fontSize = 10.sp)
                    }
                    var expanded by remember { mutableStateOf(false) }
                    Box {
                        TextButton(onClick = { expanded = true }) { Text(language, color = Gold) }
                        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            listOf("हिन्दी", "English", "Hinglish").forEach { DropdownMenuItem(text = { Text(it) }, onClick = { language = it; expanded = false }) }
                        }
                    }
                }
                Spacer(Modifier.height(22.dp))
                Surface(color = Panel, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(18.dp)) {
                        Text("CREATE LIKE A BOSS", color = Gold, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                        Text("Your AI-powered creative studio", color = Color.LightGray)
                        Spacer(Modifier.height(12.dp))
                        Button(onClick = { selected = "Create" }, colors = ButtonDefaults.buttonColors(containerColor = Red)) { Text("Start Creating") }
                    }
                }
                Spacer(Modifier.height(20.dp))
                Text(if (selected == "Home") "CREATIVE TOOLS" else selected.uppercase(), color = Gold, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                LazyVerticalGrid(columns = GridCells.Fixed(2), verticalArrangement = Arrangement.spacedBy(10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(tools) { tool ->
                        Surface(color = Panel, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp)) {
                                Text("✦", color = Red, fontSize = 22.sp)
                                Text(tool, color = Color.White, fontWeight = FontWeight.SemiBold)
                                Text("Coming soon", color = Color.Gray, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
