package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.SpellingListWithWords
import com.example.data.StickerCatalog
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

@Composable
fun KidHomeScreen(
    lists: List<SpellingListWithWords>,
    onStartPractice: (SpellingListWithWords) -> Unit,
    onOpenStickerBoard: () -> Unit,
    onOpenParentMode: () -> Unit
) {
    val totalStars = lists.sumOf { it.list.totalStarsEarned }
    val cardAccents = listOf(SkyBlue, HoneyGold, MintSuccess, PlumParent)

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
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                            MaterialTheme.colorScheme.background,
                            MaterialTheme.colorScheme.background
                        )
                    )
                )
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header Row
                item(key = "header") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.headlineLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            val starsDesc = stringResource(R.string.home_total_stars_cd)
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = HoneyContainer,
                                border = BorderStroke(1.5.dp, HoneyGold.copy(alpha = 0.5f)),
                                modifier = Modifier.semantics { contentDescription = "$starsDesc: $totalStars" }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = HoneyGold,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = totalStars.toString(),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = HoneyDark
                                    )
                                }
                            }
                        }

                        FilledTonalButton(
                            onClick = onOpenParentMode,
                            shape = RoundedCornerShape(16.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("open_parent_mode_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = stringResource(R.string.parent_mode_cd),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.parent_mode_button),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }

                // Hero Banner
                item(key = "hero") {
                    Card(
                        shape = RoundedCornerShape(28.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(176.dp)
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            Image(
                                painter = painterResource(id = R.drawable.img_hero_spellbee_1797126725262),
                                contentDescription = stringResource(R.string.home_greeting),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                Color.Transparent,
                                                Color(0xB3102040)
                                            ),
                                            startY = 80f
                                        )
                                    )
                            )
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(20.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.home_greeting),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = Color.White
                                )
                                Text(
                                    text = stringResource(R.string.home_subtitle),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White.copy(alpha = 0.92f)
                                )
                            }
                        }
                    }
                }

                // Sticker Reward Board Entry Card
                item(key = "sticker_board_card") {
                    StickerBoardHomeCard(
                        totalStars = totalStars,
                        onOpenStickerBoard = onOpenStickerBoard
                    )
                }

                if (lists.isEmpty()) {
                    item(key = "empty") {
                        EmptySpellingListsCard(onOpenParentMode = onOpenParentMode)
                    }
                } else {
                    itemsIndexed(
                        items = lists,
                        key = { _, item -> item.list.id }
                    ) { index, item ->
                        val accentColor = cardAccents[index % cardAccents.size]
                        SpellingListKidCard(
                            listWithWords = item,
                            accentColor = accentColor,
                            onPracticeClick = { onStartPractice(item) }
                        )
                    }
                }

                item(key = "bottom_spacer") {
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun SpellingListKidCard(
    listWithWords: SpellingListWithWords,
    accentColor: Color,
    onPracticeClick: () -> Unit
) {
    val wordCount = listWithWords.words.size
    val bestStars = listWithWords.list.bestStars
    val totalStars = listWithWords.list.totalStarsEarned

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(2.dp, accentColor.copy(alpha = 0.28f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("kid_list_card_${listWithWords.list.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Cheerful top accent bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .background(accentColor)
            )
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = listWithWords.list.title,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = accentColor.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = stringResource(R.string.words_count_format, wordCount),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = accentColor,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            if (totalStars > 0) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = HoneyContainer
                                ) {
                                    Text(
                                        text = stringResource(R.string.total_stars_earned_format, totalStars),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = HoneyDark,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.width(12.dp))

                    // Best 3-star indicator
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier.semantics {
                            contentDescription = "Best $bestStars of 3 stars"
                        }
                    ) {
                        repeat(3) { starIdx ->
                            val earned = starIdx < bestStars
                            Icon(
                                imageVector = if (earned) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                contentDescription = null,
                                tint = if (earned) HoneyBright else MaterialTheme.colorScheme.outline,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }

                Button(
                    onClick = onPracticeClick,
                    enabled = wordCount > 0,
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accentColor,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("practice_list_${listWithWords.list.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.practice_button),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptySpellingListsCard(onOpenParentMode: () -> Unit) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoStories,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp)
                )
            }
            Text(
                text = stringResource(R.string.empty_lists_title),
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(R.string.empty_lists_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Button(
                onClick = onOpenParentMode,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .height(50.dp)
                    .testTag("empty_open_parent_button")
            ) {
                Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(text = stringResource(R.string.parent_mode_button))
            }
        }
    }
}

@Composable
private fun StickerBoardHomeCard(
    totalStars: Int,
    onOpenStickerBoard: () -> Unit
) {
    val unlocked = StickerCatalog.unlockedForStars(totalStars)
    val previewStickers = if (unlocked.isNotEmpty()) {
        unlocked.takeLast(3)
    } else {
        StickerCatalog.allStickers.take(3)
    }

    Card(
        onClick = onOpenStickerBoard,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = HoneyContainer.copy(alpha = 0.72f)),
        border = BorderStroke(2.dp, HoneyGold.copy(alpha = 0.55f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("open_sticker_board_button")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.sticker_board_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = HoneyDark
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = PlumContainer
                    ) {
                        Text(
                            text = "${unlocked.size}/${StickerCatalog.allStickers.size}",
                            style = MaterialTheme.typography.labelMedium,
                            color = PlumDark,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = stringResource(R.string.sticker_board_home_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = HoneyDark.copy(alpha = 0.85f)
                )
            }

            Spacer(Modifier.width(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy((-10).dp)) {
                previewStickers.forEach { sticker ->
                    StickerBadge(
                        stickerId = sticker.id,
                        size = 44.dp,
                        locked = totalStars < sticker.requiredStars
                    )
                }
            }
        }
    }
}
