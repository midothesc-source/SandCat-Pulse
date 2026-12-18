package com.example.ui.screens

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.DrillCategory
import com.example.model.LearnerStats
import com.example.model.ThemePreset
import com.example.ui.components.ArabicSubtitle
import com.example.ui.components.BilingualSectionHeader
import com.example.ui.components.rememberTactileInteractionSource
import com.example.ui.components.tactilePressScale
import com.example.ui.theme.ArabicMicroStyle
import com.example.ui.theme.SandcatTheme

@Composable
fun HomeScreen(
    selectedTheme: ThemePreset,
    stats: LearnerStats,
    categories: List<DrillCategory>,
    isVipUnlocked: Boolean,
    onThemeToggleClick: () -> Unit,
    onOpenVipModal: () -> Unit,
    onStartDrillClick: () -> Unit,
    onCategoryClick: (DrillCategory) -> Unit,
    modifier: Modifier = Modifier,
) {
    val gridCategories = categories.filterNot { it.isFeaturedWide }
    val featuredWideCategory = categories.firstOrNull { it.isFeaturedWide }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item(key = "header") {
            HomeHeader(
                selectedTheme = selectedTheme,
                onThemeToggleClick = onThemeToggleClick,
            )
        }

        item(key = "stats_row") {
            StatsRow(stats = stats)
        }

        item(key = "hero_cta") {
            HeroDrillCard(onStartDrillClick = onStartDrillClick)
        }

        item(key = "categories_header") {
            BilingualSectionHeader(
                titleRes = R.string.section_categories_title,
                arabicRes = R.string.section_categories_ar,
                trailing = {
                    Surface(
                        onClick = onOpenVipModal,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("home_vip_button"),
                        shape = RoundedCornerShape(999.dp),
                        color = if (isVipUnlocked) {
                            SandcatTheme.extended.successBg
                        } else {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f)
                        },
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isVipUnlocked) {
                                SandcatTheme.extended.successAccent.copy(alpha = 0.65f)
                            } else {
                                SandcatTheme.extended.accentBorder
                            },
                        ),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = if (isVipUnlocked) {
                                    Icons.Rounded.CheckCircle
                                } else {
                                    Icons.Rounded.WorkspacePremium
                                },
                                contentDescription = null,
                                tint = if (isVipUnlocked) {
                                    SandcatTheme.extended.successAccent
                                } else {
                                    MaterialTheme.colorScheme.primary
                                },
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = stringResource(
                                    if (isVipUnlocked) {
                                        R.string.vip_home_chip_unlocked
                                    } else {
                                        R.string.vip_home_chip_locked
                                    }
                                ),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = if (isVipUnlocked) {
                                    SandcatTheme.extended.successAccent
                                } else {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                },
                                maxLines = 1,
                            )
                        }
                    }
                },
            )
        }

        item(key = "categories_grid") {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                gridCategories.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        pair.forEach { category ->
                            CompactCategoryCard(
                                category = category,
                                onClick = { onCategoryClick(category) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }

                if (featuredWideCategory != null) {
                    WideCategoryCard(
                        category = featuredWideCategory,
                        onClick = { onCategoryClick(featuredWideCategory) },
                    )
                }
            }
        }

        item(key = "bottom_spacer") {
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
private fun HomeHeader(
    selectedTheme: ThemePreset,
    onThemeToggleClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .border(
                        width = 1.dp,
                        color = SandcatTheme.extended.accentBorder,
                        shape = RoundedCornerShape(13.dp),
                    ),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_sandcat_logo_1797590772189),
                    contentDescription = stringResource(R.string.logo_cd),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = SandcatTheme.extended.successBg,
                        border = BorderStroke(
                            0.8.dp,
                            SandcatTheme.extended.successAccent.copy(alpha = 0.5f),
                        ),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(SandcatTheme.extended.successAccent),
                            )
                            Text(
                                text = stringResource(R.string.offline_status_home_chip),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = SandcatTheme.extended.successAccent,
                                maxLines = 1,
                            )
                        }
                    }
                }
                ArabicSubtitle(
                    text = stringResource(R.string.app_arabic_subtitle),
                    color = MaterialTheme.colorScheme.primary,
                    style = ArabicMicroStyle,
                )
            }
        }

        // Unsized IconButton preserves full 48dp touch target
        IconButton(
            onClick = onThemeToggleClick,
            modifier = Modifier.testTag("header_theme_toggle"),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .border(
                        width = 1.dp,
                        color = SandcatTheme.extended.accentBorder,
                        shape = CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Palette,
                    contentDescription = stringResource(R.string.theme_toggle_cd),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(6.dp)
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(selectedTheme.previewAccent),
                )
            }
        }
    }
}

@Composable
private fun StatsRow(stats: LearnerStats) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        CompactStatCard(
            icon = Icons.Rounded.Bolt,
            iconTint = SandcatTheme.extended.statXpTint,
            valueText = stats.xp.toString(),
            labelRes = R.string.stat_xp_label,
            arabicRes = R.string.stat_xp_ar,
            testTag = "stat_card_xp",
            modifier = Modifier.weight(1f),
        )
        CompactStatCard(
            icon = Icons.Rounded.LocalFireDepartment,
            iconTint = SandcatTheme.extended.statStreakTint,
            valueText = if (stats.streakDays == 1) {
                stringResource(R.string.stat_streak_day_single)
            } else {
                stringResource(R.string.stat_streak_days_format, stats.streakDays)
            },
            labelRes = R.string.stat_streak_label,
            arabicRes = R.string.stat_streak_ar,
            testTag = "stat_card_streak",
            modifier = Modifier.weight(1f),
        )
        CompactStatCard(
            icon = Icons.Rounded.TrackChanges,
            iconTint = SandcatTheme.extended.statAccuracyTint,
            valueText = stringResource(R.string.stat_accuracy_percent_format, stats.accuracyPercent),
            labelRes = R.string.stat_accuracy_label,
            arabicRes = R.string.stat_accuracy_ar,
            testTag = "stat_card_accuracy",
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun CompactStatCard(
    icon: ImageVector,
    iconTint: Color,
    valueText: String,
    @StringRes labelRes: Int,
    @StringRes arabicRes: Int,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.testTag(testTag),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, SandcatTheme.extended.cardBorder),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(iconTint.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(16.dp),
                    )
                }
                ArabicSubtitle(
                    text = stringResource(arabicRes),
                    style = ArabicMicroStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = valueText,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(labelRes),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun HeroDrillCard(
    onStartDrillClick: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.2.dp, SandcatTheme.extended.accentBorder),
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = R.drawable.img_sandcat_hero_1797590769289),
                contentDescription = stringResource(R.string.hero_art_cd),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize()
                    .alpha(SandcatTheme.extended.heroArtAlpha),
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                SandcatTheme.extended.heroGradientStart,
                                SandcatTheme.extended.heroGradientEnd,
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                    border = BorderStroke(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                    ),
                ) {
                    Text(
                        text = stringResource(R.string.hero_kicker),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = stringResource(R.string.hero_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                Spacer(modifier = Modifier.height(6.dp))

                ArabicSubtitle(
                    text = stringResource(R.string.hero_subtitle_ar),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                )

                Spacer(modifier = Modifier.height(18.dp))

                val ctaInteraction = rememberTactileInteractionSource()
                Button(
                    onClick = onStartDrillClick,
                    interactionSource = ctaInteraction,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .tactilePressScale(ctaInteraction)
                        .testTag("start_60s_drill_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    contentPadding = PaddingValues(horizontal = 18.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.cta_start_drill),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "•",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    ArabicSubtitle(
                        text = stringResource(R.string.cta_start_drill_ar),
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.92f),
                        style = ArabicMicroStyle,
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactCategoryCard(
    category: DrillCategory,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cardInteraction = rememberTactileInteractionSource()
    Surface(
        onClick = onClick,
        interactionSource = cardInteraction,
        modifier = modifier
            .tactilePressScale(cardInteraction)
            .testTag("category_card_${category.id}"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, SandcatTheme.extended.cardBorder),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f))
                        .border(
                            width = 1.dp,
                            color = SandcatTheme.extended.accentBorder,
                            shape = RoundedCornerShape(11.dp),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = category.icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                }

                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                    modifier = Modifier.size(16.dp),
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = stringResource(category.titleRes),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                ArabicSubtitle(
                    text = stringResource(category.arabicLabelRes),
                    color = MaterialTheme.colorScheme.primary,
                    style = ArabicMicroStyle,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = stringResource(category.hintRes),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun WideCategoryCard(
    category: DrillCategory,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cardInteraction = rememberTactileInteractionSource()
    Surface(
        onClick = onClick,
        interactionSource = cardInteraction,
        modifier = modifier
            .fillMaxWidth()
            .tactilePressScale(cardInteraction)
            .testTag("category_card_${category.id}"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, SandcatTheme.extended.accentBorder),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f))
                    .border(
                        width = 1.dp,
                        color = SandcatTheme.extended.accentBorder,
                        shape = RoundedCornerShape(12.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = category.icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp),
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(category.titleRes),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    ArabicSubtitle(
                        text = stringResource(category.arabicLabelRes),
                        color = MaterialTheme.colorScheme.primary,
                        style = ArabicMicroStyle,
                    )
                }
                Text(
                    text = stringResource(category.hintRes),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}
