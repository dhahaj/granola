package com.granola.notes.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

object TimeUtils {
    fun formatDuration(millis: Long): String {
        val hours = TimeUnit.MILLISECONDS.toHours(millis)
        val minutes = TimeUnit.MILLISECONDS.toMinutes(millis) % 60
        val seconds = TimeUnit.MILLISECONDS.toSeconds(millis) % 60

        return when {
            hours > 0 -> String.format(Locale.getDefault(), "%d:%02d:%02d", hours, minutes, seconds)
            else -> String.format(Locale.getDefault(), "%d:%02d", minutes, seconds)
        }
    }

    fun formatDate(date: Date): String {
        val today = Date()
        val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        val timeFormat = SimpleDateFormat("h:mm a", Locale.getDefault())

        return if (isSameDay(date, today)) {
            "Today at ${timeFormat.format(date)}"
        } else if (isYesterday(date, today)) {
            "Yesterday at ${timeFormat.format(date)}"
        } else {
            "${dateFormat.format(date)} at ${timeFormat.format(date)}"
        }
    }

    private fun isSameDay(date1: Date, date2: Date): Boolean {
        val cal1 = java.util.Calendar.getInstance().apply { time = date1 }
        val cal2 = java.util.Calendar.getInstance().apply { time = date2 }
        return cal1.get(java.util.Calendar.YEAR) == cal2.get(java.util.Calendar.YEAR) &&
                cal1.get(java.util.Calendar.DAY_OF_YEAR) == cal2.get(java.util.Calendar.DAY_OF_YEAR)
    }

    private fun isYesterday(date: Date, today: Date): Boolean {
        val cal = java.util.Calendar.getInstance().apply {
            time = today
            add(java.util.Calendar.DAY_OF_YEAR, -1)
        }
        return isSameDay(date, cal.time)
    }
}
