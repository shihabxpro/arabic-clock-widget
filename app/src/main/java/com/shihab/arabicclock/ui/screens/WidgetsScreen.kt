package com.shihab.arabicclock.ui.screens

import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shihab.arabicclock.data.ClockSettings
import com.shihab.arabicclock.data.WidgetFace
import com.shihab.arabicclock.ui.theme.LocalStrings
import com.shihab.arabicclock.util.dateLines
import com.shihab.arabicclock.util.hijriText
import com.shihab.arabicclock.util.timeParts
import com.shihab.arabicclock.widget.requestPinWidget
import java.time.LocalDateTime
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun WidgetsScreen(
    settings: ClockSettings,
    now: LocalDateTime,
    onSelectFace: (WidgetFace) -> Unit,
) {
    val strings = LocalStrings.current
    val context = LocalContext.current

    Column(modifier = Modifier.fillMaxWidth()) {
        MediumFlexibleTopAppBar(
            title = { Text(strings.tabWidgets) },
            subtitle = { Text(strings.widgetSizeHint) },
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
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            WidgetCard(
                title = strings.widgetDigitalName,
                body = strings.widgetDigitalBody,
                preview = { DigitalPreview(settings, now) },
                selected = settings.widgetFace == WidgetFace.Digital,
                onClick = { onSelectFace(WidgetFace.Digital) },
                onAdd = {
                    val added = requestPinWidget(context, WidgetFace.Digital)
                    Toast.makeText(
                        context,
                        if (added) strings.widgetAdded else strings.widgetPinUnsupported,
                        Toast.LENGTH_SHORT,
                    ).show()
                },
                addLabel = strings.addToHome,
            )

            WidgetCard(
                title = strings.widgetAnalogName,
                body = strings.widgetAnalogBody,
                preview = { AnalogPreview(settings, now) },
                selected = settings.widgetFace == WidgetFace.Analog,
                onClick = { onSelectFace(WidgetFace.Analog) },
                onAdd = {
                    val added = requestPinWidget(context, WidgetFace.Analog)
                    Toast.makeText(
                        context,
                        if (added) strings.widgetAdded else strings.widgetPinUnsupported,
                        Toast.LENGTH_SHORT,
                    ).show()
                },
                addLabel = strings.addToHome,
            )

            WidgetCard(
                title = strings.widgetDateName,
                body = strings.widgetDateBody,
                preview = { DatePreview(settings, now) },
                selected = settings.widgetFace == WidgetFace.Date,
                onClick = { onSelectFace(WidgetFace.Date) },
                onAdd = {
                    val added = requestPinWidget(context, WidgetFace.Date)
                    Toast.makeText(
                        context,
                        if (added) strings.widgetAdded else strings.widgetPinUnsupported,
                        Toast.LENGTH_SHORT,
                    ).show()
                },
                addLabel = strings.addToHome,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    Icons.Rounded.Widgets,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = strings.widgetSizeHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun WidgetCard(
    title: String,
    body: String,
    preview: @Composable () -> Unit,
    selected: Boolean,
    onClick: () -> Unit,
    onAdd: () -> Unit,
    addLabel: String,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = if (selected) {
            MaterialTheme.colorScheme.surfaceContainerHigh
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        onClick = onClick,
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Box(modifier = Modifier.fillMaxWidth()) { preview() }
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = body,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                FilledTonalButton(onClick = onAdd) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.height(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(addLabel)
                }
            }
        }
    }
}

@Composable
private fun PreviewFrame(content: @Composable () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(2.1f),
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            content()
        }
    }
}

@Composable
private fun DigitalPreview(settings: ClockSettings, now: LocalDateTime) {
    val strings = LocalStrings.current
    val parts = timeParts(now, settings.hour24, settings.showSeconds, settings.numerals, strings.am, strings.pm)
    val dates = dateLines(
        now.toLocalDate(),
        settings.language,
        settings.numerals,
        settings.dateMode,
        settings.hijriOffsetDays,
    )
    PreviewFrame {
        Column {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = parts.main,
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    fontSize = 34.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                )
                parts.period?.let {
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = it,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            dates.take(2).forEachIndexed { index, line ->
                Text(
                    text = line,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (index == 0) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.primary
                    },
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun AnalogPreview(settings: ClockSettings, now: LocalDateTime) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(2.1f),
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            val face = MaterialTheme.colorScheme.onSurface
            val accent = MaterialTheme.colorScheme.primary
            Canvas(modifier = Modifier.fillMaxSize(0.62f)) {
                val radius = size.minDimension / 2f
                val center = Offset(size.width / 2f, size.height / 2f)
                drawCircle(
                    color = face.copy(alpha = 0.18f),
                    radius = radius,
                    center = center,
                    style = Stroke(width = radius * 0.06f),
                )
                for (i in 0 until 12) {
                    val angle = Math.toRadians((i * 30 - 90).toDouble())
                    val major = i % 3 == 0
                    val inner = radius * if (major) 0.74f else 0.82f
                    drawLine(
                        color = face.copy(alpha = if (major) 0.75f else 0.35f),
                        start = Offset(
                            center.x + (cos(angle) * inner).toFloat(),
                            center.y + (sin(angle) * inner).toFloat(),
                        ),
                        end = Offset(
                            center.x + (cos(angle) * radius * 0.94f).toFloat(),
                            center.y + (sin(angle) * radius * 0.94f).toFloat(),
                        ),
                        strokeWidth = radius * if (major) 0.05f else 0.03f,
                        cap = StrokeCap.Round,
                    )
                }
                val minuteAngle = Math.toRadians((now.minute * 6 - 90).toDouble())
                val hourAngle = Math.toRadians(((now.hour % 12) * 30 + now.minute * 0.5 - 90).toDouble())
                drawLine(
                    color = face,
                    start = center,
                    end = Offset(
                        center.x + (cos(hourAngle) * radius * 0.5f).toFloat(),
                        center.y + (sin(hourAngle) * radius * 0.5f).toFloat(),
                    ),
                    strokeWidth = radius * 0.13f,
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = accent,
                    start = center,
                    end = Offset(
                        center.x + (cos(minuteAngle) * radius * 0.72f).toFloat(),
                        center.y + (sin(minuteAngle) * radius * 0.72f).toFloat(),
                    ),
                    strokeWidth = radius * 0.08f,
                    cap = StrokeCap.Round,
                )
                drawCircle(color = accent, radius = radius * 0.1f, center = center)
                drawCircle(color = face, radius = radius * 0.04f, center = center)
            }
        }
    }
}

@Composable
private fun DatePreview(settings: ClockSettings, now: LocalDateTime) {
    val hijri = hijriText(
        date = now.toLocalDate(),
        offsetDays = settings.hijriOffsetDays,
        language = settings.language,
        numerals = settings.numerals,
    )
    val gregorian = dateLines(
        date = now.toLocalDate(),
        language = settings.language,
        numerals = settings.numerals,
        mode = com.shihab.arabicclock.data.DateMode.Gregorian,
        hijriOffsetDays = settings.hijriOffsetDays,
    ).firstOrNull().orEmpty()
    PreviewFrame {
        Column {
            Text(
                text = hijri,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
            Text(
                text = gregorian,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Start,
                maxLines = 1,
            )
        }
    }
}
