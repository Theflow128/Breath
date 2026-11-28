package com.example.core.util

object TimeFormatter {
    fun formatMmSs(totalSeconds: Int): String {
        val safe = totalSeconds.coerceAtLeast(0)
        val minutes = safe / 60
        val seconds = safe % 60
        return buildString(5) {
            if (minutes < 10) append('0')
            append(minutes)
            append(':')
            if (seconds < 10) append('0')
            append(seconds)
        }
    }

    fun formatTwoDigits(value: Int): String {
        val safe = value.coerceAtLeast(0)
        return if (safe < 10) "0$safe" else safe.toString()
    }
}
