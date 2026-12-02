package com.example.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class DayOption(
    val dateIso: String,
    val shortDayLabel: String,
    val dateLabel: String
)

object DateTimeUtils {
    private val turkishLocale = Locale("tr", "TR")

    fun todayIso(): String {
        val cal = Calendar.getInstance()
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }

    fun upcomingDays(count: Int = 7): List<DayOption> {
        val isoFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val weekdayFormat = SimpleDateFormat("EEE", turkishLocale)
        val dayMonthFormat = SimpleDateFormat("d MMM", turkishLocale)

        val result = mutableListOf<DayOption>()
        val cal = Calendar.getInstance()
        for (i in 0 until count) {
            val iso = isoFormat.format(cal.time)
            val shortLabel = when (i) {
                0 -> "Bugün"
                1 -> "Yarın"
                else -> weekdayFormat.format(cal.time)
                    .replace(".", "")
                    .replaceFirstChar { it.titlecase(turkishLocale) }
            }
            val dateLabel = dayMonthFormat.format(cal.time)
            result.add(DayOption(dateIso = iso, shortDayLabel = shortLabel, dateLabel = dateLabel))
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        return result
    }

    fun slotStartEpochMillis(dateIso: String, timeSlot: String): Long {
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
            sdf.parse("$dateIso $timeSlot")?.time ?: System.currentTimeMillis()
        } catch (_: Exception) {
            System.currentTimeMillis()
        }
    }

    fun formatDisplayDay(dateIso: String): String {
        val today = todayIso()
        val calTomorrow = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 1) }
        val tomorrowIso = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(calTomorrow.time)
        return when (dateIso) {
            today -> "Bugün"
            tomorrowIso -> "Yarın"
            else -> {
                try {
                    val parsed = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(dateIso)
                    if (parsed != null) {
                        SimpleDateFormat("EEE, d MMM", turkishLocale)
                            .format(parsed)
                            .replace(".", "")
                            .replaceFirstChar { it.titlecase(turkishLocale) }
                    } else {
                        dateIso
                    }
                } catch (_: Exception) {
                    dateIso
                }
            }
        }
    }

    fun formatReminderTime(startEpochMillis: Long, minutesBefore: Int): String {
        val trigger = Date(startEpochMillis - minutesBefore * 60_000L)
        return SimpleDateFormat("HH:mm", Locale.US).format(trigger)
    }

    fun isSlotPast(dateIso: String, timeSlot: String, nowMillis: Long = System.currentTimeMillis()): Boolean {
        return slotStartEpochMillis(dateIso, timeSlot) <= nowMillis
    }

    fun isWithinOneHour(dateIso: String, timeSlot: String, nowMillis: Long = System.currentTimeMillis()): Boolean {
        val diff = slotStartEpochMillis(dateIso, timeSlot) - nowMillis
        return diff in 1L until (60 * 60 * 1000L)
    }

    fun isWithinOneHour(startEpochMillis: Long, nowMillis: Long = System.currentTimeMillis()): Boolean {
        val diff = startEpochMillis - nowMillis
        return diff < 60 * 60 * 1000L
    }
}
