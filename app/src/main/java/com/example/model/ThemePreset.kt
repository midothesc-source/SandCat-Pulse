package com.example.model

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import com.example.R

enum class ThemePreset(
    val storageKey: String,
    @StringRes val titleRes: Int,
    @StringRes val arabicSubtitleRes: Int,
    @StringRes val descriptionRes: Int,
    val isDark: Boolean,
    val previewBg: Color,
    val previewSurface: Color,
    val previewAccent: Color,
    val previewSecondaryAccent: Color,
) {
    BLACK_GOLD(
        storageKey = "black_gold",
        titleRes = R.string.theme_black_gold,
        arabicSubtitleRes = R.string.theme_black_gold_ar,
        descriptionRes = R.string.theme_black_gold_desc,
        isDark = true,
        previewBg = Color(0xFF0B0B0F),
        previewSurface = Color(0xFF14141B),
        previewAccent = Color(0xFFD4AF37),
        previewSecondaryAccent = Color(0xFFF3DC8B),
    ),
    DESERT_PARCHMENT(
        storageKey = "desert_parchment",
        titleRes = R.string.theme_desert_parchment,
        arabicSubtitleRes = R.string.theme_desert_parchment_ar,
        descriptionRes = R.string.theme_desert_parchment_desc,
        isDark = false,
        previewBg = Color(0xFFF4EDE0),
        previewSurface = Color(0xFFFFFBF3),
        previewAccent = Color(0xFF965E22),
        previewSecondaryAccent = Color(0xFFC78E3C),
    ),
    SLATE_NIGHT(
        storageKey = "slate_night",
        titleRes = R.string.theme_slate_night,
        arabicSubtitleRes = R.string.theme_slate_night_ar,
        descriptionRes = R.string.theme_slate_night_desc,
        isDark = true,
        previewBg = Color(0xFF0C1420),
        previewSurface = Color(0xFF152233),
        previewAccent = Color(0xFF38BDF8),
        previewSecondaryAccent = Color(0xFFF59E0B),
    );

    fun next(): ThemePreset {
        val values = entries
        return values[(ordinal + 1) % values.size]
    }

    companion object {
        fun fromStorageKey(key: String?): ThemePreset {
            return entries.firstOrNull { it.storageKey == key } ?: BLACK_GOLD
        }
    }
}
