package com.example.pma_jh_sp_servisni_knizka.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.pma_jh_sp_servisni_knizka.data.entity.Car
import kotlinx.coroutines.flow.Flow

/** Kolik údajů patří k autu, ukazuje se před smazáním. */
data class CarCounts(val items: Int, val records: Int, val damages: Int)

/**
 * Operace s tabulkou aut.
 */
@Dao
interface CarDao {

    /** Všechna auta podle názvu. NOCASE = nerozlišuje velká a malá písmena. */
    @Query("SELECT * FROM car ORDER BY name COLLATE NOCASE")
    fun getAll(): Flow<List<Car>>

    /** Jedno auto, null když neexistuje. :id se nahradí parametrem funkce. */
    @Query("SELECT * FROM car WHERE id = :id")
    fun getById(id: Long): Flow<Car?>

    /** Kolik JINÝCH aut má tuto SPZ. excludeId = auto, které se nepočítá (při úpravě). */
    @Query("SELECT COUNT(*) FROM car WHERE licensePlate = :plate AND id != :excludeId")
    suspend fun countByPlate(plate: String, excludeId: Long): Int

    /** Tři počty jedním dotazem. Názvy za AS odpovídají polím v CarCounts. */
    @Query(
        """
        SELECT
            (SELECT COUNT(*) FROM service_item WHERE carId = :carId) AS items,
            (SELECT COUNT(*) FROM service_record
                INNER JOIN service_item ON service_item.id = service_record.serviceItemId
                WHERE service_item.carId = :carId) AS records,
            (SELECT COUNT(*) FROM damage_record WHERE carId = :carId) AS damages
        """
    )
    suspend fun getCounts(carId: Long): CarCounts

    /**
     * Zvýší stav tachometru auta, kterému patří daná položka.
     * Podmínka na konci zajistí, že se nikdy nesníží.
     */
    @Query(
        """
        UPDATE car SET currentKm = :km
        WHERE id = (SELECT carId FROM service_item WHERE id = :itemId)
            AND currentKm < :km
        """
    )
    suspend fun raiseKm(itemId: Long, km: Int)

    /** Přidá auto a vrátí jeho nové ID. */
    @Insert
    suspend fun insert(car: Car): Long

    /** Upraví auto se stejným ID. */
    @Update
    suspend fun update(car: Car)

    /** Smaže auto, kaskádově i jeho položky, záznamy a poškození. */
    @Delete
    suspend fun delete(car: Car)
}