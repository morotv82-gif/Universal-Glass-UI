package com.morotv82.universalglass

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.morotv82.universalglass.compat.CapabilityReport
import com.morotv82.universalglass.compat.CapabilityState
import com.morotv82.universalglass.designsystem.GlassTokens

private enum class Screen(val label: String, val symbol: String) {
 HOME("الرئيسية", "⌂"), CONTROL("مركز التحكم", "◈"),
 WALLPAPER("الخلفيات", "▧"), SETTINGS("الإعدادات", "⚙")
}

class MainActivity : ComponentActivity() {
 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState)
  enableEdgeToEdge()
  setContent { GlassApp() }
 }
}

@Composable
private fun GlassApp() {
 var screen by remember { mutableStateOf(Screen.HOME) }
 var blur by remember { mutableFloatStateOf(0.55f) }
 var glow by remember { mutableStateOf(true) }
 var motion by remember { mutableStateOf(true) }
 MaterialTheme(colorScheme = darkColorScheme(
  background = GlassTokens.Background, surface = GlassTokens.Surface,
  primary = GlassTokens.Accent, onBackground = GlassTokens.TextPrimary,
  onSurface = GlassTokens.TextPrimary
 )) {
  Box(Modifier.fillMaxSize().background(Brush.linearGradient(
   listOf(Color(0xFF111D34), GlassTokens.Background, Color(0xFF17132D))
  ))) {
   Column(Modifier.fillMaxSize().statusBarsPadding()) {
    Header()
    Box(Modifier.weight(1f).fillMaxWidth()) {
     when (screen) {
      Screen.HOME -> HomeScreen { screen = it }
      Screen.CONTROL -> ControlScreen()
      Screen.WALLPAPER -> WallpaperScreen()
      Screen.SETTINGS -> SettingsScreen(blur, { blur = it }, glow, { glow = it }, motion, { motion = it })
     }
    }
    BottomBar(screen) { screen = it }
   }
  }
 }
}

@Composable
private fun Header() {
 Row(Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 14.dp),
  verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
  Column {
   Text("UNIVERSAL", color = GlassTokens.TextSecondary, fontSize = 10.sp, letterSpacing = 3.sp, fontWeight = FontWeight.Bold)
   Text("Glass UI", color = GlassTokens.TextPrimary, fontSize = 25.sp, fontWeight = FontWeight.SemiBold)
  }
  Box(Modifier.size(42.dp).clip(CircleShape).background(Color(0x3391D8FF))
   .border(1.dp, GlassTokens.Outline, CircleShape), contentAlignment = Alignment.Center) {
   Text("UG", color = GlassTokens.Accent, fontWeight = FontWeight.Bold)
  }
 }
}

@Composable
private fun HomeScreen(onNavigate: (Screen) -> Unit) {
 LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 24.dp),
  verticalArrangement = Arrangement.spacedBy(16.dp)) {
  item {
   GlassCard(Modifier.fillMaxWidth(), 22.dp) {
    Text("واجهة واحدة. تحكم أوسع.", color = GlassTokens.TextPrimary, fontSize = 25.sp, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(8.dp))
    Text("تجربة زجاجية مستقلة تتكيف مع إمكانيات جهازك، بدون Root.", color = GlassTokens.TextSecondary, fontSize = 14.sp, lineHeight = 22.sp)
    Spacer(Modifier.height(20.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
     StatusPill("ALPHA 0.1", GlassTokens.Accent)
     StatusPill("ROOTLESS", GlassTokens.AccentViolet)
    }
   }
  }
  item { SectionTitle("مساحاتك") }
  item {
   Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
    FeatureCard("مركز التحكم", "إجراءاتك السريعة", "◈", Modifier.weight(1f)) { onNavigate(Screen.CONTROL) }
    FeatureCard("استوديو الخلفيات", "عمق وطبقات", "▧", Modifier.weight(1f)) { onNavigate(Screen.WALLPAPER) }
   }
  }
  item {
   GlassCard(Modifier.fillMaxWidth(), 18.dp) {
    Row(verticalAlignment = Alignment.CenterVertically) {
     Column(Modifier.weight(1f)) {
      Text("توافق الجهاز", color = GlassTokens.TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
      Text("فحص أولي لقدرات Android المتاحة", color = GlassTokens.TextSecondary, fontSize = 12.sp)
     }
     Text("LIVE", color = Color(0xFF8BE0BD), fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
    Spacer(Modifier.height(14.dp))
    val report = CapabilityReport.collect()
    Text(report.count { it.state == CapabilityState.SUPPORTED }.toString() + " من " + report.size + " قدرات متاحة مبدئياً",
     color = GlassTokens.Accent, fontSize = 14.sp)
   }
  }
  item { SectionTitle("مصمم حتى يتطور") }
  item {
   GlassCard(Modifier.fillMaxWidth(), 18.dp) {
    Text("المظهر الزجاجي", color = GlassTokens.TextPrimary, fontWeight = FontWeight.SemiBold)
    Text("شفافية • إضاءة • حواف ناعمة • تباين قابل للقراءة", color = GlassTokens.TextSecondary, fontSize = 12.sp)
   }
  }
 }
}

@Composable
private fun ControlScreen() {
 var wifi by remember { mutableStateOf(true) }
 var bluetooth by remember { mutableStateOf(false) }
 var torch by remember { mutableStateOf(false) }
 var quiet by remember { mutableStateOf(false) }
 LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
  item {
   Text("مركز التحكم", color = GlassTokens.TextPrimary, fontSize = 28.sp, fontWeight = FontWeight.Bold)
   Text("لوحة مستقلة لإجراءات التطبيق والاختصارات المدعومة.", color = GlassTokens.TextSecondary, fontSize = 13.sp)
  }
  item {
   Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
    ToggleTile("Wi-Fi", "شبكة لاسلكية", "⌁", wifi, { wifi = it }, Modifier.weight(1f))
    ToggleTile("Bluetooth", "اتصال قريب", "ᛒ", bluetooth, { bluetooth = it }, Modifier.weight(1f))
   }
  }
  item {
   Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
    ToggleTile("Flashlight", "مصباح يدوي", "✦", torch, { torch = it }, Modifier.weight(1f))
    ToggleTile("Do not disturb", "وضع الهدوء", "◌", quiet, { quiet = it }, Modifier.weight(1f))
   }
  }
  item {
   GlassCard(Modifier.fillMaxWidth(), 18.dp) {
    Text("حدود النموذج", color = GlassTokens.TextPrimary, fontWeight = FontWeight.SemiBold)
    Spacer(Modifier.height(6.dp))
    Text("هذه مفاتيح تجريبية محلية داخل التطبيق حالياً؛ لا تغيّر إعدادات النظام. ربط الإجراءات الفعلية سيستخدم واجهات Android الرسمية وصلاحياتها.", color = GlassTokens.TextSecondary, fontSize = 12.sp, lineHeight = 19.sp)
   }
  }
 }
}

@Composable
private fun WallpaperScreen() {
 Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
  Text("استوديو الخلفيات", color = GlassTokens.TextPrimary, fontSize = 28.sp, fontWeight = FontWeight.Bold)
  Text("جهّز خلفيات بطبقات وتأثير عمق، مع إبقاء المعالجة محلية.", color = GlassTokens.TextSecondary, fontSize = 13.sp)
  GlassCard(Modifier.fillMaxWidth().height(330.dp), 18.dp) {
   Box(Modifier.fillMaxSize().clip(RoundedCornerShape(22.dp))
    .background(Brush.linearGradient(listOf(Color(0xFF263D62), Color(0xFF17152E), Color(0xFF4B315B)))),
    contentAlignment = Alignment.Center) {
    Box(Modifier.size(170.dp).offset(x = 18.dp, y = 28.dp).clip(CircleShape).background(Color(0x556FBAE9)))
    Box(Modifier.size(145.dp).offset(x = (-16).dp, y = (-12).dp).clip(CircleShape)
     .background(Brush.radialGradient(listOf(Color(0xFFB8DFFF), Color(0x336F8CCB), Color.Transparent))))
    Text("DEPTH STUDIO", color = Color.White, fontSize = 13.sp, letterSpacing = 4.sp, fontWeight = FontWeight.Bold)
   }
  }
  GlassCard(Modifier.fillMaxWidth(), 18.dp) {
   Text("قريباً في Alpha", color = GlassTokens.TextPrimary, fontWeight = FontWeight.SemiBold)
   Text("استيراد صورة عبر Photo Picker، قصّها، إنشاء طبقات، ثم تصديرها إلى منتقي خلفيات Android. هذه معاينة تصميمية فقط.", color = GlassTokens.TextSecondary, fontSize = 12.sp, lineHeight = 19.sp)
  }
 }
}

@Composable
private fun SettingsScreen(
 blur: Float, onBlur: (Float) -> Unit, glow: Boolean, onGlow: (Boolean) -> Unit,
 motion: Boolean, onMotion: (Boolean) -> Unit
) {
 LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
  item { Text("تخصيص الواجهة", color = GlassTokens.TextPrimary, fontSize = 27.sp, fontWeight = FontWeight.Bold) }
  item {
   GlassCard(Modifier.fillMaxWidth(), 18.dp) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
     Text("شدة الزجاج", color = GlassTokens.TextPrimary, fontWeight = FontWeight.SemiBold)
     Text((blur * 100).toInt().toString() + "%", color = GlassTokens.Accent)
    }
    Slider(value = blur, onValueChange = onBlur, colors = SliderDefaults.colors(thumbColor = GlassTokens.Accent, activeTrackColor = GlassTokens.Accent))
    SettingSwitch("الإضاءة المحيطية", glow, onGlow)
    SettingSwitch("الحركات الانتقالية", motion, onMotion)
    Text(if (motion) "الحركات مفضّلة في إعدادات المعاينة" else "تقليل الحركة مفعّل في إعدادات المعاينة",
     color = GlassTokens.TextSecondary, fontSize = 10.sp)
   }
  }
  item {
   GlassCard(Modifier.fillMaxWidth(), 18.dp, blur, glow) {
    Text("معاينة مباشرة للمظهر", color = GlassTokens.TextPrimary, fontWeight = FontWeight.SemiBold)
    Text("تتغير شفافية السطح وحدوده حسب الإعدادات أعلاه.", color = GlassTokens.TextSecondary, fontSize = 11.sp)
   }
  }
  item {
   GlassCard(Modifier.fillMaxWidth(), 18.dp) {
    Text("تشخيص التوافق", color = GlassTokens.TextPrimary, fontWeight = FontWeight.SemiBold)
    Spacer(Modifier.height(10.dp))
    CapabilityReport.collect().forEach { capability ->
     val stateLabel = when (capability.state) {
      CapabilityState.SUPPORTED -> "متاح" to Color(0xFF8BE0BD)
      CapabilityState.UNSUPPORTED -> "غير مدعوم" to Color(0xFFFFB18B)
      CapabilityState.PERMISSION_REQUIRED -> "يتطلب موافقة" to GlassTokens.AccentViolet
     }
     Row(Modifier.fillMaxWidth().padding(vertical = 9.dp), verticalAlignment = Alignment.Top) {
      Column(Modifier.weight(1f)) {
       Text(capability.title, color = GlassTokens.TextPrimary, fontSize = 13.sp)
       Text(capability.detail, color = GlassTokens.TextSecondary, fontSize = 11.sp, lineHeight = 16.sp)
      }
      Text(stateLabel.first, color = stateLabel.second, fontSize = 10.sp, fontWeight = FontWeight.Bold)
     }
    }
   }
  }
 }
}

@Composable
private fun SettingSwitch(title: String, checked: Boolean, onChange: (Boolean) -> Unit) {
 Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically,
  horizontalArrangement = Arrangement.SpaceBetween) {
  Text(title, color = GlassTokens.TextPrimary, fontSize = 13.sp)
  Switch(checked = checked, onCheckedChange = onChange)
 }
}

@Composable
private fun ToggleTile(title: String, subtitle: String, symbol: String, checked: Boolean,
 onChange: (Boolean) -> Unit, modifier: Modifier = Modifier) {
 GlassCard(modifier.height(138.dp).clickable { onChange(!checked) }, 16.dp) {
  Text(symbol, color = if (checked) GlassTokens.Accent else GlassTokens.TextSecondary, fontSize = 24.sp)
  Spacer(Modifier.height(12.dp))
  Text(title, color = GlassTokens.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
  Text(if (checked) "مفعّل كنموذج" else subtitle, color = GlassTokens.TextSecondary, fontSize = 10.sp)
 }
}

@Composable
private fun FeatureCard(title: String, subtitle: String, symbol: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
 GlassCard(modifier.height(142.dp).clickable(onClick = onClick), 16.dp) {
  Text(symbol, color = GlassTokens.Accent, fontSize = 25.sp)
  Spacer(Modifier.height(12.dp))
  Text(title, color = GlassTokens.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
  Text(subtitle, color = GlassTokens.TextSecondary, fontSize = 11.sp)
 }
}

@Composable
private fun GlassCard(
 modifier: Modifier = Modifier,
 padding: Dp = 18.dp,
 glassStrength: Float = 0.70f,
 glowEnabled: Boolean = true,
 content: @Composable ColumnScope.() -> Unit
) {
 val opacity = glassStrength.coerceIn(0.15f, 0.95f)
 val edge = if (glowEnabled) GlassTokens.Accent.copy(alpha = 0.48f) else GlassTokens.Outline
 Column(modifier.clip(RoundedCornerShape(26.dp))
  .background(Brush.linearGradient(listOf(Color(0xFF23354C).copy(alpha = opacity), Color(0xFF121D30).copy(alpha = opacity))))
  .border(1.dp, edge, RoundedCornerShape(26.dp))
  .padding(padding), content = content)
}

@Composable
private fun StatusPill(label: String, tint: Color) {
 Box(Modifier.clip(CircleShape).background(tint.copy(alpha = 0.13f))
  .border(1.dp, tint.copy(alpha = 0.35f), CircleShape).padding(horizontal = 12.dp, vertical = 6.dp)) {
  Text(label, color = tint, fontSize = 9.sp, letterSpacing = 1.sp, fontWeight = FontWeight.Bold)
 }
}

@Composable
private fun SectionTitle(label: String) {
 Text(label, color = GlassTokens.TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
}

@Composable
private fun BottomBar(selected: Screen, onSelect: (Screen) -> Unit) {
 Row(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 14.dp, vertical = 10.dp)
  .clip(RoundedCornerShape(24.dp)).background(Color(0xB51B2940))
  .border(1.dp, GlassTokens.Outline, RoundedCornerShape(24.dp)).padding(6.dp),
  horizontalArrangement = Arrangement.SpaceAround) {
  Screen.entries.forEach { item ->
   val active = item == selected
   Column(Modifier.weight(1f).clip(RoundedCornerShape(18.dp))
    .background(if (active) Color(0x4491D8FF) else Color.Transparent)
    .clickable { onSelect(item) }.padding(vertical = 9.dp),
    horizontalAlignment = Alignment.CenterHorizontally) {
    Text(item.symbol, color = if (active) GlassTokens.Accent else GlassTokens.TextSecondary, fontSize = 18.sp)
    Text(item.label, color = if (active) GlassTokens.TextPrimary else GlassTokens.TextSecondary, fontSize = 9.sp)
   }
  }
 }
}
