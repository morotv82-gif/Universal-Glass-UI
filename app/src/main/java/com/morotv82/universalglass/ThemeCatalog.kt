package com.morotv82.universalglass
import androidx.compose.ui.graphics.Color

data class DeviceTheme(val id:String,val name:String,val subtitle:String,val background:Color,val surface:Color,val accent:Color,val iconShape:Float,val columns:Int)
object ThemeCatalog {
 const val PREFS="glass_preferences"
 const val KEY_ACTIVE_THEME="active_theme_id"
 val themes=listOf(
  DeviceTheme("ios","iOS Inspired","أيقونات مستديرة وترتيب نظيف",Color(0xFF10131C),Color(0xFF252B38),Color(0xFF83B9FF),27f,4),
  DeviceTheme("glass","Liquid Glass","أسطح زجاجية وإضاءة باردة",Color(0xFF101C2C),Color(0xAA263C56),Color(0xFF8DDCFF),23f,4),
  DeviceTheme("pixel","Pixel Minimal","ألوان هادئة ومساحات واضحة",Color(0xFF171923),Color(0xFF303542),Color(0xFFC4B8FF),18f,5),
  DeviceTheme("dark","Midnight","مظهر داكن عالي التباين",Color(0xFF080A0F),Color(0xFF1B2029),Color(0xFF8BE0BD),15f,4)
 )
 fun get(id:String?):DeviceTheme=themes.firstOrNull{it.id==id}?:themes.first()
}
