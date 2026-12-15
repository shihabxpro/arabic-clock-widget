package com.shihab.arabicclock.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.shihab.arabicclock.MainActivity
import com.shihab.arabicclock.data.ClockSettings
import com.shihab.arabicclock.data.SettingsRepository
import com.shihab.arabicclock.data.WidgetFace
import com.shihab.arabicclock.ui.Strings
import com.shihab.arabicclock.util.dateLines
import com.shihab.arabicclock.util.hijriText
import com.shihab.arabicclock.util.timeParts
import kotlinx.coroutines.flow.first
import java.time.LocalDateTime

abstract class BaseClockWidget(private val face: WidgetFace) : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val settings = SettingsRepository(context).settings.first()
        val now = LocalDateTime.now()
        val colors = resolveWidgetColors(context, settings)
        val analog = if (face == WidgetFace.Analog) {
            renderAnalogFace(resolveWidgetScheme(context, settings), now)
        } else {
            null
        }

        provideContent {
            when (face) {
                WidgetFace.Digital -> DigitalContent(settings, now, colors)
                WidgetFace.Analog -> AnalogContent(analog, colors)
                WidgetFace.Date -> DateContent(settings, now, colors)
            }
        }
    }
}

class DigitalClockWidget : BaseClockWidget(WidgetFace.Digital)

class AnalogClockWidget : BaseClockWidget(WidgetFace.Analog)

class DateWidget : BaseClockWidget(WidgetFace.Date)

@Composable
private fun DigitalContent(settings: ClockSettings, now: LocalDateTime, colors: WidgetColors) {
    val strings = Strings(settings.language)
    val parts = timeParts(now, settings.hour24, settings.showSeconds, settings.numerals, strings.am, strings.pm)
    val size = LocalSize.current
    val roomy = size.height >= 96.dp

    val available = (size.width.value - 32f).coerceAtLeast(80f)
    val byWidth = available / (parts.main.length * 0.62f)
    val cap = if (roomy) 58f else 40f
    val timeSize = byWidth.coerceIn(18f, cap)

    val dates = dateLines(
        date = now.toLocalDate(),
        language = settings.language,
        numerals = settings.numerals,
        mode = settings.dateMode,
        hijriOffsetDays = settings.hijriOffsetDays,
    )

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .appWidgetBackground()
            .background(colors.background)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .clickable(actionStartActivity<MainActivity>()),
        verticalAlignment = Alignment.Vertical.CenterVertically,
    ) {
        Row(verticalAlignment = Alignment.Vertical.Bottom) {
            Text(
                text = parts.main,
                style = TextStyle(
                    color = colors.onBackground,
                    fontSize = timeSize.sp,
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 1,
            )
            val period = parts.period
            if (period != null) {
                Spacer(modifier = GlanceModifier.width(6.dp))
                Text(
                    text = period,
                    style = TextStyle(
                        color = colors.accent,
                        fontSize = if (roomy) 15.sp else 11.sp,
                        fontWeight = FontWeight.Medium,
                    ),
                    maxLines = 1,
                )
            }
        }
        if (dates.isNotEmpty() && roomy) {
            Spacer(modifier = GlanceModifier.height(3.dp))
            dates.forEachIndexed { index, line ->
                Text(
                    text = line,
                    style = TextStyle(
                        color = if (index == 0) colors.muted else colors.accent,
                        fontSize = 12.sp,
                    ),
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun AnalogContent(bitmap: android.graphics.Bitmap?, colors: WidgetColors) {
    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .appWidgetBackground()
            .background(colors.background)
            .padding(10.dp)
            .clickable(actionStartActivity<MainActivity>()),
        contentAlignment = Alignment.Center,
    ) {
        if (bitmap != null) {
            Image(
                provider = ImageProvider(bitmap),
                contentDescription = null,
                modifier = GlanceModifier.fillMaxSize(),
            )
        }
    }
}

@Composable
private fun DateContent(settings: ClockSettings, now: LocalDateTime, colors: WidgetColors) {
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

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .appWidgetBackground()
            .background(colors.background)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .clickable(actionStartActivity<MainActivity>()),
        verticalAlignment = Alignment.Vertical.CenterVertically,
    ) {
        Text(
            text = hijri,
            style = TextStyle(color = colors.onBackground, fontSize = 20.sp, fontWeight = FontWeight.Bold),
            maxLines = 1,
        )
        if (gregorian.isNotEmpty()) {
            Spacer(modifier = GlanceModifier.height(2.dp))
            Text(
                text = gregorian,
                style = TextStyle(color = colors.accent, fontSize = 12.sp),
                maxLines = 1,
            )
        }
    }
}
