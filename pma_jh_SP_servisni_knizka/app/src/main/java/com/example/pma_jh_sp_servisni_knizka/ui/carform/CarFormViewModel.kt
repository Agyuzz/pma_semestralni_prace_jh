package com.example.pma_jh_sp_servisni_knizka.ui.carform

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.pma_jh_sp_servisni_knizka.R
import com.example.pma_jh_sp_servisni_knizka.ServisniKnizkaApp
import com.example.pma_jh_sp_servisni_knizka.data.entity.Car
import com.example.pma_jh_sp_servisni_knizka.data.repository.CarRepository
import com.example.pma_jh_sp_servisni_knizka.domain.model.FuelType
import com.example.pma_jh_sp_servisni_knizka.util.CarValidator
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import kotlinx.coroutines.flow.first
import android.net.Uri
import com.example.pma_jh_sp_servisni_knizka.data.PhotoStorage

/**
 * Logika formuláře auta: načtení, kontrola polí, fotka a uložení.
 */
class CarFormViewModel(
    private val carRepository: CarRepository,
    private val photoStorage: PhotoStorage,
    private val savedState: SavedStateHandle // přežije i ukončení aplikace systémem
) : ViewModel() {

    // Argument z navigace, 0 = nové auto
    private val carId: Long = savedState["carId"] ?: 0L

    /** true = upravujeme existující auto. */
    val isEditing: Boolean = carId != 0L

    /** Vybrané palivo, null = zatím nevybráno. */
    var fuelType: FuelType?
        get() = savedState.get<String>(KEY_FUEL)?.let { FuelType.valueOf(it) }
        set(value) {
            savedState[KEY_FUEL] = value?.name
        }

    /** Fotka, kterou formulář právě ukazuje, null = bez fotky. */
    val photoPath: StateFlow<String?> = savedState.getStateFlow(KEY_PHOTO, null)

    // Fotka uložená v databázi. Dokud uživatel neuloží, nesmíme ji smazat
    private val originalPhoto: String?
        get() = savedState[KEY_ORIGINAL_PHOTO]

    // Chyby, které má formulář právě zobrazovat
    private val _errors = MutableStateFlow(CarFormErrors())
    val errors: StateFlow<CarFormErrors> = _errors.asStateFlow()

    // Jednorázové události. Na rozdíl od StateFlow se po otočení neopakují
    private val _events = Channel<CarFormEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    // Auto, kterým se má formulář jednou předvyplnit
    private val _carToFill = Channel<Car>(Channel.BUFFERED)
    val carToFill = _carToFill.receiveAsFlow()

    // Brání dvojímu uložení a uložení během načítání fotky
    private var isWorking = false

    // true = fotka z formuláře už patří autu v databázi
    private var isSaved = false

    // init se spustí při vytvoření ViewModelu, tedy ne po otočení displeje
    init {
        if (isEditing) loadCar()
    }

    /** Načte upravované auto, ale jen poprvé, ať nepřepíše rozepsané změny. */
    private fun loadCar() {
        if (savedState.get<Boolean>(KEY_LOADED) == true) return

        viewModelScope.launch {
            val car = carRepository.getCar(carId).first() ?: return@launch
            fuelType = car.fuelType
            savedState[KEY_PHOTO] = car.photoPath
            savedState[KEY_ORIGINAL_PHOTO] = car.photoPath
            savedState[KEY_LOADED] = true
            _carToFill.send(car)
        }
    }

    /** Uloží kopii vybrané fotky a ukáže ji ve formuláři. */
    fun setPhoto(uri: Uri) {
        if (isWorking) return
        isWorking = true
        viewModelScope.launch {
            val newPath = photoStorage.importPhoto(uri)
            if (newPath != null) {
                deletePendingPhoto() // předchozí neuložený výběr už není potřeba
                savedState[KEY_PHOTO] = newPath
            } else {
                _events.send(CarFormEvent.PHOTO_ERROR)
            }
            isWorking = false
        }
    }

    /** Odebere fotku z formuláře. */
    fun removePhoto() {
        deletePendingPhoto()
        savedState[KEY_PHOTO] = null
    }

    // Smaže fotku z formuláře, ale jen když ještě není v databázi
    private fun deletePendingPhoto() {
        if (photoPath.value != originalPhoto) photoStorage.delete(photoPath.value)
    }

    /** Skryje chybu pole, které uživatel právě opravuje. */
    fun clearError(change: (CarFormErrors) -> CarFormErrors) {
        _errors.update(change)
    }

    /** Zkontroluje pole a při úspěchu uloží auto. */
    fun save(input: CarFormInput) {
        if (isWorking) return
        isWorking = true

        viewModelScope.launch {
            val plate = CarValidator.normalizePlate(input.plate)
            val fuel = fuelType
            val errors = validate(input, plate, fuel)
            _errors.value = errors

            // fuel == null už hlídá validate, tady to potřebuje vědět i Kotlin
            if (errors.hasErrors || fuel == null) {
                isWorking = false
                _events.send(CarFormEvent.INVALID)
                return@launch
            }

            val car = Car(
                id = carId, // 0 = databáze přidělí nové ID
                name = input.name,
                brand = input.brand,
                model = input.model,
                year = input.year.toInt(), // bezpečné, číslo už prošlo kontrolou
                licensePlate = plate,
                fuelType = fuel,
                currentKm = input.km.toInt(),
                // ifEmpty { null } = prázdné pole se uloží jako "neuvedeno"
                vin = CarValidator.normalizeVin(input.vin).ifEmpty { null },
                engineCcm = CarValidator.parseEngine(input.engine), // "1,4" -> 1400
                powerKw = input.power.toIntOrNull(),
                photoPath = photoPath.value
            )
            if (isEditing) carRepository.updateCar(car) else carRepository.addCar(car)
            isSaved = true

            // Vyměněnou nebo odebranou fotku smažeme až po uložení
            if (originalPhoto != car.photoPath) photoStorage.delete(originalPhoto)

            _events.send(CarFormEvent.SAVED)
        }
    }

    /** Volá se po zavření formuláře (ne při otočení). Uklidí neuloženou fotku. */
    override fun onCleared() {
        if (!isSaved) deletePendingPhoto()
    }

    // Projde všechna pole podle kapitoly 3.8 specifikace
    private suspend fun validate(
        input: CarFormInput,
        plate: String,
        fuel: FuelType?
    ) = CarFormErrors(
        name = CarValidator.text(input.name, 40, R.string.error_car_name),
        brand = CarValidator.text(input.brand, 30, R.string.error_car_brand),
        model = CarValidator.text(input.model, 30, R.string.error_car_model),
        year = CarValidator.year(input.year, LocalDate.now().year),
        // Nejdřív tvar SPZ, pak dotaz do databáze. carId = vlastní SPZ se nepočítá
        plate = CarValidator.plate(plate)
            ?: if (carRepository.isPlateTaken(plate, carId)) {
                R.string.error_car_plate_taken
            } else {
                null
            },
        vin = CarValidator.vin(CarValidator.normalizeVin(input.vin)),
        fuel = if (fuel == null) R.string.error_car_fuel else null,
        engine = CarValidator.engine(input.engine),
        power = CarValidator.power(input.power),
        km = CarValidator.km(input.km)
    )

    companion object {
        private const val KEY_FUEL = "fuel"
        private const val KEY_PHOTO = "photo"
        private const val KEY_ORIGINAL_PHOTO = "originalPhoto"
        private const val KEY_LOADED = "loaded"

        /** Návod, jak ViewModel vytvořit: závislosti si vezme z AppContaineru. */
        val Factory = viewModelFactory {
            initializer {
                val container = (this[APPLICATION_KEY] as ServisniKnizkaApp).container
                CarFormViewModel(
                    container.carRepository,
                    container.photoStorage,
                    createSavedStateHandle()
                )
            }
        }
    }
}