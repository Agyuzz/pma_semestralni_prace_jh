package com.example.pma_jh_sp_servisni_knizka.ui.carform

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.NavHostFragment
import com.example.pma_jh_sp_servisni_knizka.R
import com.example.pma_jh_sp_servisni_knizka.data.entity.Car
import com.example.pma_jh_sp_servisni_knizka.databinding.FragmentCarFormBinding
import com.example.pma_jh_sp_servisni_knizka.domain.model.FuelType
import com.example.pma_jh_sp_servisni_knizka.ui.common.showPhoto
import com.example.pma_jh_sp_servisni_knizka.util.Formatters
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.launch

/**
 * S3 Formulář auta – založení a úprava auta.
 */
class CarFormFragment : Fragment() {

    // Binding existuje jen po dobu života view, proto může být null
    private var _binding: FragmentCarFormBinding? = null

    // Pohodlný přístup bez otazníků, používat jen mezi onCreateView a onDestroyView
    private val binding get() = _binding!!

    // ViewModel se vytvoří při prvním použití a přežije otočení displeje
    private val viewModel: CarFormViewModel by viewModels { CarFormViewModel.Factory }

    // Systémový výběr fotky. uri je null, když uživatel nic nevybere
    private val photoPicker =
        registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) viewModel.setPhoto(uri)
        }

    // Vytvoří view z fragment_car_form.xml
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCarFormBinding.inflate(inflater, container, false)
        return binding.root
    }

    // View už existuje, můžeme nastavit reakce na klepnutí
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupToolbar()
        setupPhoto()
        setupFuel()
        setupErrorClearing()
        observeViewModel()
    }

    // ---------- Horní lišta ----------

    private fun setupToolbar() {
        // Nadpis podle toho, jestli auto zakládáme, nebo upravujeme
        binding.toolbar.setTitle(
            if (viewModel.isEditing) R.string.car_form_title_edit else R.string.car_form_title_new
        )

        // Křížek zavře formulář a vrátí uživatele tam, odkud přišel
        binding.toolbar.setNavigationOnClickListener { close() }

        // Uložit: true = klepnutí jsme zpracovali
        binding.toolbar.setOnMenuItemClickListener { item ->
            if (item.itemId == R.id.action_save) {
                viewModel.save(readInput())
                true
            } else {
                false
            }
        }
    }

    // ---------- Fotografie ----------

    private fun setupPhoto() = with(binding.photo) {
        ivFormPhoto.setOnClickListener { pickPhoto() }
        btnPickPhoto.setOnClickListener { pickPhoto() }
        btnRemovePhoto.setOnClickListener { viewModel.removePhoto() }
    }

    /** Otevře výběr fotek, ImageOnly = bez videí. */
    private fun pickPhoto() {
        photoPicker.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    /** Ukáže fotku a přizpůsobí tlačítka. */
    private fun renderPhoto(path: String?) = with(binding.photo) {
        ivFormPhoto.showPhoto(path, R.drawable.ic_add_photo)
        btnPickPhoto.setText(if (path == null) R.string.photo_pick else R.string.photo_change)
        btnRemovePhoto.isVisible = path != null
    }

    // ---------- Palivo ----------

    private fun setupFuel() {
        // Po otočení displeje vrátí dříve vybrané palivo
        viewModel.fuelType?.let { showFuel(it) }

        // Pořadí v nabídce odpovídá pořadí ve FuelType
        binding.actvFuel.setOnItemClickListener { _, _, position, _ ->
            viewModel.fuelType = FuelType.entries[position]
            viewModel.clearError { it.copy(fuel = null) }
        }
    }

    /** Vypíše palivo česky. false = neotvírat přitom nabídku. */
    private fun showFuel(fuel: FuelType) {
        val labels = resources.getStringArray(R.array.fuel_types)
        binding.actvFuel.setText(labels[fuel.ordinal], false)
    }

    // ---------- Propojení s ViewModelem ----------

    /** Jakmile uživatel pole upraví, jeho chyba zmizí. */
    private fun setupErrorClearing() = with(binding) {
        etName.doAfterTextChanged { viewModel.clearError { it.copy(name = null) } }
        etBrand.doAfterTextChanged { viewModel.clearError { it.copy(brand = null) } }
        etModel.doAfterTextChanged { viewModel.clearError { it.copy(model = null) } }
        etYear.doAfterTextChanged { viewModel.clearError { it.copy(year = null) } }
        etPlate.doAfterTextChanged { viewModel.clearError { it.copy(plate = null) } }
        etVin.doAfterTextChanged { viewModel.clearError { it.copy(vin = null) } }
        etEngine.doAfterTextChanged { viewModel.clearError { it.copy(engine = null) } }
        etPower.doAfterTextChanged { viewModel.clearError { it.copy(power = null) } }
        etKm.doAfterTextChanged { viewModel.clearError { it.copy(km = null) } }
    }

    /** Sleduje ViewModel, ale jen když je obrazovka vidět (STARTED). */
    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                // Každé sledování běží ve vlastní coroutine
                launch { viewModel.errors.collect { showErrors(it) } }
                launch { viewModel.photoPath.collect { renderPhoto(it) } }
                launch { viewModel.carToFill.collect { fillForm(it) } }
                launch { viewModel.events.collect { handleEvent(it) } }
            }
        }
    }

    /** Zareaguje na jednorázovou událost z ViewModelu. */
    private fun handleEvent(event: CarFormEvent) {
        when (event) {
            CarFormEvent.SAVED -> close()
            CarFormEvent.INVALID -> focusFirstError(viewModel.errors.value)
            CarFormEvent.PHOTO_ERROR ->
                Snackbar.make(binding.root, R.string.photo_error, Snackbar.LENGTH_LONG).show()
        }
    }

    // ---------- Pole formuláře ----------

    /** Předvyplní pole údaji upravovaného auta. Fotku řeší renderPhoto. */
    private fun fillForm(car: Car) = with(binding) {
        etName.setText(car.name)
        etBrand.setText(car.brand)
        etModel.setText(car.model)
        etYear.setText(car.year.toString())
        etPlate.setText(car.licensePlate)
        etVin.setText(car.vin.orEmpty()) // orEmpty: null -> prázdný text
        // ?.let = převeď, jen když je objem vyplněný
        etEngine.setText(car.engineCcm?.let { Formatters.liters(it) }.orEmpty())
        etPower.setText(car.powerKw?.toString().orEmpty())
        etKm.setText(car.currentKm.toString())
        showFuel(car.fuelType)
    }

    private fun showErrors(errors: CarFormErrors) = with(binding) {
        setError(tilName, errors.name)
        setError(tilBrand, errors.brand)
        setError(tilModel, errors.model)
        setError(tilYear, errors.year)
        setError(tilPlate, errors.plate)
        setError(tilVin, errors.vin)
        setError(tilFuel, errors.fuel)
        setError(tilEngine, errors.engine)
        setError(tilPower, errors.power)
        setError(tilKm, errors.km)
    }

    // null hlášku skryje
    private fun setError(layout: TextInputLayout, errorRes: Int?) {
        layout.error = errorRes?.let { getString(it) }
    }

    /** Přesune kurzor na první chybné pole, formulář se k němu sám posune. */
    private fun focusFirstError(errors: CarFormErrors) {
        // Pořadí odpovídá pořadí polí na obrazovce
        val field = when {
            errors.name != null -> binding.etName
            errors.brand != null -> binding.etBrand
            errors.model != null -> binding.etModel
            errors.year != null -> binding.etYear
            errors.plate != null -> binding.etPlate
            errors.vin != null -> binding.etVin
            errors.fuel != null -> binding.actvFuel
            errors.engine != null -> binding.etEngine
            errors.power != null -> binding.etPower
            errors.km != null -> binding.etKm
            else -> null
        }
        field?.requestFocus()
    }

    /** Přečte texty ze všech polí. */
    private fun readInput() = CarFormInput(
        name = textOf(binding.etName),
        brand = textOf(binding.etBrand),
        model = textOf(binding.etModel),
        year = textOf(binding.etYear),
        plate = textOf(binding.etPlate),
        vin = textOf(binding.etVin),
        engine = textOf(binding.etEngine),
        power = textOf(binding.etPower),
        km = textOf(binding.etKm)
    )

    // trim = odstraní mezery na začátku a na konci
    private fun textOf(field: TextView): String = field.text.toString().trim()

    private fun close() {
        NavHostFragment.findNavController(this).popBackStack()
    }

    // View zaniká, uvolněním bindingu předejdeme úniku paměti
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}