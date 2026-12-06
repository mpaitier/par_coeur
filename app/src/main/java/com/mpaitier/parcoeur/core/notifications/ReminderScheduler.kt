package com.mpaitier.parcoeur.core.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.content.edit
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.features.deadline.domain.entities.Reminder
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

// Plans the reminders with AlarmManager. Each sync cancels the alarms planned by the
// previous one, then plans the given reminders: the alarms always match the data.
// Alarms are inexact (no special permission needed) and are lost when the phone
// restarts, which is why BootReceiver syncs again after a restart.
class ReminderScheduler(private val context: Context) {
    private val alarmManager = context.getSystemService(AlarmManager::class.java)
    private val preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
    private val dateFormatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL)

    fun sync(reminders: List<Reminder>) {
        preferences.getStringSet(KEY_SCHEDULED, emptySet()).orEmpty().forEach { cancel(it) }
        reminders.forEach { schedule(it) }
        preferences.edit { putStringSet(KEY_SCHEDULED, reminders.map { it.key }.toSet()) }
    }

    private fun schedule(reminder: Reminder) {
        val title = context.getString(R.string.reminder_notification_title, reminder.deadlineTitle, reminder.courseName)
        val text = context.getString(
            R.string.reminder_notification_text,
            reminder.daysBefore,
            dateFormatter.format(reminder.deadlineDate)
        )
        val intent = reminderIntent()
            .putExtra(ReminderReceiver.EXTRA_NOTIFICATION_ID, reminder.key.hashCode())
            .putExtra(ReminderReceiver.EXTRA_TITLE, title)
            .putExtra(ReminderReceiver.EXTRA_TEXT, text)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            reminder.key.hashCode(),
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val triggerAtMillis = reminder.triggerAt.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
    }

    private fun cancel(key: String) {
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            key.hashCode(),
            reminderIntent(),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_NO_CREATE
        )
        pendingIntent?.let {
            alarmManager.cancel(it)
            it.cancel()
        }
    }

    private fun reminderIntent(): Intent = Intent(context, ReminderReceiver::class.java)

    private companion object {
        const val PREFERENCES_NAME = "par_coeur_reminders"
        const val KEY_SCHEDULED = "scheduled_reminder_keys"
    }
}
