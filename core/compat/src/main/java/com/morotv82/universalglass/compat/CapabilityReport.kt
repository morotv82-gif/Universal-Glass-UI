package com.morotv82.universalglass.compat
import android.os.Build
enum class CapabilityState { SUPPORTED, UNSUPPORTED, PERMISSION_REQUIRED }
data class Capability(val id: String, val title: String, val state: CapabilityState, val detail: String)
object CapabilityReport {
 fun collect(): List<Capability> = listOf(
  Capability("platform_blur", "Platform blur effects",
   if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) CapabilityState.SUPPORTED else CapabilityState.UNSUPPORTED,
   if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) "RenderEffect API is available; rendering fallback remains required." else "Translucent fallback is used on this Android version."),
  Capability("quick_settings", "Quick Settings tile integration",
   if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) CapabilityState.SUPPORTED else CapabilityState.UNSUPPORTED,
   "A user-added tile can launch supported app actions; it does not replace the system shade."),
  Capability("notification_access", "Notification companion", CapabilityState.PERMISSION_REQUIRED,
   "Not enabled in this prototype. Future integration requires explicit approval in Android settings."),
  Capability("wallpaper_picker", "Wallpaper export", CapabilityState.SUPPORTED,
   "The app can hand an exported image to Android's wallpaper flow.")
 )
}
