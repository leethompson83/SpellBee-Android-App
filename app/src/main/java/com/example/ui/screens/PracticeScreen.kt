package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.PracticeSessionState
import com.example.ui.WordFeedback
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.CoralDark
import com.example.ui.theme.CoralTryAgain
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.HoneyBright
import com.example.ui.theme.HoneyContainer
import com.example.ui.theme.HoneyDark
import com.example.ui.theme.HoneyGold
import com.example.ui.theme.MintContainer
import com.example.ui.theme.MintDark
import com.example.ui.theme.MintSuccess
import com.example.ui.theme.PlumContainer
import com.example.ui.theme.PlumDark
import com.example.ui.theme.PlumParent
import com.example.ui.theme.SkyBlue

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PracticeScreen(
    state: PracticeSessionState,
    isSpeaking: Boolean,
    isTtsUnavailable: Boolean,
    isSlowSpeech: Boolean,
    onRepeatWord: () -> Unit,
    onHearSentence: () -> Unit,
    onToggleSlowSpeech: () -> Unit,
    onInputChanged: (String) -> Unit,
    onClearInput: () -> Unit,
    onCheckSpelling: () -> Unit,
    onAdvanceNext: () -> Unit,
    onExit: () -> Unit
) {
    BackHandler { onExit() }

    val keyboardController = LocalSoftwareKeyboardController.current
    val scrollState = rememberScrollState()

    val targetProgress = if (state.queue.isNotEmpty()) {
        val completedCount = state.currentIndex + if (state.feedback != WordFeedback.None) 1 else 0
        completedCount.toFloat() / state.queue.size.toFloat()
    } else {
        0f
    }
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress.coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "practice_progress"
    )

    val pulseTransition = rememberInfiniteTransition(label = "speaker_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isSpeaking) 1.12f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(420, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "speaker_scale"
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            if (state.isReviewRound) PlumContainer.copy(alpha = 0.55f)
                            else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                            MaterialTheme.colorScheme.background
                        )
                    )
                )
                .padding(innerPadding)
                .imePadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
                    .verticalScroll(scrollState)
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Top Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = onExit,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surface)
                            .testTag("practice_exit_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.practice_exit_cd),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Text(
                        text = state.listTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 12.dp),
                        textAlign = TextAlign.Center
                    )

                    FilledTonalButton(
                        onClick = onToggleSlowSpeech,
                        shape = RoundedCornerShape(50),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = if (isSlowSpeech) HoneyContainer else MaterialTheme.colorScheme.surface,
                            contentColor = if (isSlowSpeech) HoneyDark else MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("toggle_speech_speed")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Speed,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (isSlowSpeech) {
                                stringResource(R.string.practice_speed_slow)
                            } else {
                                stringResource(R.string.practice_speed_normal)
                            },
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }

                // Review Round Banner (when re-quizzing missed words!)
                AnimatedVisibility(visible = state.isReviewRound) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = PlumParent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("review_round_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = stringResource(R.string.practice_review_banner),
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White
                            )
                        }
                    }
                }

                // Progress + Streak Bar
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (state.isReviewRound) {
                                stringResource(
                                    R.string.practice_review_progress,
                                    state.currentIndex + 1,
                                    state.queue.size
                                )
                            } else {
                                stringResource(
                                    R.string.practice_word_progress,
                                    state.currentIndex + 1,
                                    state.queue.size
                                )
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = if (state.isReviewRound) PlumDark else MaterialTheme.colorScheme.primary
                        )

                        if (state.streak > 0) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = HoneyContainer
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = HoneyGold,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "${state.streak} streak!",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = HoneyDark
                                    )
                                }
                            }
                        }
                    }

                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(14.dp)
                            .clip(RoundedCornerShape(50)),
                        color = if (state.isReviewRound) PlumParent else MintSuccess,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        strokeCap = StrokeCap.Round
                    )
                }

                // Listen & Audio Controls Card
                Card(
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(
                        2.dp,
                        if (isSpeaking) SkyBlue else MaterialTheme.colorScheme.outlineVariant
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Animated Sound Circle
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .scale(pulseScale)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(
                                            SkyBlue,
                                            Color(0xFF1D4ED8)
                                        )
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            IconButton(
                                onClick = onRepeatWord,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .testTag("speaker_circle_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = stringResource(R.string.practice_repeat_word),
                                    tint = Color.White,
                                    modifier = Modifier.size(38.dp)
                                )
                            }
                        }

                        Text(
                            text = if (isSpeaking) {
                                stringResource(R.string.practice_speaking_now)
                            } else {
                                stringResource(R.string.practice_listen_prompt)
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )

                        if (isTtsUnavailable) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = HoneyContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = stringResource(R.string.practice_tts_unavailable),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = HoneyDark,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }

                        // Repeat Word & Hear in a Sentence buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Button(
                                onClick = onRepeatWord,
                                shape = RoundedCornerShape(18.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SkyBlue,
                                    contentColor = Color.White
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(56.dp)
                                    .testTag("repeat_word_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.practice_repeat_word),
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            FilledTonalButton(
                                onClick = onHearSentence,
                                shape = RoundedCornerShape(18.dp),
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = HoneyContainer,
                                    contentColor = HoneyDark
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(56.dp)
                                    .testTag("hear_sentence_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MenuBook,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.practice_hear_sentence),
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                // Large, Colorful Spelling Input Box
                val inputBorderColor = when (state.feedback) {
                    is WordFeedback.Correct -> MintSuccess
                    is WordFeedback.Missed -> CoralTryAgain
                    WordFeedback.None -> SkyBlue
                }
                val inputBgColor = when (state.feedback) {
                    is WordFeedback.Correct -> MintContainer.copy(alpha = 0.45f)
                    is WordFeedback.Missed -> CoralContainer.copy(alpha = 0.45f)
                    WordFeedback.None -> MaterialTheme.colorScheme.surface
                }

                OutlinedTextField(
                    value = state.typedInput,
                    onValueChange = onInputChanged,
                    enabled = state.feedback == WordFeedback.None,
                    singleLine = true,
                    textStyle = TextStyle(
                        fontFamily = FredokaFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 30.sp,
                        letterSpacing = 2.sp,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    placeholder = {
                        Text(
                            text = stringResource(R.string.practice_input_placeholder),
                            style = TextStyle(
                                fontFamily = FredokaFontFamily,
                                fontSize = 22.sp,
                                textAlign = TextAlign.Center
                            ),
                            modifier = Modifier.fillMaxWidth(),
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                        )
                    },
                    trailingIcon = {
                        if (state.typedInput.isNotEmpty() && state.feedback == WordFeedback.None) {
                            IconButton(
                                onClick = onClearInput,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("clear_spelling_input")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = stringResource(R.string.practice_clear_input_cd)
                                )
                            }
                        }
                    },
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.None,
                        autoCorrectEnabled = false,
                        keyboardType = KeyboardType.Ascii,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            if (state.typedInput.isNotBlank() && state.feedback == WordFeedback.None) {
                                keyboardController?.hide()
                                onCheckSpelling()
                            }
                        }
                    ),
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = inputBorderColor,
                        unfocusedBorderColor = inputBorderColor.copy(alpha = 0.7f),
                        disabledBorderColor = inputBorderColor,
                        focusedContainerColor = inputBgColor,
                        unfocusedContainerColor = inputBgColor,
                        disabledContainerColor = inputBgColor
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("spelling_input_field")
                )

                // Check Button OR Encouraging Feedback Card
                AnimatedContent(
                    targetState = state.feedback,
                    transitionSpec = {
                        (fadeIn(tween(220)) + scaleIn(initialScale = 0.94f, animationSpec = spring(dampingRatio = 0.7f)))
                            .togetherWith(fadeOut(tween(150)))
                    },
                    label = "feedback_transition"
                ) { feedback ->
                    when (feedback) {
                        WordFeedback.None -> {
                            Button(
                                onClick = {
                                    keyboardController?.hide()
                                    onCheckSpelling()
                                },
                                enabled = state.typedInput.trim().isNotEmpty(),
                                shape = RoundedCornerShape(22.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MintSuccess,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(62.dp)
                                    .testTag("check_spelling_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    modifier = Modifier.size(26.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = stringResource(R.string.practice_check_button),
                                    style = MaterialTheme.typography.titleLarge
                                )
                            }
                        }

                        is WordFeedback.Correct -> {
                            CorrectFeedbackCard(
                                feedback = feedback,
                                nextButtonText = nextButtonLabel(state),
                                onNextClick = onAdvanceNext
                            )
                        }

                        is WordFeedback.Missed -> {
                            MissedFeedbackCard(
                                feedback = feedback,
                                nextButtonText = nextButtonLabel(state),
                                onNextClick = onAdvanceNext
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun nextButtonLabel(state: PracticeSessionState): String {
    return when {
        !state.isLastWordInRound -> stringResource(R.string.practice_next_word)
        state.hasMissedWordsToReview -> stringResource(R.string.practice_start_review)
        else -> stringResource(R.string.practice_see_results)
    }
}

@Composable
private fun CorrectFeedbackCard(
    feedback: WordFeedback.Correct,
    nextButtonText: String,
    onNextClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = MintContainer),
        border = BorderStroke(2.dp, MintSuccess),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("feedback_correct_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Star, contentDescription = null, tint = HoneyBright, modifier = Modifier.size(28.dp))
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MintSuccess, modifier = Modifier.size(32.dp))
                Icon(Icons.Rounded.Star, contentDescription = null, tint = HoneyBright, modifier = Modifier.size(28.dp))
            }
            Text(
                text = feedback.cheerMessage,
                style = MaterialTheme.typography.headlineMedium,
                color = MintDark,
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(R.string.practice_correct_sub, feedback.word),
                style = MaterialTheme.typography.titleMedium,
                color = MintDark.copy(alpha = 0.9f),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Button(
                onClick = onNextClick,
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MintSuccess,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("next_word_button")
            ) {
                Text(text = nextButtonText, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.width(8.dp))
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MissedFeedbackCard(
    feedback: WordFeedback.Missed,
    nextButtonText: String,
    onNextClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = CoralContainer),
        border = BorderStroke(2.dp, CoralTryAgain),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("feedback_missed_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.practice_missed_headline),
                style = MaterialTheme.typography.headlineSmall,
                color = CoralDark,
                textAlign = TextAlign.Center
            )

            // What child typed
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = stringResource(R.string.practice_missed_compare_yours),
                    style = MaterialTheme.typography.bodyMedium,
                    color = CoralDark.copy(alpha = 0.85f)
                )
                Text(
                    text = feedback.typed,
                    style = MaterialTheme.typography.titleMedium,
                    color = CoralDark,
                    fontWeight = FontWeight.Bold
                )
            }

            // Correct spelling shown in bright letter tiles
            Text(
                text = stringResource(R.string.practice_missed_compare_correct),
                style = MaterialTheme.typography.labelLarge,
                color = CoralDark
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                feedback.expected.forEachIndexed { idx, ch ->
                    val matchesTyped = feedback.typed.getOrNull(idx)
                        ?.equals(ch, ignoreCase = true) == true
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (matchesTyped) MintContainer else Color.White,
                        border = BorderStroke(
                            2.dp,
                            if (matchesTyped) MintSuccess else HoneyGold
                        )
                    ) {
                        Text(
                            text = ch.toString(),
                            style = MaterialTheme.typography.headlineSmall,
                            color = if (matchesTyped) MintDark else CoralDark,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = HoneyContainer
            ) {
                Text(
                    text = stringResource(R.string.practice_missed_requeue_note),
                    style = MaterialTheme.typography.labelMedium,
                    color = HoneyDark,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }

            Spacer(Modifier.height(4.dp))

            Button(
                onClick = onNextClick,
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SkyBlue,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("next_word_button")
            ) {
                Text(text = nextButtonText, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.width(8.dp))
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
            }
        }
    }
}
