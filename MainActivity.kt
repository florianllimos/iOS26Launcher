package fr.webolys.ios26launcher

import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioManager
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Ink = Color(0xFF10131F)
private val Glass = Color(0xB82B3045)
private val White = Color(0xFFF7F7FC)
private val Muted = Color(0xFFB8BDCC)
private val Accent = Color(0xFF8DAAFF)

data class LaunchApp(val label: String, val packageName: String, val icon: android.graphics.drawable.Drawable)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        window.navigationBarColor = android.graphics.Color.TRANSPARENT
        window.decorView.systemUiVisibility =
            (android.view.View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    or android.view.View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    or android.view.View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION)
        setContent { IOSLauncherApp() }
    }
}

@Composable
fun IOSLauncherApp() {
    val context = LocalContext.current
    val pm = context.packageManager
    var showLibrary by remember { mutableStateOf(false) }
    var showControl by remember { mutableStateOf(false) }
    var search by remember { mutableStateOf("") }
    var volume by remember { mutableFloatStateOf(0.55f) }
    val audio = remember { context.getSystemService(AudioManager::class.java) }
    val apps = remember {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        pm.queryIntentActivities(intent, PackageManager.MATCH_ALL)
            .mapNotNull {
                val ai = it.activityInfo ?: return@mapNotNull null
                LaunchApp(it.loadLabel(pm).toString(), ai.packageName, it.loadIcon(pm))
            }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase(Locale.getDefault()) }
    }
    val visibleApps = apps.filter { it.label.contains(search, true) }

    Box(
        Modifier.fillMaxSize().background(
            Brush.linearGradient(listOf(Color(0xFF101B39), Color(0xFF344A78), Color(0xFF171A2D)))
        )
    ) {
        // Soft decorative light fields
        Box(Modifier.offset(x = 190.dp, y = 110.dp).size(220.dp).blur(75.dp).background(Color(0x6689AFFF), CircleShape))
        Box(Modifier.offset(x = (-65).dp, y = 440.dp).size(200.dp).blur(70.dp).background(Color(0x665D75C8), CircleShape))

        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = 20.dp)) {
            Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(SimpleDateFormat("EEE d MMM", Locale.getDefault()).format(Date()).replaceFirstChar { it.uppercase() },
                    color = White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.SignalCellularAlt, null, tint = White, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(5.dp))
                    Icon(Icons.Default.Wifi, null, tint = White, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(5.dp))
                    Icon(Icons.Default.BatteryFull, null, tint = White, modifier = Modifier.size(18.dp))
                }
            }

            Spacer(Modifier.height(24.dp))
            Text(SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()),
                color = White, fontSize = 58.sp, fontWeight = FontWeight.Light, letterSpacing = (-2).sp)
            Text("Bienvenue", color = Muted, fontSize = 15.sp)

            Spacer(Modifier.height(26.dp))
            if (!showLibrary) {
                val featured = apps.take(16)
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(22.dp),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    items(featured) { app ->
                        AppIcon(app) {
                            val launch = pm.getLaunchIntentForPackage(app.packageName)
                            if (launch != null) context.startActivity(launch)
                        }
                    }
                }
            } else {
                Text("Bibliothèque d’apps", color = White, fontSize = 25.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = search, onValueChange = { search = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Rechercher", color = Muted) },
                    leadingIcon = { Icon(Icons.Default.Search, null, tint = Muted) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = White, unfocusedTextColor = White,
                        focusedBorderColor = Accent, unfocusedBorderColor = Muted.copy(alpha = .4f)
                    )
                )
                Spacer(Modifier.height(12.dp))
                LazyVerticalGrid(columns = GridCells.Fixed(4), modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                    items(visibleApps) { app ->
                        AppIcon(app) {
                            pm.getLaunchIntentForPackage(app.packageName)?.let(context::startActivity)
                        }
                    }
                }
            }

            // Dock
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(30.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xAAFFFFFF), Color(0x552D3858))))
                    .padding(horizontal = 12.dp, vertical = 13.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                DockButton(Icons.Default.Phone, "Téléphone") { openApp(context, pm, listOf("com.samsung.android.dialer", "com.google.android.dialer")) }
                DockButton(Icons.Default.Message, "Messages") { openApp(context, pm, listOf("com.google.android.apps.messaging", "com.samsung.android.messaging")) }
                DockButton(Icons.Default.Language, "Internet") { openApp(context, pm, listOf("com.android.chrome", "com.sec.android.app.sbrowser")) }
                DockButton(Icons.Default.CameraAlt, "Appareil photo") { openApp(context, pm, listOf("com.sec.android.app.camera")) }
            }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                TextButton(onClick = { showLibrary = !showLibrary; search = "" }) {
                    Text(if (showLibrary) "Accueil" else "Bibliothèque", color = White)
                }
                TextButton(onClick = { showControl = true }) {
                    Icon(Icons.Default.Tune, null, tint = White, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("Centre de contrôle", color = White)
                }
            }
        }

        AnimatedVisibility(showControl) {
            ControlCenter(
                volume = volume,
                onVolume = {
                    volume = it
                    val max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
                    audio.setStreamVolume(AudioManager.STREAM_MUSIC, (it * max).toInt(), 0)
                },
                onClose = { showControl = false },
                onSettings = { showControl = false; context.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) },
                onWifi = { showControl = false; context.startActivity(Intent(Settings.ACTION_WIFI_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) },
                onBluetooth = { showControl = false; context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
            )
        }
    }
}

@Composable
fun AppIcon(app: LaunchApp, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable(onClick = onClick).width(66.dp)) {
        androidx.compose.foundation.Image(
            painter = androidx.compose.ui.graphics.painter.DrawablePainter(app.icon),
            contentDescription = app.label,
            modifier = Modifier.size(57.dp).clip(RoundedCornerShape(16.dp))
        )
        Spacer(Modifier.height(5.dp))
        Text(app.label, color = White, fontSize = 10.sp, maxLines = 1, textAlign = TextAlign.Center)
    }
}

@Composable
fun DockButton(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    Box(Modifier.size(52.dp).clip(RoundedCornerShape(17.dp)).background(Color(0x55FFFFFF)).clickable(onClick = onClick),
        contentAlignment = Alignment.Center) {
        Icon(icon, contentDescription = label, tint = White, modifier = Modifier.size(27.dp))
    }
}

@Composable
fun ControlCenter(
    volume: Float, onVolume: (Float) -> Unit, onClose: () -> Unit,
    onSettings: () -> Unit, onWifi: () -> Unit, onBluetooth: () -> Unit
) {
    Box(Modifier.fillMaxSize().background(Color(0x99070A12)).clickable { onClose() }, contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 35.dp)
                .clip(RoundedCornerShape(34.dp))
                .background(Brush.linearGradient(listOf(Color(0xEE39435D), Color(0xE91A2032))))
                .clickable(enabled = false) {}.padding(20.dp)
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Centre de contrôle", color = White, fontSize = 21.sp, fontWeight = FontWeight.SemiBold)
                IconButton(onClick = onClose) { Icon(Icons.Default.Close, null, tint = White) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ControlTile(Icons.Default.Wifi, "Wi-Fi", "Paramètres", Modifier.weight(1f)) { onWifi() }
                ControlTile(Icons.Default.Bluetooth, "Bluetooth", "Paramètres", Modifier.weight(1f)) { onBluetooth() }
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ControlTile(Icons.Default.DoNotDisturbOn, "Concentration", "À configurer", Modifier.weight(1f)) { onSettings() }
                ControlTile(Icons.Default.Flight, "Mode avion", "Paramètres", Modifier.weight(1f)) { onSettings() }
            }
            Spacer(Modifier.height(22.dp))
            Text("Luminosité", color = White, fontWeight = FontWeight.Medium)
            var brightness by remember { mutableFloatStateOf(.7f) }
            Slider(value = brightness, onValueChange = { brightness = it }, colors = SliderDefaults.colors(thumbColor = White, activeTrackColor = White))
            Spacer(Modifier.height(8.dp))
            Text("Volume", color = White, fontWeight = FontWeight.Medium)
            Slider(value = volume, onValueChange = onVolume, colors = SliderDefaults.colors(thumbColor = White, activeTrackColor = White))
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = onSettings, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = Color(0x668DAAFF))) {
                    Icon(Icons.Default.Settings, null); Spacer(Modifier.width(6.dp)); Text("Réglages")
                }
                OutlinedButton(onClick = onClose, modifier = Modifier.weight(1f)) { Text("Terminer", color = White) }
            }
        }
    }
}

@Composable
fun ControlTile(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Column(
        modifier.height(90.dp).clip(RoundedCornerShape(22.dp))
            .background(Color(0x664F5C78)).clickable(onClick = onClick).padding(13.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Icon(icon, null, tint = White, modifier = Modifier.size(24.dp))
        Column {
            Text(title, color = White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(subtitle, color = Muted, fontSize = 10.sp)
        }
    }
}

fun openApp(context: android.content.Context, pm: PackageManager, packages: List<String>) {
    for (pkg in packages) {
        val intent = pm.getLaunchIntentForPackage(pkg)
        if (intent != null) {
            context.startActivity(intent)
            return
        }
    }
}
