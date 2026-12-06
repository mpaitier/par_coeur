package com.mpaitier.parcoeur.features.deadline.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.features.chapter.domain.entities.Chapter
import com.mpaitier.parcoeur.features.deadline.domain.entities.Deadline
import com.mpaitier.parcoeur.features.deadline.presentation.viewmodels.DeadlineForm
import com.mpaitier.parcoeur.shared.components.rememberFullDateFormatter
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

private const val MAX_REMINDER_DIGITS = 3

// A list that survives a rotation, its items being saved one by one
@Composable
private fun <T : Any> rememberSaveableList(initial: List<T>): SnapshotStateList<T> = rememberSaveable(
    saver = listSaver(save = { it.toList() }, restore = { it.toMutableStateList() })
) { initial.toMutableStateList() }

// Creates or edits a deadline: title, date picked in a calendar, chapters to revise
// among those of the course, and reminders (days before the date).
// header is shown above the fields (the calendar puts the course choice there).
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeadlineDialog(
    title: String,
    confirmLabel: String,
    chapters: List<Chapter>,
    initialDate: LocalDate,
    onConfirm: (DeadlineForm) -> Unit,
    onDismiss: () -> Unit,
    initialTitle: String = "",
    initialChapterIds: List<String> = emptyList(),
    initialReminderDays: List<Int> = Deadline.DEFAULT_REMINDER_DAYS,
    canConfirm: Boolean = true,
    header: (@Composable () -> Unit)? = null
) {
    var deadlineTitle by rememberSaveable { mutableStateOf(initialTitle) }
    // Stored as an epoch day, which survives a rotation
    var epochDay by rememberSaveable { mutableLongStateOf(initialDate.toEpochDay()) }
    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    val selectedChapterIds = rememberSaveableList(initialChapterIds)
    val reminderDays = rememberSaveableList(initialReminderDays)
    var newReminderText by rememberSaveable { mutableStateOf("") }
    val date = LocalDate.ofEpochDay(epochDay)
    val formatter = rememberFullDateFormatter()

    fun addReminder() {
        val days = newReminderText.toIntOrNull()
        if (days != null && days > 0 && days !in reminderDays) {
            val sorted = (reminderDays + days).sortedDescending()
            reminderDays.clear()
            reminderDays.addAll(sorted)
        }
        newReminderText = ""
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = title) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                header?.invoke()
                OutlinedTextField(
                    value = deadlineTitle,
                    onValueChange = { deadlineTitle = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(text = stringResource(R.string.deadline_title_label)) },
                    singleLine = true
                )
                OutlinedButton(onClick = { showDatePicker = true }, modifier = Modifier.fillMaxWidth()) {
                    Icon(painter = painterResource(R.drawable.ic_event), contentDescription = null)
                    Text(text = formatter.format(date), modifier = Modifier.padding(start = 8.dp))
                }

                SectionTitle(text = stringResource(R.string.deadline_chapters_label))
                if (chapters.isEmpty()) {
                    Text(
                        text = stringResource(R.string.deadline_no_chapter),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                chapters.forEach { chapter ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = chapter.id in selectedChapterIds,
                            onCheckedChange = { checked ->
                                if (checked) {
                                    selectedChapterIds.add(
                                        chapter.id
                                    )
                                } else {
                                    selectedChapterIds.remove(chapter.id)
                                }
                            }
                        )
                        Text(text = chapter.title, style = MaterialTheme.typography.bodyMedium)
                    }
                }

                SectionTitle(text = stringResource(R.string.deadline_reminders_label))
                if (reminderDays.isEmpty()) {
                    Text(
                        text = stringResource(R.string.deadline_no_reminder),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                reminderDays.forEach { days ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = stringResource(R.string.deadline_reminder_item, days),
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodyMedium
                        )
                        IconButton(onClick = { reminderDays.remove(days) }) {
                            Icon(
                                painter = painterResource(R.drawable.ic_close),
                                contentDescription = stringResource(R.string.action_remove)
                            )
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = newReminderText,
                        // Digits only: the field is a number of days
                        onValueChange = { text ->
                            newReminderText = text.filter { it.isDigit() }.take(MAX_REMINDER_DIGITS)
                        },
                        modifier = Modifier.width(140.dp),
                        label = { Text(text = stringResource(R.string.deadline_reminder_days_label)) },
                        singleLine = true
                    )
                    TextButton(onClick = { addReminder() }, enabled = newReminderText.isNotEmpty()) {
                        Text(text = stringResource(R.string.action_add))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirm(
                        DeadlineForm(
                            title = deadlineTitle.trim(),
                            date = date,
                            // Keep the order of the chapters in the course
                            chapterIds = chapters.map { it.id }.filter { it in selectedChapterIds },
                            reminderDays = reminderDays.toList()
                        )
                    )
                },
                enabled = canConfirm && deadlineTitle.isNotBlank()
            ) {
                Text(text = confirmLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.action_cancel))
            }
        }
    )

    if (showDatePicker) {
        // The date picker works with UTC milliseconds
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { millis ->
                            epochDay = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate().toEpochDay()
                        }
                        showDatePicker = false
                    }
                ) {
                    Text(text = stringResource(R.string.action_ok))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(text = stringResource(R.string.action_cancel))
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text = text, style = MaterialTheme.typography.titleSmall)
}
