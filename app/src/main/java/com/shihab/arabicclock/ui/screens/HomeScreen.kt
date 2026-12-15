package com.shihab.arabicclock.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumFlexibleTopAppBar
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.shihab.arabicclock.data.ClockSettings
import com.shihab.arabicclock.data.WidgetFace
import com.shihab.arabicclock.ui.ClockCard
import com.shihab.arabicclock.ui.Strings
import com.shihab.arabicclock.ui.components.SectionHeader
import com.shihab.arabicclock.ui.theme.LocalStrings
import com.shihab.arabicclock.util.PrayerName
import com.shihab.arabicclock.util.formatClockTime
import com.shihab.arabicclock.util.gregorianText
import com.shihab.arabicclock.util.hijriText
import com.shihab.arabicclock.util.nextPrayer
import com.shihab.arabicclock.util.occasionsFor
import com.shihab.arabicclock.util.prayerTimes
import java.time.Duration
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZonedDateTime

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun HomeScreen(
    settings: ClockSettings,
    now: LocalDateTime,
    onOpenCustomize: () -> Unit,
    onOpenWidgets: () -> Unit,
    onAddWidget: () -> Unit,
) {
    val strings = LocalStrings.current
    val occasion = remember(now.toLocalDate(), settings.hijriOffsetDays, settings.language) {
        occasionsFor(now.toLocalDate(), settings.hijriOffsetDays).firstOrNull()
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        MediumFlexibleTopAppBar(
            title = { Text(strings.appName) },
            subtitle = { Text(gregorianText(now.toLocalDate(), settings.language, settings.numerals, withYear = true)) },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color.Transparent,
                scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
            ),
            actions = {
                FilledTonalIconButton(onClick = onAddWidget) {
                    Icon(Icons.Rounded.Add, contentDescription = strings.quickAddWidget)
                }
            },
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, bottom = 28.dp),
        ) {
            ClockCard(now = now, settings = settings)

            Spacer(Modifier.height(18.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilledTonalButton(onClick = onOpenCustomize, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(strings.quickCustomize)
                }
                FilledTonalButton(onClick = onOpenWidgets, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(strings.quickAddWidget)
                }
            }

            if (settings.showPrayer) {
                Spacer(Modifier.height(22.dp))
                SectionHeader(strings.prayerTimesTitle)
                NextPrayerCard(settings = settings, now = now)
            }

            Spacer(Modifier.height(22.dp))
            SectionHeader(strings.todayTitle)
            TodayRow(
                settings = settings,
                now = now,
                occasion = occasion?.let { strings.occasion(it) },
            )

            Spacer(Modifier.height(22.dp))
            SectionHeader(strings.widgetStyleTitle)
            WidgetStyleCard(settings = settings, now = now, onClick = onOpenWidgets)
        }
    }
}

@Composable
private fun NextPrayerCard(settings: ClockSettings, now: LocalDateTime) {
    val strings = LocalStrings.current
    val zone = remember(settings.prayerCity) { ZoneId.of(settings.prayerCity.zoneId) }
    val localNow = remember(now, zone) { ZonedDateTime.now(zone) }
    val today = remember(localNow.toLocalDate(), settings.prayerCity) {
        prayerTimes(localNow.toLocalDate(), settings.prayerCity)
    }
    val next = remember(localNow, settings.prayerCity) { nextPrayer(localNow, settings.prayerCity) }
    val remaining = Duration.between(localNow, next.second).let { Duration.ofMinutes(it.toMinutes()) }
    val remainingText = remember(remaining) {
        val hours = remaining.toHours()
        val minutes = remaining.toMinutes() % 60
        when {
            remaining.isNegative || remaining.isZero -> strings.nowLabel
            hours > 0 -> "$hours${strings.hoursShort} $minutes${strings.minutesShort}"
            else -> "$minutes${strings.minutesShort}"
        }
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.primaryContainer,
    ) {
        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Rounded.Mosque,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.nextPrayerTitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f),
                    )
                    Text(
                        text = strings.prayerName(next.first),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = formatClockTime(next.second.toLocalTime(), settings.hour24, settings.numerals),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    Text(
                        text = "${strings.inLabel} $remainingText",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f),
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                val names = listOf(PrayerName.Fajr, PrayerName.Dhuhr, PrayerName.Asr, PrayerName.Maghrib, PrayerName.Isha)
                names.forEach { name ->
                    val isNext = name == next.first
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (isNext) {
                                    MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.14f)
                                } else {
                                    Color.Transparent
                                },
                            )
                            .padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = strings.prayerName(name),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(
                                alpha = if (isNext) 1f else 0.6f,
                            ),
                            maxLines = 1,
                        )
                        Text(
                            text = formatClockTime(today.slot(name), settings.hour24, settings.numerals),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(
                                alpha = if (isNext) 1f else 0.75f,
                            ),
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TodayRow(settings: ClockSettings, now: LocalDateTime, occasion: String?) {
    val strings: Strings = LocalStrings.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = hijriText(
                        date = now.toLocalDate(),
                        offsetDays = settings.hijriOffsetDays,
                        language = settings.language,
                        numerals = settings.numerals,
                    ),
                    style = MaterialTheme.typography.titleMedium,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = occasion ?: strings.noOccasion,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (occasion != null) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
            }
        }
    }
}

@Composable
private fun WidgetStyleCard(settings: ClockSettings, now: LocalDateTime, onClick: () -> Unit) {
    val strings = LocalStrings.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = widgetInitial(settings.widgetFace, strings),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = widgetName(settings.widgetFace, strings), style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(2.dp))
                Text(
                    text = strings.widgetStyleBody,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Icon(
                Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private fun widgetName(face: WidgetFace, strings: Strings): String = when (face) {
    WidgetFace.Digital -> strings.widgetDigitalName
    WidgetFace.Analog -> strings.widgetAnalogName
    WidgetFace.Date -> strings.widgetDateName
}

private fun widgetInitial(face: WidgetFace, strings: Strings): String = when (face) {
    WidgetFace.Digital -> "12"
    WidgetFace.Analog -> "🕐"
    WidgetFace.Date -> strings.hijriLabel.take(2)
}
