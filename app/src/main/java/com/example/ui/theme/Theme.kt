package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class ThemePreset(val labelBn: String, val labelEn: String, val previewHex: Color) {
    CORAL("দারাজ কোরাল", "Daraz Coral", CoralPrimary),
    EMERALD("এমারেল্ড শপ", "Emerald Shop", EmeraldPrimary),
    INDIGO("রয়েল ইন্ডিগো", "Royal Indigo", RoyalIndigoPrimary),
    CRIMSON("ক্রিমসন এক্সপ্রেস", "Crimson Express", CrimsonPrimary),
    GOLD("গোল্ডেন মার্ট", "Golden Mart", GoldPrimary);

    companion object {
        fun fromRaw(raw: String?): ThemePreset =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: CORAL
    }
}

enum class ThemeMode(val labelBn: String, val labelEn: String) {
    SYSTEM("সিস্টেম", "System"),
    LIGHT("লাইট", "Light"),
    DARK("ডার্ক", "Dark");

    companion object {
        fun fromRaw(raw: String?): ThemeMode =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: SYSTEM
    }
}

private val NahidZoneShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp)
)

private fun buildLightScheme(preset: ThemePreset): ColorScheme {
    val (primary, container, onContainer) = when (preset) {
        ThemePreset.CORAL -> Triple(CoralPrimary, CoralContainer, OnCoralContainer)
        ThemePreset.EMERALD -> Triple(EmeraldPrimary, EmeraldContainer, OnEmeraldContainer)
        ThemePreset.INDIGO -> Triple(RoyalIndigoPrimary, RoyalIndigoContainer, OnRoyalIndigoContainer)
        ThemePreset.CRIMSON -> Triple(CrimsonPrimary, CrimsonContainer, OnCrimsonContainer)
        ThemePreset.GOLD -> Triple(GoldPrimary, GoldContainer, OnGoldContainer)
    }
    return lightColorScheme(
        primary = primary,
        onPrimary = Color.White,
        primaryContainer = container,
        onPrimaryContainer = onContainer,
        secondary = IndigoSecondary,
        onSecondary = Color.White,
        secondaryContainer = IndigoContainer,
        onSecondaryContainer = OnIndigoContainer,
        tertiary = AmberTertiary,
        onTertiary = Color.White,
        tertiaryContainer = AmberContainer,
        onTertiaryContainer = OnAmberContainer,
        background = WarmBackgroundLight,
        onBackground = Color(0xFF1A1816),
        surface = SurfaceLight,
        onSurface = Color(0xFF1A1816),
        surfaceVariant = SurfaceVariantLight,
        onSurfaceVariant = Color(0xFF5D5752),
        outline = OutlineLight,
        error = ErrorRed,
        onError = Color.White
    )
}

private fun buildDarkScheme(preset: ThemePreset): ColorScheme {
    val primary = when (preset) {
        ThemePreset.CORAL -> Color(0xFFFF7A3D)
        ThemePreset.EMERALD -> Color(0xFF2DD4BF)
        ThemePreset.INDIGO -> Color(0xFF818CF8)
        ThemePreset.CRIMSON -> Color(0xFFFB7185)
        ThemePreset.GOLD -> Color(0xFFFBBF24)
    }
    val container = when (preset) {
        ThemePreset.CORAL -> Color(0xFF5A1D00)
        ThemePreset.EMERALD -> Color(0xFF115E59)
        ThemePreset.INDIGO -> Color(0xFF312E81)
        ThemePreset.CRIMSON -> Color(0xFF881337)
        ThemePreset.GOLD -> Color(0xFF78350F)
    }
    return darkColorScheme(
        primary = primary,
        onPrimary = Color(0xFF1A0800),
        primaryContainer = container,
        onPrimaryContainer = Color.White,
        secondary = Color(0xFFA5B4FC),
        onSecondary = Color(0xFF111827),
        secondaryContainer = Color(0xFF283142),
        onSecondaryContainer = Color(0xFFE5E7EB),
        tertiary = Color(0xFFFBBF24),
        onTertiary = Color(0xFF271900),
        tertiaryContainer = Color(0xFF573B00),
        onTertiaryContainer = Color(0xFFFEF3C7),
        background = DarkBackground,
        onBackground = Color(0xFFF3F4F6),
        surface = SurfaceDark,
        onSurface = Color(0xFFF3F4F6),
        surfaceVariant = SurfaceVariantDark,
        onSurfaceVariant = Color(0xFF9CA3AF),
        outline = OutlineDark,
        error = Color(0xFFF87171),
        onError = Color(0xFF450A0A)
    )
}

@Composable
fun NahidZoneTheme(
    preset: ThemePreset = ThemePreset.CORAL,
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val colorScheme = if (useDark) buildDarkScheme(preset) else buildLightScheme(preset)

    MaterialTheme(
        colorScheme = colorScheme,
        typography = NahidZoneTypography,
        shapes = NahidZoneShapes,
        content = content
    )
}
