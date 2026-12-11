package com.example.model

enum class DexTag {
    NEED_TO_BREED,
    NEED_TO_EVOLVE,
    NEED_TO_TRADE,
    SHINY_HUNT,
    PRIORITY
}

enum class DexFilterStatus {
    ALL,
    CAUGHT,
    MISSING,
    NEED_TO_BREED,
    NEED_TO_EVOLVE,
    NEED_TO_TRADE,
    SHINY_HUNT,
    PRIORITY
}

data class GameCatchLocation(
    val games: String,
    val location: String
)

data class PokemonSpecies(
    val id: Int,
    val name: String,
    val generation: Int,
    val types: List<String>,
    val evolutionSteps: String,
    val catchLocations: List<GameCatchLocation>
) {
    val formattedNumber: String
        get() = "#${id.toString().padStart(3, '0')}"

    val spriteUrl: String
        get() = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/$id.png"

    val shinySpriteUrl: String
        get() = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/shiny/$id.png"
}

data class PokemonProgress(
    val dexId: Int,
    val isCaught: Boolean = false,
    val needToBreed: Boolean = false,
    val needToEvolve: Boolean = false,
    val needToTrade: Boolean = false,
    val isShinyHunt: Boolean = false,
    val isPriority: Boolean = false
) {
    val hasActiveTags: Boolean
        get() = needToBreed || needToEvolve || needToTrade || isShinyHunt || isPriority
}

data class PokemonEntry(
    val species: PokemonSpecies,
    val progress: PokemonProgress
) {
    val isCaught: Boolean
        get() = progress.isCaught

    val boxIndex: Int
        get() = (species.id - 1) / 30
}

data class DexBoxInfo(
    val boxIndex: Int,
    val boxNumber: Int,
    val startDex: Int,
    val endDex: Int,
    val entries: List<PokemonEntry>
) {
    val titleRange: String
        get() = "${startDex.toString().padStart(3, '0')}-${endDex.toString().padStart(3, '0')}"

    val caughtCount: Int
        get() = entries.count { it.isCaught }

    val totalSlots: Int
        get() = entries.size
}
