package com.example.pma_jh_sp_servisni_knizka.ui.overview

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.pma_jh_sp_servisni_knizka.ServisniKnizkaApp
import com.example.pma_jh_sp_servisni_knizka.data.ActiveCarStore
import com.example.pma_jh_sp_servisni_knizka.data.entity.Car
import com.example.pma_jh_sp_servisni_knizka.data.repository.CarRepository
import com.example.pma_jh_sp_servisni_knizka.data.repository.ServiceRepository
import com.example.pma_jh_sp_servisni_knizka.domain.model.ItemState
import com.example.pma_jh_sp_servisni_knizka.domain.model.ServiceItemStatus
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Všechny stavy Přehledu. Vždy platí právě jeden. */
sealed interface OverviewUiState {
    data object Loading : OverviewUiState // načítá se
    data object NoCar : OverviewUiState   // není žádné aktivní auto
    data class Content(
        val car: Car,
        val deadlines: List<ServiceItemStatus>, // nejvýš 3 nejnaléhavější
        val hasItems: Boolean                   // sleduje auto vůbec něco?
    ) : OverviewUiState {

        /** true = termíny známe a žádný nespěchá. */
        val isAllGood: Boolean
            get() = deadlines.isNotEmpty() && deadlines.all { it.state == ItemState.OK }
    }
}

/**
 * Připravuje úvodní obrazovku: aktivní auto a jeho nejbližší termíny.
 */
class OverviewViewModel(
    activeCarStore: ActiveCarStore,
    private val carRepository: CarRepository,
    serviceRepository: ServiceRepository
) : ViewModel() {

    // flatMapLatest = po změně aktivního auta přepne na data nového auta
    @OptIn(ExperimentalCoroutinesApi::class)
    val state: StateFlow<OverviewUiState> =
        activeCarStore.activeCarId.flatMapLatest { carId ->
            if (carId == null) {
                flowOf(OverviewUiState.NoCar)
            } else {
                combine(
                    carRepository.getCar(carId),
                    serviceRepository.getItemStatuses(carId)
                ) { car, statuses ->
                    if (car == null) {
                        OverviewUiState.NoCar
                    } else {
                        OverviewUiState.Content(
                            car = car,
                            // Seznam už je seřazený, stačí vybrat první tři s termínem
                            deadlines = statuses.filter { it.hasDeadline() }.take(MAX_DEADLINES),
                            hasItems = statuses.isNotEmpty()
                        )
                    }
                }
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = OverviewUiState.Loading
        )

    /** Uloží nový stav tachometru (F13). copy = stejné auto, jen s jinou hodnotou. */
    fun updateKm(car: Car, km: Int) {
        viewModelScope.launch { carRepository.updateCar(car.copy(currentKm = km)) }
    }

    // Položky bez servisu nebo bez intervalu žádný termín nemají
    private fun ServiceItemStatus.hasDeadline(): Boolean =
        state != ItemState.NOT_RECORDED && state != ItemState.NO_INTERVAL

    companion object {
        private const val MAX_DEADLINES = 3

        /** Návod, jak ViewModel vytvořit. */
        val Factory = viewModelFactory {
            initializer {
                val container = (this[APPLICATION_KEY] as ServisniKnizkaApp).container
                OverviewViewModel(
                    container.activeCarStore,
                    container.carRepository,
                    container.serviceRepository
                )
            }
        }
    }
}