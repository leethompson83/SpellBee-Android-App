package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.RotateLeft
import androidx.compose.material.icons.automirrored.rounded.RotateRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BoardTheme
import com.example.data.PlacedStickerEntity
import com.example.data.StickerCatalog
import com.example.data.StickerDefinition
import com.example.ui.components.BoardBackdropCanvas
import com.example.ui.components.StickerBadge
import com.example.ui.theme.HoneyContainer
import com.example.ui.theme.HoneyDark
import com.example.ui.theme.HoneyGold
import com.example.ui.theme.PlumContainer
import com.example.ui.theme.PlumDark
import com.example.ui.theme.SkyBlue
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StickerBoardScreen(
    totalStars: Int,
    boardTheme: BoardTheme,
    placedStickers: List<PlacedStickerEntity>,
    selectedPlacedId: Long?,
    onSelectBoardTheme: (BoardTheme) -> Unit,
    onPlaceSticker: (StickerDefinition) -> Unit,
    onSelectPlacedSticker: (Long?) -> Unit,
    onMoveSticker: (PlacedStickerEntity, Float, Float) -> Unit,
    onScaleSticker: (PlacedStickerEntity, Float) -> Unit,
    onRotateSticker: (PlacedStickerEntity, Float) -> Unit,
    onRemovePlacedSticker: (Long) -> Unit,
    onClearBoard: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    var showClearDialog by remember { mutableStateOf(false) }
    val unlockedCount = StickerCatalog.unlockedForStars(totalStars).size
    val nextLocked = StickerCatalog.nextLocked(totalStars)
    val selectedSticker = placedStickers.firstOrNull { it.id == selectedPlacedId }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surface)
                                .testTag("sticker_board_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.sticker_board_back_cd)
                            )
                        }
                        Text(
                            text = stringResource(R.string.sticker_board_title),
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = HoneyContainer,
                            border = BorderStroke(1.dp, HoneyGold.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = HoneyGold,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = totalStars.toString(),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = HoneyDark
                                )
                            }
                        }

                        if (placedStickers.isNotEmpty()) {
                            IconButton(
                                onClick = { showClearDialog = true },
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.errorContainer)
                                    .testTag("sticker_board_clear_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteSweep,
                                    contentDescription = stringResource(R.string.sticker_board_clear_cd),
                                    tint = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                    }
                }

                // Board Backdrop Theme Selector
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BoardTheme.entries.forEach { themeOption ->
                        val selected = themeOption == boardTheme
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectBoardTheme(themeOption) },
                            label = {
                                Text(
                                    text = themeOption.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            leadingIcon = {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(themeOption.previewColor)
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SkyBlue.copy(alpha = 0.16f),
                                selectedLabelColor = SkyBlue
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("board_theme_${themeOption.id}")
                        )
                    }
                }

                // Customizable Interactive Reward Board Canvas
                Card(
                    shape = RoundedCornerShape(28.dp),
                    border = BorderStroke(3.dp, Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(310.dp)
                        .testTag("sticker_reward_board_canvas")
                ) {
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(Unit) {
                                detectTapGestures { onSelectPlacedSticker(null) }
                            }
                    ) {
                        val density = LocalDensity.current
                        val boardWidthPx = with(density) { maxWidth.toPx() }.coerceAtLeast(1f)
                        val boardHeightPx = with(density) { maxHeight.toPx() }.coerceAtLeast(1f)
                        val baseStickerSizeDp = 72.dp
                        val baseStickerSizePx = with(density) { baseStickerSizeDp.toPx() }

                        BoardBackdropCanvas(
                            theme = boardTheme,
                            modifier = Modifier.fillMaxSize()
                        )

                        if (placedStickers.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .padding(24.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(Color.Black.copy(alpha = 0.32f))
                                    .padding(horizontal = 16.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.sticker_board_empty_hint),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        placedStickers.forEach { placed ->
                            val isSelected = placed.id == selectedPlacedId
                            DraggableBoardSticker(
                                placed = placed,
                                isSelected = isSelected,
                                boardWidthPx = boardWidthPx,
                                boardHeightPx = boardHeightPx,
                                baseStickerSizePx = baseStickerSizePx,
                                onSelect = { onSelectPlacedSticker(placed.id) },
                                onCommitMove = { newX, newY ->
                                    onMoveSticker(placed, newX, newY)
                                }
                            )
                        }
                    }
                }

                // Selected Sticker Editing Toolbar (Scale, Tilt, Remove)
                AnimatedVisibility(visible = selectedSticker != null) {
                    selectedSticker?.let { active ->
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.5.dp, SkyBlue.copy(alpha = 0.4f)),
                            shadowElevation = 2.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("sticker_edit_toolbar")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = { onScaleSticker(active, (active.scale - 0.18f).coerceAtLeast(0.65f)) },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("sticker_scale_down")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Remove,
                                        contentDescription = stringResource(R.string.sticker_smaller_cd),
                                        tint = SkyBlue
                                    )
                                }
                                IconButton(
                                    onClick = { onScaleSticker(active, (active.scale + 0.18f).coerceAtMost(1.65f)) },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("sticker_scale_up")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = stringResource(R.string.sticker_bigger_cd),
                                        tint = SkyBlue
                                    )
                                }
                                IconButton(
                                    onClick = { onRotateSticker(active, (active.rotationDeg - 15f).coerceAtLeast(-45f)) },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("sticker_rotate_left")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.RotateLeft,
                                        contentDescription = stringResource(R.string.sticker_tilt_left_cd),
                                        tint = PlumDark
                                    )
                                }
                                IconButton(
                                    onClick = { onRotateSticker(active, (active.rotationDeg + 15f).coerceAtMost(45f)) },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("sticker_rotate_right")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.RotateRight,
                                        contentDescription = stringResource(R.string.sticker_tilt_right_cd),
                                        tint = PlumDark
                                    )
                                }
                                IconButton(
                                    onClick = { onRemovePlacedSticker(active.id) },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("sticker_remove_selected")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = stringResource(R.string.sticker_remove_cd),
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }

                // Sticker Tray Header
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.sticker_tray_title),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = PlumContainer
                        ) {
                            Text(
                                text = stringResource(
                                    R.string.sticker_unlocked_count_format,
                                    unlockedCount,
                                    StickerCatalog.allStickers.size
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                color = PlumDark,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    val nextHint = if (nextLocked != null) {
                        val remaining = (nextLocked.requiredStars - totalStars).coerceAtLeast(1)
                        stringResource(R.string.sticker_next_unlock_hint, remaining, nextLocked.name)
                    } else {
                        stringResource(R.string.sticker_all_unlocked_hint)
                    }
                    Text(
                        text = nextHint,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Collectible Sticker Tray Grid
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StickerCatalog.allStickers.forEach { sticker ->
                        val isUnlocked = totalStars >= sticker.requiredStars
                        StickerTrayItem(
                            sticker = sticker,
                            unlocked = isUnlocked,
                            onClick = {
                                if (isUnlocked) onPlaceSticker(sticker)
                            }
                        )
                    }
                }

                Spacer(Modifier.height(20.dp))
            }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text(stringResource(R.string.sticker_clear_dialog_title)) },
            text = { Text(stringResource(R.string.sticker_clear_dialog_body)) },
            confirmButton = {
                Button(
                    onClick = {
                        onClearBoard()
                        showClearDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.testTag("confirm_clear_board_button")
                ) {
                    Text(stringResource(R.string.sticker_clear_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text(stringResource(R.string.parent_cancel))
                }
            }
        )
    }
}

@Composable
private fun DraggableBoardSticker(
    placed: PlacedStickerEntity,
    isSelected: Boolean,
    boardWidthPx: Float,
    boardHeightPx: Float,
    baseStickerSizePx: Float,
    onSelect: () -> Unit,
    onCommitMove: (Float, Float) -> Unit
) {
    var liveXFrac by remember(placed.id, placed.xFraction) { mutableFloatStateOf(placed.xFraction) }
    var liveYFrac by remember(placed.id, placed.yFraction) { mutableFloatStateOf(placed.yFraction) }

    val xPx = (liveXFrac * boardWidthPx - baseStickerSizePx / 2f).roundToInt()
    val yPx = (liveYFrac * boardHeightPx - baseStickerSizePx / 2f).roundToInt()

    Box(
        modifier = Modifier
            .offset { IntOffset(xPx, yPx) }
            .size(72.dp)
            .scale(placed.scale)
            .rotate(placed.rotationDeg)
            .then(
                if (isSelected) {
                    Modifier.border(2.5.dp, Color.White, CircleShape)
                } else {
                    Modifier
                }
            )
            .pointerInput(placed.id) {
                detectTapGestures(onTap = { onSelect() })
            }
            .pointerInput(placed.id, boardWidthPx, boardHeightPx) {
                detectDragGestures(
                    onDragStart = { onSelect() },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        liveXFrac = (liveXFrac + dragAmount.x / boardWidthPx).coerceIn(0.08f, 0.92f)
                        liveYFrac = (liveYFrac + dragAmount.y / boardHeightPx).coerceIn(0.10f, 0.90f)
                    },
                    onDragEnd = {
                        onCommitMove(liveXFrac, liveYFrac)
                    }
                )
            }
            .testTag("board_placed_sticker_${placed.id}"),
        contentAlignment = Alignment.Center
    ) {
        StickerBadge(
            stickerId = placed.stickerId,
            size = 66.dp,
            locked = false
        )
    }
}

@Composable
private fun StickerTrayItem(
    sticker: StickerDefinition,
    unlocked: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (unlocked) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        border = BorderStroke(
            width = 1.5.dp,
            color = if (unlocked) SkyBlue.copy(alpha = 0.30f) else MaterialTheme.colorScheme.outlineVariant
        ),
        shadowElevation = if (unlocked) 2.dp else 0.dp,
        modifier = Modifier
            .width(102.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable(enabled = unlocked, onClick = onClick)
            .testTag("sticker_tray_${sticker.id}")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(contentAlignment = Alignment.BottomEnd) {
                StickerBadge(
                    stickerId = sticker.id,
                    size = 60.dp,
                    locked = !unlocked
                )
                if (!unlocked) {
                    Surface(
                        shape = CircleShape,
                        color = HoneyContainer,
                        border = BorderStroke(1.dp, HoneyGold)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = HoneyDark,
                                modifier = Modifier.size(10.dp)
                            )
                            Text(
                                text = "${sticker.requiredStars}★",
                                style = MaterialTheme.typography.labelSmall,
                                color = HoneyDark
                            )
                        }
                    }
                }
            }

            Text(
                text = sticker.name,
                style = MaterialTheme.typography.labelSmall,
                color = if (unlocked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
