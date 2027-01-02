package com.example.pma_jh_sp_servisni_knizka.ui.damageform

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
import com.example.pma_jh_sp_servisni_knizka.data.entity.DamageRecord
import com.example.pma_jh_sp_servisni_knizka.data.repository.DamageRepository
import com.example.pma_jh_sp_servisni_knizka.util.CarValidator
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
import android.net.Uri
import com.example.pma_jh_sp_servisni_knizka.data.PhotoStorage

/**
 * Logika formuláře poškození: načtení, kontrola, fotka, uložení a smazání.
 */
class DamageFormViewModel(
    private val damageRepository: DamageRepository,
    private val activeCarStore: ActiveCarStore,
    private val photoStorage: PhotoStorage,
    private val savedState: SavedStateHandle // přežije i ukončení aplikace systémem
) : ViewModel() {

    // Argument z navigace, 0 = nové poškození
    private val damageId: Long = savedState["damageId"] ?: 0L

    /** true = upravujeme existující poškození. */
    val isEditing: Boolean = damageId != 0L

    /** Datum poškození, výchozí je dnešek. Ukládá se jako počet dní. */
    var date: LocalDate
        get() = savedState.get<Long>(KEY_DATE)?.let { LocalDate.ofEpochDay(it) }
            ?: LocalDate.now()
        set(value) {
            savedState[KEY_DATE] = value.toEpochDay()
        }

    /** Datum opravy, null = neopraveno. */
    var repairDate: LocalDate?
        get() = savedState.get<Long>(KEY_REPAIR_DATE)?.let { LocalDate.ofEpochDay(it) }
        set(value) {
            savedState[KEY_REPAIR_DATE] = value?.toEpochDay()
        }

    /** Fotka, kterou formulář právě ukazuje, null = bez fotky. */
    val photoPath: StateFlow<String?> = savedState.getStateFlow(KEY_PHOTO, null)

    // Fotka uložená v databázi. Dokud uživatel neuloží, nesmíme ji smazat
    private val originalPhoto: String?
        get() = savedState[KEY_ORIGINAL_PHOTO]

    // Chyby, které má formulář právě zobrazovat
    private val _errors = MutableStateFlow(DamageFormErrors())
    val errors: StateFlow<DamageFormErrors> = _errors.asStateFlow()

    // Jednorázové události, po otočení se neopakují
    private val _events = Channel<DamageFormEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    // Poškození, kterým se má formulář jednou předvyplnit
    private val _damageToFill = Channel<DamageRecord>(Channel.BUFFERED)
    val damageToFill = _damageToFill.receiveAsFlow()

    // Brání dvojímu uložení a uložení během načítání fotky
    private var isWorking = false

    // true = fotka z formuláře už patří záznamu v databázi
    private var isSaved = false

    init {
        if (isEditing) loadDamage()
    }

    /** Načte upravované poškození, ale jen poprvé. */
    private fun loadDamage() {
        if (savedState.get<Boolean>(KEY_LOADED) == true) return

        viewModelScope.launch {
            val damage = damageRepository.getDamage(damageId).first() ?: return@launch
            date = damage.date
            repairDate = damage.repairDate
            savedState[KEY_PHOTO] = damage.photoPath
            savedState[KEY_ORIGINAL_PHOTO] = damage.photoPath
            savedState[KEY_LOADED] = true
            _damageToFill.send(damage)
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
                _events.send(DamageFormEvent.PHOTO_ERROR)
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
    fun clearError(change: (DamageFormErrors) -> DamageFormErrors) {
        _errors.update(change)
    }

    /** Zkontroluje pole a při úspěchu poškození uloží. */
    fun save(input: DamageFormInput) {
        if (isWorking) return

        val errors = validate(input)
        _errors.value = errors
        if (errors.hasErrors) {
            _events.trySend(DamageFormEvent.INVALID)
            return
        }

        isWorking = true
        viewModelScope.launch {
            val original =
                if (isEditing) damageRepository.getDamage(damageId).first() else null

            // Úprava zůstává u svého auta, nové poškození patří aktivnímu
            val carId = original?.carId ?: activeCarStore.activeCarId.value

            if (carId != null) {
                val damage = DamageRecord(
                    id = damageId, // 0 = databáze přidělí nové ID
                    carId = carId,
                    date = date,
                    title = input.title,
                    description = input.description.ifEmpty { null },
                    repairDate = repairDate,
                    repairCost = PriceValidator.parse(input.cost),
                    photoPath = photoPath.value
                )
                if (isEditing) {
                    damageRepository.updateDamage(damage)
                } else {
                    damageRepository.addDamage(damage)
                }
                isSaved = true

                // Vyměněnou nebo odebranou fotku smažeme až po uložení
                if (originalPhoto != damage.photoPath) photoStorage.delete(originalPhoto)
            }
            _events.send(DamageFormEvent.CLOSE)
        }
    }

    /** Smaže upravované poškození i s fotkou. */
    fun delete() {
        if (isWorking) return
        isWorking = true
        viewModelScope.launch {
            damageRepository.getDamage(damageId).first()?.let {
                damageRepository.deleteDamage(it)
            }
            _events.send(DamageFormEvent.CLOSE)
        }
    }

    /** Volá se po zavření formuláře (ne při otočení). Uklidí neuloženou fotku. */
    override fun onCleared() {
        if (!isSaved) deletePendingPhoto()
    }

    private fun validate(input: DamageFormInput): DamageFormErrors {
        val repaired = repairDate
        return DamageFormErrors(
            title = CarValidator.text(input.title, 60, R.string.error_damage_title),
            // Opravit jde až to, co se už stalo
            repairDate = if (repaired != null && repaired.isBefore(date)) {
                R.string.error_repair_date
            } else {
                null
            },
            cost = PriceValidator.check(input.cost)
        )
    }

    companion object {
        private const val KEY_DATE = "date"
        private const val KEY_REPAIR_DATE = "repairDate"
        private const val KEY_PHOTO = "photo"
        private const val KEY_ORIGINAL_PHOTO = "originalPhoto"
        private const val KEY_LOADED = "loaded"

        /** Návod, jak ViewModel vytvořit. */
        val Factory = viewModelFactory {
            initializer {
                val container = (this[APPLICATION_KEY] as ServisniKnizkaApp).container
                DamageFormViewModel(
                    container.damageRepository,
                    container.activeCarStore,
                    container.photoStorage,
                    createSavedStateHandle()
                )
            }
        }
    }
}