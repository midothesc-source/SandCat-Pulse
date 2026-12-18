package com.example.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// --- Theme 1: Black & Gold (Default Futuristic) ---
val ObsidianBackground = Color(0xFF0B0B0F)
val ObsidianSurface = Color(0xFF14141B)
val ObsidianSurfaceElevated = Color(0xFF1C1C26)
val SandcatGold = Color(0xFFD4AF37)
val SandcatGoldBright = Color(0xFFF1D37A)
val SandcatGoldContainer = Color(0xFF282212)
val IvoryInk = Color(0xFFF6F4EE)
val MutedTitanium = Color(0xFFA2A1B2)
val ObsidianOutline = Color(0xFF2B2822)
val GoldHairline = Color(0x47D4AF37)

val BlackGoldColorScheme: ColorScheme = darkColorScheme(
    primary = SandcatGold,
    onPrimary = Color(0xFF0B0B0F),
    primaryContainer = SandcatGoldContainer,
    onPrimaryContainer = SandcatGoldBright,
    secondary = SandcatGoldBright,
    onSecondary = Color(0xFF1A1506),
    secondaryContainer = Color(0xFF232029),
    onSecondaryContainer = IvoryInk,
    tertiary = Color(0xFFE59A4B),
    onTertiary = Color(0xFF1B0F02),
    background = ObsidianBackground,
    onBackground = IvoryInk,
    surface = ObsidianSurface,
    onSurface = IvoryInk,
    surfaceVariant = ObsidianSurfaceElevated,
    onSurfaceVariant = MutedTitanium,
    surfaceContainerLowest = Color(0xFF08080C),
    surfaceContainerLow = Color(0xFF111118),
    surfaceContainer = ObsidianSurface,
    surfaceContainerHigh = ObsidianSurfaceElevated,
    surfaceContainerHighest = Color(0xFF242432),
    outline = ObsidianOutline,
    outlineVariant = Color(0xFF23232E),
)

// --- Theme 2: Desert Parchment (Warm Editorial Light) ---
val ParchmentBackground = Color(0xFFF4EDE0)
val ParchmentSurface = Color(0xFFFFFBF3)
val ParchmentSurfaceElevated = Color(0xFFEBE0CC)
val BurnishedBronze = Color(0xFF965E22)
val WarmAmberBronze = Color(0xFFC48636)
val BronzeContainer = Color(0xFFEFE1C6)
val DesertInk = Color(0xFF1E1914)
val WarmSepiaMuted = Color(0xFF64584A)
val ParchmentOutline = Color(0xFFD6C7AE)

val DesertParchmentColorScheme: ColorScheme = lightColorScheme(
    primary = BurnishedBronze,
    onPrimary = Color(0xFFFFFCF7),
    primaryContainer = BronzeContainer,
    onPrimaryContainer = Color(0xFF4A2B0A),
    secondary = WarmAmberBronze,
    onSecondary = Color(0xFFFFFCF7),
    secondaryContainer = Color(0xFFE9DEC9),
    onSecondaryContainer = DesertInk,
    tertiary = Color(0xFF3E6A5C),
    onTertiary = Color(0xFFFFFFFF),
    background = ParchmentBackground,
    onBackground = DesertInk,
    surface = ParchmentSurface,
    onSurface = DesertInk,
    surfaceVariant = ParchmentSurfaceElevated,
    onSurfaceVariant = WarmSepiaMuted,
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFAF4E8),
    surfaceContainer = ParchmentSurface,
    surfaceContainerHigh = ParchmentSurfaceElevated,
    surfaceContainerHighest = Color(0xFFE2D4BC),
    outline = ParchmentOutline,
    outlineVariant = Color(0xFFE3D7C2),
)

// --- Theme 3: Slate Night (Deep Slate + Cyan / Amber) ---
val SlateBackground = Color(0xFF0C1420)
val SlateSurface = Color(0xFF152233)
val SlateSurfaceElevated = Color(0xFF1D2E44)
val ElectricCyan = Color(0xFF38BDF8)
val WarmSignalAmber = Color(0xFFF59E0B)
val SlateCyanContainer = Color(0xFF123045)
val IceWhiteInk = Color(0xFFF1F5F9)
val SteelSlateMuted = Color(0xFF94A3B8)
val SlateOutline = Color(0xFF263B54)

val SlateNightColorScheme: ColorScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = Color(0xFF061A26),
    primaryContainer = SlateCyanContainer,
    onPrimaryContainer = Color(0xFFBAE6FD),
    secondary = WarmSignalAmber,
    onSecondary = Color(0xFF1E1302),
    secondaryContainer = Color(0xFF2B261C),
    onSecondaryContainer = Color(0xFFFDE68A),
    tertiary = Color(0xFF34D399),
    onTertiary = Color(0xFF032117),
    background = SlateBackground,
    onBackground = IceWhiteInk,
    surface = SlateSurface,
    onSurface = IceWhiteInk,
    surfaceVariant = SlateSurfaceElevated,
    onSurfaceVariant = SteelSlateMuted,
    surfaceContainerLowest = Color(0xFF080E17),
    surfaceContainerLow = Color(0xFF111B2B),
    surfaceContainer = SlateSurface,
    surfaceContainerHigh = SlateSurfaceElevated,
    surfaceContainerHighest = Color(0xFF253A54),
    outline = SlateOutline,
    outlineVariant = Color(0xFF1E3147),
)

@Immutable
data class SandcatExtendedColors(
    val cardBorder: Color,
    val accentBorder: Color,
    val heroGradientStart: Color,
    val heroGradientEnd: Color,
    val statXpTint: Color,
    val statStreakTint: Color,
    val statAccuracyTint: Color,
    val navBarBackground: Color,
    val heroArtAlpha: Float,
    val successBg: Color,
    val successAccent: Color,
    val dangerBg: Color,
    val dangerAccent: Color,
    val urgencyBg: Color,
    val urgencyAccent: Color,
)

val BlackGoldExtendedColors = SandcatExtendedColors(
    cardBorder = Color(0xFF26242E),
    accentBorder = GoldHairline,
    heroGradientStart = Color(0xEE111118),
    heroGradientEnd = Color(0xB81E190E),
    statXpTint = SandcatGold,
    statStreakTint = Color(0xFFF09A43),
    statAccuracyTint = Color(0xFF6AD4B5),
    navBarBackground = Color(0xFF101016),
    heroArtAlpha = 0.55f,
    successBg = Color(0xFF112920),
    successAccent = Color(0xFF4ADE80),
    dangerBg = Color(0xFF2D1419),
    dangerAccent = Color(0xFFF87171),
    urgencyBg = Color(0xFF361318),
    urgencyAccent = Color(0xFFFF5A6E),
)

val DesertParchmentExtendedColors = SandcatExtendedColors(
    cardBorder = Color(0xFFDFD2BC),
    accentBorder = Color(0x66965E22),
    heroGradientStart = Color(0xECFFFBF3),
    heroGradientEnd = Color(0xD8EFE1C6),
    statXpTint = BurnishedBronze,
    statStreakTint = Color(0xFFC25B28),
    statAccuracyTint = Color(0xFF2E6F5E),
    navBarBackground = Color(0xFFFAF4E8),
    heroArtAlpha = 0.14f,
    successBg = Color(0xFFE3F2EA),
    successAccent = Color(0xFF1F6F4E),
    dangerBg = Color(0xFFFBE7E5),
    dangerAccent = Color(0xFFB4332C),
    urgencyBg = Color(0xFFF9D8D4),
    urgencyAccent = Color(0xFFC62828),
)

val SlateNightExtendedColors = SandcatExtendedColors(
    cardBorder = Color(0xFF22364F),
    accentBorder = Color(0x5538BDF8),
    heroGradientStart = Color(0xEE0F1B2B),
    heroGradientEnd = Color(0xBD15314A),
    statXpTint = ElectricCyan,
    statStreakTint = WarmSignalAmber,
    statAccuracyTint = Color(0xFF34D399),
    navBarBackground = Color(0xFF101A28),
    heroArtAlpha = 0.42f,
    successBg = Color(0xFF0F2B28),
    successAccent = Color(0xFF34D399),
    dangerBg = Color(0xFF2E1620),
    dangerAccent = Color(0xFFFB7185),
    urgencyBg = Color(0xFF3A1622),
    urgencyAccent = Color(0xFFFF5C77),
)
