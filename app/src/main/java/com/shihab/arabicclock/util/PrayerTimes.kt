package com.shihab.arabicclock.util

import com.shihab.arabicclock.data.PrayerCity
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToLong
import kotlin.math.sin
import kotlin.math.tan

private const val DEG = Math.PI / 180.0

enum class PrayerName { Fajr, Sunrise, Dhuhr, Asr, Maghrib, Isha }

data class PrayerTimes(
    val fajr: LocalTime,
    val sunrise: LocalTime,
    val dhuhr: LocalTime,
    val asr: LocalTime,
    val maghrib: LocalTime,
    val isha: LocalTime,
) {
    fun slot(name: PrayerName): LocalTime = when (name) {
        PrayerName.Fajr -> fajr
        PrayerName.Sunrise -> sunrise
        PrayerName.Dhuhr -> dhuhr
        PrayerName.Asr -> asr
        PrayerName.Maghrib -> maghrib
        PrayerName.Isha -> isha
    }
}

private fun fixAngle(angle: Double) = ((angle % 360) + 360) % 360
private fun fixHour(hours: Double) = ((hours % 24) + 24) % 24

/**
 * Standard (Muslim World League) prayer times: Fajr 18°, Isha 17°, Asr at shadow factor 1.
 * Pure Kotlin so the card works offline and without a location permission.
 */
fun prayerTimes(date: LocalDate, city: PrayerCity): PrayerTimes {
    val zone = ZoneId.of(city.zoneId)
    val timezone = date.atStartOfDay(zone).offset.totalSeconds / 3600.0
    val days = (date.toEpochDay() - LocalDate.of(2000, 1, 1).toEpochDay()).toDouble()

    val g = fixAngle(357.529 + 0.98560028 * days)
    val q = fixAngle(280.459 + 0.98564736 * days)
    val l = fixAngle(q + 1.915 * sin(g * DEG) + 0.020 * sin(2 * g * DEG))
    val e = 23.439 - 0.00000036 * days
    val declination = asin(sin(e * DEG) * sin(l * DEG)) / DEG
    val rightAscension = atan2(cos(e * DEG) * sin(l * DEG), cos(l * DEG)) / DEG / 15
    val equationOfTime = q / 15 - fixHour(rightAscension)

    val noon = fixHour(12 + timezone - city.longitude / 15 - equationOfTime)

    fun hourAngle(altitude: Double): Double {
        val latRad = city.latitude * DEG
        val decRad = declination * DEG
        val cosH = (sin(altitude * DEG) - sin(latRad) * sin(decRad)) /
            (cos(latRad) * cos(decRad))
        if (cosH.isNaN() || cosH > 1 || cosH < -1) return Double.NaN
        return acos(cosH) / DEG / 15
    }

    val horizon = hourAngle(-0.833)
    val asrAltitude = atan(1.0 / (1.0 + tan(abs(city.latitude - declination) * DEG))) / DEG
    val asr = hourAngle(asrAltitude)

    val midnight = date.atStartOfDay(zone)

    fun timeAt(hours: Double): LocalTime {
        val resolved = if (hours.isNaN()) noon else hours
        return midnight.plusSeconds((resolved * 3600.0).roundToLong()).toLocalTime()
    }

    return PrayerTimes(
        fajr = timeAt(noon - hourAngle(18.0)),
        sunrise = timeAt(noon - horizon),
        dhuhr = timeAt(noon),
        asr = timeAt(noon + asr),
        maghrib = timeAt(noon + horizon),
        isha = timeAt(noon + hourAngle(17.0)),
    )
}

fun nextPrayer(now: ZonedDateTime, city: PrayerCity): Pair<PrayerName, ZonedDateTime> {
    val zone = ZoneId.of(city.zoneId)
    val local = now.withZoneSameInstant(zone)
    val date = local.toLocalDate()
    val today = prayerTimes(date, city)

    val order = listOf(PrayerName.Fajr, PrayerName.Dhuhr, PrayerName.Asr, PrayerName.Maghrib, PrayerName.Isha)
    for (name in order) {
        val at = ZonedDateTime.of(date, today.slot(name), zone)
        if (at.isAfter(local)) return name to at
    }
    val tomorrow = date.plusDays(1)
    return PrayerName.Fajr to ZonedDateTime.of(tomorrow, prayerTimes(tomorrow, city).fajr, zone)
}
