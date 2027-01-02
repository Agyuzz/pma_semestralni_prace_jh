package com.example.pma_jh_sp_servisni_knizka.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.pma_jh_sp_servisni_knizka.data.entity.Car
import kotlinx.coroutines.flow.Flow

/**
 * Operace s tabulkou aut.
 */
@Dao
interface CarDao {

    /** Všechna auta podle názvu. NOCASE = nerozlišuje velká a malá písmena. */
    @Query("SELECT * FROM car ORDER BY name COLLATE NOCASE")
    fun getAll(): Flow<List<Car>> //flow je živý výsledek - při změně tabulky sám pošle nová data a seznam na obrazovce se obnoví

    /** Jedno auto, null když neexistuje. :id se nahradí parametrem funkce. */
    @Query("SELECT * FROM car WHERE id = :id")
    fun getById(id: Long): Flow<Car?>

    /** Přidá auto a vrátí jeho nové ID. */
    @Insert
    suspend fun insert(car: Car): Long
    //suspend - funkce běží na pozadí a nezasekne aplikaci

    /** Upraví auto se stejným ID. */
    @Update
    suspend fun update(car: Car)

    /** Smaže auto, kaskádově i jeho položky, záznamy a poškození. */
    @Delete
    suspend fun delete(car: Car)

    /** Kolik JINÝCH aut má tuto SPZ. excludeId = auto, které se nepočítá (při úpravě). */
    @Query("SELECT COUNT(*) FROM car WHERE licensePlate = :plate AND id != :excludeId")
    suspend fun countByPlate(plate: String, excludeId: Long): Int
}