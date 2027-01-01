package com.morotv82.universalglass

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.compose.runtime.mutableStateListOf

data class ThemeNotification(
    val key: String,
    val packageName: String,
    val appName: String,
    val title: String,
    val message: String,
    val postedAt: Long
)

object ThemeNotificationStore {
    val active = mutableStateListOf<ThemeNotification>()

    @Synchronized
    fun upsert(item: ThemeNotification) {
        val index = active.indexOfFirst { it.key == item.key }
        if (index >= 0) active[index] = item else active.add(0, item)
    }

    @Synchronized
    fun remove(key: String) {
        active.removeAll { it.key == key }
    }

    @Synchronized
    fun clear() {
        active.clear()
    }
}

class ThemeNotificationListener : NotificationListenerService() {
    override fun onListenerConnected() {
        super.onListenerConnected()
        activeNotifications?.forEach(::publish)
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        publish(sbn)
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification) {
        ThemeNotificationStore.remove(sbn.key)
    }

    private fun publish(sbn: StatusBarNotification) {
        val notification = sbn.notification ?: return
        if ((notification.flags and Notification.FLAG_ONGOING_EVENT) != 0) return
        val extras = notification.extras
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val message = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()
            ?: extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
        if (title.isBlank() && message.isBlank()) return
        val appName = runCatching {
            packageManager.getApplicationLabel(
                packageManager.getApplicationInfo(sbn.packageName, 0)
            ).toString()
        }.getOrDefault(sbn.packageName)
        ThemeNotificationStore.upsert(
            ThemeNotification(sbn.key, sbn.packageName, appName, title, message, sbn.postTime)
        )
    }
}
