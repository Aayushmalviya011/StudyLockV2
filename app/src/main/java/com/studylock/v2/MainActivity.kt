package com.studylock.v2

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import android.Manifest
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat

private val Navy = Color(0xFF0A1020)
private val Panel = Color(0xFF171F35)
private val Blue = Color(0xFF5B8CFF)
private val Purple = Color(0xFF9B72FF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (android.os.Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 10)
        }
        setContent { StudyLockScreen(
            onStart = { minutes -> startService(Intent(this, StudyTimerService::class.java).apply {
                action = StudyTimerService.ACTION_START
                putExtra(StudyTimerService.EXTRA_MINUTES, minutes)
            }) },
            onStop = { startService(Intent(this, StudyTimerService::class.java).apply { action = StudyTimerService.ACTION_STOP }) },
            onAccessibility = { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        ) }
    }
}

@Composable
fun StudyLockScreen(onStart:(Int)->Unit, onStop:()->Unit, onAccessibility:()->Unit) {
    val prefs = androidx.compose.ui.platform.LocalContext.current.getSharedPreferences("studylock", 0)
    var selected by remember { mutableIntStateOf(60) }
    var active by remember { mutableStateOf(prefs.getBoolean("active", false)) }
    var totalSeconds by remember { mutableIntStateOf(prefs.getInt("today_seconds", 0)) }
    var sessions by remember { mutableIntStateOf(prefs.getInt("sessions", 0)) }
    var customHours by remember { mutableIntStateOf(1) }
    var customMins by remember { mutableIntStateOf(0) }

    MaterialTheme(colorScheme = darkColorScheme(
        background = Navy, surface = Panel, primary = Blue, secondary = Purple,
        onBackground = Color.White, onSurface = Color.White
    )) {
        Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF111A32), Navy)))
            .verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("STUDYLOCK", color = Blue, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text("Focus Mode", fontSize = 28.sp, fontWeight = FontWeight.Bold)
                }
                Surface(color = if (active) Color(0xFF174B3B) else Panel, shape = RoundedCornerShape(30.dp)) {
                    Text(if (active) "● ACTIVE" else "○ READY", modifier = Modifier.padding(12.dp), color = if(active) Color(0xFF72E0B1) else Color.LightGray)
                }
            }
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(24.dp)) {
                Column(Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(if(active) "SESSION RUNNING" else "READY FOR A DEEP WORK SESSION", color = Color.LightGray, fontSize = 12.sp)
                    Spacer(Modifier.height(12.dp))
                    Text(if(active) "Check your notification" else "%02d:%02d".format(selected/60, selected%60),
                        fontSize = 48.sp, fontWeight = FontWeight.Bold)
                    Text(if(active) "Countdown continues in background" else "Choose a duration below", color = Color.LightGray)
                    Spacer(Modifier.height(18.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(30,60,90,120).forEach { m ->
                            FilterChip(selected == m && !active, onClick = { if(!active) selected=m },
                                label = { Text("${m}m") }, enabled = !active)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("Custom duration (15 min – 12 hr)", color = Color.LightGray)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                        OutlinedButton(onClick = { customHours=(customHours-1).coerceAtLeast(0) }, enabled=!active) { Text("−") }
                        Text("$customHours hr", modifier=Modifier.padding(horizontal=8.dp))
                        OutlinedButton(onClick = { customHours=(customHours+1).coerceAtMost(12) }, enabled=!active) { Text("+") }
                        OutlinedButton(onClick = { customMins=(customMins+15)%60 }, enabled=!active) { Text("$customMins min") }
                    }
                    Spacer(Modifier.height(18.dp))
                    Button(onClick = {
                        if(active) { onStop(); active=false }
                        else {
                            val custom = (customHours*60+customMins).coerceIn(15,720)
                            selected = if(customHours==1 && customMins==0) selected else custom
                            onStart(selected); active=true
                        }
                    }, modifier=Modifier.fillMaxWidth().height(54.dp), shape=RoundedCornerShape(16.dp)) {
                        Text(if(active) "END SESSION" else "▶  START STUDY SESSION", fontSize=16.sp, fontWeight=FontWeight.Bold)
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard("TODAY'S STUDY", "${totalSeconds/3600}h ${(totalSeconds%3600)/60}m", Modifier.weight(1f))
                StatCard("COMPLETED", "$sessions sessions", Modifier.weight(1f))
            }
            Card(colors=CardDefaults.cardColors(containerColor=Panel), shape=RoundedCornerShape(20.dp)) {
                Column(Modifier.fillMaxWidth().padding(18.dp)) {
                    Text("Focus protection", fontWeight=FontWeight.Bold, fontSize=18.sp)
                    Spacer(Modifier.height(6.dp))
                    Text("Enable StudyLock Accessibility Service to detect distraction-app launches. This is a reversible focus aid, not an unbreakable device lock.", color=Color.LightGray)
                    Spacer(Modifier.height(12.dp))
                    OutlinedButton(onClick=onAccessibility, modifier=Modifier.fillMaxWidth()) { Text("OPEN ACCESSIBILITY SETTINGS") }
                }
            }
            Text("StudyLock V2 • Local-only stats • No hidden messages", color=Color.Gray, fontSize=12.sp, modifier=Modifier.align(Alignment.CenterHorizontally))
        }
    }
}

@Composable
fun StatCard(title:String, value:String, modifier:Modifier=Modifier) {
    Card(modifier, colors=CardDefaults.cardColors(containerColor=Panel), shape=RoundedCornerShape(20.dp)) {
        Column(Modifier.padding(18.dp)) {
            Text(title, color=Color.LightGray, fontSize=11.sp)
            Spacer(Modifier.height(8.dp))
            Text(value, fontSize=22.sp, fontWeight=FontWeight.Bold)
        }
    }
}
