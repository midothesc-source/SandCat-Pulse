package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.Routes
import com.example.model.ScenarioOption
import com.example.ui.components.ArabicSubtitle
import com.example.ui.components.rememberOfflineSpeechSpeaker
import com.example.ui.components.rememberTactileInteractionSource
import com.example.ui.components.tactilePressScale
import com.example.ui.theme.ArabicMicroStyle
import com.example.ui.theme.ArabicSubtitleStyle
import com.example.ui.theme.SandcatTheme
import com.example.viewmodel.DRILL_DURATION_SECONDS
import com.example.viewmodel.DrillQuestion
import com.example.viewmodel.DrillSessionState

@Composable
fun DrillScreen(
    session: DrillSessionState,
    autoPronounceEnabled: Boolean,
    onTogglePause: () -> Unit,
    onSelectOption: (ScenarioOption) -> Unit,
    onNextSituation: () -> Unit,
    onPlayAgain: () -> Unit,
    onBackToHome: () -> Unit,
    onExitCleanup: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val speaker = rememberOfflineSpeechSpeaker()
    val ttsUnavailableText = stringResource(R.string.drill_tts_unavailable)

    DisposableEffect(Unit) {
        onDispose {
            speaker.stop()
            onExitCleanup()
        }
    }

    val currentQuestion = session.currentQuestion

    LaunchedEffect(
        currentQuestion?.scenario?.id,
        session.selectedOptionId,
        autoPronounceEnabled,
    ) {
        if (
            autoPronounceEnabled &&
            !session.isFinished &&
            !session.isPaused &&
            session.selectedOptionId != null &&
            currentQuestion != null &&
            speaker.isAvailable
        ) {
            speaker.speak(currentQuestion.scenario.correctOption.textEn)
        }
    }

    fun speakSafely(text: String) {
        if (!speaker.speak(text)) {
            Toast.makeText(context, ttsUnavailableText, Toast.LENGTH_SHORT).show()
        }
    }

    if (session.isFinished) {
        DrillSummaryView(
            session = session,
            onPlayAgain = onPlayAgain,
            onBackToHome = onBackToHome,
            modifier = modifier,
        )
        return
    }

    val modeTitle = when {
        session.categoryFilter != null -> stringResource(session.categoryFilter.titleRes)
        session.mode == Routes.MODE_SINGLE -> stringResource(R.string.drill_mode_retry)
        else -> stringResource(R.string.drill_mode_mixed)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
    ) {
        DrillTopBar(
            title = modeTitle,
            remainingSeconds = session.remainingSeconds,
            isPaused = session.isPaused,
            isUrgent = session.isUrgent,
            onBackClick = onBackToHome,
            onTogglePause = onTogglePause,
        )

        Spacer(modifier = Modifier.height(6.dp))

        DrillTimerBar(
            remainingSeconds = session.remainingSeconds,
            isUrgent = session.isUrgent,
        )

        if (session.isPaused) {
            PausedOverlayCard(
                onResume = onTogglePause,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            )
        } else if (currentQuestion != null) {
            DrillQuestionContent(
                question = currentQuestion,
                questionIndex = session.currentIndex,
                totalQuestions = session.questions.size,
                selectedOptionId = session.selectedOptionId,
                isLastQuestion = session.isLastQuestion,
                isSpeechAvailable = speaker.isAvailable,
                onSpeakText = ::speakSafely,
                onSelectOption = onSelectOption,
                onNextSituation = {
                    speaker.stop()
                    onNextSituation()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            )
        }
    }
}

@Composable
private fun DrillTopBar(
    title: String,
    remainingSeconds: Int,
    isPaused: Boolean,
    isUrgent: Boolean,
    onBackClick: () -> Unit,
    onTogglePause: () -> Unit,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "urgency_pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.55f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 450),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse_alpha",
    )

    val timerContainerColor by animateColorAsState(
        targetValue = if (isUrgent) {
            SandcatTheme.extended.urgencyBg
        } else {
            MaterialTheme.colorScheme.surface
        },
        label = "timer_bg",
    )
    val timerContentColor by animateColorAsState(
        targetValue = if (isUrgent) {
            SandcatTheme.extended.urgencyAccent
        } else {
            MaterialTheme.colorScheme.primary
        },
        label = "timer_fg",
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier.testTag("drill_back_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.back_button_cd),
                    tint = MaterialTheme.colorScheme.onBackground,
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Surface(
                modifier = Modifier.testTag("drill_timer_pill"),
                shape = RoundedCornerShape(999.dp),
                color = timerContainerColor,
                border = BorderStroke(
                    width = if (isUrgent) 1.5.dp else 1.dp,
                    color = if (isUrgent) {
                        SandcatTheme.extended.urgencyAccent.copy(alpha = pulseAlpha)
                    } else {
                        SandcatTheme.extended.accentBorder
                    },
                ),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Timer,
                        contentDescription = null,
                        tint = timerContentColor,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = stringResource(R.string.drill_seconds_format, remainingSeconds),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = timerContentColor,
                    )
                    if (isUrgent) {
                        Text(
                            text = stringResource(R.string.drill_hurry_label),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = SandcatTheme.extended.urgencyAccent,
                            maxLines = 1,
                        )
                    }
                }
            }

            IconButton(
                onClick = onTogglePause,
                modifier = Modifier.testTag("drill_pause_button"),
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, SandcatTheme.extended.cardBorder, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                        contentDescription = stringResource(
                            if (isPaused) R.string.drill_resume_cd else R.string.drill_pause_cd
                        ),
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun DrillTimerBar(
    remainingSeconds: Int,
    isUrgent: Boolean,
) {
    val progress = (remainingSeconds.toFloat() / DRILL_DURATION_SECONDS.toFloat()).coerceIn(0f, 1f)
    val barColor by animateColorAsState(
        targetValue = if (isUrgent) {
            SandcatTheme.extended.urgencyAccent
        } else {
            MaterialTheme.colorScheme.primary
        },
        label = "progress_color",
    )

    LinearProgressIndicator(
        progress = { progress },
        modifier = Modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(RoundedCornerShape(999.dp)),
        color = barColor,
        trackColor = MaterialTheme.colorScheme.surfaceVariant,
        strokeCap = StrokeCap.Round,
    )
}

@Composable
private fun PausedOverlayCard(
    onResume: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("drill_paused_card"),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.2.dp, SandcatTheme.extended.accentBorder),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Pause,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp),
                    )
                }
                Text(
                    text = stringResource(R.string.drill_paused_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                ArabicSubtitle(
                    text = stringResource(R.string.drill_paused_ar),
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Button(
                    onClick = onResume,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("drill_resume_button"),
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
                        text = stringResource(R.string.drill_paused_resume),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    )
                }
            }
        }
    }
}

@Composable
private fun DrillQuestionContent(
    question: DrillQuestion,
    questionIndex: Int,
    totalQuestions: Int,
    selectedOptionId: String?,
    isLastQuestion: Boolean,
    isSpeechAvailable: Boolean,
    onSpeakText: (String) -> Unit,
    onSelectOption: (ScenarioOption) -> Unit,
    onNextSituation: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scenario = question.scenario
    val isLocked = selectedOptionId != null
    val selectedOption = question.shuffledOptions.firstOrNull { it.id == selectedOptionId }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(top = 14.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "scenario_prompt_${scenario.id}") {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("drill_scenario_card"),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, SandcatTheme.extended.accentBorder),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(
                                R.string.drill_question_progress,
                                questionIndex + 1,
                                totalQuestions,
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )

                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                        ) {
                            Text(
                                text = stringResource(
                                    R.string.tone_goal_label,
                                    stringResource(scenario.toneGoal.labelRes),
                                ),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = scenario.titleEn,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            ArabicSubtitle(
                                text = scenario.titleAr,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 2,
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        OutlinedButton(
                            onClick = { onSpeakText(scenario.situationEn) },
                            enabled = isSpeechAvailable,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("drill_speak_prompt_button"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                1.dp,
                                if (isSpeechAvailable) {
                                    SandcatTheme.extended.accentBorder
                                } else {
                                    SandcatTheme.extended.cardBorder
                                },
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp),
                        ) {
                            Icon(
                                imageVector = if (isSpeechAvailable) {
                                    Icons.AutoMirrored.Rounded.VolumeUp
                                } else {
                                    Icons.AutoMirrored.Rounded.VolumeOff
                                },
                                contentDescription = stringResource(R.string.drill_speak_prompt_cd),
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(
                                    if (isSpeechAvailable) {
                                        R.string.drill_listen_label
                                    } else {
                                        R.string.drill_listen_unavailable_label
                                    }
                                ),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            )
                        }
                    }

                    Text(
                        text = scenario.situationEn,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }

        items(
            count = question.shuffledOptions.size,
            key = { index -> "${scenario.id}_${question.shuffledOptions[index].id}" },
        ) { index ->
            val option = question.shuffledOptions[index]
            val letter = listOf("A", "B", "C").getOrElse(index) { "${index + 1}" }
            DrillOptionButton(
                letter = letter,
                option = option,
                isLocked = isLocked,
                isSelected = option.id == selectedOptionId,
                isSpeechAvailable = isSpeechAvailable,
                onSpeakOption = { onSpeakText(option.textEn) },
                onClick = { onSelectOption(option) },
            )
        }

        item(key = "feedback_panel") {
            AnimatedVisibility(
                visible = selectedOption != null,
                enter = fadeIn(tween(180)) + expandVertically(tween(220)),
            ) {
                if (selectedOption != null) {
                    DrillFeedbackPanel(
                        selectedOption = selectedOption,
                        correctOption = scenario.correctOption,
                        isLastQuestion = isLastQuestion,
                        isSpeechAvailable = isSpeechAvailable,
                        onSpeakIdealReply = { onSpeakText(scenario.correctOption.textEn) },
                        onNextSituation = onNextSituation,
                    )
                }
            }
        }
    }
}

@Composable
private fun DrillOptionButton(
    letter: String,
    option: ScenarioOption,
    isLocked: Boolean,
    isSelected: Boolean,
    isSpeechAvailable: Boolean,
    onSpeakOption: () -> Unit,
    onClick: () -> Unit,
) {
    val showAsCorrect = isLocked && option.isCorrect
    val showAsWrong = isLocked && isSelected && !option.isCorrect

    val containerColor = when {
        showAsCorrect -> SandcatTheme.extended.successBg
        showAsWrong -> SandcatTheme.extended.dangerBg
        else -> MaterialTheme.colorScheme.surface
    }
    val borderColor = when {
        showAsCorrect -> SandcatTheme.extended.successAccent
        showAsWrong -> SandcatTheme.extended.dangerAccent
        else -> SandcatTheme.extended.cardBorder
    }
    val badgeBg = when {
        showAsCorrect -> SandcatTheme.extended.successAccent
        showAsWrong -> SandcatTheme.extended.dangerAccent
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val badgeContentColor = when {
        showAsCorrect || showAsWrong -> MaterialTheme.colorScheme.onPrimary
        else -> MaterialTheme.colorScheme.primary
    }

    val optionInteraction = rememberTactileInteractionSource()
    Surface(
        onClick = onClick,
        enabled = !isLocked,
        interactionSource = optionInteraction,
        modifier = Modifier
            .fillMaxWidth()
            .tactilePressScale(optionInteraction, pressedScale = 0.98f)
            .testTag("drill_option_${option.id}"),
        shape = RoundedCornerShape(18.dp),
        color = containerColor,
        border = BorderStroke(
            width = if (showAsCorrect || showAsWrong) 1.6.dp else 1.dp,
            color = borderColor,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(badgeBg),
                contentAlignment = Alignment.Center,
            ) {
                when {
                    showAsCorrect -> Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = badgeContentColor,
                        modifier = Modifier.size(18.dp),
                    )
                    showAsWrong -> Icon(
                        imageVector = Icons.Rounded.Cancel,
                        contentDescription = null,
                        tint = badgeContentColor,
                        modifier = Modifier.size(18.dp),
                    )
                    else -> Text(
                        text = letter,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = badgeContentColor,
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = option.textEn,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                if (isLocked && (isSelected || option.isCorrect)) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (option.isCorrect) {
                            SandcatTheme.extended.successAccent.copy(alpha = 0.16f)
                        } else {
                            SandcatTheme.extended.dangerAccent.copy(alpha = 0.16f)
                        },
                    ) {
                        Text(
                            text = option.toneTag,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (option.isCorrect) {
                                SandcatTheme.extended.successAccent
                            } else {
                                SandcatTheme.extended.dangerAccent
                            },
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                        )
                    }
                }
            }

            IconButton(
                onClick = onSpeakOption,
                enabled = isSpeechAvailable,
                modifier = Modifier.testTag("drill_speak_option_${option.id}"),
            ) {
                Icon(
                    imageVector = if (isSpeechAvailable) {
                        Icons.AutoMirrored.Rounded.VolumeUp
                    } else {
                        Icons.AutoMirrored.Rounded.VolumeOff
                    },
                    contentDescription = stringResource(R.string.drill_speak_option_cd),
                    tint = if (isSpeechAvailable) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
                    },
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun DrillFeedbackPanel(
    selectedOption: ScenarioOption,
    correctOption: ScenarioOption,
    isLastQuestion: Boolean,
    isSpeechAvailable: Boolean,
    onSpeakIdealReply: () -> Unit,
    onNextSituation: () -> Unit,
) {
    val isCorrect = selectedOption.isCorrect
    val accent = if (isCorrect) {
        SandcatTheme.extended.successAccent
    } else {
        SandcatTheme.extended.dangerAccent
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("drill_feedback_card"),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.7f)),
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = if (isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.Bolt,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = stringResource(
                            if (isCorrect) {
                                R.string.drill_feedback_correct_title
                            } else {
                                R.string.drill_feedback_wrong_title
                            }
                        ),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = accent,
                    )
                }

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = accent.copy(alpha = 0.14f),
                ) {
                    Text(
                        text = stringResource(R.string.drill_feedback_tone_label, selectedOption.toneTag),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = accent,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    )
                }
            }

            ArabicSubtitle(
                text = selectedOption.feedbackAr,
                color = MaterialTheme.colorScheme.onSurface,
                style = ArabicSubtitleStyle.copy(fontSize = 14.sp, lineHeight = 21.sp),
                maxLines = 4,
            )

            if (!isCorrect) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SandcatTheme.extended.successBg.copy(alpha = 0.75f),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Text(
                            text = stringResource(
                                R.string.drill_feedback_best_tone_label,
                                correctOption.toneTag,
                            ),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = SandcatTheme.extended.successAccent,
                        )
                        ArabicSubtitle(
                            text = correctOption.feedbackAr,
                            color = MaterialTheme.colorScheme.onSurface,
                            style = ArabicMicroStyle.copy(fontSize = 12.sp, lineHeight = 18.sp),
                            maxLines = 3,
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedButton(
                    onClick = onSpeakIdealReply,
                    enabled = isSpeechAvailable,
                    modifier = Modifier
                        .height(50.dp)
                        .testTag("drill_speak_ideal_button"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(
                        1.dp,
                        if (isSpeechAvailable) {
                            SandcatTheme.extended.accentBorder
                        } else {
                            SandcatTheme.extended.cardBorder
                        },
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp),
                ) {
                    Icon(
                        imageVector = if (isSpeechAvailable) {
                            Icons.AutoMirrored.Rounded.VolumeUp
                        } else {
                            Icons.AutoMirrored.Rounded.VolumeOff
                        },
                        contentDescription = stringResource(R.string.drill_speak_reply_cd),
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(
                            if (isSpeechAvailable) {
                                R.string.drill_listen_label
                            } else {
                                R.string.drill_listen_unavailable_label
                            }
                        ),
                        style = MaterialTheme.typography.labelMedium,
                    )
                }

                Button(
                    onClick = onNextSituation,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("drill_next_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                ) {
                    Text(
                        text = stringResource(
                            if (isLastQuestion) R.string.drill_finish_summary else R.string.drill_next_situation
                        ),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DrillSummaryView(
    session: DrillSessionState,
    onPlayAgain: () -> Unit,
    onBackToHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val distinctWeakTones = session.weakToneTags.groupingBy { it }.eachCount()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item(key = "summary_card") {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("drill_summary_card"),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.2.dp, SandcatTheme.extended.accentBorder),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(62.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .border(1.dp, SandcatTheme.extended.accentBorder, RoundedCornerShape(18.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (session.endedByTimer) Icons.Rounded.Timer else Icons.Rounded.EmojiEvents,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(30.dp),
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                    ) {
                        Text(
                            text = stringResource(
                                if (session.endedByTimer) R.string.summary_time_up_badge else R.string.summary_completed_badge
                            ),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = stringResource(R.string.summary_title),
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        ArabicSubtitle(
                            text = stringResource(R.string.summary_subtitle_ar),
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        SummaryMetricTile(
                            label = stringResource(R.string.summary_score_label),
                            value = "${session.correctCount}/${session.answeredCount}",
                            modifier = Modifier.weight(1f),
                        )
                        SummaryMetricTile(
                            label = stringResource(R.string.summary_accuracy_label),
                            value = stringResource(
                                R.string.stat_accuracy_percent_format,
                                session.sessionAccuracyPercent,
                            ),
                            modifier = Modifier.weight(1f),
                        )
                        SummaryMetricTile(
                            label = stringResource(R.string.summary_xp_earned_label),
                            value = stringResource(R.string.summary_xp_plus_format, session.sessionXp),
                            modifier = Modifier.weight(1f),
                        )
                    }

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, SandcatTheme.extended.cardBorder),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.summary_weak_tones_title),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            ArabicSubtitle(
                                text = stringResource(R.string.summary_weak_tones_ar),
                                style = ArabicMicroStyle,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )

                            if (distinctWeakTones.isEmpty()) {
                                Text(
                                    text = stringResource(R.string.summary_no_weak_tones),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SandcatTheme.extended.successAccent,
                                )
                                ArabicSubtitle(
                                    text = stringResource(R.string.summary_no_weak_tones_ar),
                                    style = ArabicMicroStyle,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                )
                            } else {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    distinctWeakTones.forEach { (toneTag, count) ->
                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = SandcatTheme.extended.dangerBg,
                                            border = BorderStroke(
                                                1.dp,
                                                SandcatTheme.extended.dangerAccent.copy(alpha = 0.6f),
                                            ),
                                        ) {
                                            val suffix = if (count > 1) " ×$count" else ""
                                            Text(
                                                text = "$toneTag$suffix",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = SandcatTheme.extended.dangerAccent,
                                                modifier = Modifier.padding(
                                                    horizontal = 10.dp,
                                                    vertical = 5.dp,
                                                ),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = onPlayAgain,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("summary_play_again_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.summary_play_again),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        ArabicSubtitle(
                            text = stringResource(R.string.summary_play_again_ar),
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f),
                            style = ArabicMicroStyle,
                        )
                    }

                    OutlinedButton(
                        onClick = onBackToHome,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("summary_back_home_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, SandcatTheme.extended.cardBorder),
                    ) {
                        Text(
                            text = stringResource(R.string.summary_back_home),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryMetricTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                softWrap = false,
                textAlign = TextAlign.Center,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                softWrap = false,
                textAlign = TextAlign.Center,
            )
        }
    }
}
