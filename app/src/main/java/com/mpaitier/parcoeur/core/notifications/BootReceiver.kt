package com.mpaitier.parcoeur.core.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.mpaitier.parcoeur.core.di.AppContainer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

// Alarms are cleared when the phone restarts: plans the reminders again
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        // Keeps the receiver alive until the reminders are planned
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.Default).launch {
            try {
                val reminders = AppContainer.getUpcomingRemindersUseCase()().first()
                ReminderScheduler(context.applicationContext).sync(reminders)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
