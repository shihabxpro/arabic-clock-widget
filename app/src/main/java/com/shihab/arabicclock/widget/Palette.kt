package com.shihab.arabicclock.widget

import android.content.Context
import android.content.res.Configuration
import android.os.Build
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.ui.graphics.Color
import com.shihab.arabicclock.data.BackgroundStyle
import com.shihab.arabicclock.ui.theme.FixedDarkScheme

object Palette {

    data class ClockColors(
        val background: Color,
        val time: Color,
        val accent: Color,
        val secondary: Color,
    )

    fun resolve(context: Context, style: BackgroundStyle): ClockColors {
        if (style == BackgroundStyle.TRANSPARENT) {
            val night = (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
                Configuration.UI_MODE_NIGHT_YES
            return if (night) {
                ClockColors(
                    background = Color.Transparent,
                    time = Color(0xFFF1F5F3),
                    accent = Color(0xFF8BE0C6),
                    secondary = Color(0xFFC3D0CB),
                )
            } else {
                ClockColors(
                    background = Color.Transparent,
                    time = Color(0xFF101513),
                    accent = Color(0xFF005B47),
                    secondary = Color(0xFF475450),
                )
            }
        }

        val scheme = if (style == BackgroundStyle.DYNAMIC && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            runCatching { dynamicDarkColorScheme(context) }.getOrElse { FixedDarkScheme }
        } else {
            FixedDarkScheme
        }

        return ClockColors(
            background = scheme.surfaceContainerHigh,
            time = scheme.onSurface,
            accent = scheme.primary,
            secondary = scheme.onSurfaceVariant,
        )
    }
}
