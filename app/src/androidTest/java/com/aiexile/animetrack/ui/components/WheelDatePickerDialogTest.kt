package com.aiexile.animetrack.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.aiexile.animetrack.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class WheelDatePickerDialogTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun openingAnEmptyPickerDoesNotSelectToday() {
        val results = mutableListOf<LocalDate?>()
        compose.setContent {
            MaterialTheme {
                WheelDatePickerDialog(
                    title = "Date",
                    initialDate = null,
                    onConfirm = { date, _ -> results.add(date) },
                    onDismiss = {}
                )
            }
        }

        compose.onNodeWithText(text(R.string.common_ok)).assertIsNotEnabled()
        compose.runOnIdle { assertTrue(results.isEmpty()) }
        compose.onNodeWithText(text(R.string.date_picker_today)).performClick()
        compose.runOnIdle { assertTrue(results.isEmpty()) }
        compose.onNodeWithText(text(R.string.common_ok)).performClick()
        compose.runOnIdle { assertEquals(listOf(LocalDate.now()), results) }
    }

    @Test
    fun cancellingAClearDoesNotWriteTheDate() {
        val results = mutableListOf<Long?>()
        var dismissed = false
        compose.setContent {
            MaterialTheme {
                WatchDatePickerDialog(
                    title = "Date",
                    timestamp = 1_700_000_000_000L,
                    onConfirm = { results.add(it) },
                    onDismiss = { dismissed = true }
                )
            }
        }

        compose.onNodeWithText(text(R.string.common_clear)).performClick()
        compose.runOnIdle { assertTrue(results.isEmpty()) }
        compose.onNodeWithText(text(R.string.common_cancel)).performClick()
        compose.runOnIdle {
            assertTrue(dismissed)
            assertTrue(results.isEmpty())
        }
    }

    @Test
    fun selectingMonthPrecisionDoesNotSaveAnInventedDay() {
        val results = mutableListOf<String?>()
        compose.setContent {
            MaterialTheme {
                AirDateEditor(airDate = "2026-12-25", onAirDateChange = { results.add(it) })
            }
        }

        compose.onNodeWithText("2026-12-25").performClick()
        compose.onNodeWithText(text(R.string.detail_air_date_mode_year_month)).performClick()
        compose.runOnIdle { assertTrue(results.isEmpty()) }
        compose.onNodeWithText(text(R.string.common_ok)).performClick()
        compose.runOnIdle { assertEquals(listOf("2026-12"), results) }
    }

    private fun text(id: Int): String =
        InstrumentationRegistry.getInstrumentation().targetContext.getString(id)
}
