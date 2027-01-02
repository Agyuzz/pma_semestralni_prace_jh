package com.example.pma_jh_sp_servisni_knizka

import android.content.Context
import androidx.room.Room
import com.example.pma_jh_sp_servisni_knizka.data.ActiveCarStore
import com.example.pma_jh_sp_servisni_knizka.data.db.AppDatabase
import com.example.pma_jh_sp_servisni_knizka.data.repository.CarRepository

/**
 * Vytváří sdílené objekty na jednom místě, každý existuje jen jednou.
 */
class AppContainer(context: Context) {

    /** Databáze, na disku jako soubor servisni_knizka.db. */
    val database: AppDatabase = Room.databaseBuilder(
        context,
        AppDatabase::class.java,
        "servisni_knizka.db"
    ).build()

    val activeCarStore = ActiveCarStore(context)

    val carRepository = CarRepository(database.carDao(), activeCarStore)
}