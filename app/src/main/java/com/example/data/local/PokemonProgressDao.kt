package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PokemonProgressDao {
    @Query("SELECT * FROM pokemon_progress")
    fun observeAllProgress(): Flow<List<PokemonProgressEntity>>

    @Query("SELECT * FROM pokemon_progress WHERE dexId = :dexId LIMIT 1")
    suspend fun getProgressById(dexId: Int): PokemonProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(entity: PokemonProgressEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entities: List<PokemonProgressEntity>)
}
