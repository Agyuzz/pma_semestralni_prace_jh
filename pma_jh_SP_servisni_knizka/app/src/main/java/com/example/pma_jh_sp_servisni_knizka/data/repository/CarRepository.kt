package com.example.pma_jh_sp_servisni_knizka.data.repository

import com.example.pma_jh_sp_servisni_knizka.data.ActiveCarStore
import com.example.pma_jh_sp_servisni_knizka.data.dao.CarDao
import com.example.pma_jh_sp_servisni_knizka.data.entity.Car
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import com.example.pma_jh_sp_servisni_knizka.data.dao.CarCounts

/**
 * Práce s auty včetně pravidel pro aktivní auto.
 * Obrazovky mluví s repository, ne přímo s databází.
 */
class CarRepository(
    private val carDao: CarDao,
    private val activeCarStore: ActiveCarStore
) {
    fun getCars(): Flow<List<Car>> = carDao.getAll()

    fun getCar(id: Long): Flow<Car?> = carDao.getById(id)

    /** Zjistí, jestli SPZ už má jiné auto. U nového auta je excludeId 0. */
    suspend fun isPlateTaken(plate: String, excludeId: Long = 0): Boolean =
        carDao.countByPlate(plate, excludeId) > 0

    /** Přidá auto. Pokud žádné není aktivní, rovnou ho aktivuje (F4). */
    suspend fun addCar(car: Car): Long {
        val id = carDao.insert(car)
        if (activeCarStore.activeCarId.value == null) {
            activeCarStore.setActiveCar(id)
        }
        return id
    }

    suspend fun updateCar(car: Car) = carDao.update(car)

    /** Smaže auto. Bylo-li aktivní, aktivuje první zbylé (F7). */
    suspend fun deleteCar(car: Car) {
        carDao.delete(car)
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
    //first() = vezmi z flow aktuální hodnoty a dál nesleduj
    private suspend fun activateFirstCar() {
        val firstCar = carDao.getAll().first().firstOrNull()
        activeCarStore.setActiveCar(firstCar?.id)
    }

    /** Počty navázaných údajů pro potvrzení smazání. */
    suspend fun getCounts(carId: Long): CarCounts = carDao.getCounts(carId)
}