package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material.icons.rounded.AutoAwesome
import com.example.R
import com.example.ui.PracticeSessionState
import com.example.ui.components.StickerBadge
import com.example.ui.theme.HoneyBright
import com.example.ui.theme.HoneyContainer
import com.example.ui.theme.HoneyDark
import com.example.ui.theme.HoneyGold
import com.example.ui.theme.MintSuccess
import com.example.ui.theme.PlumContainer
import com.example.ui.theme.PlumDark
import com.example.ui.theme.PlumParent
import com.example.ui.theme.SkyBlue
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PracticeSummaryScreen(
    state: PracticeSessionState,
    onOpenStickerBoard: () -> Unit,
    onPracticeAgain: () -> Unit,
    onBackHome: () -> Unit
) {
    BackHandler { onBackHome() }

    var revealedStars by remember { mutableStateOf(0) }
    LaunchedEffect(state.starsEarned) {
        revealedStars = 0
        for (i in 1..state.starsEarned) {
            delay(220L)
            revealedStars = i
        }
    }

    val subtitleRes = when (state.starsEarned) {
        3 -> R.string.summary_subtitle_3
        2 -> R.string.summary_subtitle_2
        else -> R.string.summary_subtitle_1
    }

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
                            HoneyContainer.copy(alpha = 0.65f),
                            MaterialTheme.colorScheme.background
                        )
                    )
                )
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 560.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_celebration_trophy_1797126725655),
                    contentDescription = stringResource(R.string.summary_title),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(210.dp)
                        .clip(RoundedCornerShape(32.dp))
                )

                Text(
                    text = stringResource(R.string.summary_title),
                    style = MaterialTheme.typography.displayMedium,
                    color = HoneyDark,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = state.listTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                )

                // Animated 3-Star Row
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.testTag("summary_stars_row")
                ) {
                    for (starIndex in 1..3) {
                        val isEarned = starIndex <= revealedStars
                        val scale by animateFloatAsState(
                            targetValue = if (isEarned) 1.15f else 0.9f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium
                            ),
                            label = "star_scale_$starIndex"
                        )
                        Icon(
                            imageVector = if (isEarned) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                            contentDescription = null,
                            tint = if (isEarned) HoneyBright else MaterialTheme.colorScheme.outline,
                            modifier = Modifier
                                .size(if (starIndex == 2) 64.dp else 54.dp)
                                .scale(scale)
                        )
                    }
                }

                Text(
                    text = stringResource(subtitleRes),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                // Stats Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SummaryStatCard(
                        label = stringResource(R.string.summary_first_try_label),
                        value = "${state.firstTryCorrectCount}/${state.totalWordsInList}",
                        accent = SkyBlue,
                        modifier = Modifier.weight(1f)
                    )
                    SummaryStatCard(
                        label = stringResource(R.string.summary_words_mastered_label),
                        value = "${state.totalWordsInList}/${state.totalWordsInList}",
                        accent = MintSuccess,
                        modifier = Modifier.weight(1f)
                    )
                    SummaryStatCard(
                        label = stringResource(R.string.summary_stars_earned_label),
                        value = "+${state.starsEarned}",
                        accent = HoneyGold,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Newly Unlocked Stickers Showcase!
                if (state.newlyUnlockedStickers.isNotEmpty()) {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = PlumContainer.copy(alpha = 0.72f)),
                        border = BorderStroke(2.dp, PlumParent.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("summary_unlocked_stickers_card")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = PlumParent,
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    text = stringResource(
                                        if (state.newlyUnlockedStickers.size == 1) {
                                            R.string.summary_new_sticker_unlocked
                                        } else {
                                            R.string.summary_new_stickers_unlocked
                                        }
                                    ),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = PlumDark
                                )
                            }

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                state.newlyUnlockedStickers.forEach { sticker ->
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        StickerBadge(
                                            stickerId = sticker.id,
                                            size = 66.dp,
                                            locked = false
                                        )
                                        Text(
                                            text = sticker.name,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = PlumDark
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Button(
                    onClick = onOpenStickerBoard,
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PlumParent,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .testTag("summary_open_sticker_board_button")
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.summary_open_sticker_board),
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                Button(
                    onClick = onPracticeAgain,
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SkyBlue,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .testTag("practice_again_button")
                ) {
                    Icon(Icons.Rounded.Replay, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.summary_practice_again),
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                OutlinedButton(
                    onClick = onBackHome,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("back_to_lists_button")
                ) {
                    Icon(Icons.Rounded.Home, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.summary_back_home),
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryStatCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.35f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                color = accent
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}
