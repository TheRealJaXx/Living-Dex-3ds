package com.example.ui.sheets

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Egg
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.DexTag
import com.example.model.PokemonEntry
import com.example.ui.components.MiniPokeBallBadge
import com.example.ui.components.PcBoxWallpaperCanvas
import com.example.ui.components.PixelBoxFrame
import com.example.ui.components.PixelTabChip
import com.example.ui.components.PokemonSpriteImage
import com.example.ui.components.PokemonTypeChip
import com.example.ui.theme.LocalPokemonPalette
import com.example.ui.theme.LocalPokemonThemePreset
import com.example.ui.theme.TagBreedColor
import com.example.ui.theme.TagEvolveColor
import com.example.ui.theme.TagPriorityColor
import com.example.ui.theme.TagShinyColor
import com.example.ui.theme.TagTradeColor

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PokemonDetailSheet(
    entry: PokemonEntry,
    onDismiss: () -> Unit,
    onToggleCaught: (Int) -> Unit,
    onToggleTag: (Int, DexTag) -> Unit,
    onJumpToBox: (Int) -> Unit,
    totalSpeciesCount: Int = 807
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val palette = LocalPokemonPalette.current
    val activePreset = LocalPokemonThemePreset.current
    var previewShiny by remember(entry.species.id) { mutableStateOf(false) }

    val boxNumber = (entry.species.id - 1) / 30 + 1
    val boxStart = (boxNumber - 1) * 30 + 1
    val boxEnd = (boxStart + 29).coerceAtMost(totalSpeciesCount.coerceAtLeast(1))
    val slotInBox = (entry.species.id - 1) % 30
    val boxRow = (slotInBox / 6) + 1
    val boxCol = (slotInBox % 6) + 1

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Sprite framed directly on the active PC Box Wallpaper!
                    PixelBoxFrame(modifier = Modifier.size(104.dp)) {
                        Box(modifier = Modifier.matchParentSize()) {
                            PcBoxWallpaperCanvas(
                                preset = activePreset,
                                modifier = Modifier.matchParentSize()
                            )
                            PokemonSpriteImage(
                                species = entry.species,
                                isCaught = entry.isCaught,
                                showShiny = previewShiny,
                                forceColor = previewShiny,
                                modifier = Modifier
                                    .size(84.dp)
                                    .align(Alignment.Center)
                            )
                        }
                    }

                    PixelTabChip(
                        label = stringResource(
                            id = if (previewShiny) R.string.detail_shiny_preview else R.string.detail_normal_preview
                        ),
                        selected = previewShiny,
                        onClick = { previewShiny = !previewShiny },
                        selectedColor = TagShinyColor,
                        selectedTextColor = palette.frameOuter,
                        modifier = Modifier.testTag("toggle_shiny_preview_chip")
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        MiniPokeBallBadge(
                            isCaught = entry.isCaught,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${entry.species.formattedNumber} · GEN ${entry.species.generation}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Text(
                        text = entry.species.name.uppercase(),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        entry.species.types.forEach { typeName ->
                            PokemonTypeChip(typeName = typeName)
                        }
                    }

                    Text(
                        text = "BOX ${boxNumber.toString().padStart(2, '0')} (${boxStart.toString().padStart(3, '0')}-${boxEnd.toString().padStart(3, '0')}) · ROW $boxRow · SLOT $boxCol",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    PixelTabChip(
                        label = stringResource(id = R.string.jump_to_box, boxNumber),
                        selected = false,
                        onClick = { onJumpToBox(entry.species.id) },
                        modifier = Modifier.testTag("detail_jump_to_box_button")
                    )
                }
            }

            // Primary pixel-framed Caught button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(palette.frameOuter, RoundedCornerShape(4.dp))
                    .padding(2.dp)
                    .background(palette.frameBevel, RoundedCornerShape(2.dp))
                    .padding(2.dp)
                    .background(
                        if (entry.isCaught) {
                            MaterialTheme.colorScheme.secondary
                        } else {
                            MaterialTheme.colorScheme.primary
                        }
                    )
                    .clickable { onToggleCaught(entry.species.id) }
                    .minimumInteractiveComponentSize()
                    .padding(vertical = 12.dp)
                    .testTag("detail_caught_button"),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MiniPokeBallBadge(
                        isCaught = entry.isCaught,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = stringResource(
                            id = if (entry.isCaught) R.string.action_caught_done else R.string.action_mark_caught
                        ),
                        style = MaterialTheme.typography.titleLarge,
                        color = if (entry.isCaught) {
                            MaterialTheme.colorScheme.onSecondary
                        } else {
                            MaterialTheme.colorScheme.onPrimary
                        }
                    )
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PixelTabChip(
                    label = stringResource(id = R.string.filter_breed),
                    selected = entry.progress.needToBreed,
                    onClick = { onToggleTag(entry.species.id, DexTag.NEED_TO_BREED) },
                    selectedColor = TagBreedColor,
                    selectedTextColor = palette.frameOuter
                )
                PixelTabChip(
                    label = stringResource(id = R.string.filter_evolve),
                    selected = entry.progress.needToEvolve,
                    onClick = { onToggleTag(entry.species.id, DexTag.NEED_TO_EVOLVE) },
                    selectedColor = TagEvolveColor,
                    selectedTextColor = palette.frameOuter
                )
                PixelTabChip(
                    label = stringResource(id = R.string.filter_trade),
                    selected = entry.progress.needToTrade,
                    onClick = { onToggleTag(entry.species.id, DexTag.NEED_TO_TRADE) },
                    selectedColor = TagTradeColor,
                    selectedTextColor = palette.frameOuter
                )
                PixelTabChip(
                    label = stringResource(id = R.string.filter_shiny),
                    selected = entry.progress.isShinyHunt,
                    onClick = { onToggleTag(entry.species.id, DexTag.SHINY_HUNT) },
                    selectedColor = TagShinyColor,
                    selectedTextColor = palette.frameOuter
                )
                PixelTabChip(
                    label = stringResource(id = R.string.filter_priority),
                    selected = entry.progress.isPriority,
                    onClick = { onToggleTag(entry.species.id, DexTag.PRIORITY) },
                    selectedColor = TagPriorityColor,
                    selectedTextColor = palette.frameOuter
                )
            }

            // Evolution Steps Section
            PixelBoxFrame(
                modifier = Modifier.fillMaxWidth(),
                innerPadding = 12.dp
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.TrendingUp,
                            contentDescription = stringResource(id = R.string.detail_evolution_steps),
                            tint = TagEvolveColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(id = R.string.detail_evolution_steps),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    val steps = entry.species.evolutionSteps.split("->").map { it.trim() }.filter { it.isNotEmpty() }
                    if (steps.size > 1) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            steps.forEachIndexed { idx, step ->
                                Box(
                                    modifier = Modifier
                                        .background(
                                            if (idx % 2 == 0) {
                                                MaterialTheme.colorScheme.surfaceVariant
                                            } else {
                                                MaterialTheme.colorScheme.primaryContainer
                                            },
                                            RoundedCornerShape(3.dp)
                                        )
                                        .border(
                                            1.dp,
                                            MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
                                            RoundedCornerShape(3.dp)
                                        )
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = step,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                if (idx < steps.lastIndex) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier
                                            .size(14.dp)
                                            .align(Alignment.CenterVertically)
                                    )
                                }
                            }
                        }
                    } else {
                        Text(
                            text = entry.species.evolutionSteps,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Where to Catch Section
            PixelBoxFrame(
                modifier = Modifier.fillMaxWidth(),
                innerPadding = 12.dp
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Explore,
                            contentDescription = stringResource(id = R.string.detail_where_to_catch),
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(id = R.string.detail_where_to_catch),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    entry.species.catchLocations.forEach { loc ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                    RoundedCornerShape(3.dp)
                                )
                                .border(
                                    1.dp,
                                    MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                                    RoundedCornerShape(3.dp)
                                )
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = loc.games.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = loc.location,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokemonLongPressSheet(
    entry: PokemonEntry,
    onDismiss: () -> Unit,
    onToggleCaught: (Int) -> Unit,
    onToggleTag: (Int, DexTag) -> Unit,
    onClearTags: (Int) -> Unit,
    onOpenGuide: (Int) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val palette = LocalPokemonPalette.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PixelBoxFrame(modifier = Modifier.size(60.dp)) {
                    PokemonSpriteImage(
                        species = entry.species,
                        isCaught = entry.isCaught,
                        modifier = Modifier
                            .size(52.dp)
                            .align(Alignment.Center)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${entry.species.formattedNumber} · ${entry.species.name.uppercase()}",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(id = R.string.sheet_options_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            OptionSwitchRow(
                title = stringResource(id = R.string.tag_caught),
                icon = Icons.Rounded.CheckCircle,
                accent = MaterialTheme.colorScheme.primary,
                checked = entry.isCaught,
                onToggle = { onToggleCaught(entry.species.id) },
                testTag = "option_caught"
            )
            OptionSwitchRow(
                title = stringResource(id = R.string.tag_need_to_breed),
                icon = Icons.Rounded.Egg,
                accent = TagBreedColor,
                checked = entry.progress.needToBreed,
                onToggle = { onToggleTag(entry.species.id, DexTag.NEED_TO_BREED) },
                testTag = "option_breed"
            )
            OptionSwitchRow(
                title = stringResource(id = R.string.tag_need_to_evolve),
                icon = Icons.Rounded.TrendingUp,
                accent = TagEvolveColor,
                checked = entry.progress.needToEvolve,
                onToggle = { onToggleTag(entry.species.id, DexTag.NEED_TO_EVOLVE) },
                testTag = "option_evolve"
            )
            OptionSwitchRow(
                title = stringResource(id = R.string.tag_need_to_trade),
                icon = Icons.Rounded.SwapHoriz,
                accent = TagTradeColor,
                checked = entry.progress.needToTrade,
                onToggle = { onToggleTag(entry.species.id, DexTag.NEED_TO_TRADE) },
                testTag = "option_trade"
            )
            OptionSwitchRow(
                title = stringResource(id = R.string.tag_shiny_hunt),
                icon = Icons.Rounded.AutoAwesome,
                accent = TagShinyColor,
                checked = entry.progress.isShinyHunt,
                onToggle = { onToggleTag(entry.species.id, DexTag.SHINY_HUNT) },
                testTag = "option_shiny"
            )
            OptionSwitchRow(
                title = stringResource(id = R.string.tag_priority),
                icon = Icons.Rounded.Flag,
                accent = TagPriorityColor,
                checked = entry.progress.isPriority,
                onToggle = { onToggleTag(entry.species.id, DexTag.PRIORITY) },
                testTag = "option_priority"
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PixelTabChip(
                    label = stringResource(id = R.string.action_view_details),
                    selected = true,
                    onClick = { onOpenGuide(entry.species.id) },
                    selectedColor = palette.bannerBg,
                    selectedTextColor = palette.bannerText,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("option_open_guide")
                )

                if (entry.progress.hasActiveTags) {
                    PixelTabChip(
                        label = stringResource(id = R.string.action_clear_tags),
                        selected = false,
                        onClick = { onClearTags(entry.species.id) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("option_clear_tags")
                    )
                }
            }
        }
    }
}

@Composable
private fun OptionSwitchRow(
    title: String,
    icon: ImageVector,
    accent: Color,
    checked: Boolean,
    onToggle: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f), RoundedCornerShape(3.dp))
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(3.dp))
            .clickable(onClick = onToggle)
            .minimumInteractiveComponentSize()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = accent,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = { onToggle() }
        )
    }
}
