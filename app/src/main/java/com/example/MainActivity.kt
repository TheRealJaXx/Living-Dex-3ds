package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.LivingDexRepository
import com.example.data.ThemePreferences
import com.example.data.local.LivingDexDatabase
import com.example.ui.BoxHelperScreen
import com.example.ui.DexScreen
import com.example.ui.LivingDexTab
import com.example.ui.LivingDexViewModel
import com.example.ui.components.MiniPokeBallBadge
import com.example.ui.sheets.PokemonDetailSheet
import com.example.ui.sheets.PokemonLongPressSheet
import com.example.ui.sheets.PokemonThemeSheet
import com.example.ui.theme.LivingDexTheme
import com.example.ui.theme.LocalPokemonPalette

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LivingDexApp()
        }
    }
}

@Composable
fun LivingDexApp() {
    val context = LocalContext.current
    val repository = remember(context) {
        val db = LivingDexDatabase.getInstance(context)
        LivingDexRepository(context.applicationContext, db.pokemonProgressDao())
    }
    val themePreferences = remember(context) {
        ThemePreferences(context.applicationContext)
    }
    val viewModel: LivingDexViewModel = viewModel(
        factory = remember(repository, themePreferences) {
            LivingDexViewModel.provideFactory(repository, themePreferences)
        }
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LivingDexTheme(themePreset = uiState.selectedTheme) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                HandheldConsoleTabBar(
                    activeTab = uiState.activeTab,
                    onSelectTab = viewModel::selectTab
                )
            }
        ) { innerPadding ->
            val contentModifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)

            when (uiState.activeTab) {
                LivingDexTab.DEX -> {
                    DexScreen(
                        uiState = uiState,
                        onSearchChange = viewModel::updateSearchQuery,
                        onSelectGeneration = viewModel::selectGeneration,
                        onSelectStatusFilter = viewModel::selectStatusFilter,
                        onSetQuickCatchMode = viewModel::setQuickCatchMode,
                        onDismissOnboardingTip = viewModel::dismissOnboardingTip,
                        onResetFilters = viewModel::resetFilters,
                        onOpenThemePicker = viewModel::openThemeSheet,
                        onPokemonTap = viewModel::onDexPokemonTapped,
                        onPokemonLongPress = viewModel::onPokemonLongPressed,
                        onToggleCaught = viewModel::toggleCaught,
                        modifier = contentModifier
                    )
                }

                LivingDexTab.BOX_HELPER -> {
                    BoxHelperScreen(
                        uiState = uiState,
                        onSelectBox = viewModel::selectBox,
                        onJumpNextIncomplete = viewModel::jumpToNextIncompleteBox,
                        onMarkBoxCaught = viewModel::setCurrentBoxCaught,
                        onSetQuickCatchMode = viewModel::setQuickCatchMode,
                        onOpenThemePicker = viewModel::openThemeSheet,
                        onPokemonTap = viewModel::onBoxSlotTapped,
                        onPokemonLongPress = viewModel::onPokemonLongPressed,
                        onToggleCaught = viewModel::toggleCaught,
                        onOpenGuide = viewModel::openDetails,
                        onOpenOptions = viewModel::openOptions,
                        onBackToDex = { viewModel.selectTab(LivingDexTab.DEX) },
                        modifier = contentModifier
                    )
                }
            }
        }

        uiState.detailPokemon?.let { entry ->
            PokemonDetailSheet(
                entry = entry,
                onDismiss = viewModel::dismissDetails,
                onToggleCaught = viewModel::toggleCaught,
                onToggleTag = viewModel::toggleTag,
                onJumpToBox = viewModel::jumpToPokemonInBox,
                totalSpeciesCount = uiState.totalCount.coerceAtLeast(807)
            )
        }

        uiState.optionsPokemon?.let { entry ->
            PokemonLongPressSheet(
                entry = entry,
                onDismiss = viewModel::dismissOptions,
                onToggleCaught = viewModel::toggleCaught,
                onToggleTag = viewModel::toggleTag,
                onClearTags = viewModel::clearTags,
                onOpenGuide = viewModel::openDetails
            )
        }

        if (uiState.isThemeSheetOpen) {
            PokemonThemeSheet(
                selectedTheme = uiState.selectedTheme,
                onSelectTheme = viewModel::selectTheme,
                onDismiss = viewModel::dismissThemeSheet
            )
        }
    }
}

@Composable
private fun HandheldConsoleTabBar(
    activeTab: LivingDexTab,
    onSelectTab: (LivingDexTab) -> Unit
) {
    val palette = LocalPokemonPalette.current

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.frameOuter)
            .padding(top = 2.dp)
            .background(MaterialTheme.colorScheme.surface)
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ConsoleTabButton(
                label = stringResource(id = R.string.tab_dex),
                selected = activeTab == LivingDexTab.DEX,
                onClick = { onSelectTab(LivingDexTab.DEX) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("nav_tab_dex"),
                icon = {
                    MiniPokeBallBadge(
                        isCaught = activeTab == LivingDexTab.DEX,
                        modifier = Modifier.size(18.dp)
                    )
                }
            )

            ConsoleTabButton(
                label = stringResource(id = R.string.tab_box_helper),
                selected = activeTab == LivingDexTab.BOX_HELPER,
                onClick = { onSelectTab(LivingDexTab.BOX_HELPER) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("nav_tab_box_helper"),
                icon = {
                    Icon(
                        imageVector = Icons.Rounded.Inventory2,
                        contentDescription = stringResource(id = R.string.tab_box_helper),
                        tint = if (activeTab == LivingDexTab.BOX_HELPER) {
                            palette.bannerText
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.size(18.dp)
                    )
                }
            )
        }
    }
}

@Composable
private fun ConsoleTabButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit
) {
    val palette = LocalPokemonPalette.current
    val bg = if (selected) palette.bannerBg else MaterialTheme.colorScheme.surfaceVariant
    val fg = if (selected) palette.bannerText else MaterialTheme.colorScheme.onSurfaceVariant

    Box(
        modifier = modifier
            .background(palette.frameOuter, RoundedCornerShape(4.dp))
            .padding(2.dp)
            .background(if (selected) palette.frameBevel else palette.outline.copy(alpha = 0.5f), RoundedCornerShape(2.dp))
            .padding(2.dp)
            .background(bg)
            .clickable(onClick = onClick)
            .minimumInteractiveComponentSize()
            .padding(horizontal = 10.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            icon()
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = fg
            )
        }
    }
}
