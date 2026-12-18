package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ScenarioDataset
import com.example.model.DrillCategory
import com.example.model.MistakeRecord
import com.example.model.ScenarioItem
import com.example.model.ScenarioOption
import com.example.ui.components.ArabicSubtitle
import com.example.ui.components.FocusedMistakePracticeSheet
import com.example.ui.theme.ArabicMicroStyle
import com.example.ui.theme.SandcatTheme

@Composable
fun MistakesScreen(
    mistakes: List<MistakeRecord>,
    autoPronounceEnabled: Boolean,
    onFocusedMistakeAttempt: (scenarioId: String, option: ScenarioOption) -> Unit,
    onClearResolved: () -> Unit,
    onStartMixedDrill: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedCategoryId by rememberSaveable { mutableStateOf<String?>(null) }
    var focusedScenarioId by rememberSaveable { mutableStateOf<String?>(null) }

    val allResolvedMistakes = mistakes.mapNotNull { record ->
        val scenario = ScenarioDataset.byId(record.scenarioId) ?: return@mapNotNull null
        val chosenOption = scenario.options.firstOrNull { it.id == record.chosenOptionId }
        Triple(record, scenario, chosenOption)
    }

    val unresolvedCount = allResolvedMistakes.count { !it.first.isResolved }
    val resolvedCount = allResolvedMistakes.count { it.first.isResolved }

    val filteredMistakes = if (selectedCategoryId == null) {
        allResolvedMistakes
    } else {
        allResolvedMistakes.filter { (_, scenario, _) -> scenario.category.id == selectedCategoryId }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(key = "header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.mistakes_screen_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    ArabicSubtitle(
                        text = stringResource(R.string.mistakes_screen_ar),
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                if (unresolvedCount > 0) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = SandcatTheme.extended.dangerBg,
                        border = BorderStroke(1.dp, SandcatTheme.extended.dangerAccent.copy(alpha = 0.55f)),
                    ) {
                        Text(
                            text = stringResource(R.string.mistakes_count_badge_format, unresolvedCount),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = SandcatTheme.extended.dangerAccent,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                }
            }
        }

        if (allResolvedMistakes.isNotEmpty()) {
            item(key = "category_filters") {
                MistakeCategoryFilterRow(
                    selectedCategoryId = selectedCategoryId,
                    onSelectCategory = { selectedCategoryId = it },
                )
            }

            if (resolvedCount > 0) {
                item(key = "clear_resolved_bar") {
                    OutlinedButton(
                        onClick = onClearResolved,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("mistakes_clear_resolved_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, SandcatTheme.extended.successAccent.copy(alpha = 0.6f)),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CleaningServices,
                            contentDescription = null,
                            tint = SandcatTheme.extended.successAccent,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.mistakes_clear_resolved, resolvedCount),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = SandcatTheme.extended.successAccent,
                        )
                    }
                }
            }
        }

        if (allResolvedMistakes.isEmpty()) {
            item(key = "empty_mistakes") {
                EmptyMistakesCard(onStartMixedDrill = onStartMixedDrill)
            }
        } else if (filteredMistakes.isEmpty()) {
            item(key = "empty_filtered") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, SandcatTheme.extended.cardBorder),
                ) {
                    Text(
                        text = stringResource(R.string.mistakes_filter_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(20.dp),
                    )
                }
            }
        } else {
            items(
                items = filteredMistakes,
                key = { (record, _, _) -> "${record.scenarioId}_${record.timestampMillis}_${record.isResolved}" },
            ) { (record, scenario, chosenOption) ->
                MistakeReviewCard(
                    record = record,
                    scenario = scenario,
                    chosenOption = chosenOption,
                    onRetryClick = { focusedScenarioId = scenario.id },
                )
            }
        }

        item(key = "bottom_space") {
            Spacer(modifier = Modifier.height(8.dp))
        }
    }

    val activePracticeScenario = focusedScenarioId?.let { ScenarioDataset.byId(it) }
    if (activePracticeScenario != null) {
        FocusedMistakePracticeSheet(
            scenario = activePracticeScenario,
            autoPronounceEnabled = autoPronounceEnabled,
            onOptionSubmitted = { option ->
                onFocusedMistakeAttempt(activePracticeScenario.id, option)
            },
            onDismiss = { focusedScenarioId = null },
        )
    }
}

@Composable
private fun MistakeCategoryFilterRow(
    selectedCategoryId: String?,
    onSelectCategory: (String?) -> Unit,
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        item(key = "filter_all") {
            FilterChip(
                selected = selectedCategoryId == null,
                onClick = { onSelectCategory(null) },
                modifier = Modifier.testTag("mistakes_filter_all"),
                label = {
                    Text(
                        text = stringResource(R.string.cat_all_filter),
                        style = MaterialTheme.typography.labelMedium,
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.primary,
                ),
            )
        }

        items(
            items = DrillCategory.entries,
            key = { it.id },
        ) { category ->
            val selected = selectedCategoryId == category.id
            FilterChip(
                selected = selected,
                onClick = { onSelectCategory(if (selected) null else category.id) },
                modifier = Modifier.testTag("mistakes_filter_${category.id}"),
                leadingIcon = {
                    Icon(
                        imageVector = category.icon,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                },
                label = {
                    Text(
                        text = stringResource(category.titleRes),
                        style = MaterialTheme.typography.labelMedium,
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.primary,
                    selectedLeadingIconColor = MaterialTheme.colorScheme.primary,
                ),
            )
        }
    }
}

@Composable
private fun MistakeReviewCard(
    record: MistakeRecord,
    scenario: ScenarioItem,
    chosenOption: ScenarioOption?,
    onRetryClick: () -> Unit,
) {
    val isResolved = record.isResolved
    val cardBorderColor = if (isResolved) {
        SandcatTheme.extended.successAccent.copy(alpha = 0.6f)
    } else {
        SandcatTheme.extended.dangerAccent.copy(alpha = 0.45f)
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("mistake_card_${scenario.id}"),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, cardBorderColor),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = scenario.category.icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = stringResource(scenario.category.titleRes),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (isResolved) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = SandcatTheme.extended.successBg,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = SandcatTheme.extended.successAccent,
                                    modifier = Modifier.size(13.dp),
                                )
                                Text(
                                    text = stringResource(R.string.mistakes_resolved_badge),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = SandcatTheme.extended.successAccent,
                                )
                            }
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = SandcatTheme.extended.dangerBg,
                        ) {
                            Text(
                                text = stringResource(
                                    R.string.mistakes_picked_tone_format,
                                    record.chosenToneTag,
                                ),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = SandcatTheme.extended.dangerAccent,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = scenario.titleEn,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                ArabicSubtitle(
                    text = scenario.titleAr,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = ArabicMicroStyle,
                )
            }

            if (chosenOption != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SandcatTheme.extended.dangerBg.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, SandcatTheme.extended.dangerAccent.copy(alpha = 0.35f)),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Cancel,
                                contentDescription = null,
                                tint = SandcatTheme.extended.dangerAccent,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = "${stringResource(R.string.mistakes_your_wrong_pick)} • ${chosenOption.toneTag}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = SandcatTheme.extended.dangerAccent,
                            )
                        }
                        Text(
                            text = chosenOption.textEn,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = SandcatTheme.extended.successBg.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, SandcatTheme.extended.successAccent.copy(alpha = 0.4f)),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = SandcatTheme.extended.successAccent,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = "${stringResource(R.string.mistakes_ideal_answer)} • ${scenario.correctOption.toneTag}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = SandcatTheme.extended.successAccent,
                        )
                    }
                    Text(
                        text = scenario.correctOption.textEn,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    ArabicSubtitle(
                        text = scenario.correctOption.feedbackAr,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = ArabicMicroStyle,
                        maxLines = 3,
                    )
                }
            }

            Button(
                onClick = onRetryClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("retry_mistake_${scenario.id}"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(
                        if (isResolved) R.string.mistakes_practice_again_cta else R.string.mistakes_retry_cta
                    ),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                )
                Spacer(modifier = Modifier.width(8.dp))
                ArabicSubtitle(
                    text = stringResource(R.string.mistakes_retry_ar),
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f),
                    style = ArabicMicroStyle,
                )
            }
        }
    }
}

@Composable
private fun EmptyMistakesCard(
    onStartMixedDrill: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("mistakes_empty_card"),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, SandcatTheme.extended.cardBorder),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .border(1.dp, SandcatTheme.extended.accentBorder, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.BookmarkBorder,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = stringResource(R.string.mistakes_empty_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                ArabicSubtitle(
                    text = stringResource(R.string.mistakes_empty_ar),
                    color = MaterialTheme.colorScheme.primary,
                    style = ArabicMicroStyle,
                )
            }

            Text(
                text = stringResource(R.string.mistakes_empty_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Button(
                onClick = onStartMixedDrill,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("mistakes_start_drill_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.cta_start_drill),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                )
            }
        }
    }
}
