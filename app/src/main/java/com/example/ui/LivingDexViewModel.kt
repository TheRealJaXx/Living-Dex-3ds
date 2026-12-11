package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.LivingDexRepository
import com.example.data.ThemePreferences
import com.example.model.DexBoxInfo
import com.example.model.DexFilterStatus
import com.example.model.DexTag
import com.example.model.PokemonEntry
import com.example.ui.theme.PokemonThemePreset
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class LivingDexTab {
    DEX,
    BOX_HELPER
}

data class LivingDexMainUiState(
    val isLoading: Boolean = true,
    val activeTab: LivingDexTab = LivingDexTab.DEX,
    val selectedTheme: PokemonThemePreset = PokemonThemePreset.FOREST,
    val isThemeSheetOpen: Boolean = false,
    val showOnboardingTip: Boolean = true,
    val allEntries: List<PokemonEntry> = emptyList(),
    val filteredEntries: List<PokemonEntry> = emptyList(),
    val boxes: List<DexBoxInfo> = emptyList(),
    val selectedBoxIndex: Int = 0,
    val selectedBoxPokemonId: Int = 1,
    val searchQuery: String = "",
    val selectedGeneration: Int? = null,
    val selectedStatusFilter: DexFilterStatus = DexFilterStatus.ALL,
    val quickCatchMode: Boolean = false,
    val detailPokemon: PokemonEntry? = null,
    val optionsPokemon: PokemonEntry? = null
) {
    val totalCount: Int get() = allEntries.size
    val totalCaught: Int get() = allEntries.count { it.isCaught }
    val gen1Caught: Int get() = allEntries.count { it.species.generation == 1 && it.isCaught }
    val gen2Caught: Int get() = allEntries.count { it.species.generation == 2 && it.isCaught }
    val gen3Caught: Int get() = allEntries.count { it.species.generation == 3 && it.isCaught }
    val gen4Caught: Int get() = allEntries.count { it.species.generation == 4 && it.isCaught }
    val gen5Caught: Int get() = allEntries.count { it.species.generation == 5 && it.isCaught }
    val gen6Caught: Int get() = allEntries.count { it.species.generation == 6 && it.isCaught }
    val gen7Caught: Int get() = allEntries.count { it.species.generation == 7 && it.isCaught }
    val currentBox: DexBoxInfo? get() = boxes.getOrNull(selectedBoxIndex)
    val selectedBoxPokemon: PokemonEntry?
        get() = currentBox?.entries?.find { it.species.id == selectedBoxPokemonId }
            ?: currentBox?.entries?.firstOrNull()
}

private data class FilterInputs(
    val activeTab: LivingDexTab,
    val selectedTheme: PokemonThemePreset,
    val isThemeSheetOpen: Boolean,
    val showOnboardingTip: Boolean,
    val searchQuery: String,
    val selectedGeneration: Int?,
    val selectedStatusFilter: DexFilterStatus,
    val quickCatchMode: Boolean,
    val selectedBoxIndex: Int,
    val selectedBoxPokemonId: Int,
    val detailPokemonId: Int?,
    val optionsPokemonId: Int?
)

class LivingDexViewModel(
    private val repository: LivingDexRepository,
    private val themePreferences: ThemePreferences
) : ViewModel() {

    private val activeTab = MutableStateFlow(LivingDexTab.DEX)
    private val selectedTheme = MutableStateFlow(themePreferences.loadTheme())
    private val isThemeSheetOpen = MutableStateFlow(false)
    private val showOnboardingTip = MutableStateFlow(!themePreferences.isOnboardingTipDismissed())
    private val searchQuery = MutableStateFlow("")
    private val selectedGeneration = MutableStateFlow<Int?>(null)
    private val selectedStatusFilter = MutableStateFlow(DexFilterStatus.ALL)
    private val quickCatchMode = MutableStateFlow(false)
    private val selectedBoxIndex = MutableStateFlow(0)
    private val selectedBoxPokemonId = MutableStateFlow(1)
    private val detailPokemonId = MutableStateFlow<Int?>(null)
    private val optionsPokemonId = MutableStateFlow<Int?>(null)

    private val firstInputs = combine(
        activeTab,
        selectedTheme,
        isThemeSheetOpen,
        showOnboardingTip,
        searchQuery
    ) { tab, theme, themeOpen, showTip, query ->
        arrayOf<Any?>(tab, theme, themeOpen, showTip, query)
    }

    private val secondInputs = combine(
        selectedGeneration,
        selectedStatusFilter,
        quickCatchMode,
        selectedBoxIndex,
        selectedBoxPokemonId
    ) { gen, filter, quick, box, boxPokemonId ->
        arrayOf<Any?>(gen, filter, quick, box, boxPokemonId)
    }

    private val modalInputs = combine(detailPokemonId, optionsPokemonId) { detailId, optId ->
        detailId to optId
    }

    private val filterInputs = combine(firstInputs, secondInputs, modalInputs) { first, second, modals ->
        FilterInputs(
            activeTab = first[0] as LivingDexTab,
            selectedTheme = first[1] as PokemonThemePreset,
            isThemeSheetOpen = first[2] as Boolean,
            showOnboardingTip = first[3] as Boolean,
            searchQuery = first[4] as String,
            selectedGeneration = second[0] as Int?,
            selectedStatusFilter = second[1] as DexFilterStatus,
            quickCatchMode = second[2] as Boolean,
            selectedBoxIndex = second[3] as Int,
            selectedBoxPokemonId = second[4] as Int,
            detailPokemonId = modals.first,
            optionsPokemonId = modals.second
        )
    }

    val uiState: StateFlow<LivingDexMainUiState> = combine(
        repository.observeEntries(),
        filterInputs
    ) { entries, inputs ->
        val queryTrimmed = inputs.searchQuery.trim()
        val filtered = entries.filter { entry ->
            val matchesGen = inputs.selectedGeneration == null || entry.species.generation == inputs.selectedGeneration
            val matchesStatus = when (inputs.selectedStatusFilter) {
                DexFilterStatus.ALL -> true
                DexFilterStatus.CAUGHT -> entry.isCaught
                DexFilterStatus.MISSING -> !entry.isCaught
                DexFilterStatus.NEED_TO_BREED -> entry.progress.needToBreed
                DexFilterStatus.NEED_TO_EVOLVE -> entry.progress.needToEvolve
                DexFilterStatus.NEED_TO_TRADE -> entry.progress.needToTrade
                DexFilterStatus.SHINY_HUNT -> entry.progress.isShinyHunt
                DexFilterStatus.PRIORITY -> entry.progress.isPriority
            }
            val matchesQuery = if (queryTrimmed.isEmpty()) {
                true
            } else {
                val numericQuery = queryTrimmed.removePrefix("#").toIntOrNull()
                entry.species.name.contains(queryTrimmed, ignoreCase = true) ||
                    entry.species.formattedNumber.contains(queryTrimmed, ignoreCase = true) ||
                    (numericQuery != null && entry.species.id == numericQuery)
            }
            matchesGen && matchesStatus && matchesQuery
        }

        val boxes = entries.chunked(30).mapIndexed { index, boxEntries ->
            val startDex = index * 30 + 1
            val endDex = startDex + boxEntries.size - 1
            DexBoxInfo(
                boxIndex = index,
                boxNumber = index + 1,
                startDex = startDex,
                endDex = endDex,
                entries = boxEntries
            )
        }

        val clampedBox = inputs.selectedBoxIndex.coerceIn(0, (boxes.size - 1).coerceAtLeast(0))

        LivingDexMainUiState(
            isLoading = entries.isEmpty(),
            activeTab = inputs.activeTab,
            selectedTheme = inputs.selectedTheme,
            isThemeSheetOpen = inputs.isThemeSheetOpen,
            showOnboardingTip = inputs.showOnboardingTip,
            allEntries = entries,
            filteredEntries = filtered,
            boxes = boxes,
            selectedBoxIndex = clampedBox,
            selectedBoxPokemonId = inputs.selectedBoxPokemonId,
            searchQuery = inputs.searchQuery,
            selectedGeneration = inputs.selectedGeneration,
            selectedStatusFilter = inputs.selectedStatusFilter,
            quickCatchMode = inputs.quickCatchMode,
            detailPokemon = inputs.detailPokemonId?.let { id -> entries.find { it.species.id == id } },
            optionsPokemon = inputs.optionsPokemonId?.let { id -> entries.find { it.species.id == id } }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = LivingDexMainUiState(
            selectedTheme = themePreferences.loadTheme(),
            showOnboardingTip = !themePreferences.isOnboardingTipDismissed()
        )
    )

    fun selectTab(tab: LivingDexTab) {
        activeTab.value = tab
    }

    fun openThemeSheet() {
        isThemeSheetOpen.value = true
    }

    fun dismissThemeSheet() {
        isThemeSheetOpen.value = false
    }

    fun selectTheme(preset: PokemonThemePreset) {
        selectedTheme.value = preset
        themePreferences.saveTheme(preset)
        isThemeSheetOpen.value = false
    }

    fun dismissOnboardingTip() {
        showOnboardingTip.value = false
        themePreferences.dismissOnboardingTip()
    }

    fun updateSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun selectGeneration(generation: Int?) {
        selectedGeneration.value = generation
    }

    fun selectStatusFilter(filter: DexFilterStatus) {
        selectedStatusFilter.value = filter
    }

    fun setQuickCatchMode(enabled: Boolean) {
        quickCatchMode.value = enabled
    }

    fun resetFilters() {
        searchQuery.value = ""
        selectedGeneration.value = null
        selectedStatusFilter.value = DexFilterStatus.ALL
    }

    fun selectBox(index: Int) {
        selectedBoxIndex.value = index
        val firstInBox = uiState.value.boxes.getOrNull(index)?.entries?.firstOrNull()
        if (firstInBox != null) {
            selectedBoxPokemonId.value = firstInBox.species.id
        }
    }

    fun jumpToPokemonInBox(dexId: Int) {
        val boxIdx = ((dexId - 1) / 30).coerceIn(0, (uiState.value.boxes.size - 1).coerceAtLeast(0))
        detailPokemonId.value = null
        optionsPokemonId.value = null
        selectedBoxIndex.value = boxIdx
        selectedBoxPokemonId.value = dexId
        activeTab.value = LivingDexTab.BOX_HELPER
    }

    fun jumpToNextIncompleteBox() {
        val boxes = uiState.value.boxes
        if (boxes.isEmpty()) return
        val current = selectedBoxIndex.value
        val nextIncomplete = boxes.drop(current + 1).firstOrNull { it.caughtCount < it.totalSlots }
            ?: boxes.firstOrNull { it.caughtCount < it.totalSlots }
        if (nextIncomplete != null) {
            selectedBoxIndex.value = nextIncomplete.boxIndex
            val firstUncaught = nextIncomplete.entries.firstOrNull { !it.isCaught }
                ?: nextIncomplete.entries.firstOrNull()
            if (firstUncaught != null) {
                selectedBoxPokemonId.value = firstUncaught.species.id
            }
        }
    }

    fun onDexPokemonTapped(entry: PokemonEntry) {
        if (quickCatchMode.value) {
            toggleCaught(entry.species.id)
        } else {
            detailPokemonId.value = entry.species.id
        }
    }

    fun onBoxSlotTapped(entry: PokemonEntry) {
        val wasAlreadySelected = selectedBoxPokemonId.value == entry.species.id
        selectedBoxPokemonId.value = entry.species.id
        if (quickCatchMode.value) {
            toggleCaught(entry.species.id)
        } else if (wasAlreadySelected) {
            detailPokemonId.value = entry.species.id
        }
    }

    fun onPokemonLongPressed(entry: PokemonEntry) {
        selectedBoxPokemonId.value = entry.species.id
        optionsPokemonId.value = entry.species.id
    }

    fun openDetails(dexId: Int) {
        optionsPokemonId.value = null
        detailPokemonId.value = dexId
    }

    fun openOptions(dexId: Int) {
        detailPokemonId.value = null
        optionsPokemonId.value = dexId
    }

    fun dismissDetails() {
        detailPokemonId.value = null
    }

    fun dismissOptions() {
        optionsPokemonId.value = null
    }

    fun toggleCaught(dexId: Int) {
        viewModelScope.launch {
            repository.toggleCaught(dexId)
        }
    }

    fun toggleTag(dexId: Int, tag: DexTag) {
        viewModelScope.launch {
            repository.toggleTag(dexId, tag)
        }
    }

    fun clearTags(dexId: Int) {
        viewModelScope.launch {
            repository.clearTags(dexId)
        }
    }

    fun setCurrentBoxCaught(caught: Boolean) {
        val box = uiState.value.currentBox ?: return
        val ids = box.entries.map { it.species.id }
        viewModelScope.launch {
            repository.setBoxCaught(ids, caught)
        }
    }

    companion object {
        fun provideFactory(
            repository: LivingDexRepository,
            themePreferences: ThemePreferences
        ): ViewModelProvider.Factory =
            viewModelFactory {
                initializer {
                    LivingDexViewModel(repository, themePreferences)
                }
            }
    }
}
