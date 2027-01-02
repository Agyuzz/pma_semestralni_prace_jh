package com.example.pma_jh_sp_servisni_knizka.ui.garage

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.pma_jh_sp_servisni_knizka.ServisniKnizkaApp
import com.example.pma_jh_sp_servisni_knizka.data.ActiveCarStore
import com.example.pma_jh_sp_servisni_knizka.data.entity.Car
import com.example.pma_jh_sp_servisni_knizka.data.repository.CarRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import com.example.pma_jh_sp_servisni_knizka.data.dao.CarCounts
import kotlinx.coroutines.launch

/** Jedna karta v seznamu: auto a informace, jestli je aktivní. */
data class CarListItem(val car: Car, val isActive: Boolean)

/**
 * Připravuje seznam aut pro Garáž.
 */
/**
 * Připravuje seznam aut pro Garáž.
 */
class GarageViewModel(
    private val carRepository: CarRepository,
    private val activeCarStore: ActiveCarStore
) : ViewModel() {

    /**
     * combine = spojí dva zdroje. Seznam se přepočítá, když se změní
     * auta v databázi NEBO aktivní auto. null = ještě se načítá.
     */
    val cars: StateFlow<List<CarListItem>?> =
        combine(carRepository.getCars(), activeCarStore.activeCarId) { cars, activeId ->
            cars.map { CarListItem(it, isActive = it.id == activeId) }
                // Aktivní první, ostatní zůstanou podle abecedy z databáze
                .sortedByDescending { it.isActive }
        }.stateIn(
            scope = viewModelScope,
            // Po odchodu z obrazovky ještě 5 s sleduje, aby otočení nenačítalo znovu
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null
        )

    /** Nastaví auto jako aktivní (F5). */
    fun setActive(car: Car) = activeCarStore.setActiveCar(car.id)

    /** Počty navázaných údajů pro potvrzení smazání. */
    suspend fun getCounts(car: Car): CarCounts = carRepository.getCounts(car.id)

    /** Smaže auto i vše, co k němu patří (F12). */
    fun delete(car: Car) {
        viewModelScope.launch { carRepository.deleteCar(car) }
    }

    companion object {
        /** Návod, jak ViewModel vytvořit. */
        val Factory = viewModelFactory {
            initializer {
                val container = (this[APPLICATION_KEY] as ServisniKnizkaApp).container
                GarageViewModel(container.carRepository, container.activeCarStore)
            }
        }
    }
}