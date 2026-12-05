package com.aiexile.animetrack.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.aiexile.animetrack.R
import com.kez.picker.PickerDefaults
import com.kez.picker.date.DatePicker
import com.kez.picker.date.YearMonthPicker
import com.kez.picker.date.rememberDatePickerState
import com.kez.picker.date.rememberYearMonthPickerState
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

@Composable
internal fun WatchDatePickerDialog(
    title: String,
    timestamp: Long?,
    onConfirm: (Long?) -> Unit,
    onDismiss: () -> Unit
) {
    val zone = remember { ZoneId.systemDefault() }
    val initialDate = timestamp?.let { Instant.ofEpochMilli(it).atZone(zone).toLocalDate() }
    WheelDatePickerDialog(
        title = title,
        initialDate = initialDate,
        onConfirm = { date, _ ->
            // Keep existing time-of-day if only the date was inspected and confirmed unchanged.
            onConfirm(if (date == initialDate) timestamp else date?.atStartOfDay(zone)?.toInstant()?.toEpochMilli())
        },
        onDismiss = onDismiss
    )
}

/** The wheels edit a draft; only the confirm button reports a value to the caller. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun WheelDatePickerDialog(
    title: String,
    initialDate: LocalDate?,
    onConfirm: (LocalDate?, Boolean) -> Unit,
    onDismiss: () -> Unit,
    allowYearMonth: Boolean = false,
    initialYearMonthOnly: Boolean = false,
    hasExistingValue: Boolean = initialDate != null
) {
    // The library only accepts four-digit years from 1000 through 9999.
    val today = remember {
        LocalDate.now().let { it.withYear(it.year.coerceIn(1000, 9999)) }
    }
    val selectableInitialDate = initialDate?.takeIf { it.year in 1000..9999 }
    val seed = selectableInitialDate ?: today
    val years = remember(seed.year, today.year) {
        (minOf(1900, seed.year, today.year)..maxOf(2100, seed.year, today.year)).toList()
    }
    val dateItems = remember(years) { PickerDefaults.datePickerItems(yearItems = years) }
    val monthItems = remember(years) { PickerDefaults.yearMonthPickerItems(yearItems = years) }
    val dateState = rememberDatePickerState(
        items = dateItems,
        initialYear = seed.year,
        initialMonth = seed.monthValue,
        initialDay = seed.dayOfMonth
    )
    val monthState = rememberYearMonthPickerState(
        items = monthItems,
        initialYear = seed.year,
        initialMonth = seed.monthValue
    )
    var monthOnly by rememberSaveable { mutableStateOf(allowYearMonth && initialYearMonthOnly) }
    var hasSelection by rememberSaveable { mutableStateOf(initialDate != null) }
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    val yearLabel = stringResource(R.string.detail_year_label)
    val monthLabel = stringResource(R.string.detail_month_label)
    val dayLabel = stringResource(R.string.date_picker_day_label)
    val previousLabel = stringResource(R.string.date_picker_previous_value)
    val nextLabel = stringResource(R.string.date_picker_next_value)
    val columnSpacing = 4.dp
    val style = PickerDefaults.style(
        visibleItemsCount = 3,
        colors = PickerDefaults.colors(
            dividerColor = colors.outlineVariant,
            textColor = colors.onSurfaceVariant,
            selectedTextColor = colors.primary
        ),
        textStyles = PickerDefaults.textStyles(
            textStyle = typography.bodyLarge,
            selectedTextStyle = typography.titleLarge.copy(fontWeight = FontWeight.SemiBold)
        ),
        itemPadding = PaddingValues(horizontal = 2.dp, vertical = 11.dp)
    )

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .widthIn(max = 360.dp)
                .fillMaxWidth()
                .dialogBlurBehind(),
            shape = SquircleShape(24.dp),
            color = colors.surfaceContainerHigh
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(title, style = typography.titleLarge)
                if (allowYearMonth) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = !monthOnly,
                            onClick = {
                                if (monthOnly) {
                                    val month = YearMonth.of(monthState.selectedYear, monthState.selectedMonth)
                                    val day = dateState.selectedDay.coerceAtMost(month.lengthOfMonth())
                                    dateState.selectDate(month.year, month.monthValue, day)
                                    monthOnly = false
                                }
                            },
                            label = { Text(stringResource(R.string.detail_air_date_mode_full)) }
                        )
                        FilterChip(
                            selected = monthOnly,
                            onClick = {
                                if (!monthOnly) {
                                    monthState.selectYearMonth(dateState.selectedYear, dateState.selectedMonth)
                                    monthOnly = true
                                }
                            },
                            label = { Text(stringResource(R.string.detail_air_date_mode_year_month)) }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(columnSpacing)
                ) {
                    val labelStyle = typography.labelMedium.copy(color = colors.onSurfaceVariant)
                    Text(yearLabel, Modifier.weight(if (monthOnly) 1f else 1.2f), style = labelStyle, textAlign = TextAlign.Center)
                    Text(monthLabel, Modifier.weight(if (monthOnly) 1f else 0.8f), style = labelStyle, textAlign = TextAlign.Center)
                    if (!monthOnly) {
                        Text(dayLabel, Modifier.weight(0.8f), style = labelStyle, textAlign = TextAlign.Center)
                    }
                }
                if (monthOnly) {
                    YearMonthPicker(
                        state = monthState,
                        items = monthItems,
                        onSelectedYearMonthChange = { hasSelection = true },
                        style = style,
                        spacingBetweenPickers = columnSpacing,
                        semantics = PickerDefaults.yearMonthPickerSemantics(
                            yearPickerLabel = yearLabel,
                            monthPickerLabel = monthLabel,
                            previousItemActionLabel = previousLabel,
                            nextItemActionLabel = nextLabel
                        )
                    )
                } else {
                    DatePicker(
                        state = dateState,
                        items = dateItems,
                        onSelectedDateChange = { hasSelection = true },
                        style = style,
                        spacingBetweenPickers = columnSpacing,
                        semantics = PickerDefaults.datePickerSemantics(
                            yearPickerLabel = yearLabel,
                            monthPickerLabel = monthLabel,
                            dayPickerLabel = dayLabel,
                            previousItemActionLabel = previousLabel,
                            nextItemActionLabel = nextLabel
                        )
                    )
                }
                if (!hasSelection) {
                    Text(
                        text = stringResource(R.string.common_not_set),
                        style = typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )
                }

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.End)
                ) {
                    if (hasSelection) {
                        TextButton(onClick = { hasSelection = false }) {
                            Text(stringResource(R.string.common_clear))
                        }
                    } else {
                        TextButton(onClick = {
                            if (monthOnly) {
                                monthState.selectYearMonth(today.year, today.monthValue)
                            } else {
                                dateState.selectDate(today.year, today.monthValue, today.dayOfMonth)
                            }
                            hasSelection = true
                        }) {
                            Text(stringResource(if (monthOnly) R.string.date_picker_this_month else R.string.date_picker_today))
                        }
                    }
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(R.string.common_cancel))
                    }
                    Button(
                        enabled = hasSelection || hasExistingValue,
                        onClick = {
                            val result = when {
                                !hasSelection -> null
                                monthOnly -> LocalDate.of(monthState.selectedYear, monthState.selectedMonth, 1)
                                else -> LocalDate.of(dateState.selectedYear, dateState.selectedMonth, dateState.selectedDay)
                            }
                            onConfirm(result, monthOnly)
                        }
                    ) {
                        Text(stringResource(R.string.common_ok))
                    }
                }
            }
        }
    }
}
