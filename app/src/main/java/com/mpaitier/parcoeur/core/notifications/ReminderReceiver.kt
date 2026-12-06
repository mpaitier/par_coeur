package com.mpaitier.parcoeur.core.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

// Woken up by AlarmManager when a reminder is due: shows its notification
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra(EXTRA_TITLE) ?: return
        val text = intent.getStringExtra(EXTRA_TEXT).orEmpty()
        val notificationId = intent.getIntExtra(EXTRA_NOTIFICATION_ID, title.hashCode())
        ReminderNotifications.show(context, notificationId, title, text)
    }

    companion object {
        const val EXTRA_NOTIFICATION_ID = "notification_id"
        const val EXTRA_TITLE = "title"
        const val EXTRA_TEXT = "text"
    }
}
