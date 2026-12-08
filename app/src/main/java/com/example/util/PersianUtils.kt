package com.example.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val PERSIAN_DIGITS = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')

/** Converts all ASCII digits (0-9) in any string or number to Persian digits (۰-۹). */
fun toPersianDigits(input: Any): String {
    val raw = input.toString()
    val sb = StringBuilder(raw.length)
    for (ch in raw) {
        if (ch in '0'..'9') {
            sb.append(PERSIAN_DIGITS[ch - '0'])
        } else {
            sb.append(ch)
        }
    }
    return sb.toString()
}

/** Returns today's date key in yyyy-MM-dd format using local timezone. */
fun todayDateKey(nowMs: Long = System.currentTimeMillis()): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    return sdf.format(Date(nowMs))
}

/** Returns yesterday's date key relative to nowMs. */
fun yesterdayDateKey(nowMs: Long = System.currentTimeMillis()): String {
    val cal = Calendar.getInstance().apply {
        timeInMillis = nowMs
        add(Calendar.DAY_OF_YEAR, -1)
    }
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    return sdf.format(cal.time)
}

/** Returns date key offset by deltaDays from nowMs. */
fun offsetDateKey(deltaDays: Int, nowMs: Long = System.currentTimeMillis()): String {
    val cal = Calendar.getInstance().apply {
        timeInMillis = nowMs
        add(Calendar.DAY_OF_YEAR, deltaDays)
    }
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    return sdf.format(cal.time)
}

/** Returns a short Persian weekday name for a yyyy-MM-dd date key. */
fun persianShortWeekday(dateKey: String): String {
    return try {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val date = sdf.parse(dateKey) ?: return ""
        val cal = Calendar.getInstance().apply { time = date }
        when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.SATURDAY -> "ش"
            Calendar.SUNDAY -> "ی"
            Calendar.MONDAY -> "د"
            Calendar.TUESDAY -> "س"
            Calendar.WEDNESDAY -> "چ"
            Calendar.THURSDAY -> "پ"
            Calendar.FRIDAY -> "ج"
            else -> ""
        }
    } catch (_: Exception) {
        ""
    }
}

/** Formats milliseconds into MM:SS in Persian digits. */
fun formatCountdownPersian(remainingMs: Long): String {
    val totalSec = (remainingMs.coerceAtLeast(0L) / 1000L).toInt()
    val mins = totalSec / 60
    val secs = totalSec % 60
    val formatted = String.format(Locale.US, "%02d:%02d", mins, secs)
    return toPersianDigits(formatted)
}

/** Formats duration in seconds to a human-readable Persian string like ۲ دقیقه و ۱۵ ثانیه. */
fun formatDurationPersian(totalSeconds: Int): String {
    val mins = totalSeconds / 60
    val secs = totalSeconds % 60
    return when {
        mins > 0 && secs > 0 -> "${toPersianDigits(mins)} دقیقه و ${toPersianDigits(secs)} ثانیه"
        mins > 0 -> "${toPersianDigits(mins)} دقیقه"
        else -> "${toPersianDigits(secs)} ثانیه"
    }
}

/** Formats a timestamp into a clean Persian-digit date string (approximate Jalali or readable date). */
fun formatJoinDatePersian(epochMs: Long): String {
    val cal = Calendar.getInstance().apply { timeInMillis = epochMs }
    val year = cal.get(Calendar.YEAR)
    val month = cal.get(Calendar.MONTH) + 1
    val day = cal.get(Calendar.DAY_OF_MONTH)
    // Simple Gregorian-to-Jalali conversion for authentic Persian UX
    val jalali = gregorianToJalali(year, month, day)
    val monthName = when (jalali.second) {
        1 -> "فروردین"
        2 -> "اردیبهشت"
        3 -> "خرداد"
        4 -> "تیر"
        5 -> "مرداد"
        6 -> "شهریور"
        7 -> "مهر"
        8 -> "آبان"
        9 -> "آذر"
        10 -> "دی"
        11 -> "بهمن"
        else -> "اسفند"
    }
    return "${toPersianDigits(jalali.third)} $monthName ${toPersianDigits(jalali.first)}"
}

private fun gregorianToJalali(gy: Int, gm: Int, gd: Int): Triple<Int, Int, Int> {
    val gdm = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
    val gy2 = if (gm > 2) gy + 1 else gy
    var days = 355666 + (365 * gy) + ((gy2 + 3) / 4) - ((gy2 + 99) / 100) + ((gy2 + 399) / 400) + gd + gdm[gm - 1]
    var jy = -1595 + (33 * (days / 12053))
    days %= 12053
    jy += 4 * (days / 1461)
    days %= 1461
    if (days > 365) {
        jy += (days - 1) / 365
        days = (days - 1) % 365
    }
    val jm: Int
    val jd: Int
    if (days < 186) {
        jm = 1 + (days / 31)
        jd = 1 + (days % 31)
    } else {
        jm = 7 + ((days - 186) / 30)
        jd = 1 + ((days - 186) % 30)
    }
    return Triple(jy, jm, jd)
}
