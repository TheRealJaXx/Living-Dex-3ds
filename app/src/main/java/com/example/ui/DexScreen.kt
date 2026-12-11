package com.example.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Egg
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.DexFilterStatus
import com.example.model.PokemonEntry
import com.example.ui.components.MiniPokeBallBadge
import com.example.ui.components.PixelBoxFrame
import com.example.ui.components.PixelTabChip
import com.example.ui.components.PokemonSpriteImage
import com.example.ui.components.SegmentedPixelModeSwitch
import com.example.ui.sheets.displayName
import com.example.ui.theme.LocalPokemonPalette
import com.example.ui.theme.TagBreedColor
import com.example.ui.theme.TagEvolveColor
import com.example.ui.theme.TagPriorityColor
import com.example.ui.theme.TagShinyColor
import com.example.ui.theme.TagTradeColor

@Composable
fun DexScreen(
    uiState: LivingDexMainUiState,
    onSearchChange: (String) -> Unit,
    onSelectGeneration: (Int?) -> Unit,
    onSelectStatusFilter: (DexFilterStatus) -> Unit,
    onSetQuickCatchMode: (Boolean) -> Unit,
    onDismissOnboardingTip: () -> Unit,
    onResetFilters: () -> Unit,
    onOpenThemePicker: () -> Unit,
    onPokemonTap: (PokemonEntry) -> Unit,
    onPokemonLongPress: (PokemonEntry) -> Unit,
    onToggleCaught: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 104.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 700.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                PokedexScannerHeader(
                    uiState = uiState,
                    onSetQuickCatchMode = onSetQuickCatchMode,
                    onOpenThemePicker = onOpenThemePicker
                )
            }

            if (uiState.showOnboardingTip) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    OnboardingTipBanner(onDismiss = onDismissOnboardingTip)
                }
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                PokedexSearchAndFilters(
                    searchQuery = uiState.searchQuery,
                    selectedGeneration = uiState.selectedGeneration,
                    selectedStatus = uiState.selectedStatusFilter,
                    onSearchChange = onSearchChange,
                    onSelectGeneration = onSelectGeneration,
                    onSelectStatusFilter = onSelectStatusFilter
                )
            }

            if (uiState.filteredEntries.isEmpty() && !uiState.isLoading) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    EmptyDexState(onResetFilters = onResetFilters)
                }
            } else {
                items(
                    items = uiState.filteredEntries,
                    key = { it.species.id }
                ) { entry ->
                    PokedexEntryTile(
                        entry = entry,
                        onTap = {
                            if (uiState.quickCatchMode) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            onPokemonTap(entry)
                        },
                        onLongPress = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onPokemonLongPress(entry)
                        },
                        onQuickCaughtToggle = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onToggleCaught(entry.species.id)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun PokedexScannerHeader(
    uiState: LivingDexMainUiState,
    onSetQuickCatchMode: (Boolean) -> Unit,
    onOpenThemePicker: () -> Unit
) {
    val palette = LocalPokemonPalette.current
    val total = uiState.totalCount.coerceAtLeast(807)
    val progressFraction = (uiState.totalCaught.toFloat() / total.toFloat()).coerceIn(0f, 1f)

    PixelBoxFrame(
        modifier = Modifier.fillMaxWidth(),
        innerPadding = 12.dp
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .padding(2.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.secondary)
                            .border(1.5.dp, palette.frameOuter, CircleShape)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        LedDot(color = MaterialTheme.colorScheme.primary)
                        LedDot(color = MaterialTheme.colorScheme.tertiary)
                        LedDot(color = MaterialTheme.colorScheme.secondary)
                    }
                    Column {
                        Text(
                            text = stringResource(id = R.string.dex_header_title),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(id = R.string.dex_header_subtitle),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                PixelTabChip(
                    label = uiState.selectedTheme.displayName().uppercase(),
                    selected = true,
                    onClick = onOpenThemePicker,
                    selectedColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("dex_theme_picker_button")
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(14.dp)
                        .background(palette.frameOuter, RoundedCornerShape(2.dp))
                        .padding(2.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progressFraction)
                            .height(10.dp)
                            .background(MaterialTheme.colorScheme.primary)
                    )
                }

                Box(
                    modifier = Modifier
                        .background(palette.bannerBg, RoundedCornerShape(3.dp))
                        .border(1.5.dp, palette.frameOuter, RoundedCornerShape(3.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "${uiState.totalCaught}/$total",
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.bannerText
                    )
                }
            }

            val regionCounters = listOf(
                Triple("KANTO", uiState.gen1Caught, 151),
                Triple("JOHTO", uiState.gen2Caught, 100),
                Triple("HOENN", uiState.gen3Caught, 135),
                Triple("SINNOH", uiState.gen4Caught, 107),
                Triple("UNOVA", uiState.gen5Caught, 156),
                Triple("KALOS", uiState.gen6Caught, 72),
                Triple("ALOLA", uiState.gen7Caught, 86)
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(regionCounters) { (prefix, count, regionTotal) ->
                    GenPixelCounter(prefix, count, regionTotal)
                }
            }

            SegmentedPixelModeSwitch(
                leftLabel = stringResource(id = R.string.mode_inspect),
                rightLabel = stringResource(id = R.string.mode_quick_catch),
                isRightSelected = uiState.quickCatchMode,
                onSelectRight = onSetQuickCatchMode,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quick_catch_toggle")
            )

            Text(
                text = stringResource(
                    id = if (uiState.quickCatchMode) {
                        R.string.mode_quick_catch_desc
                    } else {
                        R.string.mode_inspect_desc
                    }
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun OnboardingTipBanner(onDismiss: () -> Unit) {
    val palette = LocalPokemonPalette.current

    PixelBoxFrame(
        modifier = Modifier.fillMaxWidth(),
        backgroundColor = palette.bannerBg,
        innerPadding = 12.dp
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(id = R.string.onboarding_tip_title),
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.bannerText
                )
                PixelTabChip(
                    label = stringResource(id = R.string.onboarding_got_it),
                    selected = true,
                    onClick = onDismiss,
                    selectedColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.testTag("dismiss_onboarding_tip")
                )
            }
            Text(
                text = stringResource(id = R.string.onboarding_tip_body),
                style = MaterialTheme.typography.bodyMedium,
                color = palette.bannerText.copy(alpha = 0.88f)
            )
        }
    }
}

@Composable
private fun LedDot(color: Color) {
    val palette = LocalPokemonPalette.current
    Box(
        modifier = Modifier
            .size(9.dp)
            .clip(CircleShape)
            .background(color)
            .border(1.dp, palette.frameOuter, CircleShape)
    )
}

@Composable
private fun GenPixelCounter(prefix: String, count: Int, total: Int) {
    Box(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(2.dp))
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f), RoundedCornerShape(2.dp))
            .padding(horizontal = 6.dp, vertical = 3.dp)
    ) {
        Text(
            text = "$prefix $count/$total",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun PokedexSearchAndFilters(
    searchQuery: String,
    selectedGeneration: Int?,
    selectedStatus: DexFilterStatus,
    onSearchChange: (String) -> Unit,
    onSelectGeneration: (Int?) -> Unit,
    onSelectStatusFilter: (DexFilterStatus) -> Unit
) {
    val palette = LocalPokemonPalette.current

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(palette.frameOuter, RoundedCornerShape(3.dp))
                .padding(2.dp)
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = stringResource(id = R.string.dex_search_placeholder),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )

                Box(modifier = Modifier.weight(1f)) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            text = stringResource(id = R.string.dex_search_placeholder),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = onSearchChange,
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            color = MaterialTheme.colorScheme.onSurface
                        ),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dex_search_input")
                    )
                }

                if (searchQuery.isNotEmpty()) {
                    IconButton(
                        onClick = { onSearchChange("") },
                        modifier = Modifier
                            .size(28.dp)
                            .testTag("clear_search_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(id = R.string.dex_clear_search),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            val genOptions = listOf(
                null to R.string.dex_all_gens,
                1 to R.string.dex_gen_1,
                2 to R.string.dex_gen_2,
                3 to R.string.dex_gen_3,
                4 to R.string.dex_gen_4,
                5 to R.string.dex_gen_5,
                6 to R.string.dex_gen_6,
                7 to R.string.dex_gen_7
            )
            items(genOptions) { (gen, labelRes) ->
                PixelTabChip(
                    label = stringResource(id = labelRes),
                    selected = selectedGeneration == gen,
                    onClick = { onSelectGeneration(gen) },
                    selectedColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.testTag("gen_filter_${gen ?: "all"}")
                )
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            val statusOptions = listOf(
                DexFilterStatus.ALL to R.string.filter_all,
                DexFilterStatus.CAUGHT to R.string.filter_caught,
                DexFilterStatus.MISSING to R.string.filter_missing,
                DexFilterStatus.NEED_TO_BREED to R.string.filter_breed,
                DexFilterStatus.NEED_TO_EVOLVE to R.string.filter_evolve,
                DexFilterStatus.NEED_TO_TRADE to R.string.filter_trade,
                DexFilterStatus.SHINY_HUNT to R.string.filter_shiny,
                DexFilterStatus.PRIORITY to R.string.filter_priority
            )
            items(statusOptions) { (status, labelRes) ->
                PixelTabChip(
                    label = stringResource(id = labelRes),
                    selected = selectedStatus == status,
                    onClick = { onSelectStatusFilter(status) },
                    selectedColor = MaterialTheme.colorScheme.secondary,
                    selectedTextColor = MaterialTheme.colorScheme.onSecondary,
                    modifier = Modifier.testTag("status_filter_${status.name.lowercase()}")
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PokedexEntryTile(
    entry: PokemonEntry,
    onTap: () -> Unit,
    onLongPress: () -> Unit,
    onQuickCaughtToggle: () -> Unit
) {
    val palette = LocalPokemonPalette.current
    val catchToggleLabel = stringResource(id = R.string.catch_toggle_desc, entry.species.name)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.frameOuter, RoundedCornerShape(4.dp))
            .padding(1.5.dp)
            .background(
                if (entry.isCaught) palette.frameBevel else palette.outline.copy(alpha = 0.45f),
                RoundedCornerShape(2.dp)
            )
            .padding(1.5.dp)
            .background(
                if (entry.isCaught) {
                    MaterialTheme.colorScheme.surface
                } else {
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                }
            )
            .combinedClickable(
                onClick = onTap,
                onLongClick = onLongPress
            )
            .testTag("dex_card_${entry.species.id}")
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 6.dp, end = 4.dp, top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = entry.species.formattedNumber,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (entry.isCaught) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                    }
                )

                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(
                            if (entry.isCaught) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                            } else {
                                MaterialTheme.colorScheme.surface.copy(alpha = 0.55f)
                            }
                        )
                        .border(
                            1.dp,
                            if (entry.isCaught) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                            },
                            CircleShape
                        )
                        .clickable(role = Role.Checkbox, onClick = onQuickCaughtToggle)
                        .semantics { contentDescription = catchToggleLabel }
                        .testTag("quick_catch_btn_${entry.species.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    MiniPokeBallBadge(
                        isCaught = entry.isCaught,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            PokemonSpriteImage(
                species = entry.species,
                isCaught = entry.isCaught,
                showShiny = entry.progress.isShinyHunt && entry.isCaught,
                modifier = Modifier.size(62.dp)
            )

            if (entry.progress.hasActiveTags) {
                Row(
                    modifier = Modifier.padding(bottom = 3.dp),
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (entry.progress.needToBreed) {
                        Icon(
                            imageVector = Icons.Rounded.Egg,
                            contentDescription = stringResource(id = R.string.tag_need_to_breed),
                            tint = TagBreedColor,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                    if (entry.progress.needToEvolve) {
                        Icon(
                            imageVector = Icons.Rounded.TrendingUp,
                            contentDescription = stringResource(id = R.string.tag_need_to_evolve),
                            tint = TagEvolveColor,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                    if (entry.progress.needToTrade) {
                        Icon(
                            imageVector = Icons.Rounded.SwapHoriz,
                            contentDescription = stringResource(id = R.string.tag_need_to_trade),
                            tint = TagTradeColor,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                    if (entry.progress.isShinyHunt) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = stringResource(id = R.string.tag_shiny_hunt),
                            tint = TagShinyColor,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                    if (entry.progress.isPriority) {
                        Icon(
                            imageVector = Icons.Rounded.Flag,
                            contentDescription = stringResource(id = R.string.tag_priority),
                            tint = TagPriorityColor,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(15.dp))
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        if (entry.isCaught) {
                            palette.bannerBg
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        }
                    )
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = entry.species.name.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (entry.isCaught) {
                        palette.bannerText
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f)
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun EmptyDexState(onResetFilters: () -> Unit) {
    PixelBoxFrame(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        innerPadding = 20.dp
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = stringResource(id = R.string.empty_results_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(id = R.string.empty_results_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            PixelTabChip(
                label = stringResource(id = R.string.reset_filters),
                selected = true,
                onClick = onResetFilters,
                selectedColor = MaterialTheme.colorScheme.primary,
                selectedTextColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("reset_filters_button")
            )
        }
    }
}
