package com.example.vanocni_aplikace.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

// Seznam tabulek a verze databáze.
// version = 1: při každé změně struktury tabulek by se číslo zvýšilo.
// exportSchema = false: nebudeme ukládat soubor se schématem (zbytečné pro školní projekt).
@Database(
    entities = [PlayerEntity::class, ScoreEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    // "Brána" k dotazům na hráče. Implementaci vygeneruje Room.
    abstract fun playerDao(): PlayerDao
    // "Brána" k dotazům na výsledky
    abstract fun scoreDao(): ScoreDao

    companion object {
        // @Volatile = změna instance je hned vidět ve všech vláknech.
        @Volatile
        private var INSTANCE: AppDatabase? = null

        // Singleton: celá aplikace používá JEDNU databázi.
        // Vytváření více instancí by bylo pomalé a mohlo by dělat chyby.
        fun getInstance(context: Context): AppDatabase {
            // Když už existuje, vrať ji. Jinak ji vytvoř (synchronized = jen jedno vlákno naráz).
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "vanoce.db"            // jméno souboru databáze v telefonu
                ).build().also { INSTANCE = it }
            }
        }
    }
}