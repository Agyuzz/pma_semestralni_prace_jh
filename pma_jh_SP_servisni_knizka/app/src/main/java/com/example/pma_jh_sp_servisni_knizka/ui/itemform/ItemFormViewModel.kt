package com.example.pma_jh_sp_servisni_knizka.ui.itemform

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.pma_jh_sp_servisni_knizka.R
import com.example.pma_jh_sp_servisni_knizka.ServisniKnizkaApp
import com.example.pma_jh_sp_servisni_knizka.data.ActiveCarStore
import com.example.pma_jh_sp_servisni_knizka.data.entity.ServiceItem
import com.example.pma_jh_sp_servisni_knizka.data.repository.ServiceRepository
import com.example.pma_jh_sp_servisni_knizka.util.CarValidator
import com.example.pma_jh_sp_servisni_knizka.util.IntervalValidator
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Logika formuláře sledované položky: načtení, kontrola, uložení a smazání.
 */
class ItemFormViewModel(
    private val serviceRepository: ServiceRepository,
    private val activeCarStore: ActiveCarStore,
    private val savedState: SavedStateHandle // přežije i ukončení aplikace systémem
) : ViewModel() {

    // Argument z navigace, 0 = nová položka
    private val itemId: Long = savedState["itemId"] ?: 0L

    /** true = upravujeme existující položku. */
    val isEditing: Boolean = itemId != 0L

    // Chyby, které má formulář právě zobrazovat
    private val _errors = MutableStateFlow(ItemFormErrors())
    val errors: StateFlow<ItemFormErrors> = _errors.asStateFlow()

    // Jednorázové události, po otočení se neopakují
    private val _events = Channel<ItemFormEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    // Položka, kterou se má formulář jednou předvyplnit
    private val _itemToFill = Channel<ServiceItem>(Channel.BUFFERED)
    val itemToFill = _itemToFill.receiveAsFlow()

    // Brání dvojímu uložení nebo smazání při rychlém dvojkliku
    private var isWorking = false

    init {
        if (isEditing) loadItem()
    }

    /** Načte upravovanou položku, ale jen poprvé. */
    private fun loadItem() {
        if (savedState.get<Boolean>(KEY_LOADED) == true) return

        viewModelScope.launch {
            val item = serviceRepository.getItem(itemId).first() ?: return@launch
            savedState[KEY_LOADED] = true
            _itemToFill.send(item)
        }
    }

    /** Skryje chybu pole, které uživatel právě opravuje. */
    fun clearError(change: (ItemFormErrors) -> ItemFormErrors) {
        _errors.update(change)
    }

    /** Zkontroluje pole a při úspěchu položku uloží. */
    fun save(input: ItemFormInput) {
        if (isWorking) return
        isWorking = true

        viewModelScope.launch {
            val original =
                if (isEditing) serviceRepository.getItem(itemId).first() else null

            // Úprava zůstává u svého auta, nová položka patří aktivnímu
            val carId = original?.carId ?: activeCarStore.activeCarId.value
            if (carId == null) {
                _events.send(ItemFormEvent.CLOSE)
                return@launch
            }

            val errors = validate(input, carId)
            _errors.value = errors
            if (errors.hasErrors) {
                isWorking = false
                _events.send(ItemFormEvent.INVALID)
                return@launch
            }

            val item = ServiceItem(
                id = itemId, // 0 = databáze přidělí nové ID
                carId = carId,
                name = input.name,
                intervalKm = input.intervalKm.toIntOrNull(), // prázdné -> null
                intervalMonths = input.intervalMonths.toIntOrNull()
            )
            if (isEditing) serviceRepository.updateItem(item) else serviceRepository.addItem(item)
            _events.send(ItemFormEvent.CLOSE)
        }
    }

    /** Počet záznamů pro potvrzení smazání. */
    suspend fun countRecords(): Int = serviceRepository.countRecords(itemId)

    /** Smaže položku i s její historií. */
    fun delete() {
        if (isWorking) return
        isWorking = true
        viewModelScope.launch {
            serviceRepository.getItem(itemId).first()?.let { serviceRepository.deleteItem(it) }
            _events.send(ItemFormEvent.CLOSE)
        }
    }

    private suspend fun validate(input: ItemFormInput, carId: Long) = ItemFormErrors(
        // Nejdřív jestli je název vyplněný, pak jestli už neexistuje
        name = CarValidator.text(input.name, 50, R.string.error_item_name)
            ?: if (serviceRepository.isItemNameTaken(carId, input.name, itemId)) {
                R.string.error_item_name_taken
            } else {
                null
            },
        intervalKm = IntervalValidator.km(input.intervalKm),
        intervalMonths = IntervalValidator.months(input.intervalMonths)
    )

    companion object {
        private const val KEY_LOADED = "loaded"

        /** Návod, jak ViewModel vytvořit. */
        val Factory = viewModelFactory {
            initializer {
                val container = (this[APPLICATION_KEY] as ServisniKnizkaApp).container
                ItemFormViewModel(
                    container.serviceRepository,
                    container.activeCarStore,
                    createSavedStateHandle()
                )
            }
        }
    }
}