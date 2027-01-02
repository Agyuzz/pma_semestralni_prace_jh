package com.example.pma_jh_sp_servisni_knizka.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.pma_jh_sp_servisni_knizka.data.entity.ServiceRecord
import kotlinx.coroutines.flow.Flow

/**
 * Operace s tabulkou servisních záznamů.
 */
@Dao
interface ServiceRecordDao {

    /**
     * Historie servisu jednoho auta od nejnovějšího.
     * Záznam nezná auto přímo, proto se přes JOIN připojí jeho položka.
     */
    @Query(
        """
        SELECT service_record.* FROM service_record
        INNER JOIN service_item ON service_item.id = service_record.serviceItemId
        WHERE service_item.carId = :carId
        ORDER BY service_record.date DESC, service_record.km DESC, service_record.id DESC
        """
    )
    fun getByCar(carId: Long): Flow<List<ServiceRecord>>

    /** Jeden záznam, null když neexistuje. */
    @Query("SELECT * FROM service_record WHERE id = :id")
    fun getById(id: Long): Flow<ServiceRecord?>

    /** Kolik záznamů má jedna položka, ukazuje se před smazáním. */
    @Query("SELECT COUNT(*) FROM service_record WHERE serviceItemId = :itemId")
    suspend fun countByItem(itemId: Long): Int

    /** Přidá záznam a vrátí jeho nové ID. */
    @Insert
    suspend fun insert(record: ServiceRecord): Long

    @Update
    suspend fun update(record: ServiceRecord)

    @Delete
    suspend fun delete(record: ServiceRecord)
}