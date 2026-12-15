package com.shihab.arabicclock.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.LocalSize
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.shihab.arabicclock.MainActivity
import com.shihab.arabicclock.data.ClockSettings
import com.shihab.arabicclock.data.SettingsRepository
import com.shihab.arabicclock.util.ClockText
import java.time.LocalDateTime
import kotlinx.coroutines.flow.first

class ArabicClockWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val settings = SettingsRepository(context).settings.first()
        val colors = Palette.resolve(context, settings.background)
        provideContent {
            ClockWidget(
                settings = settings,
                now = LocalDateTime.now(),
                colors = colors,
            )
        }
    }
}

@Composable
private fun ClockWidget(
    settings: ClockSettings,
    now: LocalDateTime,
    colors: Palette.ClockColors,
) {
    val size = LocalSize.current
    val compact = size.height < 58.dp
    val large = size.height >= 130.dp

    val timeSize = when {
        large -> 64.sp
        compact -> 30.sp
        else -> 46.sp
    }
    val meridiemSize = when {
        large -> 18.sp
        compact -> 10.sp
        else -> 14.sp
    }
    val dateSize = if (large) 15.sp else 13.sp

    val parts = ClockText.time(now.toLocalTime(), settings)
    val date = ClockText.dateLine(settings.dateMode, now.toLocalDate(), settings.arabicDigits)

    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .appWidgetBackground()
            .background(ColorProvider(colors.background))
            .cornerRadius(24.dp)
            .clickable(actionStartActivity<MainActivity>())
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = GlanceModifier.fillMaxSize(),
            horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
            verticalAlignment = Alignment.Vertical.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.Vertical.Bottom) {
                Text(parts.hour, style = timeStyle(timeSize, colors.time))
                Text(":", style = timeStyle(timeSize, colors.accent))
                Text(parts.minute, style = timeStyle(timeSize, colors.time))
                parts.meridiem?.let { value ->
                    Text(
                        text = value,
                        modifier = GlanceModifier.padding(start = 4.dp, bottom = 6.dp),
                        style = TextStyle(
                            color = ColorProvider(colors.secondary),
                            fontSize = meridiemSize,
                            fontWeight = FontWeight.Medium,
                        ),
                    )
                }
            }
            if (!compact && date != null) {
                Text(
                    text = date,
                    modifier = GlanceModifier.padding(top = 2.dp),
                    style = TextStyle(
                        color = ColorProvider(colors.secondary),
                        fontSize = dateSize,
                    ),
                    maxLines = 1,
                )
            }
        }
    }
}

private fun timeStyle(size: TextUnit, color: Color): TextStyle = TextStyle(
    color = ColorProvider(color),
    fontSize = size,
    fontWeight = FontWeight.Medium,
)
