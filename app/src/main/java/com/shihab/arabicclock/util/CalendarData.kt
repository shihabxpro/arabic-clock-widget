package com.shihab.arabicclock.util

import java.time.LocalDate
import java.time.chrono.HijrahDate
import java.time.temporal.ChronoField

enum class OccasionKey { NewYear, Ashura, Mawlid, Isra, Baraah, Ramadan, Qadr, Fitr, Arafah, Adha }

data class Occasion(val month: Int, val day: Int, val key: OccasionKey)

val islamicOccasions: List<Occasion> = listOf(
    Occasion(1, 1, OccasionKey.NewYear),
    Occasion(1, 10, OccasionKey.Ashura),
    Occasion(3, 12, OccasionKey.Mawlid),
    Occasion(7, 27, OccasionKey.Isra),
    Occasion(8, 15, OccasionKey.Baraah),
    Occasion(9, 1, OccasionKey.Ramadan),
    Occasion(9, 27, OccasionKey.Qadr),
    Occasion(10, 1, OccasionKey.Fitr),
    Occasion(12, 9, OccasionKey.Arafah),
    Occasion(12, 10, OccasionKey.Adha),
)

fun occasionsFor(date: LocalDate, offsetDays: Int): List<OccasionKey> {
    val h = hijriDate(date, offsetDays)
    val month = h.get(ChronoField.MONTH_OF_YEAR)
    val day = h.get(ChronoField.DAY_OF_MONTH)
    return islamicOccasions.filter { it.month == month && it.day == day }.map { it.key }
}

fun occasionsInHijriMonth(year: Int, month: Int): List<Occasion> =
    islamicOccasions.filter { it.month == month }

fun hijriMonthOf(date: LocalDate, offsetDays: Int): HijrahDate = hijriDate(date, offsetDays)
