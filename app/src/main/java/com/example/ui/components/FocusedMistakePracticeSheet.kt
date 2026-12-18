package com.example.ui.components

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ScenarioItem
import com.example.model.ScenarioOption
import com.example.ui.theme.ArabicMicroStyle
import com.example.ui.theme.ArabicSubtitleStyle
import com.example.ui.theme.SandcatTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FocusedMistakePracticeSheet(
    scenario: ScenarioItem,
    autoPronounceEnabled: Boolean,
    onOptionSubmitted: (ScenarioOption) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val speaker = rememberOfflineSpeechSpeaker()
    val ttsUnavailableText = stringResource(R.string.drill_tts_unavailable)
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val shuffledOptions = remember(scenario.id) { scenario.options.shuffled() }
    var selectedOption by remember(scenario.id) { mutableStateOf<ScenarioOption?>(null) }

    fun speakSafely(text: String) {
        if (!speaker.speak(text)) {
            Toast.makeText(context, ttsUnavailableText, Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(selectedOption?.id, autoPronounceEnabled) {
        if (selectedOption != null && autoPronounceEnabled && speaker.isAvailable) {
            speaker.speak(scenario.correctOption.textEn)
        }
    }

    ModalBottomSheet(
        onDismissRequest = {
            speaker.stop()
            onDismiss()
        },
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.mistakes_focused_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    ArabicSubtitle(
                        text = stringResource(R.string.mistakes_focused_ar),
                        color = MaterialTheme.colorScheme.primary,
                        style = ArabicMicroStyle,
                    )
                }

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Text(
                        text = stringResource(
                            R.string.tone_goal_label,
                            stringResource(scenario.toneGoal.labelRes),
                        ),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("focused_practice_prompt_card"),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, SandcatTheme.extended.accentBorder),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = scenario.titleEn,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            ArabicSubtitle(
                                text = scenario.titleAr,
                                color = MaterialTheme.colorScheme.primary,
                                style = ArabicMicroStyle,
                            )
                        }
                        OutlinedButton(
                            onClick = { speakSafely(scenario.situationEn) },
                            enabled = speaker.isAvailable,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("focused_speak_prompt_button"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                1.dp,
                                if (speaker.isAvailable) {
                                    SandcatTheme.extended.accentBorder
                                } else {
                                    SandcatTheme.extended.cardBorder
                                },
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp),
                        ) {
                            Icon(
                                imageVector = if (speaker.isAvailable) {
                                    Icons.AutoMirrored.Rounded.VolumeUp
                                } else {
                                    Icons.AutoMirrored.Rounded.VolumeOff
                                },
                                contentDescription = stringResource(R.string.drill_speak_prompt_cd),
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(
                                    if (speaker.isAvailable) {
                                        R.string.drill_listen_label
                                    } else {
                                        R.string.drill_listen_unavailable_label
                                    }
                                ),
                                style = MaterialTheme.typography.labelSmall,
                            )
                        }
                    }

                    Text(
                        text = scenario.situationEn,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            val isLocked = selectedOption != null
            shuffledOptions.forEachIndexed { index, option ->
                val letter = listOf("A", "B", "C").getOrElse(index) { "${index + 1}" }
                val isSelected = selectedOption?.id == option.id
                val showAsCorrect = isLocked && option.isCorrect
                val showAsWrong = isLocked && isSelected && !option.isCorrect

                Surface(
                    onClick = {
                        if (!isLocked) {
                            selectedOption = option
                            onOptionSubmitted(option)
                        }
                    },
                    enabled = !isLocked,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("focused_option_${option.id}"),
                    shape = RoundedCornerShape(16.dp),
                    color = when {
                        showAsCorrect -> SandcatTheme.extended.successBg
                        showAsWrong -> SandcatTheme.extended.dangerBg
                        else -> MaterialTheme.colorScheme.surface
                    },
                    border = BorderStroke(
                        width = if (showAsCorrect || showAsWrong) 1.5.dp else 1.dp,
                        color = when {
                            showAsCorrect -> SandcatTheme.extended.successAccent
                            showAsWrong -> SandcatTheme.extended.dangerAccent
                            else -> SandcatTheme.extended.cardBorder
                        },
                    ),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 12.dp, top = 10.dp, bottom = 10.dp, end = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    when {
                                        showAsCorrect -> SandcatTheme.extended.successAccent
                                        showAsWrong -> SandcatTheme.extended.dangerAccent
                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                    }
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            when {
                                showAsCorrect -> Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(16.dp),
                                )
                                showAsWrong -> Icon(
                                    imageVector = Icons.Rounded.Cancel,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(16.dp),
                                )
                                else -> Text(
                                    text = letter,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }

                        Text(
                            text = option.textEn,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )

                        IconButton(
                            onClick = { speakSafely(option.textEn) },
                            enabled = speaker.isAvailable,
                            modifier = Modifier.testTag("focused_speak_option_${option.id}"),
                        ) {
                            Icon(
                                imageVector = if (speaker.isAvailable) {
                                    Icons.AutoMirrored.Rounded.VolumeUp
                                } else {
                                    Icons.AutoMirrored.Rounded.VolumeOff
                                },
                                contentDescription = stringResource(R.string.drill_speak_option_cd),
                                tint = if (speaker.isAvailable) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                                },
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = selectedOption != null,
                enter = fadeIn(tween(180)) + expandVertically(tween(220)),
            ) {
                val chosen = selectedOption
                if (chosen != null) {
                    val accent = if (chosen.isCorrect) {
                        SandcatTheme.extended.successAccent
                    } else {
                        SandcatTheme.extended.dangerAccent
                    }
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("focused_feedback_card"),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.7f)),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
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
                                        imageVector = if (chosen.isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.Bolt,
                                        contentDescription = null,
                                        tint = accent,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Text(
                                        text = stringResource(
                                            if (chosen.isCorrect) {
                                                R.string.drill_feedback_correct_title
                                            } else {
                                                R.string.drill_feedback_wrong_title
                                            }
                                        ),
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = accent,
                                    )
                                }
                                Text(
                                    text = chosen.toneTag,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = accent,
                                )
                            }

                            ArabicSubtitle(
                                text = chosen.feedbackAr,
                                color = MaterialTheme.colorScheme.onSurface,
                                style = ArabicSubtitleStyle.copy(fontSize = 13.5.sp, lineHeight = 20.sp),
                                maxLines = 4,
                            )

                            Button(
                                onClick = {
                                    speaker.stop()
                                    onDismiss()
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("focused_practice_done_button"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary,
                                ),
                            ) {
                                Text(
                                    text = stringResource(R.string.mistakes_focused_done),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
