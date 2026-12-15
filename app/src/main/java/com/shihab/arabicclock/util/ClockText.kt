package com.shihab.arabicclock.util

import com.shihab.arabicclock.data.AppLanguage
import com.shihab.arabicclock.data.Numerals
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.chrono.HijrahDate
import java.time.temporal.ChronoField
import java.time.temporal.ChronoUnit

private const val ARABIC_INDIC = "٠١٢٣٤٥٦٧٨٩"

/** Converts every ASCII digit in [raw] to the requested numeral system. */
fun String.withNumerals(numerals: Numerals): String {
    if (numerals == Numerals.Western) return this
    val builder = StringBuilder(length)
    for (char in this) {
        builder.append(if (char in '0'..'9') ARABIC_INDIC[char - '0'] else char)
    }
    return builder.toString()
}

fun Int.withNumerals(numerals: Numerals): String = toString().withNumerals(numerals)

data class TimeParts(val main: String, val period: String?)

fun timeParts(
    dateTime: LocalDateTime,
    hour24: Boolean,
    showSeconds: Boolean,
    numerals: Numerals,
    am: String,
    pm: String,
): TimeParts {
    val displayHour = if (hour24) dateTime.hour else ((dateTime.hour + 11) % 12) + 1
    val hours = displayHour.toString().padStart(2, '0')
    val minutes = dateTime.minute.toString().padStart(2, '0')
    val seconds = dateTime.second.toString().padStart(2, '0')
    val raw = if (showSeconds) "$hours:$minutes:$seconds" else "$hours:$minutes"
    val period = when {
        hour24 -> null
        dateTime.hour < 12 -> am
        else -> pm
    }
    return TimeParts(raw.withNumerals(numerals), period)
}

fun hijriDate(date: LocalDate, offsetDays: Int): HijrahDate =
    HijrahDate.from(date).plus(offsetDays.toLong(), ChronoUnit.DAYS)

fun hijriText(
    date: LocalDate,
    offsetDays: Int,
    language: AppLanguage,
    numerals: Numerals,
    short: Boolean = false,
    withYear: Boolean = true,
): String {
    val h = hijriDate(date, offsetDays)
    val month = hijriMonths(language)[h.get(ChronoField.MONTH_OF_YEAR) - 1]
    return buildString {
        append(h.get(ChronoField.DAY_OF_MONTH).withNumerals(numerals))
        append(' ')
        append(month)
        if (withYear) {
            append(' ')
            append(h.get(ChronoField.YEAR).withNumerals(numerals))
        }
    }
}

fun gregorianText(
    date: LocalDate,
    language: AppLanguage,
    numerals: Numerals,
    short: Boolean = false,
    withYear: Boolean = true,
): String {
    val month = gregorianMonths(language)[date.monthValue - 1]
    val weekday = weekdayName(date.dayOfWeek, language, short)
    return buildString {
        append(weekday)
        append(", ")
        append(date.dayOfMonth.withNumerals(numerals))
        append(' ')
        append(month)
        if (withYear) {
            append(' ')
            append(date.year.withNumerals(numerals))
        }
    }
}

fun weekdayName(day: DayOfWeek, language: AppLanguage, short: Boolean = false): String {
    val index = day.value - 1
    return when (language) {
        AppLanguage.English ->
            if (short) englishWeekdaysShort[index] else englishWeekdays[index]
        AppLanguage.Arabic -> arabicWeekdays[index]
        AppLanguage.Bengali -> bengaliWeekdays[index]
    }
}

fun monthName(month: Int, language: AppLanguage, hijri: Boolean): String =
    if (hijri) hijriMonths(language)[month - 1] else gregorianMonths(language)[month - 1]

fun hijriMonths(language: AppLanguage): List<String> = when (language) {
    AppLanguage.English -> listOf(
        "Muharram", "Safar", "Rabi al-Awwal", "Rabi al-Thani", "Jumada al-Ula",
        "Jumada al-Akhirah", "Rajab", "Sha'ban", "Ramadan", "Shawwal", "Dhu al-Qi'dah",
        "Dhu al-Hijjah",
    )
    AppLanguage.Arabic -> listOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الآخر", "جمادى الأولى", "جمادى الآخرة",
        "رجب", "شعبان", "رمضان", "شوال", "ذو القعدة", "ذو الحجة",
    )
    AppLanguage.Bengali -> listOf(
        "মুহাররম", "সফর", "রবিউল আউয়াল", "রবিউস সানি", "জমাদিউল আউয়াল",
        "জমাদিউস সানি", "রজব", "শাবান", "রমজান", "শাওয়াল", "জিলকদ", "জিলহজ",
    )
}

fun gregorianMonths(language: AppLanguage): List<String> = when (language) {
    AppLanguage.English -> listOf(
        "January", "February", "March", "April", "May", "June", "July", "August",
        "September", "October", "November", "December",
    )
    AppLanguage.Arabic -> listOf(
        "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو", "يوليو", "أغسطس",
        "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر",
    )
    AppLanguage.Bengali -> listOf(
        "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন", "জুলাই", "আগস্ট",
        "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর",
    )
}

private val englishWeekdays =
    listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")

private val englishWeekdaysShort =
    listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

private val arabicWeekdays =
    listOf("الاثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة", "السبت", "الأحد")

private val bengaliWeekdays =
    listOf("সোমবার", "মঙ্গলবার", "বুধবার", "বৃহস্পতিবার", "শুক্রবার", "শনিবার", "রবিবার")

/** The one or two date lines shown under the clock, following the user's date preference. */
fun dateLines(
    date: LocalDate,
    language: AppLanguage,
    numerals: com.shihab.arabicclock.data.Numerals,
    mode: com.shihab.arabicclock.data.DateMode,
    hijriOffsetDays: Int,
): List<String> {
    val hijri = hijriText(date, hijriOffsetDays, language, numerals)
    val gregorian = gregorianText(date, language, numerals, short = true, withYear = false)
    return when (mode) {
        com.shihab.arabicclock.data.DateMode.Hijri -> listOf(hijri)
        com.shihab.arabicclock.data.DateMode.Gregorian -> listOf(gregorian)
        com.shihab.arabicclock.data.DateMode.Both -> listOf(hijri, gregorian)
        com.shihab.arabicclock.data.DateMode.Hidden -> emptyList()
    }
}

/** "17:42" / "٥:٤٢" for prayer rows and calendar chips. */
fun formatClockTime(
    time: java.time.LocalTime,
    hour24: Boolean,
    numerals: Numerals,
): String {
    val hour = if (hour24) time.hour else ((time.hour + 11) % 12) + 1
    return "${hour.toString().padStart(2, '0')}:${time.minute.toString().padStart(2, '0')}"
        .withNumerals(numerals)
}
