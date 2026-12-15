package com.shihab.arabicclock.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumFlexibleTopAppBar
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.shihab.arabicclock.data.Accent
import com.shihab.arabicclock.data.ClockFont
import com.shihab.arabicclock.data.ClockSettings
import com.shihab.arabicclock.data.ClockStyle
import com.shihab.arabicclock.data.DateMode
import com.shihab.arabicclock.data.Numerals
import com.shihab.arabicclock.data.WidgetBackground
import com.shihab.arabicclock.ui.ClockFace
import com.shihab.arabicclock.ui.Strings
import com.shihab.arabicclock.ui.components.AccentDot
import com.shihab.arabicclock.ui.components.ChoiceChips
import com.shihab.arabicclock.ui.components.GroupCard
import com.shihab.arabicclock.ui.components.SectionHeader
import com.shihab.arabicclock.ui.components.SegmentedRow
import com.shihab.arabicclock.ui.components.ToggleRow
import com.shihab.arabicclock.ui.theme.LocalStrings
import com.shihab.arabicclock.ui.theme.isDarkTheme
import com.shihab.arabicclock.ui.theme.primary
import java.time.LocalDateTime

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun CustomizeScreen(
    settings: ClockSettings,
    now: LocalDateTime,
    onUpdate: (ClockSettings) -> Unit,
) {
    val strings = LocalStrings.current
    val dark = isDarkTheme(settings)

    Column(modifier = Modifier.fillMaxWidth()) {
        MediumFlexibleTopAppBar(
            title = { Text(strings.tabCustomize) },
            subtitle = { Text(strings.livePreview) },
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
            // Live preview
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 26.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    ClockFace(
                        now = now,
                        settings = settings,
                        maxDigitSize = 62f,
                    )
                }
            }

            Spacer(Modifier.height(22.dp))
            SectionHeader(strings.sectionClock)
            GroupCard {
                Text(
                    text = strings.clockStyleLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
                ChoiceChips(
                    options = ClockStyle.entries,
                    selected = settings.clockStyle,
                    label = { styleLabel(it, strings) },
                    onSelect = { onUpdate(settings.copy(clockStyle = it)) },
                )
                Spacer(Modifier.height(18.dp))
                Text(
                    text = strings.fontLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
                ChoiceChips(
                    options = ClockFont.entries,
                    selected = settings.clockFont,
                    label = { fontLabel(it, strings) },
                    onSelect = { onUpdate(settings.copy(clockFont = it)) },
                )
                Spacer(Modifier.height(18.dp))
                Text(
                    text = strings.timeFormatLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
                SegmentedRow(
                    options = listOf(false, true),
                    selected = settings.hour24,
                    label = { if (it) strings.format24 else strings.format12 },
                    onSelect = { onUpdate(settings.copy(hour24 = it)) },
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    text = strings.numeralsLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
                SegmentedRow(
                    options = listOf(Numerals.ArabicIndic, Numerals.Western),
                    selected = settings.numerals,
                    label = { if (it == Numerals.ArabicIndic) strings.numeralsArabic else strings.numeralsWestern },
                    onSelect = { onUpdate(settings.copy(numerals = it)) },
                )
                Spacer(Modifier.height(8.dp))
                ToggleRow(
                    title = strings.showSecondsLabel,
                    subtitle = strings.showSecondsNote,
                    checked = settings.showSeconds,
                    onCheckedChange = { onUpdate(settings.copy(showSeconds = it)) },
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = strings.dateLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
                ChoiceChips(
                    options = DateMode.entries,
                    selected = settings.dateMode,
                    label = { dateLabel(it, strings) },
                    onSelect = { onUpdate(settings.copy(dateMode = it)) },
                )
            }

            Spacer(Modifier.height(22.dp))
            SectionHeader(strings.sectionColors)
            GroupCard {
                Text(
                    text = strings.accentLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterHorizontally),
                ) {
                    Accent.entries.forEach { accent ->
                        AccentDot(
                            color = accent.primary(dark),
                            selected = accent == settings.accent,
                            onClick = { onUpdate(settings.copy(accent = accent)) },
                        )
                    }
                }
            }

            Spacer(Modifier.height(22.dp))
            SectionHeader(strings.sectionWidget)
            GroupCard {
                Text(
                    text = strings.backgroundLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
                ChoiceChips(
                    options = WidgetBackground.entries,
                    selected = settings.widgetBackground,
                    label = { backgroundLabel(it, strings) },
                    onSelect = { onUpdate(settings.copy(widgetBackground = it)) },
                )
                Spacer(Modifier.height(10.dp))
                ToggleRow(
                    title = strings.sectionPrayer,
                    subtitle = strings.nextPrayerTitle,
                    checked = settings.showPrayer,
                    onCheckedChange = { onUpdate(settings.copy(showPrayer = it)) },
                )
            }
        }
    }
}

internal fun styleLabel(style: ClockStyle, strings: Strings): String = when (style) {
    ClockStyle.Minimal -> strings.styleMinimal
    ClockStyle.Classic -> strings.styleClassic
    ClockStyle.Bold -> strings.styleBold
    ClockStyle.Outlined -> strings.styleOutlined
}

internal fun fontLabel(font: ClockFont, strings: Strings): String = when (font) {
    ClockFont.System -> strings.fontSystem
    ClockFont.Cairo -> strings.fontCairo
    ClockFont.Amiri -> strings.fontAmiri
    ClockFont.ReemKufi -> strings.fontReemKufi
    ClockFont.IbmPlex -> strings.fontIbmPlex
}

internal fun dateLabel(mode: DateMode, strings: Strings): String = when (mode) {
    DateMode.Hijri -> strings.dateHijri
    DateMode.Gregorian -> strings.dateGregorian
    DateMode.Both -> strings.dateBoth
    DateMode.Hidden -> strings.dateNone
}

internal fun backgroundLabel(background: WidgetBackground, strings: Strings): String = when (background) {
    WidgetBackground.Wallpaper -> strings.bgWallpaper
    WidgetBackground.Solid -> strings.bgSolid
    WidgetBackground.Transparent -> strings.bgTransparent
    WidgetBackground.Accent -> strings.bgAccent
}
