package com.aiexile.animetrack.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aiexile.animetrack.R
import com.aiexile.animetrack.ui.icons.AppIcon
import com.aiexile.animetrack.ui.icons.rememberAppIconPainter
import com.aiexile.animetrack.util.formatAirDateDisplay
import com.aiexile.animetrack.util.parseAirDateToLocalDate
import java.time.YearMonth

/** 放送日期可选完整日期或仅年月；未定时不保存具体日期。 */
@Composable
fun AirDateEditor(
    airDate: String?,
    onAirDateChange: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    var showPicker by rememberSaveable { mutableStateOf(false) }
    val displayText = formatAirDateDisplay(airDate)
        ?: stringResource(R.string.detail_air_date_undetermined)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(SquircleShape(8.dp))
            .clickable { showPicker = true }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            painter = rememberAppIconPainter(AppIcon.CALENDAR_MONTH),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = displayText,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    if (showPicker) {
        val initialDate = parseAirDateToLocalDate(airDate)
        val initialMonthOnly = airDate?.let { runCatching { YearMonth.parse(it) }.isSuccess } == true
        WheelDatePickerDialog(
            title = stringResource(R.string.detail_edit_air_date),
            initialDate = initialDate,
            allowYearMonth = true,
            initialYearMonthOnly = initialMonthOnly,
            hasExistingValue = !airDate.isNullOrBlank(),
            onConfirm = { date, monthOnly ->
                val result = when {
                    date == null -> null
                    date == initialDate && monthOnly == initialMonthOnly -> airDate
                    monthOnly -> YearMonth.from(date).toString()
                    else -> date.toString()
                }
                if (result != airDate) onAirDateChange(result)
                showPicker = false
            },
            onDismiss = { showPicker = false }
        )
    }
}
