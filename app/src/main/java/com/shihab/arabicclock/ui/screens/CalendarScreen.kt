package com.shihab.arabicclock.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumFlexibleTopAppBar
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shihab.arabicclock.data.AppLanguage
import com.shihab.arabicclock.data.ClockSettings
import com.shihab.arabicclock.ui.Strings
import com.shihab.arabicclock.ui.components.SectionHeader
import com.shihab.arabicclock.ui.components.SegmentedRow
import com.shihab.arabicclock.ui.theme.LocalStrings
import com.shihab.arabicclock.util.Occasion
import com.shihab.arabicclock.util.OccasionKey
import com.shihab.arabicclock.util.gregorianMonths
import com.shihab.arabicclock.util.hijriDate
import com.shihab.arabicclock.util.hijriMonths
import com.shihab.arabicclock.util.occasionsInHijriMonth
import com.shihab.arabicclock.util.withNumerals
import java.time.LocalDate
import java.time.chrono.HijrahDate
import java.time.temporal.ChronoField

private enum class CalendarMode { Hijri, Gregorian }

private data class CalendarCell(
    val day: Int,
    val isToday: Boolean,
    val occasions: List<OccasionKey>,
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun CalendarScreen(settings: ClockSettings) {
    val strings = LocalStrings.current
    val today = remember { LocalDate.now() }
    val todayHijri = remember(today, settings.hijriOffsetDays) {
        hijriDate(today, settings.hijriOffsetDays)
    }

    var mode by rememberSaveable { mutableStateOf(CalendarMode.Hijri) }
    var hijriYear by rememberSaveable { mutableStateOf(todayHijri.get(ChronoField.YEAR)) }
    var hijriMonth by rememberSaveable { mutableStateOf(todayHijri.get(ChronoField.MONTH_OF_YEAR)) }
    var gregYear by rememberSaveable { mutableStateOf(today.year) }
    var gregMonth by rememberSaveable { mutableStateOf(today.monthValue) }
    var selectedDay by rememberSaveable { mutableStateOf(-1) }

    val title: String
    val subtitle: String
    val cells: List<CalendarCell?>
    val leading: Int
    val monthOccasions: List<Occasion>

    if (mode == CalendarMode.Hijri) {
        val first = HijrahDate.of(hijriYear, hijriMonth, 1)
        val length = first.lengthOfMonth()
        leading = first.get(ChronoField.DAY_OF_WEEK) % 7
        monthOccasions = occasionsInHijriMonth(hijriYear, hijriMonth)
        cells = (0 until length).map { index ->
            val day = index + 1
            CalendarCell(
                day = day,
                isToday = hijriYear == todayHijri.get(ChronoField.YEAR) &&
                    hijriMonth == todayHijri.get(ChronoField.MONTH_OF_YEAR) &&
                    day == todayHijri.get(ChronoField.DAY_OF_MONTH),
                occasions = monthOccasions.filter { it.day == day }.map { it.key },
            )
        }
        title = "${hijriMonths(settings.language)[hijriMonth - 1]} ${hijriYear.withNumerals(settings)}"
        val hijriFirst = LocalDate.ofEpochDay(HijrahDate.of(hijriYear, hijriMonth, 1).toEpochDay())
        subtitle = "${gregorianMonths(settings.language)[hijriFirst.monthValue - 1]} " +
            hijriFirst.year.withNumerals(settings)
    } else {
        val first = LocalDate.of(gregYear, gregMonth, 1)
        val length = first.lengthOfMonth()
        leading = first.dayOfWeek.value % 7
        monthOccasions = emptyList()
        cells = (0 until length).map { index ->
            val day = index + 1
            val date = LocalDate.of(gregYear, gregMonth, day)
            val hijri = hijriDate(date, settings.hijriOffsetDays)
            val hijriMonth = hijri.get(ChronoField.MONTH_OF_YEAR)
            val hijriDay = hijri.get(ChronoField.DAY_OF_MONTH)
            CalendarCell(
                day = day,
                isToday = date == today,
                occasions = occasionsInHijriMonth(hijri.get(ChronoField.YEAR), hijriMonth)
                    .filter { it.day == hijriDay }
                    .map { it.key },
            )
        }
        title = "${gregorianMonths(settings.language)[gregMonth - 1]} ${gregYear.withNumerals(settings)}"
        val monthHijri = hijriDate(first, settings.hijriOffsetDays)
        subtitle = hijriMonths(settings.language)[monthHijri.get(ChronoField.MONTH_OF_YEAR) - 1] +
            " " + monthHijri.get(ChronoField.YEAR).withNumerals(settings)
    }

    fun step(delta: Int) {
        selectedDay = -1
        if (mode == CalendarMode.Hijri) {
            val target = HijrahDate.of(hijriYear, hijriMonth, 1)
                .plus(delta.toLong(), java.time.temporal.ChronoUnit.MONTHS)
            hijriYear = target.get(ChronoField.YEAR)
            hijriMonth = target.get(ChronoField.MONTH_OF_YEAR)
            val greg = LocalDate.ofEpochDay(target.toEpochDay())
            gregYear = greg.year
            gregMonth = greg.monthValue
        } else {
            val target = LocalDate.of(gregYear, gregMonth, 1).plusMonths(delta.toLong())
            gregYear = target.year
            gregMonth = target.monthValue
            val hijri = hijriDate(target, settings.hijriOffsetDays)
            hijriYear = hijri.get(ChronoField.YEAR)
            hijriMonth = hijri.get(ChronoField.MONTH_OF_YEAR)
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        MediumFlexibleTopAppBar(
            title = { Text(strings.tabCalendar) },
            subtitle = { Text("${strings.hijriLabel} · ${strings.gregorianLabel}") },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color.Transparent,
                scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
            ),
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, bottom = 28.dp),
        ) {
            SegmentedRow(
                options = listOf(CalendarMode.Hijri, CalendarMode.Gregorian),
                selected = mode,
                label = { if (it == CalendarMode.Hijri) strings.calendarHijri else strings.calendarGregorian },
                onSelect = {
                    mode = it
                    selectedDay = -1
                },
            )

            Spacer(Modifier.height(16.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        FilledTonalIconButton(onClick = { step(-1) }) {
                            Icon(
                                Icons.Rounded.ChevronRight,
                                contentDescription = strings.prevMonth,
                                modifier = Modifier.rotate(180f),
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                            )
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                            )
                        }
                        FilledTonalIconButton(onClick = { step(1) }) {
                            Icon(Icons.Rounded.ChevronRight, contentDescription = strings.nextMonth)
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth()) {
                        weekdayHeaders(settings.language).forEach { label ->
                            Text(
                                text = label,
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Medium,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))

                    val padded: List<CalendarCell?> =
                        List(leading.coerceIn(0, 6)) { null } + cells
                    padded.chunked(7).forEach { week ->
                        Row(modifier = Modifier.fillMaxWidth()) {
                            week.forEach { cell ->
                                DayCell(
                                    cell = cell,
                                    selected = cell != null && cell.day == selectedDay,
                                    numerals = settings.numerals,
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        if (cell != null) {
                                            selectedDay = if (selectedDay == cell.day) -1 else cell.day
                                        }
                                    },
                                )
                            }
                            repeat(7 - week.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
            }

            if (selectedDay > 0) {
                Spacer(Modifier.height(14.dp))
                SelectedDayCard(
                    settings = settings,
                    mode = mode,
                    day = selectedDay,
                    hijriYear = hijriYear,
                    hijriMonth = hijriMonth,
                    gregYear = gregYear,
                    gregMonth = gregMonth,
                )
            }

            Spacer(Modifier.height(22.dp))
            SectionHeader(strings.occasionsTitle)
            if (monthOccasions.isEmpty()) {
                Text(
                    text = strings.noOccasionsThisMonth,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 6.dp),
                )
            } else {
                monthOccasions.forEach { occasion ->
                    OccasionRow(
                        day = occasion.day,
                        label = strings.occasion(occasion.key),
                        hijriMonth = hijriMonths(settings.language)[occasion.month - 1],
                        numerals = settings.numerals,
                    )
                }
            }
        }
    }
}

@Composable
private fun DayCell(
    cell: CalendarCell?,
    selected: Boolean,
    numerals: com.shihab.arabicclock.data.Numerals,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val background by animateColorAsState(
        targetValue = when {
            cell?.isToday == true -> MaterialTheme.colorScheme.primary
            selected -> MaterialTheme.colorScheme.secondaryContainer
            else -> Color.Transparent
        },
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 900f),
        label = "dayBackground",
    )
    val content = when {
        cell?.isToday == true -> MaterialTheme.colorScheme.onPrimary
        selected -> MaterialTheme.colorScheme.onSecondaryContainer
        else -> MaterialTheme.colorScheme.onSurface
    }

    Box(
        modifier = modifier
            .aspectRatio(0.92f)
            .padding(2.dp)
            .clip(CircleShape)
            .background(background)
            .clickable(enabled = cell != null, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (cell != null) {
                Text(
                    text = cell.day.withNumerals(numerals),
                    style = MaterialTheme.typography.bodyMedium,
                    color = content,
                    fontWeight = if (cell.isToday) FontWeight.SemiBold else FontWeight.Normal,
                )
                if (cell.occasions.isNotEmpty()) {
                    Spacer(Modifier.height(2.dp))
                    Box(
                        modifier = Modifier
                            .size(4.dp)
                            .clip(CircleShape)
                            .background(
                                if (cell.isToday) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.primary
                                },
                            ),
                    )
                }
            }
        }
    }
}

@Composable
private fun SelectedDayCard(
    settings: ClockSettings,
    mode: CalendarMode,
    day: Int,
    hijriYear: Int,
    hijriMonth: Int,
    gregYear: Int,
    gregMonth: Int,
) {
    val strings = LocalStrings.current
    val hijri = if (mode == CalendarMode.Hijri) {
        HijrahDate.of(hijriYear, hijriMonth, day)
    } else {
        hijriDate(LocalDate.of(gregYear, gregMonth, day), settings.hijriOffsetDays)
    }
    val gregorian = LocalDate.ofEpochDay(hijri.toEpochDay())
    val occasion = occasionsInHijriMonth(
        hijri.get(ChronoField.YEAR),
        hijri.get(ChronoField.MONTH_OF_YEAR),
    ).firstOrNull { it.day == hijri.get(ChronoField.DAY_OF_MONTH) }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.secondaryContainer,
    ) {
        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
            Text(
                text = "${hijri.get(ChronoField.DAY_OF_MONTH).withNumerals(settings)} " +
                    hijriMonths(settings.language)[hijri.get(ChronoField.MONTH_OF_YEAR) - 1] +
                    " " + hijri.get(ChronoField.YEAR).withNumerals(settings),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
            Text(
                text = "${gregorian.dayOfMonth.withNumerals(settings)} " +
                    gregorianMonths(settings.language)[gregorian.monthValue - 1] +
                    " " + gregorian.year.withNumerals(settings),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.75f),
            )
            if (occasion != null) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = strings.occasion(occasion.key),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@Composable
private fun OccasionRow(
    day: Int,
    label: String,
    hijriMonth: String,
    numerals: com.shihab.arabicclock.data.Numerals,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = day.withNumerals(numerals),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Spacer(Modifier.size(12.dp))
            Column {
                Text(text = label, style = MaterialTheme.typography.bodyLarge)
                Text(
                    text = hijriMonth,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

private fun weekdayHeaders(language: AppLanguage): List<String> = when (language) {
    AppLanguage.English -> listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
    AppLanguage.Arabic -> listOf("ح", "ن", "ث", "ر", "خ", "ج", "س")
    AppLanguage.Bengali -> listOf("রবি", "সোম", "মঙ্গ", "বুধ", "বৃহ", "শুক্র", "শনি")
}

private fun Int.withNumerals(settings: ClockSettings): String =
    toString().withNumerals(settings.numerals)

private fun Int.withNumerals(numerals: com.shihab.arabicclock.data.Numerals): String =
    toString().withNumerals(numerals)
