package com.example.ui

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class SlotCaptureState {
    EMPTY,
    CAUGHT,
    SHINY;

    fun next(): SlotCaptureState = when (this) {
        EMPTY -> CAUGHT
        CAUGHT -> SHINY
        SHINY -> EMPTY
    }
}

data class DexSlotUi(
    val dexNumber: Int,
    val state: SlotCaptureState
)

data class LivingDexUiState(
    val slots: List<DexSlotUi> = defaultPreviewSlots()
) {
    val capturedCount: Int
        get() = slots.count { it.state != SlotCaptureState.EMPTY }

    val shinyCount: Int
        get() = slots.count { it.state == SlotCaptureState.SHINY }
}

private fun defaultPreviewSlots(): List<DexSlotUi> {
    val shinyIndices = setOf(3, 12, 24)
    val emptyIndices = setOf(7, 10, 14, 15, 19, 20, 22, 23, 27, 28, 29, 30)
    return (1..30).map { index ->
        val state = when (index) {
            in shinyIndices -> SlotCaptureState.SHINY
            in emptyIndices -> SlotCaptureState.EMPTY
            else -> SlotCaptureState.CAUGHT
        }
        DexSlotUi(dexNumber = index, state = state)
    }
}

class LivingDexViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(LivingDexUiState())
    val uiState: StateFlow<LivingDexUiState> = _uiState.asStateFlow()

    fun cycleSlot(dexNumber: Int) {
        _uiState.update { current ->
            current.copy(
                slots = current.slots.map { slot ->
                    if (slot.dexNumber == dexNumber) {
                        slot.copy(state = slot.state.next())
                    } else {
                        slot
                    }
                }
            )
        }
    }

    fun resetPreview() {
        _uiState.value = LivingDexUiState()
    }
}
