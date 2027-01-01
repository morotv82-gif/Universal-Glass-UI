package com.morotv82.universalglass

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.graphics.drawable.Drawable
import android.util.Xml
import org.xmlpull.v1.XmlPullParser
import java.util.concurrent.ConcurrentHashMap

data class InstalledIconPack(val packageName: String, val label: String)

object IconPackRepository {
    private val mappingCache = ConcurrentHashMap<String, Map<String, String>>()

    fun discover(context: Context): List<InstalledIconPack> {
        val actions = listOf(
            "org.adw.launcher.THEMES",
            "com.novalauncher.THEME",
            "com.teslacoilsw.launcher.THEME"
        )
        val found = linkedMapOf<String, InstalledIconPack>()
        actions.forEach { action ->
            val intent = Intent(action)
            val matches: List<ResolveInfo> =
                if (android.os.Build.VERSION.SDK_INT >= 33) {
                    context.packageManager.queryIntentActivities(
                        intent, PackageManager.ResolveInfoFlags.of(0)
                    )
                } else {
                    @Suppress("DEPRECATION")
                    context.packageManager.queryIntentActivities(intent, 0)
                }
            matches.forEach { info ->
                val pkg = info.activityInfo?.packageName ?: return@forEach
                found[pkg] = InstalledIconPack(
                    pkg, info.loadLabel(context.packageManager).toString()
                )
            }
        }
        return found.values.sortedBy { it.label.lowercase() }
    }

    fun iconFor(
        context: Context,
        packPackage: String?,
        appPackage: String,
        activityName: String
    ): Drawable? {
        if (packPackage.isNullOrBlank()) return null
        val mappings = mappingCache[packPackage]
            ?: loadMappings(context, packPackage).also { mappingCache[packPackage] = it }
        val normalizedActivity =
            if (activityName.startsWith(".")) appPackage + activityName else activityName
        val component = "ComponentInfo{$appPackage/$normalizedActivity}"
        val drawableName = mappings[component] ?: return null
        return runCatching {
            val resources = context.packageManager.getResourcesForApplication(packPackage)
            val id = resources.getIdentifier(drawableName, "drawable", packPackage)
            if (id == 0) null else resources.getDrawable(id, context.theme)
        }.getOrNull()
    }

    private fun loadMappings(context: Context, packPackage: String): Map<String, String> {
        val result = HashMap<String, String>()
        runCatching {
            val packContext = context.createPackageContext(packPackage, 0)
            val parser = Xml.newPullParser()
            packContext.assets.open("appfilter.xml").use { stream ->
                parser.setInput(stream, "UTF-8")
                var event = parser.eventType
                while (event != XmlPullParser.END_DOCUMENT) {
                    if (event == XmlPullParser.START_TAG && parser.name == "item") {
                        val component = parser.getAttributeValue(null, "component")
                        val drawable = parser.getAttributeValue(null, "drawable")
                        if (!component.isNullOrBlank() && !drawable.isNullOrBlank()) {
                            result[component] = drawable
                        }
                    }
                    event = parser.next()
                }
            }
        }
        return result
    }
}