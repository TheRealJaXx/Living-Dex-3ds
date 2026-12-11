package com.example.data

import android.content.Context
import com.example.data.local.PokemonProgressDao
import com.example.data.local.PokemonProgressEntity
import com.example.model.DexTag
import com.example.model.GameCatchLocation
import com.example.model.PokemonEntry
import com.example.model.PokemonProgress
import com.example.model.PokemonSpecies
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.withContext

class LivingDexRepository(
    private val context: Context,
    private val dao: PokemonProgressDao
) {
    private val speciesFlow: Flow<List<PokemonSpecies>> = flow {
        emit(loadSpeciesCatalog())
    }

    fun observeEntries(): Flow<List<PokemonEntry>> {
        return combine(speciesFlow, dao.observeAllProgress()) { speciesList, progressList ->
            val progressMap = progressList.associateBy { it.dexId }
            speciesList.map { species ->
                val progress = progressMap[species.id]?.toDomain()
                    ?: PokemonProgress(dexId = species.id)
                PokemonEntry(species = species, progress = progress)
            }
        }
    }

    suspend fun toggleCaught(dexId: Int) {
        val current = dao.getProgressById(dexId) ?: PokemonProgressEntity(dexId = dexId)
        dao.upsertProgress(current.copy(isCaught = !current.isCaught))
    }

    suspend fun setCaught(dexId: Int, caught: Boolean) {
        val current = dao.getProgressById(dexId) ?: PokemonProgressEntity(dexId = dexId)
        dao.upsertProgress(current.copy(isCaught = caught))
    }

    suspend fun toggleTag(dexId: Int, tag: DexTag) {
        val current = dao.getProgressById(dexId) ?: PokemonProgressEntity(dexId = dexId)
        val updated = when (tag) {
            DexTag.NEED_TO_BREED -> current.copy(needToBreed = !current.needToBreed)
            DexTag.NEED_TO_EVOLVE -> current.copy(needToEvolve = !current.needToEvolve)
            DexTag.NEED_TO_TRADE -> current.copy(needToTrade = !current.needToTrade)
            DexTag.SHINY_HUNT -> current.copy(isShinyHunt = !current.isShinyHunt)
            DexTag.PRIORITY -> current.copy(isPriority = !current.isPriority)
        }
        dao.upsertProgress(updated)
    }

    suspend fun clearTags(dexId: Int) {
        val current = dao.getProgressById(dexId) ?: return
        dao.upsertProgress(
            current.copy(
                needToBreed = false,
                needToEvolve = false,
                needToTrade = false,
                isShinyHunt = false,
                isPriority = false
            )
        )
    }

    suspend fun setBoxCaught(dexIds: List<Int>, caught: Boolean) {
        val updates = dexIds.map { id ->
            val current = dao.getProgressById(id) ?: PokemonProgressEntity(dexId = id)
            current.copy(isCaught = caught)
        }
        dao.upsertAll(updates)
    }

    private suspend fun loadSpeciesCatalog(): List<PokemonSpecies> = withContext(Dispatchers.IO) {
        context.assets.open("pokedex_gen1_7.tsv").bufferedReader().useLines { lines ->
            lines.mapNotNull { line ->
                val trimmed = line.trim()
                if (trimmed.isEmpty()) return@mapNotNull null
                val parts = trimmed.split("|")
                if (parts.size < 6) return@mapNotNull null

                val id = parts[0].toIntOrNull() ?: return@mapNotNull null
                val name = parts[1]
                val generation = parts[2].toIntOrNull() ?: 1
                val types = parts[3].split(",").map { it.trim() }.filter { it.isNotEmpty() }
                val evolution = parts[4]
                val locations = parts[5].split(";").mapNotNull { segment ->
                    val clean = segment.trim()
                    if (clean.isEmpty()) return@mapNotNull null
                    val idx = clean.indexOf(":")
                    if (idx > 0) {
                        GameCatchLocation(
                            games = clean.substring(0, idx).trim(),
                            location = clean.substring(idx + 1).trim()
                        )
                    } else {
                        GameCatchLocation(games = "All Gen 1–7", location = clean)
                    }
                }
                PokemonSpecies(
                    id = id,
                    name = name,
                    generation = generation,
                    types = types,
                    evolutionSteps = evolution,
                    catchLocations = locations
                )
            }.toList()
        }
    }
}
