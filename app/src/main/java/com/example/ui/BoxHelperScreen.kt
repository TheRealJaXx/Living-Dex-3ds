package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Egg
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.DexBoxInfo
import com.example.model.PokemonEntry
import com.example.ui.components.MiniPokeBallBadge
import com.example.ui.components.PcBoxWallpaperCanvas
import com.example.ui.components.PixelBoxFrame
import com.example.ui.components.PixelSelectionBrackets
import com.example.ui.components.PixelTabChip
import com.example.ui.components.PokemonSpriteImage
import com.example.ui.components.PokemonTypeChip
import com.example.ui.components.SegmentedPixelModeSwitch
import com.example.ui.sheets.displayName
import com.example.ui.theme.LocalPokemonPalette
import com.example.ui.theme.TagBreedColor
import com.example.ui.theme.TagEvolveColor
import com.example.ui.theme.TagPriorityColor
import com.example.ui.theme.TagShinyColor
import com.example.ui.theme.TagTradeColor

@Composable
fun BoxHelperScreen(
    uiState: LivingDexMainUiState,
    onSelectBox: (Int) -> Unit,
    onJumpNextIncomplete: () -> Unit,
    onMarkBoxCaught: (Boolean) -> Unit,
    onSetQuickCatchMode: (Boolean) -> Unit,
    onOpenThemePicker: () -> Unit,
    onPokemonTap: (PokemonEntry) -> Unit,
    onPokemonLongPress: (PokemonEntry) -> Unit,
    onToggleCaught: (Int) -> Unit,
    onOpenGuide: (Int) -> Unit,
    onOpenOptions: (Int) -> Unit,
    onBackToDex: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBackToDex)

    val haptics = LocalHapticFeedback.current
    val currentBox = uiState.currentBox
    val selectedEntry = uiState.selectedBoxPokemon

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 700.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            PcSystemTopBar(
                uiState = uiState,
                onJumpNextIncomplete = onJumpNextIncomplete,
                onSetQuickCatchMode = onSetQuickCatchMode,
                onOpenThemePicker = onOpenThemePicker
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                items(
                    items = uiState.boxes,
                    key = { it.boxIndex }
                ) { boxInfo ->
                    BoxSelectorTab(
                        boxInfo = boxInfo,
                        selected = boxInfo.boxIndex == uiState.selectedBoxIndex,
                        onClick = { onSelectBox(boxInfo.boxIndex) }
                    )
                }
            }

            if (currentBox != null) {
                InGamePcBoxStage(
                    uiState = uiState,
                    boxInfo = currentBox,
                    selectedPokemonId = selectedEntry?.species?.id ?: -1,
                    canGoPrev = uiState.selectedBoxIndex > 0,
                    canGoNext = uiState.selectedBoxIndex < uiState.boxes.lastIndex,
                    onPrevBox = { onSelectBox(uiState.selectedBoxIndex - 1) },
                    onNextBox = { onSelectBox(uiState.selectedBoxIndex + 1) },
                    onSlotTap = { entry ->
                        if (uiState.quickCatchMode) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        onPokemonTap(entry)
                    },
                    onSlotLongPress = { entry ->
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onPokemonLongPress(entry)
                    }
                )

                if (selectedEntry != null) {
                    SelectedBoxPokemonTray(
                        entry = selectedEntry,
                        onToggleCaught = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onToggleCaught(selectedEntry.species.id)
                        },
                        onOpenGuide = { onOpenGuide(selectedEntry.species.id) },
                        onOpenOptions = { onOpenOptions(selectedEntry.species.id) }
                    )
                }

                PcDialogueFooter(
                    boxInfo = currentBox,
                    onMarkBoxCaught = onMarkBoxCaught
                )
            }
        }
    }
}

@Composable
private fun PcSystemTopBar(
    uiState: LivingDexMainUiState,
    onJumpNextIncomplete: () -> Unit,
    onSetQuickCatchMode: (Boolean) -> Unit,
    onOpenThemePicker: () -> Unit
) {
    PixelBoxFrame(
        modifier = Modifier.fillMaxWidth(),
        innerPadding = 10.dp
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    MiniPokeBallBadge(
                        isCaught = true,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = stringResource(id = R.string.box_helper_title),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(id = R.string.box_helper_subtitle),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PixelTabChip(
                        label = stringResource(id = R.string.box_next_missing),
                        selected = false,
                        onClick = onJumpNextIncomplete,
                        modifier = Modifier.testTag("next_incomplete_box_button")
                    )
                    PixelTabChip(
                        label = uiState.selectedTheme.displayName().uppercase(),
                        selected = true,
                        onClick = onOpenThemePicker,
                        selectedColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.testTag("box_theme_picker_button")
                    )
                }
            }

            SegmentedPixelModeSwitch(
                leftLabel = stringResource(id = R.string.mode_inspect),
                rightLabel = stringResource(id = R.string.mode_quick_catch),
                isRightSelected = uiState.quickCatchMode,
                onSelectRight = onSetQuickCatchMode,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("box_quick_catch_toggle")
            )

            Text(
                text = stringResource(
                    id = if (uiState.quickCatchMode) {
                        R.string.box_mode_quick_desc
                    } else {
                        R.string.box_mode_inspect_desc
                    }
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun BoxSelectorTab(
    boxInfo: DexBoxInfo,
    selected: Boolean,
    onClick: () -> Unit
) {
    val palette = LocalPokemonPalette.current
    val complete = boxInfo.caughtCount == boxInfo.totalSlots

    val bg = when {
        selected -> palette.bannerBg
        complete -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.surface
    }
    val fg = when {
        selected -> palette.bannerText
        complete -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onSurface
    }

    Column(
        modifier = Modifier
            .background(palette.frameOuter, RoundedCornerShape(3.dp))
            .padding(1.5.dp)
            .background(if (selected) palette.frameBevel else palette.outline.copy(alpha = 0.5f))
            .padding(1.5.dp)
            .background(bg)
            .clickable(onClick = onClick)
            .minimumInteractiveComponentSize()
            .padding(horizontal = 10.dp, vertical = 5.dp)
            .testTag("box_chip_${boxInfo.boxNumber}"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = boxInfo.titleRange,
            style = MaterialTheme.typography.labelLarge,
            color = fg
        )
        Text(
            text = "${boxInfo.caughtCount}/${boxInfo.totalSlots}",
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) fg.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun InGamePcBoxStage(
    uiState: LivingDexMainUiState,
    boxInfo: DexBoxInfo,
    selectedPokemonId: Int,
    canGoPrev: Boolean,
    canGoNext: Boolean,
    onPrevBox: () -> Unit,
    onNextBox: () -> Unit,
    onSlotTap: (PokemonEntry) -> Unit,
    onSlotLongPress: (PokemonEntry) -> Unit
) {
    val palette = LocalPokemonPalette.current
    val pulseTransition = rememberInfiniteTransition(label = "cursor_pulse")
    val cursorAlpha by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 550),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cursor_alpha"
    )

    PixelBoxFrame(modifier = Modifier.fillMaxWidth()) {
        Box(modifier = Modifier.fillMaxWidth()) {
            PcBoxWallpaperCanvas(
                preset = uiState.selectedTheme,
                modifier = Modifier.matchParentSize()
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BoxArrowButton(
                        isLeft = true,
                        enabled = canGoPrev,
                        onClick = onPrevBox,
                        testTag = "prev_box_button"
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 8.dp)
                            .background(palette.frameOuter, RoundedCornerShape(4.dp))
                            .padding(2.dp)
                            .background(palette.frameBevel, RoundedCornerShape(2.dp))
                            .padding(2.dp)
                            .background(palette.bannerBg)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "BOX ${boxInfo.boxNumber.toString().padStart(2, '0')} : ${boxInfo.titleRange}",
                                style = MaterialTheme.typography.titleLarge,
                                color = palette.bannerText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${boxInfo.caughtCount}/${boxInfo.totalSlots}",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.bannerText.copy(alpha = 0.72f)
                            )
                        }
                    }

                    BoxArrowButton(
                        isLeft = false,
                        enabled = canGoNext,
                        onClick = onNextBox,
                        testTag = "next_box_button"
                    )
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    for (rowIdx in 0 until 5) {
                        val rowStart = rowIdx * 6
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            for (colIdx in 0 until 6) {
                                val entry = boxInfo.entries.getOrNull(rowStart + colIdx)
                                if (entry != null) {
                                    GameBoxSpriteSlot(
                                        entry = entry,
                                        isSelected = entry.species.id == selectedPokemonId,
                                        cursorAlpha = cursorAlpha,
                                        onTap = { onSlotTap(entry) },
                                        onLongPress = { onSlotLongPress(entry) },
                                        modifier = Modifier.weight(1f)
                                    )
                                } else {
                                    EmptyGameBoxSlot(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BoxArrowButton(
    isLeft: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val palette = LocalPokemonPalette.current
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .background(palette.frameOuter, RoundedCornerShape(3.dp))
            .padding(2.dp)
            .background(
                if (enabled) palette.bannerBg else palette.bannerBg.copy(alpha = 0.4f),
                RoundedCornerShape(2.dp)
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(6.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = if (isLeft) {
                Icons.AutoMirrored.Rounded.KeyboardArrowLeft
            } else {
                Icons.AutoMirrored.Rounded.KeyboardArrowRight
            },
            contentDescription = if (isLeft) "Previous Box" else "Next Box",
            tint = if (enabled) palette.bannerText else palette.bannerText.copy(alpha = 0.35f),
            modifier = Modifier.size(22.dp)
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun GameBoxSpriteSlot(
    entry: PokemonEntry,
    isSelected: Boolean,
    cursorAlpha: Float,
    onTap: () -> Unit,
    onLongPress: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPokemonPalette.current

    Box(
        modifier = modifier
            .aspectRatio(0.92f)
            .clip(RoundedCornerShape(3.dp))
            .background(
                if (isSelected) {
                    Color.White.copy(alpha = 0.16f)
                } else if (entry.isCaught) {
                    Color.Black.copy(alpha = 0.14f)
                } else {
                    Color.Black.copy(alpha = 0.24f)
                }
            )
            .border(
                width = if (entry.isCaught) 1.dp else 0.5.dp,
                color = if (entry.isCaught) {
                    palette.frameBevel.copy(alpha = 0.45f)
                } else {
                    palette.frameOuter.copy(alpha = 0.30f)
                },
                shape = RoundedCornerShape(3.dp)
            )
            .combinedClickable(
                onClick = onTap,
                onLongClick = onLongPress
            )
            .testTag("box_slot_${entry.species.id}")
    ) {
        Canvas(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 11.dp)
                .fillMaxWidth(0.62f)
                .height(6.dp)
        ) {
            drawOval(
                color = Color.Black.copy(alpha = if (entry.isCaught) 0.32f else 0.16f)
            )
        }

        PokemonSpriteImage(
            species = entry.species,
            isCaught = entry.isCaught,
            showShiny = entry.progress.isShinyHunt && entry.isCaught,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(bottom = 6.dp)
                .size(46.dp)
        )

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(palette.frameOuter.copy(alpha = 0.68f))
                .padding(vertical = 1.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = entry.species.id.toString().padStart(3, '0'),
                style = MaterialTheme.typography.labelSmall,
                color = if (entry.isCaught) {
                    Color.White
                } else {
                    Color.White.copy(alpha = 0.48f)
                }
            )
        }

        if (entry.progress.hasActiveTags) {
            val tagColor = when {
                entry.progress.needToBreed -> TagBreedColor
                entry.progress.needToEvolve -> TagEvolveColor
                entry.progress.needToTrade -> TagTradeColor
                entry.progress.isShinyHunt -> TagShinyColor
                else -> TagPriorityColor
            }
            val tagIcon = when {
                entry.progress.needToBreed -> Icons.Rounded.Egg
                entry.progress.needToEvolve -> Icons.Rounded.TrendingUp
                entry.progress.needToTrade -> Icons.Rounded.SwapHoriz
                entry.progress.isShinyHunt -> Icons.Rounded.AutoAwesome
                else -> Icons.Rounded.Flag
            }
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(2.dp)
                    .background(palette.frameOuter.copy(alpha = 0.8f), RoundedCornerShape(2.dp))
                    .padding(1.dp)
            ) {
                Icon(
                    imageVector = tagIcon,
                    contentDescription = entry.species.name,
                    tint = tagColor,
                    modifier = Modifier.size(11.dp)
                )
            }
        }

        if (isSelected) {
            PixelSelectionBrackets(
                color = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier
                    .matchParentSize()
                    .padding(2.dp)
                    .alpha(cursorAlpha)
            )
        }
    }
}

@Composable
private fun EmptyGameBoxSlot(modifier: Modifier = Modifier) {
    val palette = LocalPokemonPalette.current
    Box(
        modifier = modifier
            .aspectRatio(0.92f)
            .background(Color.Black.copy(alpha = 0.14f), RoundedCornerShape(3.dp))
            .border(0.5.dp, palette.frameOuter.copy(alpha = 0.22f), RoundedCornerShape(3.dp))
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SelectedBoxPokemonTray(
    entry: PokemonEntry,
    onToggleCaught: () -> Unit,
    onOpenGuide: () -> Unit,
    onOpenOptions: () -> Unit
) {
    val palette = LocalPokemonPalette.current

    PixelBoxFrame(
        modifier = Modifier.fillMaxWidth(),
        innerPadding = 10.dp
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(4.dp))
                        .border(1.dp, palette.outline, RoundedCornerShape(4.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    PokemonSpriteImage(
                        species = entry.species,
                        isCaught = entry.isCaught,
                        showShiny = entry.progress.isShinyHunt && entry.isCaught,
                        modifier = Modifier.size(48.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = entry.species.formattedNumber,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = entry.species.name.uppercase(),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        entry.species.types.forEach { typeName ->
                            PokemonTypeChip(typeName = typeName)
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PixelTabChip(
                    label = stringResource(
                        id = if (entry.isCaught) R.string.action_caught_done else R.string.action_mark_caught
                    ),
                    selected = true,
                    onClick = onToggleCaught,
                    selectedColor = if (entry.isCaught) {
                        MaterialTheme.colorScheme.secondary
                    } else {
                        MaterialTheme.colorScheme.primary
                    },
                    selectedTextColor = if (entry.isCaught) {
                        MaterialTheme.colorScheme.onSecondary
                    } else {
                        MaterialTheme.colorScheme.onPrimary
                    },
                    modifier = Modifier
                        .weight(1.3f)
                        .minimumInteractiveComponentSize()
                        .testTag("box_tray_catch_button")
                )

                PixelTabChip(
                    label = stringResource(id = R.string.box_action_guide),
                    selected = false,
                    onClick = onOpenGuide,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("box_tray_guide_button")
                )

                PixelTabChip(
                    label = stringResource(id = R.string.box_action_options),
                    selected = entry.progress.hasActiveTags,
                    onClick = onOpenOptions,
                    selectedColor = MaterialTheme.colorScheme.tertiary,
                    selectedTextColor = MaterialTheme.colorScheme.onTertiary,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("box_tray_options_button")
                )
            }
        }
    }
}

@Composable
private fun PcDialogueFooter(
    boxInfo: DexBoxInfo,
    onMarkBoxCaught: (Boolean) -> Unit
) {
    val allCaught = boxInfo.caughtCount == boxInfo.totalSlots

    PixelBoxFrame(
        modifier = Modifier.fillMaxWidth(),
        innerPadding = 10.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(
                    id = R.string.box_sorting_tip,
                    boxInfo.titleRange,
                    boxInfo.startDex,
                    boxInfo.endDex
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )

            Spacer(modifier = Modifier.width(8.dp))

            PixelTabChip(
                label = stringResource(
                    id = if (allCaught) R.string.box_clear_caught else R.string.box_mark_all_caught
                ),
                selected = !allCaught,
                onClick = { onMarkBoxCaught(!allCaught) },
                selectedColor = MaterialTheme.colorScheme.primary,
                selectedTextColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag(if (allCaught) "clear_box_caught_button" else "mark_box_caught_button")
            )
        }
    }
}
