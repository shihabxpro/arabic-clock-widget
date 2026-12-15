package com.shihab.arabicclock.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shihab.arabicclock.R
import com.shihab.arabicclock.data.Accent
import com.shihab.arabicclock.data.AppLanguage
import com.shihab.arabicclock.data.ClockFont
import com.shihab.arabicclock.data.ClockSettings
import com.shihab.arabicclock.data.PaletteMode
import com.shihab.arabicclock.data.ThemeMode
import com.shihab.arabicclock.ui.Strings

val LocalStrings = staticCompositionLocalOf { Strings(AppLanguage.English) }

// ---------------------------------------------------------------------------------------------
// Fonts
// ---------------------------------------------------------------------------------------------

private val CairoFamily = FontFamily(
    Font(R.font.cairo, FontWeight.Normal),
    Font(R.font.cairo, FontWeight.Medium),
    Font(R.font.cairo, FontWeight.SemiBold),
    Font(R.font.cairo, FontWeight.Bold),
)

private val AmiriFamily = FontFamily(
    Font(R.font.amiri_regular, FontWeight.Normal),
    Font(R.font.amiri_regular, FontWeight.Medium),
    Font(R.font.amiri_bold, FontWeight.SemiBold),
    Font(R.font.amiri_bold, FontWeight.Bold),
)

private val ReemKufiFamily = FontFamily(
    Font(R.font.reemkufi, FontWeight.Normal),
    Font(R.font.reemkufi, FontWeight.Medium),
    Font(R.font.reemkufi, FontWeight.SemiBold),
    Font(R.font.reemkufi, FontWeight.Bold),
)

private val IbmPlexFamily = FontFamily(
    Font(R.font.ibmplex_regular, FontWeight.Normal),
    Font(R.font.ibmplex_regular, FontWeight.Medium),
    Font(R.font.ibmplex_semibold, FontWeight.SemiBold),
    Font(R.font.ibmplex_semibold, FontWeight.Bold),
)

fun clockFontFamily(font: ClockFont): FontFamily = when (font) {
    ClockFont.System -> FontFamily.Default
    ClockFont.Cairo -> CairoFamily
    ClockFont.Amiri -> AmiriFamily
    ClockFont.ReemKufi -> ReemKufiFamily
    ClockFont.IbmPlex -> IbmPlexFamily
}

// ---------------------------------------------------------------------------------------------
// Accents
// ---------------------------------------------------------------------------------------------

fun Accent.primary(dark: Boolean): Color = Color(
    when (this) {
        Accent.Gold -> if (dark) 0xFFE8C97C else 0xFF836229
        Accent.Emerald -> if (dark) 0xFF7FD3AC else 0xFF2C6650
        Accent.Rose -> if (dark) 0xFFF0A8B5 else 0xFF97475A
        Accent.Sapphire -> if (dark) 0xFFA9C3F7 else 0xFF3A5C9A
        Accent.Violet -> if (dark) 0xFFCDB0F2 else 0xFF6B4B96
        Accent.Coral -> if (dark) 0xFFF2B49A else 0xFF985034
    },
)

fun Accent.container(dark: Boolean): Color = Color(
    when (this) {
        Accent.Gold -> if (dark) 0xFF4A3D22 else 0xFFF3E3BF
        Accent.Emerald -> if (dark) 0xFF1F4433 else 0xFFCDEBD9
        Accent.Rose -> if (dark) 0xFF5A2632 else 0xFFFBD9DE
        Accent.Sapphire -> if (dark) 0xFF2A3E66 else 0xFFD8E2FB
        Accent.Violet -> if (dark) 0xFF443066 else 0xFFEADCFB
        Accent.Coral -> if (dark) 0xFF5C2E1C else 0xFFFBDCCF
    },
)

fun Accent.onContainer(dark: Boolean): Color = Color(
    when (this) {
        Accent.Gold -> if (dark) 0xFFF7E6BC else 0xFF2B2107
        Accent.Emerald -> if (dark) 0xFFCDEBD9 else 0xFF06281A
        Accent.Rose -> if (dark) 0xFFFFD9E0 else 0xFF3D0A15
        Accent.Sapphire -> if (dark) 0xFFD8E2FB else 0xFF0A1B3D
        Accent.Violet -> if (dark) 0xFFEADCFB else 0xFF24103D
        Accent.Coral -> if (dark) 0xFFFFDCCB else 0xFF3A1406
    },
)

fun Accent.onPrimary(dark: Boolean): Color = if (dark) Color(0xFF1A1508) else Color.White

private fun ColorScheme.withAccent(accent: Accent, dark: Boolean): ColorScheme = copy(
    primary = accent.primary(dark),
    onPrimary = accent.onPrimary(dark),
    primaryContainer = accent.container(dark),
    onPrimaryContainer = accent.onContainer(dark),
    inversePrimary = accent.primary(!dark),
    surfaceTint = accent.primary(dark),
)

// ---------------------------------------------------------------------------------------------
// Palettes
// ---------------------------------------------------------------------------------------------

private fun ivoryLight(): ColorScheme = lightColorScheme(
    background = Color(0xFFF7F2E7),
    onBackground = Color(0xFF1D1B16),
    surface = Color(0xFFFCF8F0),
    onSurface = Color(0xFF1D1B16),
    surfaceVariant = Color(0xFFEDE5D5),
    onSurfaceVariant = Color(0xFF4C4739),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF6F0E4),
    surfaceContainer = Color(0xFFF1EADC),
    surfaceContainerHigh = Color(0xFFEBE3D3),
    surfaceContainerHighest = Color(0xFFE4DBC9),
    secondary = Color(0xFF5E6A61),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDCE6DC),
    onSecondaryContainer = Color(0xFF17201A),
    tertiary = Color(0xFF7B5E63),
    outline = Color(0xFF7D7666),
    outlineVariant = Color(0xFFD6CEBC),
)

private fun ivoryDark(): ColorScheme = darkColorScheme(
    background = Color(0xFF14130F),
    onBackground = Color(0xFFEDE6D8),
    surface = Color(0xFF1A1915),
    onSurface = Color(0xFFEDE6D8),
    surfaceVariant = Color(0xFF35322A),
    onSurfaceVariant = Color(0xFFCAC2B1),
    surfaceContainerLowest = Color(0xFF0E0D0A),
    surfaceContainerLow = Color(0xFF1F1E18),
    surfaceContainer = Color(0xFF24221C),
    surfaceContainerHigh = Color(0xFF2F2C24),
    surfaceContainerHighest = Color(0xFF3A362D),
    secondary = Color(0xFFBAC6BC),
    onSecondary = Color(0xFF25302A),
    secondaryContainer = Color(0xFF3A453D),
    onSecondaryContainer = Color(0xFFD6E2D8),
    tertiary = Color(0xFFE0BDC2),
    outline = Color(0xFF948C7C),
    outlineVariant = Color(0xFF4C4739),
)

private fun charcoalLight(): ColorScheme = lightColorScheme(
    background = Color(0xFFF2F3F0),
    onBackground = Color(0xFF191C18),
    surface = Color(0xFFFAFBF8),
    onSurface = Color(0xFF191C18),
    surfaceVariant = Color(0xFFE4E7E0),
    onSurfaceVariant = Color(0xFF44483F),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF4F5F2),
    surfaceContainer = Color(0xFFEFF0EC),
    surfaceContainerHigh = Color(0xFFE9EBE5),
    surfaceContainerHighest = Color(0xFFE2E4DD),
    secondary = Color(0xFF55605A),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD9E4DC),
    onSecondaryContainer = Color(0xFF121D17),
    tertiary = Color(0xFF5C5B72),
    outline = Color(0xFF757A70),
    outlineVariant = Color(0xFFC5C9C0),
)

private fun charcoalDark(): ColorScheme = darkColorScheme(
    background = Color(0xFF0E110F),
    onBackground = Color(0xFFE3E8E1),
    surface = Color(0xFF151917),
    onSurface = Color(0xFFE3E8E1),
    surfaceVariant = Color(0xFF313832),
    onSurfaceVariant = Color(0xFFC1C9C0),
    surfaceContainerLowest = Color(0xFF090B0A),
    surfaceContainerLow = Color(0xFF191E1B),
    surfaceContainer = Color(0xFF1E2420),
    surfaceContainerHigh = Color(0xFF262C28),
    surfaceContainerHighest = Color(0xFF313832),
    secondary = Color(0xFFBCC8C0),
    onSecondary = Color(0xFF24302A),
    secondaryContainer = Color(0xFF3A453F),
    onSecondaryContainer = Color(0xFFD8E4DC),
    tertiary = Color(0xFFC6C4DE),
    outline = Color(0xFF8B938A),
    outlineVariant = Color(0xFF414841),
)

private fun goldLight(): ColorScheme = lightColorScheme(
    background = Color(0xFFF6EDD8),
    onBackground = Color(0xFF241D0E),
    surface = Color(0xFFFDF7E9),
    onSurface = Color(0xFF241D0E),
    surfaceVariant = Color(0xFFE9DCBE),
    onSurfaceVariant = Color(0xFF544B35),
    surfaceContainerLowest = Color(0xFFFFFDF6),
    surfaceContainerLow = Color(0xFFF8F0DE),
    surfaceContainer = Color(0xFFF2E7CE),
    surfaceContainerHigh = Color(0xFFEBDEC1),
    surfaceContainerHighest = Color(0xFFE3D4B2),
    secondary = Color(0xFF6B6350),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEFE2C6),
    onSecondaryContainer = Color(0xFF272013),
    tertiary = Color(0xFF7A5C58),
    outline = Color(0xFF857B63),
    outlineVariant = Color(0xFFD9CBA9),
)

private fun goldDark(): ColorScheme = darkColorScheme(
    background = Color(0xFF17130C),
    onBackground = Color(0xFFF1E5CC),
    surface = Color(0xFF1F1A11),
    onSurface = Color(0xFFF1E5CC),
    surfaceVariant = Color(0xFF3D3423),
    onSurfaceVariant = Color(0xFFD6C8A8),
    surfaceContainerLowest = Color(0xFF100D07),
    surfaceContainerLow = Color(0xFF221D13),
    surfaceContainer = Color(0xFF282217),
    surfaceContainerHigh = Color(0xFF332B1D),
    surfaceContainerHighest = Color(0xFF3F3524),
    secondary = Color(0xFFD2C6AC),
    onSecondary = Color(0xFF39301F),
    secondaryContainer = Color(0xFF4C4230),
    onSecondaryContainer = Color(0xFFEFE2C6),
    tertiary = Color(0xFFE6BEB8),
    outline = Color(0xFF9C9179),
    outlineVariant = Color(0xFF514734),
)

private fun staticScheme(palette: PaletteMode, dark: Boolean): ColorScheme {
    val base = when (palette) {
        PaletteMode.Ivory -> if (dark) ivoryDark() else ivoryLight()
        PaletteMode.Charcoal -> if (dark) charcoalDark() else charcoalLight()
        PaletteMode.MutedGold -> if (dark) goldDark() else goldLight()
        PaletteMode.Dynamic -> if (dark) charcoalDark() else charcoalLight()
    }
    return base
}

/** Shared by the app theme and by the home-screen widgets. */
fun resolveColorScheme(
    context: android.content.Context,
    palette: PaletteMode,
    accent: Accent,
    dark: Boolean,
): ColorScheme = when (palette) {
    PaletteMode.Dynamic -> {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        } else {
            staticScheme(PaletteMode.Charcoal, dark).withAccent(accent, dark)
        }
    }
    else -> staticScheme(palette, dark).withAccent(accent, dark)
}

// ---------------------------------------------------------------------------------------------
// Typography
// ---------------------------------------------------------------------------------------------

private fun appTypography(family: FontFamily): Typography {
    val base = Typography()
    return base.copy(
        displayLarge = base.displayLarge.copy(
            fontFamily = family,
            fontWeight = FontWeight.SemiBold,
            fontSize = 64.sp,
            lineHeight = 70.sp,
            letterSpacing = 0.sp,
        ),
        displayMedium = base.displayMedium.copy(
            fontFamily = family,
            fontWeight = FontWeight.SemiBold,
            fontSize = 50.sp,
            lineHeight = 56.sp,
            letterSpacing = 0.sp,
        ),
        displaySmall = base.displaySmall.copy(
            fontFamily = family,
            fontWeight = FontWeight.Medium,
            fontSize = 38.sp,
            lineHeight = 44.sp,
            letterSpacing = 0.sp,
        ),
        headlineLarge = base.headlineLarge.copy(fontFamily = family, letterSpacing = 0.sp),
        headlineMedium = base.headlineMedium.copy(fontFamily = family, letterSpacing = 0.sp),
        headlineSmall = base.headlineSmall.copy(fontFamily = family, letterSpacing = 0.sp),
        titleLarge = base.titleLarge.copy(fontFamily = family, fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp),
        titleMedium = base.titleMedium.copy(fontFamily = family, letterSpacing = 0.sp),
        titleSmall = base.titleSmall.copy(fontFamily = family, letterSpacing = 0.sp),
        bodyLarge = base.bodyLarge.copy(fontFamily = family, letterSpacing = 0.sp),
        bodyMedium = base.bodyMedium.copy(fontFamily = family, letterSpacing = 0.sp),
        bodySmall = base.bodySmall.copy(fontFamily = family, letterSpacing = 0.sp),
        labelLarge = base.labelLarge.copy(fontFamily = family, letterSpacing = 0.sp),
        labelMedium = base.labelMedium.copy(fontFamily = family, letterSpacing = 0.sp),
        labelSmall = base.labelSmall.copy(fontFamily = family, letterSpacing = 0.sp),
    )
}

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp),
)

// ---------------------------------------------------------------------------------------------
// Theme
// ---------------------------------------------------------------------------------------------

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ArabicClockTheme(settings: ClockSettings, content: @Composable () -> Unit) {
    val dark = when (settings.themeMode) {
        ThemeMode.System -> isSystemInDarkTheme()
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
    }
    val context = LocalContext.current
    val scheme: ColorScheme = resolveColorScheme(context, settings.palette, settings.accent, dark)
    val strings = Strings(settings.language)

    CompositionLocalProvider(LocalStrings provides strings) {
        MaterialExpressiveTheme(
            colorScheme = scheme,
            motionScheme = MotionScheme.expressive(),
            shapes = AppShapes,
            typography = appTypography(clockFontFamily(settings.clockFont)),
            content = content,
        )
    }
}

@Composable
fun isDarkTheme(settings: ClockSettings): Boolean = when (settings.themeMode) {
    ThemeMode.System -> isSystemInDarkTheme()
    ThemeMode.Light -> false
    ThemeMode.Dark -> true
}

/** Convenience for previews and for code that only needs the current strings. */
@Composable
fun currentStrings(): Strings = LocalStrings.current

@Composable
fun appColors(): ColorScheme = MaterialTheme.colorScheme
