package com.mpaitier.parcoeur

import android.app.Application
import com.mpaitier.parcoeur.core.di.AppContainer
import com.mpaitier.parcoeur.core.notifications.ReminderNotifications
import com.mpaitier.parcoeur.core.notifications.ReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class ParCoeurApplication : Application() {
    // Lives as long as the app process
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        AppContainer.init(this)
        ReminderNotifications.createChannel(this)

        // Every change of a deadline, a course or a chapter plans the reminders again
        val scheduler = ReminderScheduler(this)
        applicationScope.launch {
            AppContainer.getUpcomingRemindersUseCase()().collect { scheduler.sync(it) }
        }
    }
}
