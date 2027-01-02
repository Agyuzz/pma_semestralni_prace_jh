package com.example.pma_jh_sp_servisni_knizka.ui.damage

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.pma_jh_sp_servisni_knizka.ServisniKnizkaApp
import com.example.pma_jh_sp_servisni_knizka.data.ActiveCarStore
import com.example.pma_jh_sp_servisni_knizka.data.entity.DamageRecord
import com.example.pma_jh_sp_servisni_knizka.data.repository.CarRepository
import com.example.pma_jh_sp_servisni_knizka.data.repository.DamageRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn

/** Všechny stavy, ve kterých může obrazovka být. Vždy platí právě jeden. */
sealed interface DamageUiState {
    data object Loading : DamageUiState // načítá se
    data object NoCar : DamageUiState   // není žádné aktivní auto
    data class Content(
        val carName: String,
        val damages: List<DamageRecord>
    ) : DamageUiState
}

/**
 * Připravuje seznam poškození aktivního auta.
 */
class DamageViewModel(
    activeCarStore: ActiveCarStore,
    carRepository: CarRepository,
    damageRepository: DamageRepository
) : ViewModel() {

    /**
     * flatMapLatest = při změně aktivního auta přestane sledovat
     * poškození starého a začne sledovat poškození nového (F6).
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    val state: StateFlow<DamageUiState> =
        activeCarStore.activeCarId.flatMapLatest { carId ->
            if (carId == null) {
                flowOf(DamageUiState.NoCar)
            } else {
                combine(
                    carRepository.getCar(carId),
                    damageRepository.getByCar(carId)
                ) { car, damages ->
                    if (car == null) {
                        DamageUiState.NoCar
                    } else {
                        DamageUiState.Content(car.name, damages)
                    }
                }
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DamageUiState.Loading
        )

    companion object {
        /** Návod, jak ViewModel vytvořit. */
        val Factory = viewModelFactory {
            initializer {
                val container = (this[APPLICATION_KEY] as ServisniKnizkaApp).container
                DamageViewModel(
                    container.activeCarStore,
                    container.carRepository,
                    container.damageRepository
                )
            }
        }
    }
}