package com.example.pma_jh_sp_servisni_knizka.data.repository

import androidx.room.withTransaction
import com.example.pma_jh_sp_servisni_knizka.data.db.AppDatabase
import com.example.pma_jh_sp_servisni_knizka.data.entity.ServiceItem
import com.example.pma_jh_sp_servisni_knizka.data.entity.ServiceRecord
import com.example.pma_jh_sp_servisni_knizka.domain.ServiceCalculator
import com.example.pma_jh_sp_servisni_knizka.domain.model.ServiceItemStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import java.time.LocalDate

/**
 * Práce se servisem: sledované položky, jejich záznamy a termíny.
 * Dostává celou databázi, protože potřebuje spouštět transakce.
 */
class ServiceRepository(private val database: AppDatabase) {

    private val carDao = database.carDao()
    private val itemDao = database.serviceItemDao()
    private val recordDao = database.serviceRecordDao()

    // ---------- Sledované položky ----------

    fun getItems(carId: Long): Flow<List<ServiceItem>> = itemDao.getByCar(carId)

    fun getItem(id: Long): Flow<ServiceItem?> = itemDao.getById(id)

    /**
     * Položky auta s vypočítaným stavem, nejnaléhavější první.
     * Přepočítá se při změně tachometru, položek i záznamů.
     */
    fun getItemStatuses(carId: Long): Flow<List<ServiceItemStatus>> =
        combine(
            carDao.getById(carId),
            itemDao.getByCar(carId),
            recordDao.getByCar(carId)
        ) { car, items, records ->
            if (car == null) return@combine emptyList()

            // Rozdělí záznamy podle položky: ID položky -> její záznamy
            val recordsByItem = records.groupBy { it.serviceItemId }
            val today = LocalDate.now()

            items
                .map { item ->
                    ServiceCalculator.calculate(
                        item = item,
                        records = recordsByItem[item.id].orEmpty(),
                        currentKm = car.currentKm,
                        today = today
                    )
                }
                // Nejdřív podle stavu, ve stejném stavu podle spotřebovaného intervalu
                .sortedWith(
                    compareBy<ServiceItemStatus> { it.state }.thenByDescending { it.usage }
                )
        }

    /**
     * Zjistí, jestli auto už má položku s tímto názvem.
     * ignoreCase = "Olej" a "olej" je totéž. excludeId = upravovaná položka.
     */
    suspend fun isItemNameTaken(carId: Long, name: String, excludeId: Long): Boolean =
        itemDao.getByCar(carId).first().any {
            it.id != excludeId && it.name.equals(name, ignoreCase = true)
        }

    suspend fun countRecords(itemId: Long): Int = recordDao.countByItem(itemId)

    suspend fun addItem(item: ServiceItem): Long = itemDao.insert(item)

    suspend fun updateItem(item: ServiceItem) = itemDao.update(item)

    /** Smaže položku, její záznamy smaže databáze sama (CASCADE). */
    suspend fun deleteItem(item: ServiceItem) = itemDao.delete(item)

    // ---------- Servisní záznamy ----------

    fun getRecords(carId: Long): Flow<List<ServiceRecord>> = recordDao.getByCar(carId)

    fun getRecord(id: Long): Flow<ServiceRecord?> = recordDao.getById(id)

    /**
     * Uloží záznam a případně zvýší tachometr auta (F29).
     * Transakce = buď se povede obojí, nebo se neuloží nic.
     */
    suspend fun saveRecord(record: ServiceRecord) {
        database.withTransaction {
            if (record.id == 0L) recordDao.insert(record) else recordDao.update(record)
            carDao.raiseKm(record.serviceItemId, record.km)
        }
    }

    /** Smaže záznam. Tachometr auta zůstane, jak je (F30). */
    suspend fun deleteRecord(record: ServiceRecord) = recordDao.delete(record)
}