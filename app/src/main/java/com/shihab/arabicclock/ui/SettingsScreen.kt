package com.shihab.arabicclock.ui

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.glance.appwidget.updateAll
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shihab.arabicclock.data.AppLanguage
import com.shihab.arabicclock.data.BackgroundStyle
import com.shihab.arabicclock.data.ClockSettings
import com.shihab.arabicclock.data.DateMode
import com.shihab.arabicclock.data.SettingsRepository
import com.shihab.arabicclock.util.ClockText
import com.shihab.arabicclock.widget.ArabicClockWidget
import com.shihab.arabicclock.widget.ArabicClockWidgetReceiver
import com.shihab.arabicclock.widget.Palette
import java.time.LocalDateTime
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen() {
    val context = LocalContext.current
    val repository = remember { SettingsRepository(context) }
    val settings by repository.settings.collectAsStateWithLifecycle(initialValue = ClockSettings())
    val strings = remember(settings.language) { Strings.of(settings.language) }
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var now by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = LocalDateTime.now()
            delay(1000L)
        }
    }

    var canScheduleExact by remember { mutableStateOf(canScheduleExactAlarms(context)) }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                canScheduleExact = canScheduleExactAlarms(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    fun save(transform: (ClockSettings) -> ClockSettings) {
        scope.launch {
            repository.update(transform)
            runCatching { ArabicClockWidget().updateAll(context) }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
                .padding(top = 8.dp, bottom = 32.dp),
        ) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = strings.appTitle,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = strings.appSubtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(Modifier.height(24.dp))
            PreviewCard(settings = settings, now = now, label = strings.previewLabel)

            Spacer(Modifier.height(28.dp))
            SectionTitle(strings.timeSection)
            Spacer(Modifier.height(10.dp))
            SettingsGroup {
                SwitchRow(
                    title = strings.twelveHour,
                    subtitle = strings.twelveHourHint,
                    checked = settings.use12Hour,
                    onCheckedChange = { value -> save { it.copy(use12Hour = value) } },
                )
                GroupDivider()
                SwitchRow(
                    title = strings.arabicDigits,
                    subtitle = strings.arabicDigitsHint,
                    checked = settings.arabicDigits,
                    onCheckedChange = { value -> save { it.copy(arabicDigits = value) } },
                )
                GroupDivider()
                SwitchRow(
                    title = strings.meridiem,
                    subtitle = strings.meridiemHint,
                    checked = settings.showMeridiem,
                    enabled = settings.use12Hour,
                    onCheckedChange = { value -> save { it.copy(showMeridiem = value) } },
                )
            }

            Spacer(Modifier.height(24.dp))
            SectionTitle(strings.dateSection)
            Spacer(Modifier.height(10.dp))
            SettingsGroup {
                ChoiceRow(
                    options = listOf(
                        strings.dateOff,
                        strings.dateHijri,
                        strings.dateGregorian,
                        strings.dateBoth,
                    ),
                    selectedIndex = settings.dateMode.ordinal,
                    onSelect = { index -> save { it.copy(dateMode = DateMode.entries[index]) } },
                )
            }

            Spacer(Modifier.height(24.dp))
            SectionTitle(strings.appearanceSection)
            Spacer(Modifier.height(10.dp))
            SettingsGroup {
                ChoiceRow(
                    options = listOf(
                        strings.backgroundDynamic,
                        strings.backgroundDark,
                        strings.backgroundTransparent,
                    ),
                    selectedIndex = settings.background.ordinal,
                    onSelect = { index -> save { it.copy(background = BackgroundStyle.entries[index]) } },
                )
            }

            Spacer(Modifier.height(24.dp))
            SectionTitle(strings.languageSection)
            Spacer(Modifier.height(10.dp))
            SettingsGroup {
                ChoiceRow(
                    options = listOf("বাংলা", "English"),
                    selectedIndex = settings.language.ordinal,
                    onSelect = { index -> save { it.copy(language = AppLanguage.entries[index]) } },
                )
            }

            if (!canScheduleExact) {
                Spacer(Modifier.height(24.dp))
                ExactAlarmNotice(
                    title = strings.exactTitle,
                    body = strings.exactBody,
                    action = strings.exactButton,
                    onAction = { openExactAlarmSettings(context) },
                )
            }

            Spacer(Modifier.height(28.dp))
            Button(
                onClick = {
                    if (!requestPinWidget(context)) {
                        scope.launch { snackbarHostState.showSnackbar(strings.pinFailed) }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(strings.addWidget, style = MaterialTheme.typography.titleSmall)
            }

            Spacer(Modifier.height(14.dp))
            Text(
                text = strings.footer,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun PreviewCard(settings: ClockSettings, now: LocalDateTime, label: String) {
    val context = LocalContext.current
    val colors = remember(settings.background, settings.arabicDigits) {
        Palette.resolve(context, settings.background)
    }
    val parts = ClockText.time(now.toLocalTime(), settings)
    val date = ClockText.dateLine(settings.dateMode, now.toLocalDate(), settings.arabicDigits)

    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 4.dp),
        )
        Spacer(Modifier.height(8.dp))
        val backdrop = if (settings.background == BackgroundStyle.TRANSPARENT) {
            Modifier.background(
                Brush.linearGradient(
                    listOf(Color(0xFF2C4A3F), Color(0xFF0B120F), Color(0xFF3A5A4D)),
                ),
            )
        } else {
            Modifier.background(colors.background)
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(168.dp)
                .clip(RoundedCornerShape(28.dp))
                .then(backdrop)
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = parts.hour,
                    fontSize = 54.sp,
                    lineHeight = 60.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.time,
                )
                Text(
                    text = ":",
                    fontSize = 54.sp,
                    lineHeight = 60.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.accent,
                )
                Text(
                    text = parts.minute,
                    fontSize = 54.sp,
                    lineHeight = 60.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.time,
                )
                parts.meridiem?.let { meridiem ->
                    Text(
                        text = meridiem,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.secondary,
                        modifier = Modifier.padding(start = 4.dp, bottom = 10.dp),
                    )
                }
            }
            if (date != null) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = date,
                    fontSize = 13.sp,
                    color = colors.secondary,
                )
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 4.dp),
    )
}

@Composable
private fun SettingsGroup(content: @Composable () -> Unit) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column { content() }
    }
}

@Composable
private fun GroupDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(start = 20.dp, end = 20.dp),
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
    )
}

@Composable
private fun SwitchRow(
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled) { onCheckedChange(!checked) }
            .padding(start = 20.dp, end = 14.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = if (enabled) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                },
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = if (enabled) 1f else 0.5f),
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
        )
    }
}

@Composable
private fun ChoiceRow(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        options.forEachIndexed { index, label ->
            FilterChip(
                selected = index == selectedIndex,
                onClick = { onSelect(index) },
                label = { Text(label, style = MaterialTheme.typography.labelLarge) },
                shape = RoundedCornerShape(12.dp),
                leadingIcon = if (index == selectedIndex) {
                    {
                        Icon(
                            Icons.Rounded.Check,
                            contentDescription = null,
                            modifier = Modifier.size(FilterChipDefaults.IconSize),
                        )
                    }
                } else {
                    null
                },
            )
        }
    }
}

@Composable
private fun ExactAlarmNotice(
    title: String,
    body: String,
    action: String,
    onAction: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = onAction) { Text(action) }
        }
    }
}

private fun canScheduleExactAlarms(context: Context): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
    val alarmManager = context.getSystemService(android.app.AlarmManager::class.java) ?: return true
    return alarmManager.canScheduleExactAlarms()
}

private fun openExactAlarmSettings(context: Context) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
    val intent = Intent(
        Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
        Uri.parse("package:${context.packageName}"),
    )
    runCatching { context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
}

private fun requestPinWidget(context: Context): Boolean {
    val manager = AppWidgetManager.getInstance(context) ?: return false
    if (!manager.isRequestPinAppWidgetSupported) return false
    val provider = ComponentName(context, ArabicClockWidgetReceiver::class.java)
    return runCatching { manager.requestPinAppWidget(provider, null, null) }.getOrDefault(false)
}
