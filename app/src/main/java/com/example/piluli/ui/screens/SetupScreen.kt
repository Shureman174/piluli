package com.example.piluli.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.piluli.R
import com.example.piluli.data.PillSettings
import com.example.piluli.data.SettingsValidationErrors
import com.example.piluli.data.SettingsValidator
import java.util.Locale

private val SNOOZE_PRESETS = listOf(5, 10, 15, 30, 60)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SetupScreen(
    initialSettings: PillSettings,
    isEditing: Boolean,
    onSave: (PillSettings) -> Unit,
    onCancel: (() -> Unit)? = null
) {
    var pillCount by remember(initialSettings) { mutableStateOf(initialSettings.pillCount.toString()) }
    var currentPill by remember(initialSettings) { mutableStateOf(initialSettings.currentPill.toString()) }
    var breakDays by remember(initialSettings) { mutableStateOf(initialSettings.breakDays.toString()) }
    var isOnBreak by remember(initialSettings) { mutableStateOf(initialSettings.isOnBreak) }
    var currentBreakDay by remember(initialSettings) {
        mutableStateOf(if (initialSettings.currentBreakDay > 0) initialSettings.currentBreakDay.toString() else "1")
    }
    var hour by remember(initialSettings) { mutableIntStateOf(initialSettings.reminderHour) }
    var minute by remember(initialSettings) { mutableIntStateOf(initialSettings.reminderMinute) }
    var snoozeMinutes by remember(initialSettings) { mutableStateOf(initialSettings.snoozeMinutes.toString()) }
    var isLoop by remember(initialSettings) { mutableStateOf(initialSettings.isLoop) }
    var notificationsEnabled by remember(initialSettings) { mutableStateOf(initialSettings.notificationsEnabled) }

    var showTimePicker by remember { mutableStateOf(false) }
    var errors by remember { mutableStateOf(SettingsValidationErrors()) }

    val parsedBreakDays = breakDays.trim().toIntOrNull() ?: 0
    val hasBreakConfigured = parsedBreakDays > 0

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(
                            if (isEditing) R.string.setup_title_edit else R.string.setup_title_first
                        )
                    )
                },
                navigationIcon = {
                    if (isEditing && onCancel != null) {
                        IconButton(onClick = onCancel) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.setup_cancel)
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = pillCount,
                onValueChange = {
                    pillCount = it.filter(Char::isDigit)
                    errors = errors.copy(pillCount = null)
                },
                label = { Text(stringResource(R.string.setup_pill_count_label)) },
                isError = errors.pillCount != null,
                supportingText = errors.pillCount?.let { msg -> { Text(msg) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = breakDays,
                onValueChange = {
                    val digits = it.filter(Char::isDigit)
                    breakDays = digits
                    if ((digits.toIntOrNull() ?: 0) == 0) {
                        isOnBreak = false
                    }
                    errors = errors.copy(breakDays = null)
                },
                label = { Text(stringResource(R.string.setup_break_days_label)) },
                isError = errors.breakDays != null,
                supportingText = errors.breakDays?.let { msg -> { Text(msg) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            if (hasBreakConfigured) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.setup_on_break_label),
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Switch(
                        checked = isOnBreak,
                        onCheckedChange = {
                            isOnBreak = it
                            errors = errors.copy(currentBreakDay = null, currentPill = null)
                        }
                    )
                }
            }

            if (isOnBreak && hasBreakConfigured) {
                OutlinedTextField(
                    value = currentBreakDay,
                    onValueChange = {
                        currentBreakDay = it.filter(Char::isDigit)
                        errors = errors.copy(currentBreakDay = null)
                    },
                    label = { Text(stringResource(R.string.setup_current_break_day_label)) },
                    isError = errors.currentBreakDay != null,
                    supportingText = errors.currentBreakDay?.let { msg -> { Text(msg) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                OutlinedTextField(
                    value = currentPill,
                    onValueChange = {
                        currentPill = it.filter(Char::isDigit)
                        errors = errors.copy(currentPill = null)
                    },
                    label = { Text(stringResource(R.string.setup_current_pill_label)) },
                    isError = errors.currentPill != null,
                    supportingText = errors.currentPill?.let { msg -> { Text(msg) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.setup_reminder_time_label),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = String.format(Locale.getDefault(), "%02d:%02d", hour, minute),
                            style = MaterialTheme.typography.headlineMedium
                        )
                    }
                    OutlinedButton(onClick = { showTimePicker = true }) {
                        Text(stringResource(R.string.setup_change_time))
                    }
                }
            }
            errors.time?.let { msg ->
                Text(
                    text = msg,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            OutlinedTextField(
                value = snoozeMinutes,
                onValueChange = {
                    snoozeMinutes = it.filter(Char::isDigit)
                    errors = errors.copy(snoozeMinutes = null)
                },
                label = { Text(stringResource(R.string.setup_snooze_minutes_label)) },
                isError = errors.snoozeMinutes != null,
                supportingText = errors.snoozeMinutes?.let { msg -> { Text(msg) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                SNOOZE_PRESETS.forEach { preset ->
                    FilterChip(
                        selected = snoozeMinutes.trim().toIntOrNull() == preset,
                        onClick = {
                            snoozeMinutes = preset.toString()
                            errors = errors.copy(snoozeMinutes = null)
                        },
                        label = { Text("$preset мин") }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.setup_loop_label),
                    style = MaterialTheme.typography.bodyLarge
                )
                Switch(checked = isLoop, onCheckedChange = { isLoop = it })
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.setup_notifications_enabled_label),
                    style = MaterialTheme.typography.bodyLarge
                )
                Switch(
                    checked = notificationsEnabled,
                    onCheckedChange = { notificationsEnabled = it }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    val (validated, validationErrors) = SettingsValidator.validate(
                        pillCountText = pillCount,
                        currentPillText = currentPill,
                        breakDaysText = breakDays,
                        isOnBreak = isOnBreak && hasBreakConfigured,
                        currentBreakDayText = currentBreakDay,
                        hour = hour,
                        minute = minute,
                        snoozeMinutesText = snoozeMinutes
                    )
                    errors = validationErrors
                    if (validated != null) {
                        val positionChanged =
                            validated.pillCount != initialSettings.pillCount ||
                                validated.currentPill != initialSettings.currentPill ||
                                validated.breakDays != initialSettings.breakDays ||
                                validated.currentBreakDay != initialSettings.currentBreakDay

                        onSave(
                            validated.copy(
                                isLoop = isLoop,
                                notificationsEnabled = notificationsEnabled,
                                isFirstRun = false,
                                isPackCompleted = false,
                                lastTakenDate = if (positionChanged) null else initialSettings.lastTakenDate
                            )
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    stringResource(
                        if (isEditing) R.string.setup_save_edit else R.string.setup_save_first
                    )
                )
            }

            if (isEditing && onCancel != null) {
                TextButton(
                    onClick = onCancel,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.setup_cancel))
                }
            }
        }
    }

    if (showTimePicker) {
        val timePickerState = rememberTimePickerState(
            initialHour = hour,
            initialMinute = minute,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text(stringResource(R.string.setup_time_picker_title)) },
            text = { TimePicker(state = timePickerState) },
            confirmButton = {
                TextButton(
                    onClick = {
                        hour = timePickerState.hour
                        minute = timePickerState.minute
                        errors = errors.copy(time = null)
                        showTimePicker = false
                    }
                ) {
                    Text(stringResource(R.string.setup_ok))
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text(stringResource(R.string.setup_cancel))
                }
            }
        )
    }
}