package com.example.ui.screens

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.DrillCategory
import com.example.model.ScenarioItem
import com.example.model.ThemePreset
import com.example.ui.components.ArabicSubtitle
import com.example.ui.components.BilingualSectionHeader
import com.example.ui.components.ExportProgressDialog
import com.example.ui.components.ImportProgressDialog
import com.example.ui.components.ThemePresetSelectorList
import com.example.ui.components.TwoStepResetDialog
import com.example.ui.theme.ArabicMicroStyle
import com.example.ui.theme.SandcatTheme

@Composable
fun CategoriesScreen(
    categories: List<DrillCategory>,
    allScenarios: List<ScenarioItem>,
    isVipUnlocked: Boolean,
    onCategoryDrillClick: (DrillCategory) -> Unit,
    onScenarioClick: (ScenarioItem) -> Unit,
    onOpenVipModal: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(key = "header") {
            TabScreenHeader(
                titleRes = R.string.nav_categories,
                arabicRes = R.string.nav_categories_ar,
            )
        }

        item(key = "vip_banner") {
            VipStatusBanner(
                isVipUnlocked = isVipUnlocked,
                onActionClick = onOpenVipModal,
            )
        }

        items(
            items = categories,
            key = { it.id },
        ) { category ->
            val categoryScenarios = allScenarios.filter { it.category == category }
            val unlockedCount = categoryScenarios.count { !it.isVip || isVipUnlocked }
            CategoryTrackCard(
                category = category,
                scenarios = categoryScenarios,
                unlockedCount = unlockedCount,
                isVipUnlocked = isVipUnlocked,
                onPracticeCategory = { onCategoryDrillClick(category) },
                onScenarioClick = { scenario ->
                    if (scenario.isVip && !isVipUnlocked) {
                        onOpenVipModal()
                    } else {
                        onScenarioClick(scenario)
                    }
                },
            )
        }

        item(key = "bottom_space") {
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun VipStatusBanner(
    isVipUnlocked: Boolean,
    onActionClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("vip_status_banner"),
        shape = RoundedCornerShape(20.dp),
        color = if (isVipUnlocked) {
            SandcatTheme.extended.successBg
        } else {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
        },
        border = BorderStroke(
            width = 1.dp,
            color = if (isVipUnlocked) {
                SandcatTheme.extended.successAccent.copy(alpha = 0.6f)
            } else {
                SandcatTheme.extended.accentBorder
            },
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (isVipUnlocked) {
                            SandcatTheme.extended.successAccent.copy(alpha = 0.16f)
                        } else {
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                        }
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (isVipUnlocked) Icons.Rounded.CheckCircle else Icons.Rounded.WorkspacePremium,
                    contentDescription = null,
                    tint = if (isVipUnlocked) {
                        SandcatTheme.extended.successAccent
                    } else {
                        MaterialTheme.colorScheme.primary
                    },
                    modifier = Modifier.size(22.dp),
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = stringResource(
                        if (isVipUnlocked) R.string.vip_banner_unlocked_title else R.string.vip_banner_locked_title
                    ),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                ArabicSubtitle(
                    text = stringResource(
                        if (isVipUnlocked) R.string.vip_banner_unlocked_ar else R.string.vip_banner_locked_ar
                    ),
                    style = ArabicMicroStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                )
            }

            if (isVipUnlocked) {
                OutlinedButton(
                    onClick = onActionClick,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("manage_vip_button"),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    border = BorderStroke(1.dp, SandcatTheme.extended.successAccent.copy(alpha = 0.65f)),
                ) {
                    Text(
                        text = stringResource(R.string.vip_manage_cta),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = SandcatTheme.extended.successAccent,
                        maxLines = 1,
                    )
                }
            } else {
                Button(
                    onClick = onActionClick,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("categories_unlock_vip_button"),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                ) {
                    Text(
                        text = stringResource(R.string.vip_unlock_cta),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryTrackCard(
    category: DrillCategory,
    scenarios: List<ScenarioItem>,
    unlockedCount: Int,
    isVipUnlocked: Boolean,
    onPracticeCategory: () -> Unit,
    onScenarioClick: (ScenarioItem) -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("categories_track_${category.id}"),
        shape = RoundedCornerShape(20.dp),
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
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .border(1.dp, SandcatTheme.extended.accentBorder, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = category.icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(21.dp),
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = stringResource(category.titleRes),
                            style = MaterialTheme.typography.titleMedium,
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
                        text = stringResource(
                            R.string.cat_scenarios_count_format,
                            unlockedCount,
                            scenarios.size,
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Button(
                    onClick = onPracticeCategory,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("practice_category_${category.id}"),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.cat_practice_track),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                    )
                }
            }

            HorizontalDivider(color = SandcatTheme.extended.cardBorder)

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                scenarios.forEach { scenario ->
                    val locked = scenario.isVip && !isVipUnlocked
                    Surface(
                        onClick = { onScenarioClick(scenario) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("scenario_row_${scenario.id}"),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (locked) {
                                SandcatTheme.extended.accentBorder
                            } else {
                                SandcatTheme.extended.cardBorder
                            },
                        ),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = scenario.titleEn,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (locked) {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                ArabicSubtitle(
                                    text = scenario.titleAr,
                                    style = ArabicMicroStyle,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }

                            if (scenario.isVip) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (locked) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        SandcatTheme.extended.successBg
                                    },
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Icon(
                                            imageVector = if (locked) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                                            contentDescription = if (locked) {
                                                stringResource(R.string.vip_locked_cd)
                                            } else {
                                                null
                                            },
                                            tint = if (locked) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                SandcatTheme.extended.successAccent
                                            },
                                            modifier = Modifier.size(13.dp),
                                        )
                                        Text(
                                            text = stringResource(R.string.cat_vip_badge),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = if (locked) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                SandcatTheme.extended.successAccent
                                            },
                                        )
                                    }
                                }
                            } else {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    selectedTheme: ThemePreset,
    isVipUnlocked: Boolean,
    autoPronounceEnabled: Boolean,
    onSelectTheme: (ThemePreset) -> Unit,
    onSetAutoPronounce: (Boolean) -> Unit,
    onOpenVipModal: () -> Unit,
    onBuildBackupJson: () -> String,
    onImportBackupJson: (String, (Boolean) -> Unit) -> Unit,
    onResetAllData: (alsoResetTheme: Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showResetDialog by rememberSaveable { mutableStateOf(false) }
    var exportedJson by rememberSaveable { mutableStateOf<String?>(null) }
    var showImportDialog by rememberSaveable { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item(key = "header") {
            TabScreenHeader(
                titleRes = R.string.settings_title,
                arabicRes = R.string.settings_subtitle_ar,
            )
        }

        item(key = "theme_switcher_section") {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_theme_card"),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, SandcatTheme.extended.accentBorder),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    BilingualSectionHeader(
                        titleRes = R.string.theme_sheet_title,
                        arabicRes = R.string.theme_sheet_subtitle_ar,
                    )
                    ThemePresetSelectorList(
                        selectedTheme = selectedTheme,
                        onSelectTheme = onSelectTheme,
                    )
                }
            }
        }

        item(key = "audio_section") {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_audio_card"),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, SandcatTheme.extended.cardBorder),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(21.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.settings_audio_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            ArabicSubtitle(
                                text = stringResource(R.string.settings_audio_ar),
                                color = MaterialTheme.colorScheme.primary,
                                style = ArabicMicroStyle,
                            )
                        }
                    }

                    HorizontalDivider(color = SandcatTheme.extended.cardBorder)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.settings_auto_pronounce_title),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            ArabicSubtitle(
                                text = stringResource(R.string.settings_auto_pronounce_ar),
                                style = ArabicMicroStyle,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 2,
                            )
                            Text(
                                text = stringResource(R.string.settings_auto_pronounce_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        Switch(
                            checked = autoPronounceEnabled,
                            onCheckedChange = onSetAutoPronounce,
                            modifier = Modifier.testTag("settings_auto_pronounce_switch"),
                        )
                    }
                }
            }
        }

        item(key = "vip_section") {
            VipStatusBanner(
                isVipUnlocked = isVipUnlocked,
                onActionClick = onOpenVipModal,
            )
        }

        item(key = "offline_storage_section") {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_offline_card"),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, SandcatTheme.extended.cardBorder),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CloudOff,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.settings_offline_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            ArabicSubtitle(
                                text = stringResource(R.string.settings_offline_ar),
                                color = MaterialTheme.colorScheme.primary,
                                style = ArabicMicroStyle,
                                maxLines = 2,
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier.testTag("settings_offline_resilience_badge"),
                        shape = RoundedCornerShape(999.dp),
                        color = SandcatTheme.extended.successBg,
                        border = BorderStroke(1.dp, SandcatTheme.extended.successAccent.copy(alpha = 0.55f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                tint = SandcatTheme.extended.successAccent,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = stringResource(R.string.offline_status_badge),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = SandcatTheme.extended.successAccent,
                            )
                        }
                    }

                    Text(
                        text = stringResource(R.string.settings_offline_body),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Button(
                            onClick = { exportedJson = onBuildBackupJson() },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("settings_export_json_button"),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FileUpload,
                                contentDescription = null,
                                modifier = Modifier.size(17.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.backup_export_cta),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        OutlinedButton(
                            onClick = { showImportDialog = true },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("settings_import_json_button"),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, SandcatTheme.extended.accentBorder),
                            contentPadding = PaddingValues(horizontal = 10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FileDownload,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(17.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.backup_import_cta),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = { showResetDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("settings_reset_progress_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, SandcatTheme.extended.dangerAccent.copy(alpha = 0.5f)),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = null,
                            tint = SandcatTheme.extended.dangerAccent,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.settings_reset_progress),
                            style = MaterialTheme.typography.labelLarge,
                            color = SandcatTheme.extended.dangerAccent,
                        )
                    }
                }
            }
        }

        item(key = "bottom_space") {
            Spacer(modifier = Modifier.height(6.dp))
        }
    }

    val currentExport = exportedJson
    if (currentExport != null) {
        ExportProgressDialog(
            jsonText = currentExport,
            onDismiss = { exportedJson = null },
        )
    }

    if (showImportDialog) {
        ImportProgressDialog(
            onImportJson = onImportBackupJson,
            onDismiss = { showImportDialog = false },
        )
    }

    if (showResetDialog) {
        TwoStepResetDialog(
            onConfirmReset = onResetAllData,
            onDismiss = { showResetDialog = false },
        )
    }
}

@Composable
private fun TabScreenHeader(
    @StringRes titleRes: Int,
    @StringRes arabicRes: Int,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
    ) {
        Text(
            text = stringResource(titleRes),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        ArabicSubtitle(
            text = stringResource(arabicRes),
            color = MaterialTheme.colorScheme.primary,
        )
    }
}
