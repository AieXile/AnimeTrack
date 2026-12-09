package com.aiexile.animetrack.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aiexile.animetrack.R
import com.aiexile.animetrack.ui.components.SquircleShape

@Composable
internal fun HomeReminderPill(
    showUnreadFeedback: Boolean,
    todayUpdateCount: Int?,
    modifier: Modifier = Modifier,
    onFeedbackClick: (() -> Unit)? = null,
    onTodayUpdatesClick: (() -> Unit)? = null
) {
    val message: String
    val onClick: (() -> Unit)?
    when {
        showUnreadFeedback -> {
            message = stringResource(R.string.feedback_unread_pill)
            onClick = onFeedbackClick
        }
        todayUpdateCount != null -> {
            message = stringResource(R.string.home_today_updates_format, todayUpdateCount)
            onClick = onTodayUpdatesClick
        }
        else -> return
    }

    val shape = SquircleShape(50)
    Surface(
        color = Color.Transparent,
        shape = shape,
        modifier = if (onClick == null) modifier else modifier.clip(shape).clickable(onClick = onClick)
    ) {
        Text(
            text = message,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
        )
    }
}
