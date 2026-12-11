package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [PokemonProgressEntity::class],
    version = 1,
    exportSchema = false
)
abstract class LivingDexDatabase : RoomDatabase() {
    abstract fun pokemonProgressDao(): PokemonProgressDao

    companion object {
        @Volatile
        private var INSTANCE: LivingDexDatabase? = null

        fun getInstance(context: Context): LivingDexDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    LivingDexDatabase::class.java,
                    "living_dex.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
