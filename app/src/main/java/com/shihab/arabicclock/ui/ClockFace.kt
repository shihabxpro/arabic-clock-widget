package com.shihab.arabicclock.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shihab.arabicclock.data.ClockSettings
import com.shihab.arabicclock.data.ClockStyle
import com.shihab.arabicclock.data.DateMode
import com.shihab.arabicclock.ui.theme.LocalStrings
import com.shihab.arabicclock.ui.theme.clockFontFamily
import com.shihab.arabicclock.util.dateLines
import com.shihab.arabicclock.util.timeParts
import java.time.LocalDateTime

/**
 * The clock itself. Used full-size on Home and shrunk down as the live preview in Customize,
 * so every visual choice here is driven purely by [settings].
 */
@Composable
fun ClockFace(
    now: LocalDateTime,
    settings: ClockSettings,
    modifier: Modifier = Modifier,
    maxDigitSize: Float = 92f,
    showDate: Boolean = true,
) {
    val strings = LocalStrings.current
    val parts = timeParts(
        dateTime = now,
        hour24 = settings.hour24,
        showSeconds = settings.showSeconds,
        numerals = settings.numerals,
        am = strings.am,
        pm = strings.pm,
    )
    val family = clockFontFamily(settings.clockFont)
    val weight = when (settings.clockStyle) {
        ClockStyle.Minimal -> FontWeight.Light
        ClockStyle.Classic -> FontWeight.Medium
        ClockStyle.Bold -> FontWeight.Bold
        ClockStyle.Outlined -> FontWeight.Bold
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val available = (maxWidth.value - 40f).coerceAtLeast(60f)
            val digits = parts.main.length.coerceAtLeast(4)
            val fitted = available / (digits * 0.60f)
            val size = fitted.coerceIn(20f, maxDigitSize)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.Bottom,
            ) {
                Text(
                    text = parts.main,
                    style = TextStyle(
                        fontFamily = family,
                        fontSize = size.sp,
                        fontWeight = weight,
                        letterSpacing = 0.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        drawStyle = if (settings.clockStyle == ClockStyle.Outlined) {
                            Stroke(width = (size * 0.028f).coerceAtLeast(1.2f), cap = StrokeCap.Round)
                        } else {
                            null
                        },
                    ),
                    maxLines = 1,
                )
                val period = parts.period
                if (period != null) {
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = period,
                        modifier = Modifier.padding(bottom = (size * 0.22f).dp),
                        style = TextStyle(
                            fontFamily = family,
                            fontSize = (size * 0.24f).coerceIn(11f, 24f).sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.primary,
                        ),
                        maxLines = 1,
                    )
                }
            }
        }

        if (settings.clockStyle == ClockStyle.Classic) {
            Spacer(Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .width(88.dp)
                    .height(2.dp)
                    .clip(RoundedCornerShape(50))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
            )
        }

        if (showDate && settings.dateMode != DateMode.Hidden) {
            Spacer(Modifier.height(10.dp))
            dateLines(
                date = now.toLocalDate(),
                language = settings.language,
                numerals = settings.numerals,
                mode = settings.dateMode,
                hijriOffsetDays = settings.hijriOffsetDays,
            ).forEachIndexed { index, line ->
                Text(
                    text = line,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (index == 0) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
                    },
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

/** Digital clock on a tinted card, with a slow breathing accent dot for a bit of life. */
@Composable
fun ClockCard(
    now: LocalDateTime,
    settings: ClockSettings,
    modifier: Modifier = Modifier,
    maxDigitSize: Float = 92f,
) {
    val transition = rememberInfiniteTransition(label = "clockPulse")
    val pulse by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulseAlpha",
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ClockFace(now = now, settings = settings, maxDigitSize = maxDigitSize)
            Spacer(Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .width(44.dp)
                    .height(3.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                        MaterialTheme.colorScheme.primary.copy(alpha = pulse * 0.8f),
                    ),
            )
        }
    }
}
