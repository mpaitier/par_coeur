package com.mpaitier.parcoeur.features.deadline.presentation.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
private val CHAPTER_LIST_MAX_HEIGHT = 220.dp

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

                SectionTitle(
                    iconRes = R.drawable.ic_menu_book,
                    text = stringResource(R.string.deadline_chapters_label),
                    count = if (chapters.isEmpty()) {
                        null
                    } else {
                        stringResource(R.string.deadline_chapters_count, selectedChapterIds.size, chapters.size)
                    }
                )
                if (chapters.isEmpty()) {
                    Text(
                        text = stringResource(R.string.deadline_no_chapter),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    ChapterChecklist(
                        chapters = chapters,
                        selectedIds = selectedChapterIds,
                        onToggle = { id ->
                            if (id in selectedChapterIds) selectedChapterIds.remove(id) else selectedChapterIds.add(id)
                        }
                    )
                }

                SectionTitle(
                    iconRes = R.drawable.ic_notifications,
                    text = stringResource(R.string.deadline_reminders_label)
                )
                ReminderChips(days = reminderDays, onRemove = { reminderDays.remove(it) })
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = newReminderText,
                        // Digits only: the field is a number of days
                        onValueChange = { text ->
                            newReminderText = text.filter { it.isDigit() }.take(MAX_REMINDER_DIGITS)
                        },
                        modifier = Modifier.weight(1f),
                        label = { Text(text = stringResource(R.string.deadline_reminder_days_label)) },
                        singleLine = true,
                        shape = CircleShape
                    )
                    FilledTonalIconButton(
                        onClick = { addReminder() },
                        enabled = newReminderText.isNotEmpty(),
                        modifier = Modifier.padding(start = 8.dp)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_add),
                            contentDescription = stringResource(R.string.deadline_reminder_add)
                        )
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

// Title of a part of the dialog, with its icon and, on the right, an optional counter
@Composable
private fun SectionTitle(@DrawableRes iconRes: Int, text: String, count: String? = null) {
    Row(modifier = Modifier.padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Text(
            text = text,
            modifier = Modifier
                .weight(1f)
                .padding(start = 8.dp),
            style = MaterialTheme.typography.titleSmall
        )
        if (count != null) {
            Text(
                text = count,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// Chapters of the course in a rounded box of limited height, scrolled inside.
// A tap anywhere on a row checks or unchecks it; checked rows are tinted.
@Composable
private fun ChapterChecklist(chapters: List<Chapter>, selectedIds: List<String>, onToggle: (String) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = colors.surfaceContainerHighest,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .heightIn(max = CHAPTER_LIST_MAX_HEIGHT)
                .verticalScroll(rememberScrollState())
                .padding(4.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            chapters.forEach { chapter ->
                val checked = chapter.id in selectedIds
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.small)
                        .background(if (checked) colors.primaryContainer else Color.Transparent)
                        .clickable { onToggle(chapter.id) }
                        .padding(end = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(checked = checked, onCheckedChange = null, modifier = Modifier.padding(12.dp))
                    Text(
                        text = chapter.title,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (checked) colors.onPrimaryContainer else colors.onSurface
                    )
                }
            }
        }
    }
}

// Reminders as rounded tags "J-7 ✕", the cross removes one
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ReminderChips(days: List<Int>, onRemove: (Int) -> Unit) {
    if (days.isEmpty()) {
        Text(
            text = stringResource(R.string.deadline_no_reminder),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        return
    }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        days.forEach { day ->
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.secondaryContainer) {
                Row(
                    modifier = Modifier.padding(start = 14.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.deadline_reminder_item, day),
                        style = MaterialTheme.typography.labelLarge
                    )
                    IconButton(onClick = { onRemove(day) }, modifier = Modifier.size(32.dp)) {
                        Icon(
                            painter = painterResource(R.drawable.ic_close),
                            contentDescription = stringResource(R.string.action_remove),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}
