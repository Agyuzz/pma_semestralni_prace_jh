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

/**
 * Logika formuláře auta: kontrola polí a uložení.
 */
class CarFormViewModel(
    private val carRepository: CarRepository,
    private val savedState: SavedStateHandle // přežije i ukončení aplikace systémem
) : ViewModel() {

    /** Vybrané palivo, null = zatím nevybráno. */
    var fuelType: FuelType?
        get() = savedState.get<String>(KEY_FUEL)?.let { FuelType.valueOf(it) }
        set(value) {
            savedState[KEY_FUEL] = value?.name
        }

    // Chyby, které má formulář právě zobrazovat
    private val _errors = MutableStateFlow(CarFormErrors())
    val errors: StateFlow<CarFormErrors> = _errors.asStateFlow()

    // Jednorázové události. Na rozdíl od StateFlow se po otočení neopakují
    private val _events = Channel<CarFormEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    // Brání dvojímu uložení při rychlém dvojkliku
    private var isSaving = false

    /** Skryje chybu pole, které uživatel právě opravuje. */
    fun clearError(change: (CarFormErrors) -> CarFormErrors) {
        _errors.update(change)
    }

    /** Zkontroluje pole a při úspěchu uloží auto. */
    fun save(input: CarFormInput) {
        if (isSaving) return
        isSaving = true

        viewModelScope.launch {
            val plate = CarValidator.normalizePlate(input.plate)
            val fuel = fuelType
            val errors = validate(input, plate, fuel)
            _errors.value = errors

            // fuel == null už hlídá validate, tady to potřebuje vědět i Kotlin
            if (errors.hasErrors || fuel == null) {
                isSaving = false
                _events.send(CarFormEvent.INVALID)
                return@launch
            }

            carRepository.addCar(
                Car(
                    name = input.name,
                    brand = input.brand,
                    model = input.model,
                    year = input.year.toInt(), // bezpečné, číslo už prošlo kontrolou
                    licensePlate = plate,
                    fuelType = fuel,
                    currentKm = input.km.toInt()
                )
            )
            _events.send(CarFormEvent.SAVED)
        }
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
        // Nejdřív tvar SPZ, a jen když je v pořádku, dotaz do databáze
        plate = CarValidator.plate(plate)
            ?: if (carRepository.isPlateTaken(plate)) R.string.error_car_plate_taken else null,
        fuel = if (fuel == null) R.string.error_car_fuel else null,
        km = CarValidator.km(input.km)
    )

    companion object {
        private const val KEY_FUEL = "fuel"

        /** Návod, jak ViewModel vytvořit: repository si vezme z AppContaineru. */
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as ServisniKnizkaApp
                CarFormViewModel(app.container.carRepository, createSavedStateHandle())
            }
        }
    }
}