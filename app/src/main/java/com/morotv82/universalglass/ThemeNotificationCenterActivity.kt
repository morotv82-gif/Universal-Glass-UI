package com.morotv82.universalglass

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.DateFormat
import java.util.Date

class ThemeNotificationCenterActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                background = Color(0xFF101827),
                surface = Color(0xFF202D40),
                primary = Color(0xFF8DDCFF)
            )) {
                NotificationCenterScreen(
                    onGrantAccess = {
                        runCatching { startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) }
                    }
                )
            }
        }
    }
}

@Composable
private fun NotificationCenterScreen(onGrantAccess: () -> Unit) {
    val notifications = ThemeNotificationStore.active
    Column(
        Modifier.fillMaxSize().background(Color(0xFF101827)).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("مركز الإشعارات", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
        Text(
            "يعرض الإشعارات التي يسمح Android للتطبيق بقراءتها. منح الوصول اختياري ويمكن سحبه من إعدادات النظام.",
            color = Color(0xFFB7C5D8), fontSize = 12.sp, lineHeight = 19.sp
        )
        Button(onClick = onGrantAccess, modifier = Modifier.fillMaxWidth()) {
            Text("إعداد صلاحية الوصول للإشعارات")
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("الإشعارات النشطة", color = Color.White, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.weight(1f))
            Text(notifications.size.toString(), color = Color(0xFF8DDCFF))
        }
        if (notifications.isEmpty()) {
            Text("ماكو إشعارات متاحة حالياً، أو أن صلاحية الوصول غير مفعّلة.", color = Color(0xFFB7C5D8), fontSize = 13.sp)
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(notifications.toList(), key = { it.key }) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF202D40))
                    ) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(item.appName, color = Color(0xFF8DDCFF), fontSize = 11.sp, modifier = Modifier.weight(1f))
                                Text(
                                    DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(item.postedAt)),
                                    color = Color(0xFF8D9CB1), fontSize = 10.sp
                                )
                            }
                            if (item.title.isNotBlank()) {
                                Text(item.title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            }
                            if (item.message.isNotBlank()) {
                                Text(item.message, color = Color(0xFFD1D9E5), fontSize = 12.sp, lineHeight = 18.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
