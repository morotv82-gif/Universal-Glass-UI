package com.morotv82.universalglass

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class ThemeStudioActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ThemeStudioScreen(
                onSetLauncher = {
                    runCatching { startActivity(Intent(Settings.ACTION_HOME_SETTINGS)) }
                },
                onOpenLauncher = {
                    runCatching { startActivity(Intent(this, ThemeLauncherActivity::class.java)) }
                },
                onOpenNotifications = {
                    runCatching {
                        startActivity(Intent(this, ThemeNotificationCenterActivity::class.java))
                    }
                }
            )
        }
    }
}

@Composable
private fun ThemeStudioScreen(
    onSetLauncher: () -> Unit,
    onOpenLauncher: () -> Unit,
    onOpenNotifications: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = remember {
        context.getSharedPreferences(ThemeCatalog.PREFS, android.content.Context.MODE_PRIVATE)
    }
    var selected by remember {
        mutableStateOf(prefs.getString(ThemeCatalog.KEY_ACTIVE_THEME, "ios") ?: "ios")
    }
    var message by remember {
        mutableStateOf("اختَر ثيم، طبّقه، وبعدها فعّل اللانچر من إعدادات الشاشة الرئيسية.")
    }
    var showIconPacks by remember { mutableStateOf(false) }
    var installedPacks by remember { mutableStateOf(IconPackRepository.discover(context)) }
    var activePack by remember {
        mutableStateOf(prefs.getString("active_icon_pack", "") ?: "")
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            background = Color(0xFF0D1422),
            surface = Color(0xFF172337),
            primary = Color(0xFF8DDCFF)
        )
    ) {
        LazyColumn(
            Modifier.fillMaxSize().background(
                Brush.linearGradient(listOf(Color(0xFF0A1220), Color(0xFF1B2940)))
            ),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    "THEME STORE",
                    color = Color(0xFF8DDCFF),
                    fontSize = 11.sp,
                    letterSpacing = 3.sp,
                    fontWeight = FontWeight.Bold
                )
                Text("اختَر شكل جهازك", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Text(
                    "الثيم يضبط واجهة اللانچر الخاص بالتطبيق. أجزاء HyperOS الأصلية تبقى تحت تحكم النظام.",
                    color = Color(0xFFB8C5D8), fontSize = 13.sp, lineHeight = 20.sp
                )
            }
            items(ThemeCatalog.themes.size) { index ->
                val theme = ThemeCatalog.themes[index]
                val active = selected == theme.id
                Column(
                    Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(theme.background)
                        .border(
                            if (active) 2.dp else 1.dp,
                            if (active) theme.accent else Color(0x447F9BB8),
                            RoundedCornerShape(24.dp)
                        )
                        .clickable { selected = theme.id }
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(theme.name, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Text(theme.subtitle, color = Color(0xFFB8C5D8), fontSize = 11.sp)
                        }
                        if (active) Text("محدد", color = theme.accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        repeat(4) { n ->
                            Box(
                                Modifier.weight(1f).height(58.dp)
                                    .clip(RoundedCornerShape(theme.iconShape.dp))
                                    .background(if (n % 2 == 0) theme.surface else theme.accent.copy(alpha = 0.28f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(listOf("●", "✦", "◉", "◆")[n], color = theme.accent, fontSize = 20.sp)
                            }
                        }
                    }
                    Button(
                        onClick = {
                            selected = theme.id
                            prefs.edit().putString(ThemeCatalog.KEY_ACTIVE_THEME, theme.id).apply()
                            message = "تم حفظ " + theme.name + ". افتح اللانچر حتى تشوف التغيير."
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = theme.accent,
                            contentColor = Color(0xFF101722)
                        )
                    ) {
                        Text(if (active) "تطبيق هذا الثيم" else "اختيار وتطبيق")
                    }
                }
            }
            item {
                Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
                        .background(Color(0xAA172337)).padding(16.dp)
                ) {
                    Text(message, color = Color(0xFFB8C5D8), fontSize = 12.sp, lineHeight = 18.sp)
                    Spacer(Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = {
                            installedPacks = IconPackRepository.discover(context)
                            showIconPacks = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("اختيار حزمة الأيقونات" + if (activePack.isBlank()) " (الأصلية)" else " (مخصصة)")
                    }
                    Button(onClick = onSetLauncher, modifier = Modifier.fillMaxWidth()) {
                        Text("تعيين Universal Launcher كالشاشة الرئيسية")
                    }
                    OutlinedButton(onClick = onOpenLauncher, modifier = Modifier.fillMaxWidth()) {
                        Text("معاينة اللانچر")
                    }
                    OutlinedButton(onClick = onOpenNotifications, modifier = Modifier.fillMaxWidth()) {
                        Text("فتح مركز الإشعارات الخاص بالثيم")
                    }
                }
            }
        }
    }

    if (showIconPacks) {
        AlertDialog(
            onDismissRequest = { showIconPacks = false },
            title = { Text("حزم الأيقونات المتوافقة") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("الحزم المثبتة والمتوافقة مع معايير ADW / Nova / Tesla فقط تظهر هنا.")
                    TextButton(
                        onClick = {
                            activePack = ""
                            prefs.edit().remove("active_icon_pack").apply()
                            showIconPacks = false
                            message = "تم الرجوع إلى أيقونات التطبيقات الأصلية."
                        }
                    ) { Text("استخدام الأيقونات الأصلية") }
                    installedPacks.forEach { pack ->
                        TextButton(
                            onClick = {
                                activePack = pack.packageName
                                prefs.edit().putString("active_icon_pack", pack.packageName).apply()
                                showIconPacks = false
                                message = "تم اختيار حزمة " + pack.label + ". افتح اللانچر لمعاينة الأيقونات."
                            }
                        ) { Text(pack.label) }
                    }
                    if (installedPacks.isEmpty()) {
                        Text("ما لقينا حزم أيقونات متوافقة مثبتة حالياً.")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showIconPacks = false }) { Text("إغلاق") }
            }
        )
    }
}