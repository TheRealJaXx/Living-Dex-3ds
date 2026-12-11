package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.PokemonProgress

@Entity(tableName = "pokemon_progress")
data class PokemonProgressEntity(
    @PrimaryKey val dexId: Int,
    val isCaught: Boolean = false,
    val needToBreed: Boolean = false,
    val needToEvolve: Boolean = false,
    val needToTrade: Boolean = false,
    val isShinyHunt: Boolean = false,
    val isPriority: Boolean = false
) {
    fun toDomain(): PokemonProgress = PokemonProgress(
        dexId = dexId,
        isCaught = isCaught,
        needToBreed = needToBreed,
        needToEvolve = needToEvolve,
        needToTrade = needToTrade,
        isShinyHunt = isShinyHunt,
        isPriority = isPriority
    )

    companion object {
        fun fromDomain(progress: PokemonProgress): PokemonProgressEntity = PokemonProgressEntity(
            dexId = progress.dexId,
            isCaught = progress.isCaught,
            needToBreed = progress.needToBreed,
            needToEvolve = progress.needToEvolve,
            needToTrade = progress.needToTrade,
            isShinyHunt = progress.isShinyHunt,
            isPriority = progress.isPriority
        )
    }
}
