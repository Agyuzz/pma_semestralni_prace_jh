package com.example.pma_jh_sp_servisni_knizka.ui.recordform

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
import com.example.pma_jh_sp_servisni_knizka.data.entity.ServiceRecord
import com.example.pma_jh_sp_servisni_knizka.data.repository.CarRepository
import com.example.pma_jh_sp_servisni_knizka.data.repository.ServiceRepository
import com.example.pma_jh_sp_servisni_knizka.util.CarValidator
import com.example.pma_jh_sp_servisni_knizka.util.Formatters
import com.example.pma_jh_sp_servisni_knizka.util.PriceValidator
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

/**
 * Logika formuláře servisního záznamu: načtení, kontrola, uložení a smazání.
 */
class RecordFormViewModel(
    private val serviceRepository: ServiceRepository,
    private val carRepository: CarRepository,
    private val activeCarStore: ActiveCarStore,
    private val savedState: SavedStateHandle // přežije i ukončení aplikace systémem
) : ViewModel() {

    // Argumenty z navigace, 0 = nový záznam / žádná předvybraná položka
    private val recordId: Long = savedState["recordId"] ?: 0L
    private val presetItemId: Long = savedState["presetItemId"] ?: 0L

    /** true = upravujeme existující záznam. */
    val isEditing: Boolean = recordId != 0L

    /** ID vybrané položky, null = zatím nevybráno. */
    var selectedItemId: Long?
        get() = savedState[KEY_ITEM]
        set(value) {
            savedState[KEY_ITEM] = value
        }

    /** Datum servisu, výchozí je dnešek. Ukládá se jako počet dní. */
    var date: LocalDate
        get() = savedState.get<Long>(KEY_DATE)?.let { LocalDate.ofEpochDay(it) }
            ?: LocalDate.now()
        set(value) {
            savedState[KEY_DATE] = value.toEpochDay()
        }

    // Položky auta pro rozbalovací výběr
    private val _items = MutableStateFlow<List<ServiceItem>>(emptyList())
    val items: StateFlow<List<ServiceItem>> = _items.asStateFlow()

    // Chyby, které má formulář právě zobrazovat
    private val _errors = MutableStateFlow(RecordFormErrors())
    val errors: StateFlow<RecordFormErrors> = _errors.asStateFlow()

    // Jednorázové události, po otočení se neopakují
    private val _events = Channel<RecordFormEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    // Texty, kterými se má formulář jednou předvyplnit
    private val _textsToFill = Channel<RecordFormInput>(Channel.BUFFERED)
    val textsToFill = _textsToFill.receiveAsFlow()

    // Brání dvojímu uložení nebo smazání při rychlém dvojkliku
    private var isWorking = false

    init {
        load()
    }

    /** Načte nabídku položek a poprvé i výchozí hodnoty formuláře. */
    private fun load() {
        viewModelScope.launch {
            val record =
                if (isEditing) serviceRepository.getRecord(recordId).first() else null

            // U úpravy auto zjistíme přes položku, u nového záznamu je to aktivní auto
            val recordCarId =
                record?.let { serviceRepository.getItem(it.serviceItemId).first()?.carId }
            val carId = recordCarId ?: activeCarStore.activeCarId.value ?: return@launch

            val carItems = serviceRepository.getItems(carId).first()

            // Po obnovení aplikace už jsou hodnoty v savedState, nepřepisujeme je
            if (savedState.get<Boolean>(KEY_LOADED) != true) {
                if (record != null) fillFrom(record) else fillNew(carId, carItems)
                savedState[KEY_LOADED] = true
            }
            _items.value = carItems // až nakonec, ať formulář zná vybranou položku
        }
    }

    /** Hodnoty upravovaného záznamu. */
    private suspend fun fillFrom(record: ServiceRecord) {
        selectedItemId = record.serviceItemId
        date = record.date
        _textsToFill.send(
            RecordFormInput(
                km = record.km.toString(),
                price = record.price?.let { Formatters.priceForInput(it) }.orEmpty(),
                note = record.note.orEmpty()
            )
        )
    }

    /** Výchozí hodnoty nového záznamu: položka z karty a aktuální tachometr. */
    private suspend fun fillNew(carId: Long, carItems: List<ServiceItem>) {
        selectedItemId = if (presetItemId != 0L) {
            presetItemId
        } else {
            carItems.singleOrNull()?.id // jediná položka se vybere sama
        }
        val car = carRepository.getCar(carId).first()
        _textsToFill.send(
            RecordFormInput(km = car?.currentKm?.toString().orEmpty(), price = "", note = "")
        )
    }

    /** Skryje chybu pole, které uživatel právě opravuje. */
    fun clearError(change: (RecordFormErrors) -> RecordFormErrors) {
        _errors.update(change)
    }

    /** Zkontroluje pole a při úspěchu záznam uloží. */
    fun save(input: RecordFormInput) {
        if (isWorking) return

        val itemId = selectedItemId
        val errors = RecordFormErrors(
            item = if (itemId == null) R.string.error_record_item else null,
            km = CarValidator.km(input.km),
            price = PriceValidator.check(input.price)
        )
        _errors.value = errors

        // itemId == null už hlídají chyby, tady to potřebuje vědět i Kotlin
        if (errors.hasErrors || itemId == null) {
            _events.trySend(RecordFormEvent.INVALID)
            return
        }

        isWorking = true
        viewModelScope.launch {
            serviceRepository.saveRecord(
                ServiceRecord(
                    id = recordId, // 0 = databáze přidělí nové ID
                    serviceItemId = itemId,
                    date = date,
                    km = input.km.toInt(), // bezpečné, číslo už prošlo kontrolou
                    price = PriceValidator.parse(input.price),
                    note = input.note.ifEmpty { null }
                )
            )
            _events.send(RecordFormEvent.CLOSE)
        }
    }

    /** Smaže upravovaný záznam. */
    fun delete() {
        if (isWorking) return
        isWorking = true
        viewModelScope.launch {
            serviceRepository.getRecord(recordId).first()?.let {
                serviceRepository.deleteRecord(it)
            }
            _events.send(RecordFormEvent.CLOSE)
        }
    }

    companion object {
        private const val KEY_ITEM = "selectedItem"
        private const val KEY_DATE = "date"
        private const val KEY_LOADED = "loaded"

        /** Návod, jak ViewModel vytvořit. */
        val Factory = viewModelFactory {
            initializer {
                val container = (this[APPLICATION_KEY] as ServisniKnizkaApp).container
                RecordFormViewModel(
                    container.serviceRepository,
                    container.carRepository,
                    container.activeCarStore,
                    createSavedStateHandle()
                )
            }
        }
    }
}