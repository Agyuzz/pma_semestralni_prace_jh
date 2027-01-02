package com.example.pma_jh_sp_servisni_knizka

import android.content.Context
import androidx.room.Room
import com.example.pma_jh_sp_servisni_knizka.data.ActiveCarStore
import com.example.pma_jh_sp_servisni_knizka.data.PhotoStorage
import com.example.pma_jh_sp_servisni_knizka.data.db.AppDatabase
import com.example.pma_jh_sp_servisni_knizka.data.repository.CarRepository
import com.example.pma_jh_sp_servisni_knizka.data.repository.DamageRepository
import com.example.pma_jh_sp_servisni_knizka.data.repository.ServiceRepository

/**
 * Vytváří sdílené objekty na jednom místě, každý existuje jen jednou.
 * Na pořadí záleží: co se používá níž, musí být vytvořené výš.
 */
class AppContainer(context: Context) {

    /** Databáze, na disku jako soubor servisni_knizka.db. */
    val database: AppDatabase = Room.databaseBuilder(
        context,
        AppDatabase::class.java,
        "servisni_knizka.db"
    ).build()

    val activeCarStore = ActiveCarStore(context)

    val photoStorage = PhotoStorage(context)

    val carRepository = CarRepository(
        database.carDao(),
        database.damageRecordDao(),
        activeCarStore,
        photoStorage
    )

    val damageRepository = DamageRepository(database.damageRecordDao(), photoStorage)

    val serviceRepository = ServiceRepository(database)
}