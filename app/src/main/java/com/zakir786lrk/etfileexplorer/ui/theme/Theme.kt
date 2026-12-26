package com.zakir786lrk.etfileexplorer.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.zakir786lrk.etfileexplorer.core.prefs.AccentPreset
import com.zakir786lrk.etfileexplorer.core.prefs.ThemeMode

private fun buildLightScheme(accent: Color): ColorScheme = lightColorScheme(
    primary = accent,
    onPrimary = Color.White,
    primaryContainer = accent.copy(alpha = 0.14f),
    onPrimaryContainer = accent,
    secondary = accent.copy(alpha = 0.85f),
    onSecondary = Color.White,
    secondaryContainer = accent.copy(alpha = 0.10f),
    onSecondaryContainer = Color(0xFF1A1C20),
    background = Color(0xFFF6F7FA),
    onBackground = Color(0xFF14161A),
    surface = Color(0xFFF6F7FA),
    onSurface = Color(0xFF14161A),
    surfaceVariant = Color(0xFFE7EAF0),
    onSurfaceVariant = Color(0xFF4B525E),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFDFDFF),
    surfaceContainer = Color(0xFFECEFF4),
    surfaceContainerHigh = Color(0xFFE5E8EE),
    surfaceContainerHighest = Color(0xFFDDE1E8),
    outline = Color(0xFFBDC4CE),
    outlineVariant = Color(0xFFD5DBE3)
)

private fun buildDarkScheme(accent: Color, amoled: Boolean): ColorScheme {
    val bg = if (amoled) Color.Black else Color(0xFF101216)
    val lowest = if (amoled) Color.Black else Color(0xFF0C0E11)
    val low = if (amoled) Color(0xFF09090B) else Color(0xFF16191F)
    val container = if (amoled) Color(0xFF111114) else Color(0xFF1C2027)
    val high = if (amoled) Color(0xFF18181C) else Color(0xFF232830)
    val highest = if (amoled) Color(0xFF222228) else Color(0xFF2B313B)

    return darkColorScheme(
        primary = accent,
        onPrimary = Color.White,
        primaryContainer = accent.copy(alpha = 0.22f),
        onPrimaryContainer = Color(0xFFEAF3FF),
        secondary = accent.copy(alpha = 0.85f),
        onSecondary = Color.White,
        secondaryContainer = accent.copy(alpha = 0.16f),
        onSecondaryContainer = Color(0xFFE3E7EE),
        background = bg,
        onBackground = Color(0xFFECEEF2),
        surface = bg,
        onSurface = Color(0xFFECEEF2),
        surfaceVariant = high,
        onSurfaceVariant = Color(0xFFA2AAB6),
        surfaceContainerLowest = lowest,
        surfaceContainerLow = low,
        surfaceContainer = container,
        surfaceContainerHigh = high,
        surfaceContainerHighest = highest,
        outline = Color(0xFF434954),
        outlineVariant = if (amoled) Color(0xFF1E1E24) else Color(0xFF2C323C)
    )
}

private val ETTypography = Typography(
    titleLarge = TextStyle(fontSize = 20.sp, lineHeight = 26.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold),
    titleSmall = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium),
    bodyLarge = TextStyle(fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.Normal),
    bodyMedium = TextStyle(fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Normal),
    bodySmall = TextStyle(fontSize = 11.5.sp, lineHeight = 16.sp, fontWeight = FontWeight.Normal),
    labelLarge = TextStyle(fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium),
    labelMedium = TextStyle(fontSize = 11.5.sp, lineHeight = 14.sp, fontWeight = FontWeight.Medium),
    labelSmall = TextStyle(fontSize = 10.sp, lineHeight = 12.sp, fontWeight = FontWeight.Medium)
)

@Composable
fun ETFileExplorerTheme(
    themeMode: ThemeMode,
    useDynamicColor: Boolean,
    accentPreset: AccentPreset,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK, ThemeMode.AMOLED -> true
    }
    val amoled = themeMode == ThemeMode.AMOLED
    val accent = Color(accentPreset.colorHex)
    val context = LocalContext.current

    val colorScheme = when {
        useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (useDark) {
                val base = dynamicDarkColorScheme(context)
                if (amoled) {
                    base.copy(
                        background = Color.Black,
                        surface = Color.Black,
                        surfaceContainerLowest = Color.Black,
                        surfaceContainerLow = Color(0xFF0A0A0C),
                        surfaceContainer = Color(0xFF121216),
                        surfaceContainerHigh = Color(0xFF1A1A20),
                        surfaceContainerHighest = Color(0xFF23232A),
                        outlineVariant = Color(0xFF202026)
                    )
                } else base
            } else {
                dynamicLightColorScheme(context)
            }
        }
        useDark -> buildDarkScheme(accent, amoled)
        else -> buildLightScheme(accent)
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = ETTypography,
        content = content
    )
}
