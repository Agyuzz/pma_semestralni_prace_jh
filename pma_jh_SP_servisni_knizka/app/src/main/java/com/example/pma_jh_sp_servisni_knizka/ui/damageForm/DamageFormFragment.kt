package com.example.pma_jh_sp_servisni_knizka.ui.damageform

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
import com.example.pma_jh_sp_servisni_knizka.data.entity.DamageRecord
import com.example.pma_jh_sp_servisni_knizka.databinding.FragmentDamageFormBinding
import com.example.pma_jh_sp_servisni_knizka.ui.common.showDatePicker
import com.example.pma_jh_sp_servisni_knizka.ui.common.showPhoto
import com.example.pma_jh_sp_servisni_knizka.util.Formatters
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import java.time.LocalDate

/**
 * S5 Formulář poškození – založení, úprava a zároveň detail poškození.
 */
class DamageFormFragment : Fragment() {

    // Binding existuje jen po dobu života view, proto může být null
    private var _binding: FragmentDamageFormBinding? = null

    // Pohodlný přístup bez otazníků, používat jen mezi onCreateView a onDestroyView
    private val binding get() = _binding!!

    // ViewModel přežije otočení displeje
    private val viewModel: DamageFormViewModel by viewModels { DamageFormViewModel.Factory }

    // Systémový výběr fotky. uri je null, když uživatel nic nevybere
    private val photoPicker =
        registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) viewModel.setPhoto(uri)
        }

    // Vytvoří view z fragment_damage_form.xml
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDamageFormBinding.inflate(inflater, container, false)
        return binding.root
    }

    // View už existuje, můžeme nastavit reakce na klepnutí
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupToolbar()
        setupPhoto()
        setupDates()
        setupErrorClearing()
        observeViewModel()
    }

    // ---------- Horní lišta ----------

    private fun setupToolbar() = with(binding.toolbar) {
        setTitle(
            if (viewModel.isEditing) {
                R.string.damage_form_title_edit
            } else {
                R.string.damage_form_title_new
            }
        )
        // Nové poškození není co mazat
        menu.findItem(R.id.action_delete).isVisible = viewModel.isEditing

        setNavigationOnClickListener { close() }
        setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.action_save -> {
                    viewModel.save(readInput())
                    true
                }
                R.id.action_delete -> {
                    confirmDelete()
                    true
                }
                else -> false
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

    // ---------- Data (kalendář) ----------

    /** Kalendář se otevře klepnutím na pole i na ikonu. */
    private fun setupDates() {
        showDates()
        binding.etDate.setOnClickListener { pickDate() }
        binding.tilDate.setEndIconOnClickListener { pickDate() }
        binding.etRepairDate.setOnClickListener { pickRepairDate() }
    }

    private fun pickDate() {
        showDatePicker(R.string.pick_date, viewModel.date) { picked ->
            viewModel.date = picked
            onDatesChanged()
        }
    }

    private fun pickRepairDate() {
        // Když ještě není vybráno, kalendář nabídne dnešek
        val selected = viewModel.repairDate ?: LocalDate.now()
        showDatePicker(R.string.damage_repair_date, selected) { picked ->
            viewModel.repairDate = picked
            onDatesChanged()
        }
    }

    private fun onDatesChanged() {
        viewModel.clearError { it.copy(repairDate = null) }
        showDates()
    }

    /** Vypíše obě data z ViewModelu do polí. */
    private fun showDates() {
        binding.etDate.setText(Formatters.date(viewModel.date))

        val repairDate = viewModel.repairDate
        binding.etRepairDate.setText(repairDate?.let { Formatters.date(it) }.orEmpty())

        // Prázdné pole má ikonu kalendáře, vyplněné křížek na vymazání
        with(binding.tilRepairDate) {
            if (repairDate == null) {
                setEndIconDrawable(R.drawable.ic_calendar_today)
                setEndIconContentDescription(R.string.pick_date)
                setEndIconOnClickListener { pickRepairDate() }
            } else {
                setEndIconDrawable(R.drawable.ic_close)
                setEndIconContentDescription(R.string.clear_date)
                setEndIconOnClickListener {
                    viewModel.repairDate = null
                    onDatesChanged()
                }
            }
        }
    }

    // ---------- Propojení s ViewModelem ----------

    /** Jakmile uživatel pole upraví, jeho chyba zmizí. */
    private fun setupErrorClearing() = with(binding) {
        etTitle.doAfterTextChanged { viewModel.clearError { it.copy(title = null) } }
        etCost.doAfterTextChanged { viewModel.clearError { it.copy(cost = null) } }
    }

    /** Sleduje ViewModel, ale jen když je obrazovka vidět (STARTED). */
    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                // Každé sledování běží ve vlastní coroutine
                launch { viewModel.errors.collect { showErrors(it) } }
                launch { viewModel.photoPath.collect { renderPhoto(it) } }
                launch { viewModel.damageToFill.collect { fillForm(it) } }
                launch { viewModel.events.collect { handleEvent(it) } }
            }
        }
    }

    /** Zareaguje na jednorázovou událost z ViewModelu. */
    private fun handleEvent(event: DamageFormEvent) {
        when (event) {
            DamageFormEvent.CLOSE -> close()
            DamageFormEvent.INVALID -> focusFirstError(viewModel.errors.value)
            DamageFormEvent.PHOTO_ERROR ->
                Snackbar.make(binding.root, R.string.photo_error, Snackbar.LENGTH_LONG).show()
        }
    }

    // ---------- Pole formuláře ----------

    /** Předvyplní pole údaji upravovaného poškození. Fotku řeší renderPhoto. */
    private fun fillForm(damage: DamageRecord) = with(binding) {
        etTitle.setText(damage.title)
        etDescription.setText(damage.description.orEmpty())
        etCost.setText(damage.repairCost?.let { Formatters.priceForInput(it) }.orEmpty())
        showDates()
    }

    // null hlášku skryje
    private fun showErrors(errors: DamageFormErrors) = with(binding) {
        tilTitle.error = errors.title?.let { getString(it) }
        tilRepairDate.error = errors.repairDate?.let { getString(it) }
        tilCost.error = errors.cost?.let { getString(it) }
    }

    /** Přesune kurzor na první chybné pole. Do data se nepíše, to jen zčervená. */
    private fun focusFirstError(errors: DamageFormErrors) {
        when {
            errors.title != null -> binding.etTitle.requestFocus()
            errors.cost != null -> binding.etCost.requestFocus()
        }
    }

    /** Přečte texty ze všech polí. */
    private fun readInput() = DamageFormInput(
        title = textOf(binding.etTitle),
        description = textOf(binding.etDescription),
        cost = textOf(binding.etCost)
    )

    // trim = odstraní mezery na začátku a na konci
    private fun textOf(field: TextView): String = field.text.toString().trim()

    // ---------- Mazání a zavření ----------

    /** Před smazáním požádá o potvrzení (D1). */
    private fun confirmDelete() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.delete_damage_title)
            .setMessage(R.string.delete_cannot_undo)
            .setNegativeButton(R.string.cancel, null) // null = jen zavře okno
            .setPositiveButton(R.string.delete) { _, _ -> viewModel.delete() }
            .show()
    }

    private fun close() {
        NavHostFragment.findNavController(this).popBackStack()
    }

    // View zaniká, uvolněním bindingu předejdeme úniku paměti
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}