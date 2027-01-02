package com.example.pma_jh_sp_servisni_knizka.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.pma_jh_sp_servisni_knizka.data.entity.ServiceItem
import kotlinx.coroutines.flow.Flow

/**
 * Operace s tabulkou sledovaných položek.
 */
@Dao
interface ServiceItemDao {

    /** Položky jednoho auta podle názvu. */
    @Query("SELECT * FROM service_item WHERE carId = :carId ORDER BY name COLLATE NOCASE")
    fun getByCar(carId: Long): Flow<List<ServiceItem>>

    /** Jedna položka, null když neexistuje. */
    @Query("SELECT * FROM service_item WHERE id = :id")
    fun getById(id: Long): Flow<ServiceItem?>

    /** Přidá položku a vrátí její nové ID. */
    @Insert
    suspend fun insert(item: ServiceItem): Long

    @Update
    suspend fun update(item: ServiceItem)

    /** Smaže položku, kaskádově i její záznamy. */
    @Delete
    suspend fun delete(item: ServiceItem)
}