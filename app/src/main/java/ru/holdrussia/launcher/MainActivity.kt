package ru.holdrussia.launcher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

private val Bg = Color(0xFF090A0D)
private val Panel = Color(0xCC17191F)
private val Panel2 = Color(0xFF202229)
private val Accent = Color(0xFFB9474D)
private val AccentLight = Color(0xFFE0787C)
private val Muted = Color(0xFF9A9DA7)
private val White = Color(0xFFF5F5F6)

private data class GameServer(val id: Int, val title: String, val online: Int, val capacity: Int, val tag: String)

private val testServers = listOf(
    GameServer(1, "HOLD RUSSIA | 1", 428, 1000, "ОСНОВНОЙ"),
    GameServer(2, "HOLD RUSSIA | 2", 216, 1000, "ДОПОЛНИТЕЛЬНЫЙ"),
    GameServer(3, "HOLD RUSSIA | 3", 87, 1000, "НОВЫЙ")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        window.navigationBarColor = android.graphics.Color.rgb(9, 10, 13)
        window.decorView.systemUiVisibility =
            android.view.View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
            android.view.View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
        setContent { HoldRussiaApp() }
    }
}

@Composable
private fun HoldRussiaApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("launcher_prefs", 0) }
    var nickname by remember { mutableStateOf(prefs.getString("nickname", "") ?: "") }
    var selectedServer by remember { mutableIntStateOf(prefs.getInt("server_id", 1)) }
    var screen by remember { mutableStateOf("home") }
    var showSettings by remember { mutableStateOf(false) }
    var showNotice by remember { mutableStateOf(false) }
    var search by remember { mutableStateOf("") }
    var animations by remember { mutableStateOf(prefs.getBoolean("animations", true)) }
    var vibration by remember { mutableStateOf(prefs.getBoolean("vibration", true)) }
    var highQuality by remember { mutableStateOf(prefs.getBoolean("quality", true)) }

    MaterialTheme(colorScheme = darkColorScheme(
        background = Bg, surface = Panel2, primary = AccentLight,
        onBackground = White, onSurface = White
    )) {
        Box(Modifier.fillMaxSize().background(Bg)) {
            AsyncImage(
                model = "https://i.postimg.cc/rp1CfYGm/1000002577.jpg",
                contentDescription = null,
                modifier = Modifier.fillMaxSize().graphicsLayer { alpha = 0.95f },
                contentScale = androidx.compose.ui.layout.ContentScale.Crop
            )
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.45f)))
            Box(Modifier.fillMaxSize().background(
                Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.35f), Color.Transparent, Bg.copy(alpha = 0.92f)))
            ))

            Column(Modifier.fillMaxSize()) {
                Row(
                    Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("HOLD", color = White, fontSize = 23.sp, fontWeight = FontWeight.Black, letterSpacing = 3.sp)
                        Text("RUSSIA", color = AccentLight, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 5.sp)
                    }
                    Row(
                        Modifier.size(46.dp).clip(CircleShape).background(Panel).border(1.dp, Color.White.copy(.12f), CircleShape)
                            .clickable { showSettings = true },
                        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Settings, contentDescription = "Настройки", tint = White)
                    }
                }

                if (screen == "home") {
                    Column(
                        Modifier.weight(1f).fillMaxWidth().padding(horizontal = 22.dp),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("ТВОЯ ИГРА.", color = White, fontSize = 34.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                        Text("ТВОИ ПРАВИЛА.", color = AccentLight, fontSize = 29.sp, fontWeight = FontWeight.Black)
                        Spacer(Modifier.height(12.dp))
                        Text("Добро пожаловать в мир HOLD RUSSIA", color = Muted, fontSize = 14.sp)
                        Spacer(Modifier.height(28.dp))
                        Text("ИГРОВОЙ НИКНЕЙМ", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.8.sp)
                        Spacer(Modifier.height(9.dp))
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp)).background(Panel)
                                .border(1.dp, Color.White.copy(.12f), RoundedCornerShape(17.dp)).padding(horizontal = 16.dp, vertical = 17.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            BasicTextField(
                                value = nickname,
                                onValueChange = { value ->
                                    nickname = value.filter { it.isLetterOrDigit() || it == '_' }.take(24)
                                    prefs.edit().putString("nickname", nickname).apply()
                                },
                                singleLine = true,
                                textStyle = androidx.compose.ui.text.TextStyle(color = White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold),
                                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.None),
                                decorationBox = { inner ->
                                    Box {
                                        if (nickname.isEmpty()) Text("Например, Ivan_Ivanov", color = Muted, fontSize = 14.sp)
                                        inner()
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            )
                            if (nickname.isNotEmpty()) Icon(Icons.Default.Check, null, tint = AccentLight, modifier = Modifier.size(19.dp))
                        }
                        Spacer(Modifier.height(12.dp))
                        Text("Формат ника: Name_Surname", color = Muted, fontSize = 11.sp)
                        Spacer(Modifier.height(28.dp))
                        PrimaryButton("ВЫБРАТЬ СЕРВЕР", Icons.Default.Cloud) { screen = "servers" }
                        Spacer(Modifier.height(12.dp))
                        Text("ТЕСТОВАЯ ВЕРСИЯ • 0.1.0", color = Muted.copy(.75f), fontSize = 10.sp, letterSpacing = 1.4.sp, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                    }
                } else {
                    Column(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { screen = "home" }) { Icon(Icons.Default.ArrowBack, "Назад", tint = White) }
                            Column {
                                Text("ВЫБОР СЕРВЕРА", color = White, fontSize = 19.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                                Text("Выбери, где начнётся твоя история", color = Muted, fontSize = 11.sp)
                            }
                        }
                        Spacer(Modifier.height(18.dp))
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Panel).padding(horizontal = 14.dp, vertical = 13.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Search, null, tint = Muted)
                            Spacer(Modifier.width(10.dp))
                            BasicTextField(search, { search = it }, singleLine = true,
                                textStyle = androidx.compose.ui.text.TextStyle(color = White, fontSize = 14.sp),
                                decorationBox = { inner -> Box { if (search.isEmpty()) Text("Поиск сервера...", color = Muted); inner() } },
                                modifier = Modifier.fillMaxWidth())
                        }
                        Spacer(Modifier.height(14.dp))
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
                            items(testServers.filter { it.title.contains(search, true) || it.tag.contains(search, true) }) { server ->
                                ServerCard(server, selectedServer == server.id) {
                                    selectedServer = server.id
                                    prefs.edit().putInt("server_id", server.id).apply()
                                }
                            }
                        }
                    }
                    Column(Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 16.dp)) {
                        PrimaryButton("ИГРАТЬ", Icons.Default.PlayArrow) {
                            if (nickname.matches(Regex("[A-Za-z0-9]+_[A-Za-z0-9]+"))) showNotice = true
                            else screen = "home"
                        }
                        Spacer(Modifier.height(8.dp))
                        Text("Сейчас используются демонстрационные серверы", color = Muted, fontSize = 10.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                    }
                }
            }

            if (showSettings) {
                AlertDialog(
                    onDismissRequest = { showSettings = false },
                    containerColor = Color(0xFF191B21),
                    title = { Text("Настройки", color = White, fontWeight = FontWeight.Bold) },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            SettingSwitch("Анимации интерфейса", "Плавные переходы и эффекты", animations) {
                                animations = it; prefs.edit().putBoolean("animations", it).apply()
                            }
                            SettingSwitch("Вибрация", "Отклик при нажатии", vibration) {
                                vibration = it; prefs.edit().putBoolean("vibration", it).apply()
                            }
                            SettingSwitch("Высокое качество", "Приоритет качества фоновых изображений", highQuality) {
                                highQuality = it; prefs.edit().putBoolean("quality", it).apply()
                            }
                            Text("Версия лаунчера: 0.1.0-test", color = Muted, fontSize = 11.sp)
                            Text("Все параметры сохраняются на устройстве.", color = Muted, fontSize = 11.sp)
                        }
                    },
                    confirmButton = { TextButton(onClick = { showSettings = false }) { Text("ГОТОВО", color = AccentLight) } }
                )
            }

            if (showNotice) {
                AlertDialog(
                    onDismissRequest = { showNotice = false },
                    containerColor = Color(0xFF191B21),
                    title = { Text("Тестовый запуск", color = White, fontWeight = FontWeight.Bold) },
                    text = { Text("Ник: $nickname\nСервер: HOLD RUSSIA | $selectedServer\n\nЭто демонстрационный экран. Подключение к игровому серверу и загрузка игровых файлов пока не включены.", color = Muted) },
                    confirmButton = { TextButton(onClick = { showNotice = false }) { Text("ПОНЯТНО", color = AccentLight) } }
                )
            }
        }
    }
}

@Composable
private fun PrimaryButton(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(58.dp).clip(RoundedCornerShape(17.dp))
            .background(Brush.horizontalGradient(listOf(Accent, Color(0xFF87383E))))
            .clickable(onClick = onClick).padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = White)
        Spacer(Modifier.width(10.dp))
        Text(label, color = White, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, letterSpacing = 1.5.sp)
    }
}

@Composable
private fun ServerCard(server: GameServer, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
            .background(if (selected) Color(0xCC512B30) else Panel)
            .border(1.dp, if (selected) AccentLight.copy(.75f) else Color.White.copy(.10f), RoundedCornerShape(18.dp))
            .clickable(onClick = onClick).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(42.dp).clip(RoundedCornerShape(13.dp)).background(Accent.copy(.2f)), contentAlignment = Alignment.Center) {
            Text(server.id.toString().padStart(2, '0'), color = AccentLight, fontWeight = FontWeight.Black, fontSize = 16.sp)
        }
        Spacer(Modifier.width(13.dp))
        Column(Modifier.weight(1f)) {
            Text(server.title, color = White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Spacer(Modifier.height(4.dp))
            Text(server.tag, color = Muted, fontSize = 9.sp, letterSpacing = 1.sp)
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(6.dp).clip(CircleShape).background(Color(0xFF69C58B)))
                Spacer(Modifier.width(6.dp))
                Text("${server.online} / ${server.capacity} игроков", color = Muted, fontSize = 10.sp)
            }
        }
        if (selected) {
            Icon(Icons.Default.Check, null, tint = AccentLight, modifier = Modifier.size(22.dp))
        } else {
            Icon(Icons.Default.ExpandMore, null, tint = Muted)
        }
    }
}

@Composable
private fun SettingSwitch(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, color = White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = Muted, fontSize = 10.sp)
        }
        Switch(checked = checked, onCheckedChange = onChange, colors = SwitchDefaults.colors(checkedThumbColor = White, checkedTrackColor = Accent))
    }
}
