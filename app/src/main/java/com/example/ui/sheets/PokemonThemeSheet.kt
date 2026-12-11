package com.example.ui.sheets

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.PcBoxWallpaperCanvas
import com.example.ui.theme.LocalPokemonPalette
import com.example.ui.theme.PokemonThemePreset
import com.example.ui.theme.palette

@Composable
fun PokemonThemePreset.displayName(): String = when (this) {
    PokemonThemePreset.FOREST -> stringResource(id = R.string.theme_forest_name)
    PokemonThemePreset.SKY -> stringResource(id = R.string.theme_sky_name)
    PokemonThemePreset.SEAFLOOR -> stringResource(id = R.string.theme_seafloor_name)
    PokemonThemePreset.VOLCANO -> stringResource(id = R.string.theme_volcano_name)
    PokemonThemePreset.STARS -> stringResource(id = R.string.theme_stars_name)
    PokemonThemePreset.POKECENTER -> stringResource(id = R.string.theme_pokecenter_name)
    PokemonThemePreset.TILES -> stringResource(id = R.string.theme_tiles_name)
    PokemonThemePreset.CAVE -> stringResource(id = R.string.theme_cave_name)
}

@Composable
private fun PokemonThemePreset.description(): String = when (this) {
    PokemonThemePreset.FOREST -> stringResource(id = R.string.theme_forest_desc)
    PokemonThemePreset.SKY -> stringResource(id = R.string.theme_sky_desc)
    PokemonThemePreset.SEAFLOOR -> stringResource(id = R.string.theme_seafloor_desc)
    PokemonThemePreset.VOLCANO -> stringResource(id = R.string.theme_volcano_desc)
    PokemonThemePreset.STARS -> stringResource(id = R.string.theme_stars_desc)
    PokemonThemePreset.POKECENTER -> stringResource(id = R.string.theme_pokecenter_desc)
    PokemonThemePreset.TILES -> stringResource(id = R.string.theme_tiles_desc)
    PokemonThemePreset.CAVE -> stringResource(id = R.string.theme_cave_desc)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokemonThemeSheet(
    selectedTheme: PokemonThemePreset,
    onSelectTheme: (PokemonThemePreset) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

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
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = stringResource(id = R.string.theme_sheet_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(id = R.string.theme_sheet_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            PokemonThemePreset.entries.forEach { preset ->
                WallpaperPresetRow(
                    preset = preset,
                    selected = preset == selectedTheme,
                    onClick = { onSelectTheme(preset) }
                )
            }
        }
    }
}

@Composable
private fun WallpaperPresetRow(
    preset: PokemonThemePreset,
    selected: Boolean,
    onClick: () -> Unit
) {
    val appPalette = LocalPokemonPalette.current
    val presetPalette = preset.palette()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(appPalette.frameOuter, RoundedCornerShape(4.dp))
            .padding(1.5.dp)
            .background(
                if (selected) MaterialTheme.colorScheme.primary else appPalette.outline.copy(alpha = 0.5f),
                RoundedCornerShape(3.dp)
            )
            .padding(1.5.dp)
            .background(
                if (selected) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                } else {
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                }
            )
            .clickable(onClick = onClick)
            .minimumInteractiveComponentSize()
            .padding(horizontal = 10.dp, vertical = 10.dp)
            .testTag("theme_option_${preset.id}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Live miniature PC Box Wallpaper preview!
        Box(
            modifier = Modifier
                .size(width = 64.dp, height = 48.dp)
                .background(presetPalette.frameOuter, RoundedCornerShape(3.dp))
                .padding(1.5.dp)
                .clip(RoundedCornerShape(2.dp))
        ) {
            PcBoxWallpaperCanvas(
                preset = preset,
                modifier = Modifier.matchParentSize()
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = preset.displayName().uppercase(),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = preset.description(),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (selected) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = preset.displayName(),
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}
