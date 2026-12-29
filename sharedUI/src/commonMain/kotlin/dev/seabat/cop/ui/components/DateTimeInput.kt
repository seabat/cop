package dev.seabat.cop.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDialog
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cop.sharedui.generated.resources.Res
import cop.sharedui.generated.resources.cancel
import cop.sharedui.generated.resources.date_change
import cop.sharedui.generated.resources.event_24px
import cop.sharedui.generated.resources.ok
import cop.sharedui.generated.resources.schedule_24px
import cop.sharedui.generated.resources.time_change
import cop.sharedui.generated.resources.time_select
import dev.seabat.cop.ui.theme.CopTheme
import dev.seabat.cop.ui.util.dateText
import dev.seabat.cop.ui.util.formatTime
import dev.seabat.cop.ui.util.toLocalDate
import dev.seabat.cop.ui.util.toPickerMillis
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.atTime
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** 日時の入力。日付と時刻のボタンから、それぞれの選択画面を開く */
@Composable
fun DateTimeInput(
    label: String,
    dateTime: LocalDateTime,
    onDateChange: (LocalDate) -> Unit,
    onTimeChange: (LocalTime) -> Unit,
    modifier: Modifier = Modifier
) {
    var isDateOpen by rememberSaveable { mutableStateOf(false) }
    var isTimeOpen by rememberSaveable { mutableStateOf(false) }

    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        // 文字を大きくして1行に収まらなければ、時刻を次の行に送る
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(onClick = { isDateOpen = true }, modifier = Modifier.heightIn(min = 48.dp)) {
                Icon(
                    painter = painterResource(Res.drawable.event_24px),
                    contentDescription = stringResource(Res.string.date_change),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(dateText(dateTime.date))
            }
            OutlinedButton(onClick = { isTimeOpen = true }, modifier = Modifier.heightIn(min = 48.dp)) {
                Icon(
                    painter = painterResource(Res.drawable.schedule_24px),
                    contentDescription = stringResource(Res.string.time_change),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(formatTime(dateTime.time))
            }
        }
    }

    if (isDateOpen) {
        DateDialog(
            date = dateTime.date,
            onSelect = {
                isDateOpen = false
                onDateChange(it)
            },
            onDismiss = { isDateOpen = false }
        )
    }
    if (isTimeOpen) {
        TimeDialog(
            time = dateTime.time,
            onSelect = {
                isTimeOpen = false
                onTimeChange(it)
            },
            onDismiss = { isTimeOpen = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DateDialog(
    date: LocalDate,
    onSelect: (LocalDate) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state = rememberDatePickerState(initialSelectedDateMillis = date.toPickerMillis())
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = { state.selectedDateMillis?.let { onSelect(it.toLocalDate()) } },
                enabled = state.selectedDateMillis != null
            ) {
                Text(stringResource(Res.string.ok))
            }
        },
        modifier = modifier,
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(Res.string.cancel)) }
        }
    ) {
        DatePicker(state = state, modifier = Modifier.verticalScroll(rememberScrollState()))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimeDialog(
    time: LocalTime,
    onSelect: (LocalTime) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state = rememberTimePickerState(initialHour = time.hour, initialMinute = time.minute, is24Hour = true)
    // AlertDialog は幅に上限があり、横向きで時刻と文字盤を並べると切れるため、専用のダイアログを使う
    TimePickerDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(Res.string.time_select),
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(bottom = 20.dp)
            )
        },
        modifier = modifier,
        confirmButton = {
            TextButton(onClick = { onSelect(LocalTime(state.hour, state.minute)) }) {
                Text(stringResource(Res.string.ok))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(Res.string.cancel)) }
        }
    ) {
        TimePicker(state = state)
    }
}

@Preview
@Composable
private fun DateTimeInputPreview() {
    CopTheme {
        DateTimeInput(
            label = "食べた日時",
            dateTime = LocalDate(2026, 12, 29).atTime(14, 5),
            onDateChange = {},
            onTimeChange = {}
        )
    }
}
