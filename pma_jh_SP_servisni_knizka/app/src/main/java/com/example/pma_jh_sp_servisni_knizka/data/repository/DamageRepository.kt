package com.example.pma_jh_sp_servisni_knizka.data.repository

import com.example.pma_jh_sp_servisni_knizka.data.PhotoStorage
import com.example.pma_jh_sp_servisni_knizka.data.dao.DamageRecordDao
import com.example.pma_jh_sp_servisni_knizka.data.entity.DamageRecord
import kotlinx.coroutines.flow.Flow

/**
 * Práce s poškozeními včetně mazání jejich fotek.
 */
class DamageRepository(
    private val damageDao: DamageRecordDao,
    private val photoStorage: PhotoStorage
) {

    fun getByCar(carId: Long): Flow<List<DamageRecord>> = damageDao.getByCar(carId)

    fun getDamage(id: Long): Flow<DamageRecord?> = damageDao.getById(id)

    suspend fun addDamage(damage: DamageRecord): Long = damageDao.insert(damage)

    suspend fun updateDamage(damage: DamageRecord) = damageDao.update(damage)

    /** Smaže poškození a až potom jeho fotku. */
    suspend fun deleteDamage(damage: DamageRecord) {
        damageDao.delete(damage)
        photoStorage.delete(damage.photoPath)
    }
}