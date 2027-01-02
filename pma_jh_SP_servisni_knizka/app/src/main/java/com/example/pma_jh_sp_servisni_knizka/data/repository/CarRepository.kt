package com.example.pma_jh_sp_servisni_knizka.data.repository

import com.example.pma_jh_sp_servisni_knizka.data.ActiveCarStore
import com.example.pma_jh_sp_servisni_knizka.data.PhotoStorage
import com.example.pma_jh_sp_servisni_knizka.data.dao.CarCounts
import com.example.pma_jh_sp_servisni_knizka.data.dao.CarDao
import com.example.pma_jh_sp_servisni_knizka.data.dao.DamageRecordDao
import com.example.pma_jh_sp_servisni_knizka.data.entity.Car
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

/**
 * Práce s auty včetně pravidel pro aktivní auto.
 * Obrazovky mluví s repository, ne přímo s databází.
 */
class CarRepository(
    private val carDao: CarDao,
    private val damageDao: DamageRecordDao,
    private val activeCarStore: ActiveCarStore,
    private val photoStorage: PhotoStorage
) {
    fun getCars(): Flow<List<Car>> = carDao.getAll()

    fun getCar(id: Long): Flow<Car?> = carDao.getById(id)

    /** Zjistí, jestli SPZ už má jiné auto. U nového auta je excludeId 0. */
    suspend fun isPlateTaken(plate: String, excludeId: Long = 0): Boolean =
        carDao.countByPlate(plate, excludeId) > 0

    /** Počty navázaných údajů pro potvrzení smazání. */
    suspend fun getCounts(carId: Long): CarCounts = carDao.getCounts(carId)

    /** Přidá auto. Pokud žádné není aktivní, rovnou ho aktivuje (F4). */
    suspend fun addCar(car: Car): Long {
        val id = carDao.insert(car)
        if (activeCarStore.activeCarId.value == null) {
            activeCarStore.setActiveCar(id)
        }
        return id
    }

    suspend fun updateCar(car: Car) = carDao.update(car)

    /** Smaže auto i všechny jeho fotky. Bylo-li aktivní, aktivuje první zbylé (F7). */
    suspend fun deleteCar(car: Car) {
        // Cesty si zapamatujeme předem, po smazání by už v databázi nebyly
        val damagePhotos = damageDao.getPhotoPaths(car.id)

        carDao.delete(car)

        photoStorage.delete(car.photoPath)
        damagePhotos.forEach { photoStorage.delete(it) }

        if (activeCarStore.activeCarId.value == car.id) {
            activateFirstCar()
        }
    }

    /** Při startu ověří, že uložené aktivní auto stále existuje (F2). */
    suspend fun validateActiveCar() {
        val id = activeCarStore.activeCarId.value ?: return // nic uloženého, konec
        if (carDao.getById(id).first() == null) {
            activateFirstCar()
        }
    }

    // Aktivuje první auto podle abecedy, nebo null, když žádné není
    private suspend fun activateFirstCar() {
        val firstCar = carDao.getAll().first().firstOrNull()
        activeCarStore.setActiveCar(firstCar?.id)
    }
}