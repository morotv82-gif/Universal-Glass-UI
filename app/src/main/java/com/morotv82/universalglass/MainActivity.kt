package com.morotv82.universalglass

import android.os.Bundle
import android.os.Build
import android.Manifest
import android.content.Intent
import android.app.NotificationManager
import android.app.WallpaperManager
import android.content.pm.PackageManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.provider.Settings
import android.app.StatusBarManager
import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.drawable.Icon
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.core.content.ContextCompat
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.segmentation.subject.SubjectSegmentation
import com.google.mlkit.vision.segmentation.subject.SubjectSegmenterOptions
import com.morotv82.universalglass.compat.CapabilityReport
import com.morotv82.universalglass.compat.CapabilityState
import com.morotv82.universalglass.designsystem.GlassTokens

private enum class Screen(val label: String, val symbol: String) {
 HOME("الرئيسية", "⌂"), CONTROL("مركز التحكم", "◈"),
 WALLPAPER("الخلفيات", "▧"), SETTINGS("الإعدادات", "⚙")
}

class MainActivity : ComponentActivity() {
 private var controlCenterRequest by mutableIntStateOf(0)

 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState)
  if (intent.getBooleanExtra(EXTRA_OPEN_CONTROL_CENTER, false)) controlCenterRequest++
  enableEdgeToEdge()
  setContent { GlassApp(controlCenterRequest) }
 }

 override fun onNewIntent(intent: android.content.Intent) {
  super.onNewIntent(intent)
  setIntent(intent)
  if (intent.getBooleanExtra(EXTRA_OPEN_CONTROL_CENTER, false)) controlCenterRequest++
 }

 companion object {
  const val EXTRA_OPEN_CONTROL_CENTER = "com.morotv82.universalglass.OPEN_CONTROL_CENTER"
 }
}

@Composable
private fun GlassApp(controlCenterRequest: Int) {
 val context = LocalContext.current
 val preferences = remember { context.getSharedPreferences("glass_preferences", Context.MODE_PRIVATE) }
 var screen by remember(controlCenterRequest) {
  mutableStateOf(if (controlCenterRequest > 0) Screen.CONTROL else Screen.HOME)
 }
 var blur by remember { mutableFloatStateOf(preferences.getFloat("glass_strength", 0.55f)) }
 var glow by remember { mutableStateOf(preferences.getBoolean("glow_enabled", true)) }
 var motion by remember { mutableStateOf(preferences.getBoolean("motion_enabled", true)) }
 var wallpaperUri by rememberSaveable { mutableStateOf<Uri?>(null) }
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
      Screen.WALLPAPER -> WallpaperScreen(wallpaperUri, onPick = { wallpaperUri = it })
      Screen.SETTINGS -> SettingsScreen(
       blur, { blur = it; preferences.edit().putFloat("glass_strength", it).apply() },
       glow, { glow = it; preferences.edit().putBoolean("glow_enabled", it).apply() },
       motion, { motion = it; preferences.edit().putBoolean("motion_enabled", it).apply() }
      )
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
 val context = LocalContext.current
 val cameraManager = remember { context.getSystemService(CameraManager::class.java) }
 val notificationManager = remember { context.getSystemService(NotificationManager::class.java) }
 var torch by remember { mutableStateOf(false) }
 var quiet by remember {
  mutableStateOf(notificationManager?.currentInterruptionFilter != NotificationManager.INTERRUPTION_FILTER_ALL)
 }
 var status by remember { mutableStateOf("إجراءات النظام تستخدم واجهات Android الرسمية، وبعضها يفتح صفحة الإعدادات.") }
 val cameraId = remember(cameraManager) {
  runCatching {
   cameraManager?.cameraIdList?.firstOrNull { id ->
    cameraManager.getCameraCharacteristics(id)
     .get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
   }
  }.getOrNull()
 }

 fun setTorch(enabled: Boolean) {
  val manager = cameraManager
  val id = cameraId
  if (manager == null || id == null) {
   status = "هذا الجهاز ما يوفّر فلاش كاميرا يمكن التحكم بيه."
   return
  }
  runCatching { manager.setTorchMode(id, enabled) }
   .onSuccess {
    torch = enabled
    status = if (enabled) "المصباح اليدوي مشتغل." else "المصباح اليدوي مطفأ."
   }
   .onFailure { error ->
    status = "تعذّر تغيير المصباح: ${error.localizedMessage ?: "تحقق من صلاحية الكاميرا أو استخدام تطبيق آخر للفلاش."}"
   }
 }

 val cameraPermission = rememberLauncherForActivityResult(
  ActivityResultContracts.RequestPermission()
 ) { granted ->
  if (granted) setTorch(true)
  else status = "لازم تسمح بصلاحية الكاميرا حتى نتحكم بالفلاش."
 }

 val dndSettings = rememberLauncherForActivityResult(
  ActivityResultContracts.StartActivityForResult()
 ) {
  val granted = notificationManager?.isNotificationPolicyAccessGranted == true
  quiet = notificationManager?.currentInterruptionFilter == NotificationManager.INTERRUPTION_FILTER_NONE
  status = if (granted) "صلاحية عدم الإزعاج صارت متاحة. اضغط المفتاح حتى تغيّر الوضع."
   else "صلاحية عدم الإزعاج ما انمنحت."
 }

 fun setQuietMode(enabled: Boolean) {
  val manager = notificationManager
  if (manager == null) {
   status = "خدمة الإشعارات غير متاحة على هذا الجهاز."
   return
  }
  if (!manager.isNotificationPolicyAccessGranted) {
   status = "افتح إعدادات الوصول إلى عدم الإزعاج وامنح التطبيق الصلاحية."
   runCatching {
    dndSettings.launch(Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS))
   }.onFailure {
    status = "تعذّر فتح إعدادات عدم الإزعاج."
   }
   return
  }
  runCatching {
   manager.setInterruptionFilter(
    if (enabled) NotificationManager.INTERRUPTION_FILTER_NONE
    else NotificationManager.INTERRUPTION_FILTER_ALL
   )
  }.onSuccess {
   quiet = enabled
   status = if (enabled) "تم تفعيل عدم الإزعاج." else "تم إيقاف عدم الإزعاج."
  }.onFailure { error ->
   status = "تعذّر تغيير وضع عدم الإزعاج: ${error.localizedMessage ?: "خطأ غير معروف"}"
  }
 }

 fun openSystemSettings(action: String, fallback: String, description: String) {
  val primary = Intent(action)
  val backup = Intent(fallback)
  runCatching {
   if (primary.resolveActivity(context.packageManager) != null) context.startActivity(primary)
   else context.startActivity(backup)
   status = "فتحنا إعدادات $description. التغيير يتم من صفحة النظام."
  }.onFailure {
   status = "ما قدرنا نفتح إعدادات $description."
  }
 }

 LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
  item {
   Text("مركز التحكم", color = GlassTokens.TextPrimary, fontSize = 28.sp, fontWeight = FontWeight.Bold)
   Text("اختصارات فعلية ضمن الصلاحيات التي يسمح بيها Android.", color = GlassTokens.TextSecondary, fontSize = 13.sp)
  }
  item {
   Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
    ActionTile("Wi-Fi", "إعدادات الشبكة", "⌁", Modifier.weight(1f)) {
     openSystemSettings("android.settings.panel.action.WIFI", Settings.ACTION_WIFI_SETTINGS, "Wi-Fi")
    }
    ActionTile("Bluetooth", "إعدادات الاتصال", "ᛒ", Modifier.weight(1f)) {
     openSystemSettings(Settings.ACTION_BLUETOOTH_SETTINGS, Settings.ACTION_BLUETOOTH_SETTINGS, "Bluetooth")
    }
   }
  }
  item {
   Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
    ToggleTile("Flashlight", "مصباح يدوي", "✦", torch, { enabled ->
     if (enabled && ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
      cameraPermission.launch(Manifest.permission.CAMERA)
     } else setTorch(enabled)
    }, Modifier.weight(1f))
    ToggleTile("Do not disturb", "وضع الهدوء", "◌", quiet, { setQuietMode(it) }, Modifier.weight(1f))
   }
  }
  item {
   GlassCard(Modifier.fillMaxWidth(), 18.dp) {
    Text("حالة الإجراءات", color = GlassTokens.TextPrimary, fontWeight = FontWeight.SemiBold)
    Spacer(Modifier.height(6.dp))
    Text(status, color = GlassTokens.TextSecondary, fontSize = 12.sp, lineHeight = 19.sp)
    Spacer(Modifier.height(8.dp))
    Text("Wi-Fi وBluetooth يفتحان إعدادات النظام. إذن الكاميرا يُستخدم لتشغيل الفلاش فقط دون التقاط صور. عدم الإزعاج يحتاج منح وصول خاص من إعدادات Android.", color = GlassTokens.TextSecondary, fontSize = 11.sp, lineHeight = 17.sp)
   }
  }
 }
}

@Composable
private fun WallpaperScreen(selectedUri: Uri?, onPick: (Uri?) -> Unit) {
 val context = LocalContext.current
 val scope = rememberCoroutineScope()
 var crop by remember { mutableStateOf(true) }
 var status by remember { mutableStateOf("اختَر صورة للبدء. ما نطلب صلاحية المعرض بالكامل.") }
 var applying by remember { mutableStateOf(false) }
 var segmenting by remember { mutableStateOf(false) }
 var depthBitmap by remember(selectedUri) { mutableStateOf<Bitmap?>(null) }
 val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
  depthBitmap = null
  onPick(uri)
  status = if (uri == null) "ما تم اختيار صورة." else "تم اختيار الصورة؛ المعالجة محلية داخل التطبيق."
 }
 val bitmapResult by produceState<Result<Bitmap?>?>(initialValue = null, selectedUri) {
  value = null
  if (selectedUri != null) {
   value = withContext(Dispatchers.IO) { runCatching { decodePreviewBitmap(context, selectedUri) } }
  }
 }
 val bitmap = bitmapResult?.getOrNull()
 val preview = depthBitmap ?: bitmap

 Column(Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
  Text("استوديو الخلفيات", color = GlassTokens.TextPrimary, fontSize = 27.sp, fontWeight = FontWeight.Bold)
  Text("افصل العنصر الأمامي بالذكاء الاصطناعي واصنع خلفية بطبقات وعمق بصري.", color = GlassTokens.TextSecondary, fontSize = 12.sp)
  Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
   Button(onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) {
    Text(if (selectedUri == null) "اختيار صورة" else "تغيير الصورة")
   }
   if (selectedUri != null) OutlinedButton(onClick = {
    depthBitmap = null
    onPick(null)
    status = "تم إلغاء اختيار الصورة."
   }) { Text("إزالة") }
  }
  Box(Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(24.dp))
   .background(Color(0xFF111A2B)).border(1.dp, GlassTokens.Outline, RoundedCornerShape(24.dp)),
   contentAlignment = Alignment.Center) {
   when {
    selectedUri == null -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
     Text("DEPTH STUDIO", color = GlassTokens.Accent, fontSize = 16.sp, letterSpacing = 3.sp, fontWeight = FontWeight.Bold)
     Spacer(Modifier.height(8.dp))
     Text("صورتك راح تظهر هنا", color = GlassTokens.TextSecondary, fontSize = 12.sp)
    }
    bitmapResult == null || segmenting -> CircularProgressIndicator(color = GlassTokens.Accent)
    bitmap == null -> Text("ما قدرنا نقرأ الصورة. جرّب صورة ثانية.", color = GlassTokens.TextSecondary, fontSize = 12.sp)
    preview != null -> Image(bitmap = preview.asImageBitmap(), contentDescription = "معاينة الخلفية", modifier = Modifier.fillMaxSize(), contentScale = if (crop) ContentScale.Crop else ContentScale.Fit)
   }
  }
  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
   FilterChip(selected = crop, onClick = { crop = true }, label = { Text("ملء الشاشة / قص") })
   FilterChip(selected = !crop, onClick = { crop = false }, label = { Text("إظهار الصورة كاملة") })
  }
  OutlinedButton(
   onClick = {
    val source = bitmap
    if (source == null || segmenting) return@OutlinedButton
    segmenting = true
    status = "جارٍ تهيئة نموذج فصل العناصر. أول تشغيل قد يحتاج تنزيل النموذج عبر Google Play services..."
    val segmenter = SubjectSegmentation.getClient(
     SubjectSegmenterOptions.Builder().enableForegroundBitmap().build()
    )
    segmenter.getInitTask()
     .addOnSuccessListener {
      segmenter.process(InputImage.fromBitmap(source, 0))
       .addOnSuccessListener { result ->
        val foreground = result.foregroundBitmap
        if (foreground == null) {
         status = "النموذج اشتغل لكن ما رجّع طبقة أمامية. جرّب صورة أوضح وبحجم 512×512 أو أكبر."
         segmenting = false
         segmenter.close()
        } else {
         scope.launch {
          try {
           val composed = withContext(Dispatchers.Default) {
            createDepthComposite(source, foreground)
           }
           depthBitmap = composed
           status = "تم فصل العنصر الأمامي وإنشاء طبقة خلفية ضبابية. تگدر هسه تطبق النتيجة."
          } catch (error: Exception) {
           status = "تم فصل العنصر لكن تعذّر تركيب الطبقات: ${error.localizedMessage ?: "قد تكون الصورة كبيرة على الذاكرة المتاحة."}"
          } finally {
           segmenting = false
           segmenter.close()
          }
         }
        }
       }
       .addOnFailureListener { error ->
        status = "فشل فصل العناصر: ${error.localizedMessage ?: "تحقق من Google Play services واتصال الإنترنت لأول تنزيل، ثم أعد المحاولة."}"
        segmenting = false
        segmenter.close()
       }
     }
     .addOnFailureListener { error ->
      status = "النموذج غير جاهز: ${error.localizedMessage ?: "تأكد من تحديث Google Play services واتصال الإنترنت ثم أعد المحاولة."}"
      segmenting = false
      segmenter.close()
     }
   },
   enabled = bitmap != null && !segmenting,
   modifier = Modifier.fillMaxWidth()
  ) {
   if (segmenting) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
   else Text(if (depthBitmap == null) "فصل العنصر وإضافة تأثير العمق" else "إعادة إنشاء طبقات العمق")
  }
  Button(onClick = {
   val source = preview
   if (source == null) status = "اختَر صورة صالحة أولاً." else {
    val image = if (crop) centerCropToAspect(
     source, context.resources.displayMetrics.widthPixels.toFloat() /
      context.resources.displayMetrics.heightPixels.toFloat()
    ) else source
    applying = true
    status = "جارٍ تطبيق الخلفية..."
    scope.launch {
     val result = withContext(Dispatchers.IO) {
      runCatching { WallpaperManager.getInstance(context).setBitmap(image) }
     }
     applying = false
     status = result.fold(
      { if (depthBitmap != null) "تم تطبيق الخلفية المركّبة بطبقات العمق." else "تم تطبيق الخلفية بنجاح." },
      { "تعذّر تطبيق الخلفية: ${it.localizedMessage ?: "خطأ غير معروف"}" }
     )
    }
   }
  }, enabled = preview != null && !applying && !segmenting, modifier = Modifier.fillMaxWidth()) {
   if (applying) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
   else Text(if (depthBitmap != null) "تطبيق خلفية العمق" else "تطبيق كخلفية النظام")
  }
  Text(status, color = GlassTokens.TextSecondary, fontSize = 11.sp, lineHeight = 16.sp)
 }
}

private fun createDepthComposite(source: Bitmap, foreground: Bitmap): Bitmap {
 val width = source.width
 val height = source.height
 val thumb = Bitmap.createScaledBitmap(source, (width / 24).coerceAtLeast(1), (height / 24).coerceAtLeast(1), true)
 val blurredBackground = Bitmap.createScaledBitmap(thumb, width, height, true)
 if (thumb !== blurredBackground && thumb !== source) thumb.recycle()
 val foregroundLayer = if (foreground.width == width && foreground.height == height) foreground
  else Bitmap.createScaledBitmap(foreground, width, height, true)
 val output = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
 val canvas = Canvas(output)
 canvas.drawBitmap(blurredBackground, 0f, 0f, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
 val shadow = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
  setShadowLayer((width * 0.008f).coerceAtLeast(6f), 0f, (height * 0.006f).coerceAtLeast(4f), 0x99000000.toInt())
 }
 canvas.drawBitmap(foregroundLayer, 0f, 0f, shadow)
 canvas.drawBitmap(foregroundLayer, 0f, 0f, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
 blurredBackground.recycle()
 if (foregroundLayer !== foreground) foregroundLayer.recycle()
 return output
}

private fun centerCropToAspect(source: Bitmap, targetAspect: Float): Bitmap {
 if (targetAspect <= 0f) return source
 val sourceAspect = source.width.toFloat() / source.height.toFloat()
 val cropWidth: Int
 val cropHeight: Int
 if (sourceAspect > targetAspect) {
  cropHeight = source.height
  cropWidth = (source.height * targetAspect).toInt().coerceIn(1, source.width)
 } else {
  cropWidth = source.width
  cropHeight = (source.width / targetAspect).toInt().coerceIn(1, source.height)
 }
 val left = (source.width - cropWidth) / 2
 val top = (source.height - cropHeight) / 2
 return Bitmap.createBitmap(source, left, top, cropWidth, cropHeight)
}

private fun decodePreviewBitmap(context: Context, uri: Uri): Bitmap? = runCatching {
 val resolver = context.contentResolver
 val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
 resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
 if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@runCatching null
 var sample = 1
 while (bounds.outWidth / sample > 2048 || bounds.outHeight / sample > 2048) sample *= 2
 val options = BitmapFactory.Options().apply { inSampleSize = sample; inPreferredConfig = Bitmap.Config.ARGB_8888 }
 resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
}.getOrNull()

@Composable
private fun SettingsScreen(
 blur: Float, onBlur: (Float) -> Unit, glow: Boolean, onGlow: (Boolean) -> Unit,
 motion: Boolean, onMotion: (Boolean) -> Unit
) {
 val context = LocalContext.current
 var tileStatus by remember { mutableStateOf("تگدر تضيف اختصار مركز التحكم إلى لوحة الإعدادات السريعة.") }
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
    Text("مركز التحكم السريع", color = GlassTokens.TextPrimary, fontWeight = FontWeight.SemiBold)
    Spacer(Modifier.height(8.dp))
    Text(tileStatus, color = GlassTokens.TextSecondary, fontSize = 11.sp, lineHeight = 17.sp)
    Spacer(Modifier.height(10.dp))
    Button(onClick = {
     if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      val manager = context.getSystemService(StatusBarManager::class.java)
      if (manager == null) {
       tileStatus = "النظام ما وفر خدمة إضافة الاختصار."
      } else {
       manager.requestAddTileService(
        ComponentName(context, GlassControlTileService::class.java),
        "Glass Control",
        Icon.createWithResource(context, R.drawable.ic_glass_tile),
        context.mainExecutor
       ) { result ->
        tileStatus = when (result) {
         StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ADDED -> "تمت إضافة Glass Control إلى اللوحة."
         StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED -> "الاختصار موجود مسبقاً باللوحة."
         StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_NOT_ADDED -> "ما تمت الإضافة. تگدر تضيفه يدوياً من تعديل لوحة الاختصارات."
         else -> "النظام ما كمل طلب الإضافة؛ جرّب الإضافة اليدوية من لوحة الاختصارات."
        }
       }
      }
     } else {
      tileStatus = "افتح لوحة الإعدادات السريعة، اختَر تعديل، وأضف Glass Control يدوياً."
     }
    }, modifier = Modifier.fillMaxWidth()) {
     Text("إضافة إلى لوحة الاختصارات")
    }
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
  Text(if (checked) "مفعّل" else subtitle, color = GlassTokens.TextSecondary, fontSize = 10.sp)
 }
}

@Composable
private fun ActionTile(title: String, subtitle: String, symbol: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
 GlassCard(modifier.height(138.dp).clickable(onClick = onClick), 16.dp) {
  Text(symbol, color = GlassTokens.Accent, fontSize = 24.sp)
  Spacer(Modifier.height(12.dp))
  Text(title, color = GlassTokens.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
  Text(subtitle, color = GlassTokens.TextSecondary, fontSize = 10.sp)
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
