package com.example.pma_jh_sp_servisni_knizka.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.pma_jh_sp_servisni_knizka.data.entity.DamageRecord
import kotlinx.coroutines.flow.Flow

/**
 * Operace s tabulkou poškození.
 */
@Dao
interface DamageRecordDao {

    /** Poškození jednoho auta od nejnovějšího, při stejném datu rozhodne vyšší ID. */
    @Query("SELECT * FROM damage_record WHERE carId = :carId ORDER BY date DESC, id DESC")
    fun getByCar(carId: Long): Flow<List<DamageRecord>>

    /** Jedno poškození, null když neexistuje. */
    @Query("SELECT * FROM damage_record WHERE id = :id")
    fun getById(id: Long): Flow<DamageRecord?>

    /** Přidá poškození a vrátí jeho nové ID. */
    @Insert
    suspend fun insert(damage: DamageRecord): Long

    /** Upraví poškození se stejným ID. */
    @Update
    suspend fun update(damage: DamageRecord)

    /** Smaže poškození. Soubor s fotkou se maže zvlášť, to přidáme ve fázi 4. */
    @Delete
    suspend fun delete(damage: DamageRecord)
    /** Cesty ke všem fotkám poškození jednoho auta. */
    @Query("SELECT photoPath FROM damage_record WHERE carId = :carId AND photoPath IS NOT NULL")
    suspend fun getPhotoPaths(carId: Long): List<String>
}