package com.example.ui.theme

import androidx.compose.ui.graphics.Color

enum class PokemonThemePreset(
    val id: String,
    val isDark: Boolean
) {
    FOREST("forest", isDark = true),
    SKY("sky", isDark = false),
    SEAFLOOR("seafloor", isDark = true),
    VOLCANO("volcano", isDark = true),
    STARS("stars", isDark = true),
    POKECENTER("pokecenter", isDark = false),
    TILES("tiles", isDark = false),
    CAVE("cave", isDark = true);

    companion object {
        fun fromId(id: String?): PokemonThemePreset = when (id) {
            "pokedex_classic", "tiles" -> TILES
            "great_ball", "sky" -> SKY
            "ultra_ball", "volcano" -> VOLCANO
            "master_ball", "stars" -> STARS
            "emerald_hoenn", "forest" -> FOREST
            "premier_ball", "pokecenter" -> POKECENTER
            "seafloor" -> SEAFLOOR
            "cave" -> CAVE
            else -> FOREST
        }
    }
}

data class PokemonThemePalette(
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val secondary: Color,
    val onSecondary: Color,
    val secondaryContainer: Color,
    val onSecondaryContainer: Color,
    val tertiary: Color,
    val onTertiary: Color,
    val tertiaryContainer: Color,
    val onTertiaryContainer: Color,
    val background: Color,
    val onBackground: Color,
    val surface: Color,
    val onSurface: Color,
    val surfaceVariant: Color,
    val onSurfaceVariant: Color,
    val outline: Color,
    // Authentic PC Box Wallpaper colors
    val boxSkyTop: Color,
    val boxSkyBottom: Color,
    val boxTileA: Color,
    val boxTileB: Color,
    val boxAccentA: Color,
    val boxAccentB: Color,
    val frameOuter: Color,
    val frameBevel: Color,
    val bannerBg: Color,
    val bannerText: Color
)

fun PokemonThemePreset.palette(): PokemonThemePalette = when (this) {
    PokemonThemePreset.FOREST -> PokemonThemePalette(
        primary = Color(0xFF34A853),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFF1B4326),
        onPrimaryContainer = Color(0xFFB7F4C6),
        secondary = Color(0xFFF59E0B),
        onSecondary = Color(0xFF2B1B00),
        secondaryContainer = Color(0xFF3E2D0B),
        onSecondaryContainer = Color(0xFFFFE49E),
        tertiary = Color(0xFF38BDF8),
        onTertiary = Color(0xFF042638),
        tertiaryContainer = Color(0xFF10374D),
        onTertiaryContainer = Color(0xFFC2EBFF),
        background = Color(0xFF132217),
        onBackground = Color(0xFFF3F6E8),
        surface = Color(0xFF1B2E20),
        onSurface = Color(0xFFF3F6E8),
        surfaceVariant = Color(0xFF253F2C),
        onSurfaceVariant = Color(0xFFB8CEB9),
        outline = Color(0xFF4C7254),
        boxSkyTop = Color(0xFF285936),
        boxSkyBottom = Color(0xFF3A7D44),
        boxTileA = Color(0xFF4E9A51),
        boxTileB = Color(0xFF428A47),
        boxAccentA = Color(0xFF7AD66E),
        boxAccentB = Color(0xFF1F4728),
        frameOuter = Color(0xFF0C170F),
        frameBevel = Color(0xFF78A87E),
        bannerBg = Color(0xFFF8F4DC),
        bannerText = Color(0xFF243828)
    )

    PokemonThemePreset.SKY -> PokemonThemePalette(
        primary = Color(0xFF1D75D8),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFD6E9FF),
        onPrimaryContainer = Color(0xFF0A3264),
        secondary = Color(0xFFE03E3E),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFFFDCDC),
        onSecondaryContainer = Color(0xFF6B1313),
        tertiary = Color(0xFFD97706),
        onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFFEF3C7),
        onTertiaryContainer = Color(0xFF6B3900),
        background = Color(0xFFDFEEFF),
        onBackground = Color(0xFF18293D),
        surface = Color(0xFFF8FBFF),
        onSurface = Color(0xFF18293D),
        surfaceVariant = Color(0xFFD2E4F8),
        onSurfaceVariant = Color(0xFF3B5675),
        outline = Color(0xFF5D83AE),
        boxSkyTop = Color(0xFF5BB2F5),
        boxSkyBottom = Color(0xFF9AD5FF),
        boxTileA = Color(0xFF83C7FA),
        boxTileB = Color(0xFF72BBF5),
        boxAccentA = Color(0xFFFFFFFF),
        boxAccentB = Color(0xFF398CE0),
        frameOuter = Color(0xFF213B5C),
        frameBevel = Color(0xFFFFFFFF),
        bannerBg = Color(0xFFFFFFFF),
        bannerText = Color(0xFF183457)
    )

    PokemonThemePreset.SEAFLOOR -> PokemonThemePalette(
        primary = Color(0xFF14B8A6),
        onPrimary = Color(0xFF042622),
        primaryContainer = Color(0xFF0C3F3B),
        onPrimaryContainer = Color(0xFFA7F3EB),
        secondary = Color(0xFFFF6B6B),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFF4A1B1E),
        onSecondaryContainer = Color(0xFFFFD8D8),
        tertiary = Color(0xFFFACC15),
        onTertiary = Color(0xFF2B2200),
        tertiaryContainer = Color(0xFF423508),
        onTertiaryContainer = Color(0xFFFFF0A6),
        background = Color(0xFF091B26),
        onBackground = Color(0xFFEAF7FA),
        surface = Color(0xFF102A38),
        onSurface = Color(0xFFEAF7FA),
        surfaceVariant = Color(0xFF183B4D),
        onSurfaceVariant = Color(0xFF9BC6D4),
        outline = Color(0xFF2E6A82),
        boxSkyTop = Color(0xFF0D4463),
        boxSkyBottom = Color(0xFF166B8C),
        boxTileA = Color(0xFF197B9C),
        boxTileB = Color(0xFF146B8A),
        boxAccentA = Color(0xFF7BE8F0),
        boxAccentB = Color(0xFF0A324A),
        frameOuter = Color(0xFF051017),
        frameBevel = Color(0xFF4CAEC7),
        bannerBg = Color(0xFFE8FAFC),
        bannerText = Color(0xFF0B3042)
    )

    PokemonThemePreset.VOLCANO -> PokemonThemePalette(
        primary = Color(0xFFEF4444),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFF521614),
        onPrimaryContainer = Color(0xFFFFDAD6),
        secondary = Color(0xFFF59E0B),
        onSecondary = Color(0xFF2B1B00),
        secondaryContainer = Color(0xFF472B06),
        onSecondaryContainer = Color(0xFFFFE3A3),
        tertiary = Color(0xFF38BDF8),
        onTertiary = Color(0xFF042638),
        tertiaryContainer = Color(0xFF10374D),
        onTertiaryContainer = Color(0xFFC2EBFF),
        background = Color(0xFF191010),
        onBackground = Color(0xFFFAF0EB),
        surface = Color(0xFF261717),
        onSurface = Color(0xFFFAF0EB),
        surfaceVariant = Color(0xFF382220),
        onSurfaceVariant = Color(0xFFD4B2AA),
        outline = Color(0xFF6B3A35),
        boxSkyTop = Color(0xFF3D1D1A),
        boxSkyBottom = Color(0xFF6B281B),
        boxTileA = Color(0xFF4D231E),
        boxTileB = Color(0xFF401C18),
        boxAccentA = Color(0xFFFF8C24),
        boxAccentB = Color(0xFF24100E),
        frameOuter = Color(0xFF0F0808),
        frameBevel = Color(0xFFCC644A),
        bannerBg = Color(0xFFFFF1E6),
        bannerText = Color(0xFF421914)
    )

    PokemonThemePreset.STARS -> PokemonThemePalette(
        primary = Color(0xFFFACC15),
        onPrimary = Color(0xFF1E1700),
        primaryContainer = Color(0xFF453606),
        onPrimaryContainer = Color(0xFFFFF0A3),
        secondary = Color(0xFFC084FC),
        onSecondary = Color(0xFF260942),
        secondaryContainer = Color(0xFF3D1966),
        onSecondaryContainer = Color(0xFFF0DCFF),
        tertiary = Color(0xFF38BDF8),
        onTertiary = Color(0xFF042638),
        tertiaryContainer = Color(0xFF10374D),
        onTertiaryContainer = Color(0xFFC2EBFF),
        background = Color(0xFF0C0E1E),
        onBackground = Color(0xFFF5F4FF),
        surface = Color(0xFF161933),
        onSurface = Color(0xFFF5F4FF),
        surfaceVariant = Color(0xFF23274C),
        onSurfaceVariant = Color(0xFFB5B7DF),
        outline = Color(0xFF484E8A),
        boxSkyTop = Color(0xFF14183B),
        boxSkyBottom = Color(0xFF262D66),
        boxTileA = Color(0xFF1E2454),
        boxTileB = Color(0xFF191F47),
        boxAccentA = Color(0xFFFFEE88),
        boxAccentB = Color(0xFF7B6DF2),
        frameOuter = Color(0xFF060712),
        frameBevel = Color(0xFF7B82C9),
        bannerBg = Color(0xFFF5F3FF),
        bannerText = Color(0xFF1A1E47)
    )

    PokemonThemePreset.POKECENTER -> PokemonThemePalette(
        primary = Color(0xFFDC2626),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFFEE2E2),
        onPrimaryContainer = Color(0xFF7F1D1D),
        secondary = Color(0xFF10B981),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFD1FAE5),
        onSecondaryContainer = Color(0xFF064E3B),
        tertiary = Color(0xFF0284C7),
        onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFE0F2FE),
        onTertiaryContainer = Color(0xFF0C4A6E),
        background = Color(0xFFF1EBEB),
        onBackground = Color(0xFF221B1B),
        surface = Color(0xFFFFFBFB),
        onSurface = Color(0xFF221B1B),
        surfaceVariant = Color(0xFFE7DCDC),
        onSurfaceVariant = Color(0xFF5D4D4D),
        outline = Color(0xFFB59A9A),
        boxSkyTop = Color(0xFFFAF2F2),
        boxSkyBottom = Color(0xFFF2E2E2),
        boxTileA = Color(0xFFF8ECEC),
        boxTileB = Color(0xFFEFDDDD),
        boxAccentA = Color(0xFFDC2626),
        boxAccentB = Color(0xFFD6BABA),
        frameOuter = Color(0xFF4A2525),
        frameBevel = Color(0xFFFFFFFF),
        bannerBg = Color(0xFFDC2626),
        bannerText = Color(0xFFFFFFFF)
    )

    PokemonThemePreset.TILES -> PokemonThemePalette(
        primary = Color(0xFFCC2936),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFFDE0E2),
        onPrimaryContainer = Color(0xFF6B1018),
        secondary = Color(0xFF2A9D8F),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFD5F2EE),
        onSecondaryContainer = Color(0xFF0D443D),
        tertiary = Color(0xFFD97706),
        onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFFEF3C7),
        onTertiaryContainer = Color(0xFF6B3900),
        background = Color(0xFFEAE8D8),
        onBackground = Color(0xFF22241C),
        surface = Color(0xFFF7F5EA),
        onSurface = Color(0xFF22241C),
        surfaceVariant = Color(0xFFDDD9C4),
        onSurfaceVariant = Color(0xFF575544),
        outline = Color(0xFF8C8972),
        boxSkyTop = Color(0xFFD5E6D0),
        boxSkyBottom = Color(0xFFC2DAC0),
        boxTileA = Color(0xFFD1E3CD),
        boxTileB = Color(0xFFBBD3B8),
        boxAccentA = Color(0xFF4B8A5B),
        boxAccentB = Color(0xFF8DB58E),
        frameOuter = Color(0xFF2C332B),
        frameBevel = Color(0xFFFAF9F2),
        bannerBg = Color(0xFFFDFBF0),
        bannerText = Color(0xFF253628)
    )

    PokemonThemePreset.CAVE -> PokemonThemePalette(
        primary = Color(0xFF38BDF8),
        onPrimary = Color(0xFF042638),
        primaryContainer = Color(0xFF11394F),
        onPrimaryContainer = Color(0xFFC7ECFF),
        secondary = Color(0xFFA78BFA),
        onSecondary = Color(0xFF1F1242),
        secondaryContainer = Color(0xFF332166),
        onSecondaryContainer = Color(0xFFE8DDFF),
        tertiary = Color(0xFFFBBF24),
        onTertiary = Color(0xFF2D1E00),
        tertiaryContainer = Color(0xFF423009),
        onTertiaryContainer = Color(0xFFFFE7A3),
        background = Color(0xFF14151D),
        onBackground = Color(0xFFECEDF5),
        surface = Color(0xFF1E202B),
        onSurface = Color(0xFFECEDF5),
        surfaceVariant = Color(0xFF2A2D3D),
        onSurfaceVariant = Color(0xFFAAB0C7),
        outline = Color(0xFF4D526E),
        boxSkyTop = Color(0xFF2B2C3B),
        boxSkyBottom = Color(0xFF3F4154),
        boxTileA = Color(0xFF4B4D61),
        boxTileB = Color(0xFF3E4052),
        boxAccentA = Color(0xFF67E8F9),
        boxAccentB = Color(0xFF222430),
        frameOuter = Color(0xFF0A0B10),
        frameBevel = Color(0xFF7B809E),
        bannerBg = Color(0xFFE9EBF5),
        bannerText = Color(0xFF1F2130)
    )
}

val TagBreedColor = Color(0xFFF472B6)
val TagEvolveColor = Color(0xFF60A5FA)
val TagTradeColor = Color(0xFFC084FC)
val TagShinyColor = Color(0xFFFBBF24)
val TagPriorityColor = Color(0xFFFF7849)

fun pokemonTypeColor(type: String): Color = when (type.lowercase()) {
    "grass" -> Color(0xFF4ADE80)
    "poison" -> Color(0xFFC084FC)
    "fire" -> Color(0xFFFB7185)
    "flying" -> Color(0xFF7DD3FC)
    "water" -> Color(0xFF38BDF8)
    "bug" -> Color(0xFFA3E635)
    "normal" -> Color(0xFF94A3B8)
    "electric" -> Color(0xFFFACC15)
    "ground" -> Color(0xFFD97706)
    "fighting" -> Color(0xFFF87171)
    "psychic" -> Color(0xFFF472B6)
    "rock" -> Color(0xFFB49A67)
    "steel" -> Color(0xFF64748B)
    "ice" -> Color(0xFF22D3EE)
    "ghost" -> Color(0xFF818CF8)
    "dragon" -> Color(0xFF6366F1)
    "dark" -> Color(0xFF9CA3AF)
    "fairy" -> Color(0xFFF9A8D4)
    else -> Color(0xFF94A3B8)
}
