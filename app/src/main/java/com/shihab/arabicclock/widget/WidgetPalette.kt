package com.shihab.arabicclock.widget

import android.content.Context
import android.content.res.Configuration
import android.os.Build
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.glance.unit.ColorProvider
import com.shihab.arabicclock.data.ClockSettings
import com.shihab.arabicclock.data.WidgetBackground
import com.shihab.arabicclock.ui.theme.resolveColorScheme

data class WidgetColors(
    val background: ColorProvider,
    val onBackground: ColorProvider,
    val accent: ColorProvider,
    val muted: ColorProvider,
)

fun isNightMode(context: Context): Boolean =
    (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
        Configuration.UI_MODE_NIGHT_YES

fun resolveWidgetScheme(context: Context, settings: ClockSettings): ColorScheme {
    val night = isNightMode(context)
    return if (settings.widgetBackground == WidgetBackground.Wallpaper &&
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    ) {
        if (night) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else {
        resolveColorScheme(context, settings.palette, settings.accent, night)
    }
}

fun resolveWidgetColors(context: Context, settings: ClockSettings): WidgetColors {
    val night = isNightMode(context)
    val scheme = resolveWidgetScheme(context, settings)

    val background = when (settings.widgetBackground) {
        WidgetBackground.Wallpaper -> scheme.surfaceContainerHigh
        WidgetBackground.Solid -> scheme.surfaceContainerLowest
        WidgetBackground.Transparent -> Color.Transparent
        WidgetBackground.Accent -> scheme.primaryContainer
    }
    val foreground = when (settings.widgetBackground) {
        WidgetBackground.Wallpaper, WidgetBackground.Solid -> scheme.onSurface
        WidgetBackground.Transparent -> if (night) Color(0xFFF1F4F0) else Color(0xFF10130E)
        WidgetBackground.Accent -> scheme.onPrimaryContainer
    }
    val accent = if (settings.widgetBackground == WidgetBackground.Accent) {
        scheme.primary
    } else {
        scheme.primary
    }

    return WidgetColors(
        background = ColorProvider(background),
        onBackground = ColorProvider(foreground),
        accent = ColorProvider(accent),
        muted = ColorProvider(foreground.copy(alpha = 0.6f)),
    )
}
