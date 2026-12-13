package com.aiexile.animetrack.domain

import java.time.LocalDate
import java.time.LocalTime
import java.time.ZonedDateTime

/** 按设备当地日历计算，与首页的「今日更新」保持一致。 */
internal data class DailyUpdateReminder(
    val enabled: Boolean,
    val time: LocalTime,
    val skipDate: LocalDate? = null,
    val sentDates: Set<String> = emptySet()
) {
    private fun scheduledOn(date: LocalDate, now: ZonedDateTime) =
        date.atTime(time).atZone(now.zone)

    fun isDue(now: ZonedDateTime): Boolean {
        val today = now.toLocalDate()
        return enabled && today != skipDate && today.toString() !in sentDates &&
            !now.isBefore(scheduledOn(today, now))
    }

    /** 迟到的任务不改变次日时刻。夏令时缺失或重复的时间由时区规则解析。 */
    fun nextTrigger(now: ZonedDateTime): ZonedDateTime {
        val today = now.toLocalDate()
        val target = scheduledOn(today, now)
        return if (target.isAfter(now) && today != skipDate && today.toString() !in sentDates) target
        else scheduledOn(today.plusDays(1), now)
    }

    /** 新开提醒或修改时间时，已过去的时段从明天生效。排期恢复不走这里。 */
    fun withSelection(enabled: Boolean, time: LocalTime, now: ZonedDateTime): DailyUpdateReminder {
        if (this.enabled == enabled && this.time == time) return this
        val skip = now.toLocalDate().takeIf {
            enabled && now.toLocalTime().withSecond(0).withNano(0).isAfter(time)
        }
        return copy(enabled = enabled, time = time, skipDate = skip)
    }
}
