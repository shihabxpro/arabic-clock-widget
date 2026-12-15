package com.shihab.arabicclock.ui.screens

import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumFlexibleTopAppBar
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.shihab.arabicclock.BuildConfig
import com.shihab.arabicclock.data.AppLanguage
import com.shihab.arabicclock.data.ClockSettings
import com.shihab.arabicclock.data.PaletteMode
import com.shihab.arabicclock.data.PrayerCity
import com.shihab.arabicclock.data.ThemeMode
import com.shihab.arabicclock.ui.components.GroupCard
import com.shihab.arabicclock.ui.components.SectionHeader
import com.shihab.arabicclock.ui.components.SegmentedRow
import com.shihab.arabicclock.ui.components.SettingRow
import com.shihab.arabicclock.ui.components.ToggleRow
import com.shihab.arabicclock.ui.components.ChoiceChips
import com.shihab.arabicclock.ui.components.DividerLine
import com.shihab.arabicclock.ui.theme.LocalStrings

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SettingsScreen(
    settings: ClockSettings,
    onUpdate: (ClockSettings) -> Unit,
    onRefreshWidgets: () -> Unit,
) {
    val strings = LocalStrings.current
    val context = LocalContext.current
    var showCities by remember { mutableStateOf(false) }
    var showPrivacy by remember { mutableStateOf(false) }
    val exactAlarmsAllowed = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(AlarmManager::class.java)
            manager?.canScheduleExactAlarms() ?: false
        } else {
            true
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        MediumFlexibleTopAppBar(
            title = { Text(strings.tabSettings) },
            subtitle = { Text("${strings.versionLabel} ${BuildConfig.VERSION_NAME}") },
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
            SectionHeader(strings.sectionAppearance)
            GroupCard {
                Text(
                    text = strings.themeModeLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
                SegmentedRow(
                    options = ThemeMode.entries,
                    selected = settings.themeMode,
                    label = { themeLabel(it, strings) },
                    onSelect = { onUpdate(settings.copy(themeMode = it)) },
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    text = strings.paletteLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
                ChoiceChips(
                    options = PaletteMode.entries,
                    selected = settings.palette,
                    label = { paletteLabel(it, strings) },
                    onSelect = { onUpdate(settings.copy(palette = it)) },
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    text = strings.languageLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
                SegmentedRow(
                    options = AppLanguage.entries,
                    selected = settings.language,
                    label = { languageLabel(it, strings) },
                    onSelect = { onUpdate(settings.copy(language = it)) },
                )
            }

            Spacer(Modifier.height(22.dp))
            SectionHeader(strings.sectionPrayer)
            GroupCard {
                ToggleRow(
                    title = strings.showPrayerLabel,
                    checked = settings.showPrayer,
                    onCheckedChange = { onUpdate(settings.copy(showPrayer = it)) },
                )
                DividerLine(modifier = Modifier.padding(vertical = 6.dp))
                SettingRow(
                    title = strings.cityLabel,
                    subtitle = settings.prayerCity.name(settings.language),
                    trailing = {
                        IconButton(onClick = { showCities = true }) {
                            Icon(Icons.Rounded.ChevronRight, contentDescription = strings.cityLabel)
                        }
                    },
                )
                DividerLine(modifier = Modifier.padding(vertical = 6.dp))
                SettingRow(
                    title = strings.hijriOffsetLabel,
                    subtitle = strings.hijriOffsetNote,
                    trailing = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = {
                                    onUpdate(
                                        settings.copy(
                                            hijriOffsetDays = (settings.hijriOffsetDays - 1).coerceAtLeast(-2),
                                        ),
                                    )
                                },
                            ) {
                                Text("−", style = MaterialTheme.typography.titleLarge)
                            }
                            Text(
                                text = if (settings.hijriOffsetDays > 0) {
                                    "+${settings.hijriOffsetDays}"
                                } else {
                                    settings.hijriOffsetDays.toString()
                                },
                                style = MaterialTheme.typography.titleMedium,
                            )
                            IconButton(
                                onClick = {
                                    onUpdate(
                                        settings.copy(
                                            hijriOffsetDays = (settings.hijriOffsetDays + 1).coerceAtMost(2),
                                        ),
                                    )
                                },
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null)
                            }
                        }
                    },
                )
                Text(
                    text = strings.methodNote,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }

            Spacer(Modifier.height(22.dp))
            SectionHeader(strings.sectionWidgetSettings)
            GroupCard {
                Text(
                    text = strings.widgetRefreshNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FilledTonalButton(onClick = onRefreshWidgets, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(strings.widgetStyleTitle)
                    }
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !exactAlarmsAllowed) {
                        FilledTonalButton(
                            onClick = { openExactAlarmSettings(context) },
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Rounded.NotificationsActive, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text(strings.alarmGrant)
                        }
                    } else {
                        Text(
                            text = strings.alarmGranted,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .weight(1f)
                                .padding(top = 12.dp),
                        )
                    }
                }
            }

            Spacer(Modifier.height(22.dp))
            SectionHeader(strings.sectionAbout)
            GroupCard {
                Text(
                    text = strings.aboutBody,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                DividerLine(modifier = Modifier.padding(vertical = 12.dp))
                SettingRow(title = strings.versionLabel, trailing = { Text(BuildConfig.VERSION_NAME) })
                SettingRow(
                    title = strings.privacyLabel,
                    modifier = Modifier.selectable(selected = false, onClick = { showPrivacy = true }),
                    trailing = {
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null)
                    },
                )
                DividerLine(modifier = Modifier.padding(vertical = 12.dp))
                Text(
                    text = strings.madeBy,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }

    if (showCities) {
        CityPickerDialog(
            selected = settings.prayerCity,
            language = settings.language,
            strings = strings,
            onDismiss = { showCities = false },
            onSelect = {
                onUpdate(settings.copy(prayerCity = it))
                showCities = false
            },
        )
    }

    if (showPrivacy) {
        AlertDialog(
            onDismissRequest = { showPrivacy = false },
            title = { Text(strings.privacyLabel) },
            text = { Text(strings.privacyBody) },
            confirmButton = {
                TextButton(onClick = { showPrivacy = false }) {
                    Text(strings.closeLabel)
                }
            },
        )
    }
}

@Composable
private fun CityPickerDialog(
    selected: PrayerCity,
    language: AppLanguage,
    strings: com.shihab.arabicclock.ui.Strings,
    onDismiss: () -> Unit,
    onSelect: (PrayerCity) -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.cityLabel) },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                PrayerCity.entries.forEach { city ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = city == selected,
                                onClick = { onSelect(city) },
                            )
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = city == selected, onClick = { onSelect(city) })
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = city.name(language),
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = if (city == selected) FontWeight.SemiBold else FontWeight.Normal,
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Icon(Icons.Rounded.Close, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(strings.closeLabel)
            }
        },
    )
}

private fun openExactAlarmSettings(context: Context) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
    val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${context.packageName}"))
    runCatching { context.startActivity(intent) }
}

private fun themeLabel(mode: ThemeMode, strings: com.shihab.arabicclock.ui.Strings): String = when (mode) {
    ThemeMode.System -> strings.themeSystem
    ThemeMode.Light -> strings.themeLight
    ThemeMode.Dark -> strings.themeDark
}

private fun paletteLabel(palette: PaletteMode, strings: com.shihab.arabicclock.ui.Strings): String = when (palette) {
    PaletteMode.Dynamic -> strings.paletteDynamic
    PaletteMode.Ivory -> strings.paletteIvory
    PaletteMode.Charcoal -> strings.paletteCharcoal
    PaletteMode.MutedGold -> strings.paletteGold
}

private fun languageLabel(language: AppLanguage, strings: com.shihab.arabicclock.ui.Strings): String = when (language) {
    AppLanguage.English -> strings.languageEnglish
    AppLanguage.Arabic -> strings.languageArabic
    AppLanguage.Bengali -> strings.languageBengali
}
