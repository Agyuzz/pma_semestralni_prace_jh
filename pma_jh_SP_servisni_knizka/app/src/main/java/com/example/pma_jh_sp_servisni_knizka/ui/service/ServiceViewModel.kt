package com.example.pma_jh_sp_servisni_knizka.ui.service

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.pma_jh_sp_servisni_knizka.ServisniKnizkaApp
import com.example.pma_jh_sp_servisni_knizka.data.ActiveCarStore
import com.example.pma_jh_sp_servisni_knizka.data.entity.DamageRecord
import com.example.pma_jh_sp_servisni_knizka.data.entity.ServiceRecord
import com.example.pma_jh_sp_servisni_knizka.data.repository.CarRepository
import com.example.pma_jh_sp_servisni_knizka.data.repository.DamageRepository
import com.example.pma_jh_sp_servisni_knizka.data.repository.ServiceRepository
import com.example.pma_jh_sp_servisni_knizka.domain.model.ServiceItemStatus
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn

/** Všechny stavy obrazovky Servis. Vždy platí právě jeden. */
sealed interface ServiceUiState {
    data object Loading : ServiceUiState // načítá se
    data object NoCar : ServiceUiState   // není žádné aktivní auto
    data class Content(
        val carName: String,
        val items: List<ServiceItemStatus>, // položky i s vypočítaným stavem
        val history: List<HistoryEntry>
    ) : ServiceUiState
}

/**
 * Připravuje sledované položky a historii aktivního auta.
 */
class ServiceViewModel(
    activeCarStore: ActiveCarStore,
    carRepository: CarRepository,
    serviceRepository: ServiceRepository,
    damageRepository: DamageRepository,
    private val savedState: SavedStateHandle // pamatuje si vybranou sekci
) : ViewModel() {

    /** false = Sledované položky, true = Historie. */
    val showHistory: StateFlow<Boolean> = savedState.getStateFlow(KEY_HISTORY, false)

    // flatMapLatest = po změně aktivního auta přepne na data nového auta
    @OptIn(ExperimentalCoroutinesApi::class)
    val state: StateFlow<ServiceUiState> =
        activeCarStore.activeCarId.flatMapLatest { carId ->
            if (carId == null) {
                flowOf(ServiceUiState.NoCar)
            } else {
                // Přepočítá se při změně kteréhokoli ze čtyř zdrojů
                combine(
                    carRepository.getCar(carId),
                    serviceRepository.getItemStatuses(carId),
                    serviceRepository.getRecords(carId),
                    damageRepository.getByCar(carId)
                ) { car, statuses, records, damages ->
                    if (car == null) {
                        ServiceUiState.NoCar
                    } else {
                        ServiceUiState.Content(
                            carName = car.name,
                            items = statuses,
                            history = buildHistory(statuses, records, damages)
                        )
                    }
                }
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ServiceUiState.Loading
        )

    /** Přepne sekci. */
    fun setShowHistory(show: Boolean) {
        savedState[KEY_HISTORY] = show
    }

    /** Spojí servisy a opravená poškození do jednoho seznamu od nejnovějšího. */
    private fun buildHistory(
        statuses: List<ServiceItemStatus>,
        records: List<ServiceRecord>,
        damages: List<DamageRecord>
    ): List<HistoryEntry> {
        // Slovník ID -> název, ať nemusíme položku hledat pro každý záznam znovu
        val itemNames = statuses.associate { it.item.id to it.item.name }

        // mapNotNull vynechá to, pro co vyjde null
        val services = records.mapNotNull { record ->
            itemNames[record.serviceItemId]?.let { HistoryEntry.Service(record, it) }
        }
        val repairs = damages.mapNotNull { damage ->
            damage.repairDate?.let { HistoryEntry.Repair(damage, it) } // jen opravená
        }
        return (services + repairs).sortedByDescending { it.date }
    }

    companion object {
        private const val KEY_HISTORY = "showHistory"

        /** Návod, jak ViewModel vytvořit. */
        val Factory = viewModelFactory {
            initializer {
                val container = (this[APPLICATION_KEY] as ServisniKnizkaApp).container
                ServiceViewModel(
                    container.activeCarStore,
                    container.carRepository,
                    container.serviceRepository,
                    container.damageRepository,
                    createSavedStateHandle()
                )
            }
        }
    }
}