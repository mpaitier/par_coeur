package com.mpaitier.parcoeur.features.deadline.domain.usecases

import com.mpaitier.parcoeur.features.deadline.domain.entities.DeadlineDetails
import com.mpaitier.parcoeur.features.deadline.domain.entities.Reminder
import com.mpaitier.parcoeur.features.settings.domain.repositories.SettingsRepository
import java.time.LocalDateTime
import java.time.LocalTime
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

// Reminders still to send: for each deadline and each "days before" value, a notification
// at 9:00 on that day. Reminders whose time has passed are left out, and there are none
// at all when the user turned notifications off in the settings.
// clock gives the current local time; tests replace it.
class GetUpcomingRemindersUseCase(
    private val getDeadlineDetails: GetDeadlineDetailsUseCase,
    private val settingsRepository: SettingsRepository,
    private val clock: () -> LocalDateTime = LocalDateTime::now
) {
    operator fun invoke(): Flow<List<Reminder>> = combine(
        getDeadlineDetails(),
        settingsRepository.getSettings()
    ) { deadlines, settings ->
        if (settings.notificationsEnabled) upcomingReminders(deadlines) else emptyList()
    }

    private fun upcomingReminders(deadlines: List<DeadlineDetails>): List<Reminder> {
        val now = clock()
        return deadlines.flatMap { details ->
            details.deadline.reminderDays.map { days ->
                Reminder(
                    key = "${details.deadline.id}:$days",
                    triggerAt = details.deadline.date.minusDays(days.toLong()).atTime(REMINDER_TIME),
                    deadlineTitle = details.deadline.title,
                    courseName = details.course.name,
                    deadlineDate = details.deadline.date,
                    daysBefore = days
                )
            }
        }.filter { it.triggerAt.isAfter(now) }.sortedBy { it.triggerAt }
    }

    companion object {
        val REMINDER_TIME: LocalTime = LocalTime.of(9, 0)
    }
}
