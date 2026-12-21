package ru.holdrussia.launcher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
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
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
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
import kotlinx.coroutines.delay

private val Bg = Color(0xFF090A0D)
private val Panel = Color(0xD916181D)
private val Panel2 = Color(0xFF17191F)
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
    @Suppress("DEPRECATION")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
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
    var introFinished by remember { mutableStateOf(false) }
    val introAlpha = remember { Animatable(0f) }
    val introScale = remember { Animatable(0.94f) }

    LaunchedEffect(Unit) {
        delay(180)
        introAlpha.animateTo(1f, tween(850))
        introScale.animateTo(1f, tween(850))
        delay(850)
        introAlpha.animateTo(0f, tween(650))
        introScale.animateTo(1.035f, tween(650))
        introFinished = true
    }

    MaterialTheme(colorScheme = darkColorScheme(
        background = Bg, surface = Panel2, primary = AccentLight,
        onBackground = White, onSurface = White
    )) {
        BoxWithConstraints(Modifier.fillMaxSize().background(Bg)) {
            val landscape = maxWidth > maxHeight
            Box(Modifier.fillMaxSize()) {
                AsyncImage(
                    model = "https://i.postimg.cc/rp1CfYGm/1000002577.jpg",
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize().blur(5.dp).graphicsLayer { alpha = 0.96f },
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop
                )
                Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.45f)))
                Box(Modifier.fillMaxSize().background(
                    Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.30f), Color.Transparent, Bg.copy(alpha = 0.88f)))
                ))

                Column(Modifier.fillMaxSize().padding(horizontal = if (landscape) 30.dp else 18.dp, vertical = 10.dp)) {
                    Row(
                        Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column {
                                Text("HOLD", color = White, fontSize = 23.sp, fontWeight = FontWeight.Black, letterSpacing = 3.sp)
                                Text("RUSSIA", color = AccentLight, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 5.sp)
                            }
                            if (landscape) {
                                Spacer(Modifier.width(22.dp))
                                Box(Modifier.width(1.dp).height(30.dp).background(Color.White.copy(.16f)))
                                Spacer(Modifier.width(18.dp))
                                Text("ИГРОВОЙ МИР ЖДЁТ ТЕБЯ", color = Muted, fontSize = 10.sp, letterSpacing = 1.7.sp)
                            }
                        }
                        Row(
                            Modifier.size(44.dp).clip(CircleShape).background(Panel)
                                .border(1.dp, Color.White.copy(.15f), CircleShape).clickable { showSettings = true },
                            horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Settings, contentDescription = "Настройки", tint = White)
                        }
                    }

                    if (screen == "home") {
                        if (landscape) {
                            Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                                Column(
                                    Modifier.weight(1.08f).fillMaxHeight().padding(start = 8.dp, end = 28.dp),
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text("ТВОЯ ИГРА.", color = White, fontSize = 35.sp, fontWeight = FontWeight.Black, letterSpacing = 1.2.sp)
                                    Text("ТВОИ ПРАВИЛА.", color = AccentLight, fontSize = 31.sp, fontWeight = FontWeight.Black)
                                    Spacer(Modifier.height(12.dp))
                                    Text("Добро пожаловать в HOLD RUSSIA — мир, в котором начинается твоя история.", color = Muted, fontSize = 13.sp, lineHeight = 19.sp)
                                    Spacer(Modifier.height(22.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(Modifier.size(7.dp).clip(CircleShape).background(Color(0xFF70C990)))
                                        Spacer(Modifier.width(8.dp))
                                        Text("ЛАУНЧЕР • ТЕСТОВАЯ ВЕРСИЯ 0.2.0", color = Muted, fontSize = 9.sp, letterSpacing = 1.2.sp)
                                    }
                                }
                                Column(
                                    Modifier.weight(.92f).fillMaxHeight().padding(start = 12.dp, end = 10.dp),
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text("ИГРОВОЙ НИКНЕЙМ", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.7.sp)
                                    Spacer(Modifier.height(8.dp))
                                    NicknameField(nickname) { value ->
                                        nickname = value.filter { it.isLetterOrDigit() || it == '_' }.take(24)
                                        prefs.edit().putString("nickname", nickname).apply()
                                    }
                                    Spacer(Modifier.height(7.dp))
                                    Text("Формат: Name_Surname", color = Muted, fontSize = 10.sp)
                                    Spacer(Modifier.height(19.dp))
                                    PrimaryButton("ИГРАТЬ", Icons.Default.PlayArrow) { screen = "servers" }
                                    Spacer(Modifier.height(10.dp))
                                    Text("Выбрать сервер можно на следующем экране", color = Muted, fontSize = 10.sp, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                                }
                            }
                        } else {
                            Column(Modifier.fillMaxSize().padding(horizontal = 10.dp), verticalArrangement = Arrangement.Center) {
                                Text("ТВОЯ ИГРА.", color = White, fontSize = 30.sp, fontWeight = FontWeight.Black)
                                Text("ТВОИ ПРАВИЛА.", color = AccentLight, fontSize = 26.sp, fontWeight = FontWeight.Black)
                                Spacer(Modifier.height(10.dp))
                                Text("Добро пожаловать в мир HOLD RUSSIA", color = Muted, fontSize = 13.sp)
                                Spacer(Modifier.height(22.dp))
                                Text("ИГРОВОЙ НИКНЕЙМ", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                                Spacer(Modifier.height(8.dp))
                                NicknameField(nickname) { value ->
                                    nickname = value.filter { it.isLetterOrDigit() || it == '_' }.take(24)
                                    prefs.edit().putString("nickname", nickname).apply()
                                }
                                Spacer(Modifier.height(20.dp))
                                PrimaryButton("ИГРАТЬ", Icons.Default.PlayArrow) { screen = "servers" }
                            }
                        }
                    } else {
                        if (landscape) {
                            Row(Modifier.fillMaxSize().padding(bottom = 4.dp), horizontalArrangement = Arrangement.spacedBy(22.dp)) {
                                Column(Modifier.weight(1.08f).fillMaxHeight()) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(onClick = { screen = "home" }, modifier = Modifier.size(38.dp)) {
                                            Icon(Icons.Default.ArrowBack, "Назад", tint = White)
                                        }
                                        Column {
                                            Text("ВЫБОР СЕРВЕРА", color = White, fontSize = 18.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                                            Text("Выбери сервер для подключения", color = Muted, fontSize = 10.sp)
                                        }
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    SearchField(search) { search = it }
                                    Spacer(Modifier.height(10.dp))
                                    LazyColumn(verticalArrangement = Arrangement.spacedBy(9.dp), contentPadding = PaddingValues(bottom = 10.dp)) {
                                        items(testServers.filter { it.title.contains(search, true) || it.tag.contains(search, true) }) { server ->
                                            ServerCard(server, selectedServer == server.id) {
                                                selectedServer = server.id
                                                prefs.edit().putInt("server_id", server.id).apply()
                                            }
                                        }
                                    }
                                }
                                Column(
                                    Modifier.weight(.92f).fillMaxHeight().padding(vertical = 8.dp),
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    val chosen = testServers.first { it.id == selectedServer }
                                    Text("ВЫБРАННЫЙ СЕРВЕР", color = Muted, fontSize = 10.sp, letterSpacing = 1.5.sp)
                                    Spacer(Modifier.height(10.dp))
                                    Text(chosen.title, color = White, fontSize = 22.sp, fontWeight = FontWeight.Black)
                                    Text(chosen.tag, color = AccentLight, fontSize = 10.sp, letterSpacing = 1.5.sp)
                                    Spacer(Modifier.height(18.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(Modifier.size(8.dp).clip(CircleShape).background(Color(0xFF70C990)))
                                        Spacer(Modifier.width(8.dp))
                                        Text("СЕРВЕР ДОСТУПЕН", color = White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text("\${chosen.online} / \${chosen.capacity} игроков онлайн", color = Muted, fontSize = 12.sp)
                                    Spacer(Modifier.height(24.dp))
                                    PrimaryButton("ПОДКЛЮЧИТЬСЯ", Icons.Default.PlayArrow) {
                                        if (nickname.matches(Regex("[A-Za-z0-9]+_[A-Za-z0-9]+"))) showNotice = true
                                        else screen = "home"
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    Text("Данные серверов демонстрационные", color = Muted, fontSize = 9.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                                }
                            }
                        } else {
                            Column(Modifier.fillMaxSize()) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = { screen = "home" }) { Icon(Icons.Default.ArrowBack, "Назад", tint = White) }
                                    Text("ВЫБОР СЕРВЕРА", color = White, fontSize = 18.sp, fontWeight = FontWeight.Black)
                                }
                                SearchField(search) { search = it }
                                Spacer(Modifier.height(10.dp))
                                LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                                    items(testServers.filter { it.title.contains(search, true) || it.tag.contains(search, true) }) { server ->
                                        ServerCard(server, selectedServer == server.id) {
                                            selectedServer = server.id
                                            prefs.edit().putInt("server_id", server.id).apply()
                                        }
                                    }
                                }
                                PrimaryButton("ПОДКЛЮЧИТЬСЯ", Icons.Default.PlayArrow) {
                                    if (nickname.matches(Regex("[A-Za-z0-9]+_[A-Za-z0-9]+"))) showNotice = true else screen = "home"
                                }
                            }
                        }
                    }
                }
            }

            if (!introFinished) {
                Box(Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
                    Column(
                        Modifier.graphicsLayer { alpha = introAlpha.value; scaleX = introScale.value; scaleY = introScale.value },
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("HOLD", color = White, fontSize = 43.sp, fontWeight = FontWeight.Black, letterSpacing = 8.sp)
                        Text("RUSSIA", color = AccentLight, fontSize = 19.sp, fontWeight = FontWeight.Bold, letterSpacing = 11.sp)
                    }
                }
            }

            if (showSettings) {
                AlertDialog(
                    onDismissRequest = { showSettings = false },
                    containerColor = Color(0xFF191B21),
                    title = { Text("Настройки", color = White, fontWeight = FontWeight.Bold) },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(13.dp)) {
                            SettingSwitch("Анимации интерфейса", "Плавные переходы и эффекты", animations) {
                                animations = it; prefs.edit().putBoolean("animations", it).apply()
                            }
                            SettingSwitch("Вибрация", "Отклик при нажатии", vibration) {
                                vibration = it; prefs.edit().putBoolean("vibration", it).apply()
                            }
                            SettingSwitch("Высокое качество", "Качество фоновых изображений", highQuality) {
                                highQuality = it; prefs.edit().putBoolean("quality", it).apply()
                            }
                            Text("Версия лаунчера: 0.2.0-test", color = Muted, fontSize = 11.sp)
                            Text("Настройки сохраняются на устройстве.", color = Muted, fontSize = 11.sp)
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
private fun NicknameField(nickname: String, onChange: (String) -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp)).background(Panel)
            .border(1.dp, Color.White.copy(.13f), RoundedCornerShape(15.dp)).padding(horizontal = 15.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BasicTextField(
            value = nickname, onValueChange = onChange, singleLine = true,
            textStyle = androidx.compose.ui.text.TextStyle(color = White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.None),
            decorationBox = { inner ->
                Box {
                    if (nickname.isEmpty()) Text("Введите игровой никнейм", color = Muted, fontSize = 13.sp)
                    inner()
                }
            },
            modifier = Modifier.weight(1f)
        )
        if (nickname.isNotEmpty()) Icon(Icons.Default.Check, null, tint = AccentLight, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun SearchField(value: String, onChange: (String) -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(13.dp)).background(Panel)
            .border(1.dp, Color.White.copy(.10f), RoundedCornerShape(13.dp)).padding(horizontal = 13.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Default.Search, null, tint = Muted, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(9.dp))
        BasicTextField(
            value = value, onValueChange = onChange, singleLine = true,
            textStyle = androidx.compose.ui.text.TextStyle(color = White, fontSize = 13.sp),
            decorationBox = { inner -> Box { if (value.isEmpty()) Text("Поиск сервера...", color = Muted, fontSize = 12.sp); inner() } },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun PrimaryButton(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(54.dp).clip(RoundedCornerShape(15.dp))
            .background(Brush.horizontalGradient(listOf(Accent, Color(0xFF87383E))))
            .clickable(onClick = onClick).padding(horizontal = 18.dp),
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = White, modifier = Modifier.size(19.dp))
        Spacer(Modifier.width(9.dp))
        Text(label, color = White, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, letterSpacing = 1.4.sp)
    }
}

@Composable
private fun ServerCard(server: GameServer, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp))
            .background(if (selected) Color(0xCC512B30) else Panel)
            .border(1.dp, if (selected) AccentLight.copy(.75f) else Color.White.copy(.10f), RoundedCornerShape(15.dp))
            .clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(38.dp).clip(RoundedCornerShape(11.dp)).background(Accent.copy(.2f)), contentAlignment = Alignment.Center) {
            Text(server.id.toString().padStart(2, '0'), color = AccentLight, fontWeight = FontWeight.Black, fontSize = 15.sp)
        }
        Spacer(Modifier.width(11.dp))
        Column(Modifier.weight(1f)) {
            Text(server.title, color = White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Text(server.tag, color = Muted, fontSize = 8.sp, letterSpacing = 1.sp)
            Spacer(Modifier.height(5.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(6.dp).clip(CircleShape).background(Color(0xFF70C990)))
                Spacer(Modifier.width(6.dp))
                Text("\${server.online} / \${server.capacity} игроков", color = Muted, fontSize = 9.sp)
            }
        }
        if (selected) Icon(Icons.Default.Check, null, tint = AccentLight, modifier = Modifier.size(20.dp))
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
