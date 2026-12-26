package com.example.ui

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object TimeFormatters {
    private val turkishLocale = Locale("tr", "TR")

    fun formatDuration(durationMs: Long): String {
        val totalSeconds = (durationMs / 1000L).coerceAtLeast(0L)
        val minutes = totalSeconds / 60L
        val seconds = totalSeconds % 60L
        return String.format(turkishLocale, "%02d:%02d", minutes, seconds)
    }

    fun formatDateTimeShort(millis: Long): String {
        val format = SimpleDateFormat("d MMM, HH:mm", turkishLocale)
        return format.format(Date(millis))
    }

    fun formatReminderDueLabel(dueAtMillis: Long, nowMillis: Long = System.currentTimeMillis()): String {
        val dueCal = Calendar.getInstance().apply { timeInMillis = dueAtMillis }
        val nowCal = Calendar.getInstance().apply { timeInMillis = nowMillis }

        val timeFormat = SimpleDateFormat("HH:mm", turkishLocale)
        val timeText = timeFormat.format(Date(dueAtMillis))

        val dayPrefix = when {
            isSameDay(dueCal, nowCal) -> "Bugün"
            isTomorrow(dueCal, nowCal) -> "Yarın"
            else -> SimpleDateFormat("d MMM", turkishLocale).format(Date(dueAtMillis))
        }
        return "$dayPrefix $timeText"
    }

    fun formatCountdown(dueAtMillis: Long, nowMillis: Long = System.currentTimeMillis()): String {
        val diffMs = dueAtMillis - nowMillis
        if (diffMs <= 0L) return "Vakti geldi"
        val totalMinutes = ((diffMs + 59_999L) / 60_000L)
        val hours = totalMinutes / 60L
        val minutes = totalMinutes % 60L
        return when {
            diffMs < 60_000L -> "${(diffMs / 1000L).coerceAtLeast(1L)} sn kaldı"
            hours > 0L && minutes > 0L -> "$hours sa $minutes dk kaldı"
            hours > 0L -> "$hours saat kaldı"
            else -> "$minutes dk kaldı"
        }
    }

    fun computeInMinutes(minutes: Int, nowMillis: Long = System.currentTimeMillis()): Long {
        return nowMillis + minutes * 60_000L
    }

    fun computeTodayOrTomorrowAt(hour: Int, minute: Int, nowMillis: Long = System.currentTimeMillis()): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (cal.timeInMillis <= nowMillis) {
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        return cal.timeInMillis
    }

    fun computeTomorrowAt(hour: Int, minute: Int, nowMillis: Long = System.currentTimeMillis()): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            add(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    fun computeCustomTime(
        hour: Int,
        minute: Int,
        isTomorrow: Boolean,
        nowMillis: Long = System.currentTimeMillis()
    ): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            if (isTomorrow) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (!isTomorrow && cal.timeInMillis <= nowMillis) {
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        return cal.timeInMillis
    }

    private fun isSameDay(a: Calendar, b: Calendar): Boolean {
        return a.get(Calendar.YEAR) == b.get(Calendar.YEAR) &&
            a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)
    }

    private fun isTomorrow(target: Calendar, now: Calendar): Boolean {
        val tomorrow = (now.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }
        return isSameDay(target, tomorrow)
    }
}
