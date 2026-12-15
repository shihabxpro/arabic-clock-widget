package com.shihab.arabicclock.util

import com.shihab.arabicclock.data.ClockSettings
import com.shihab.arabicclock.data.DateMode
import java.time.LocalDate
import java.time.LocalTime
import java.time.chrono.HijrahDate
import java.time.temporal.ChronoField

data class TimeParts(
    val hour: String,
    val minute: String,
    val meridiem: String?,
)

object ClockText {

    private val arabicDigits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')

    private val hijriMonths = arrayOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الآخر", "جمادى الأولى", "جمادى الآخرة",
        "رجب", "شعبان", "رمضان", "شوال", "ذو القعدة", "ذو الحجة",
    )

    private val weekdaysShort = arrayOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")

    private val gregorianMonths = arrayOf(
        "Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec",
    )

    fun number(value: Int, useArabicDigits: Boolean, minWidth: Int = 2): String {
        val plain = value.toString().padStart(minWidth, '0')
        if (!useArabicDigits) return plain
        return buildString(plain.length) {
            plain.forEach { char ->
                if (char in '0'..'9') append(arabicDigits[char - '0']) else append(char)
            }
        }
    }

    fun time(time: LocalTime, settings: ClockSettings): TimeParts {
        val hour24 = time.hour
        val hour = if (settings.use12Hour) {
            val h = hour24 % 12
            if (h == 0) 12 else h
        } else {
            hour24
        }
        val meridiem = when {
            !settings.use12Hour || !settings.showMeridiem -> null
            hour24 < 12 -> if (settings.arabicDigits) "ص" else "AM"
            else -> if (settings.arabicDigits) "م" else "PM"
        }
        return TimeParts(
            hour = number(hour, settings.arabicDigits),
            minute = number(time.minute, settings.arabicDigits),
            meridiem = meridiem,
        )
    }

    fun dateLine(mode: DateMode, date: LocalDate, useArabicDigits: Boolean): String? {
        return when (mode) {
            DateMode.OFF -> null
            DateMode.HIJRI -> hijri(date, useArabicDigits)
            DateMode.GREGORIAN -> gregorian(date)
            DateMode.BOTH -> {
                val hijri = hijri(date, useArabicDigits) ?: return gregorian(date)
                "$hijri  ·  ${gregorian(date)}"
            }
        }
    }

    private fun hijri(date: LocalDate, useArabicDigits: Boolean): String? {
        val hijri = runCatching { HijrahDate.from(date) }.getOrNull() ?: return null
        val day = hijri.get(ChronoField.DAY_OF_MONTH)
        val month = hijri.get(ChronoField.MONTH_OF_YEAR)
        val year = hijri.get(ChronoField.YEAR)
        return "${number(day, useArabicDigits)} ${hijriMonths[month - 1]} ${number(year, useArabicDigits, 4)}"
    }

    private fun gregorian(date: LocalDate): String {
        val weekday = weekdaysShort[date.dayOfWeek.value % 7]
        return "$weekday, ${date.dayOfMonth} ${gregorianMonths[date.monthValue - 1]}"
    }
}
