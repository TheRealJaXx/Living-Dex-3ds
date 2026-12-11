package com.example.data

import android.content.Context
import com.example.ui.theme.PokemonThemePreset

class ThemePreferences(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadTheme(): PokemonThemePreset {
        return PokemonThemePreset.fromId(prefs.getString(KEY_THEME_ID, null))
    }

    fun saveTheme(preset: PokemonThemePreset) {
        prefs.edit().putString(KEY_THEME_ID, preset.id).apply()
    }

    fun isOnboardingTipDismissed(): Boolean {
        return prefs.getBoolean(KEY_TIP_DISMISSED, false)
    }

    fun dismissOnboardingTip() {
        prefs.edit().putBoolean(KEY_TIP_DISMISSED, true).apply()
    }

    companion object {
        private const val PREFS_NAME = "living_dex_prefs"
        private const val KEY_THEME_ID = "pokemon_theme_id"
        private const val KEY_TIP_DISMISSED = "onboarding_tip_dismissed"
    }
}
