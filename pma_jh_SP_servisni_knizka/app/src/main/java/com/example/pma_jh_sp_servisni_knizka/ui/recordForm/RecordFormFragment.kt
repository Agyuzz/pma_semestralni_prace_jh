package com.example.pma_jh_sp_servisni_knizka.ui.recordform

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.NavHostFragment
import com.example.pma_jh_sp_servisni_knizka.R
import com.example.pma_jh_sp_servisni_knizka.data.entity.ServiceItem
import com.example.pma_jh_sp_servisni_knizka.databinding.FragmentRecordFormBinding
import com.example.pma_jh_sp_servisni_knizka.ui.common.showDatePicker
import com.example.pma_jh_sp_servisni_knizka.util.Formatters
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

/**
 * S8 Formulář záznamu – zápis a úprava provedeného servisu.
 */
class RecordFormFragment : Fragment() {

    // Binding existuje jen po dobu života view, proto může být null
    private var _binding: FragmentRecordFormBinding? = null

    // Pohodlný přístup bez otazníků, používat jen mezi onCreateView a onDestroyView
    private val binding get() = _binding!!

    // ViewModel přežije otočení displeje
    private val viewModel: RecordFormViewModel by viewModels { RecordFormViewModel.Factory }

    // Vytvoří view z fragment_record_form.xml
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRecordFormBinding.inflate(inflater, container, false)
        return binding.root
    }

    // View už existuje, můžeme nastavit reakce na klepnutí
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupToolbar()
        setupItemPicker()
        setupDate()
        setupErrorClearing()
        observeViewModel()
    }

    // ---------- Horní lišta ----------

    private fun setupToolbar() = with(binding.toolbar) {
        setTitle(
            if (viewModel.isEditing) {
                R.string.record_form_title_edit
            } else {
                R.string.record_form_title_new
            }
        )
        // Nový záznam není co mazat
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

    // ---------- Výběr položky ----------

    private fun setupItemPicker() {
        // position = kolikátou položku uživatel vybral
        binding.actvItem.setOnItemClickListener { _, _, position, _ ->
            viewModel.selectedItemId = viewModel.items.value[position].id
            viewModel.clearError { it.copy(item = null) }
        }
    }

    /** Naplní nabídku a ukáže vybranou položku. */
    private fun showItems(items: List<ServiceItem>) {
        binding.actvItem.setSimpleItems(items.map { it.name }.toTypedArray())

        val selected = items.find { it.id == viewModel.selectedItemId }
        // false = neotvírat přitom nabídku
        binding.actvItem.setText(selected?.name.orEmpty(), false)
    }

    // ---------- Datum ----------

    private fun setupDate() {
        showDate()
        binding.etDate.setOnClickListener { pickDate() }
        binding.tilDate.setEndIconOnClickListener { pickDate() }
    }

    private fun pickDate() {
        showDatePicker(R.string.pick_date, viewModel.date) { picked ->
            viewModel.date = picked
            showDate()
        }
    }

    private fun showDate() {
        binding.etDate.setText(Formatters.date(viewModel.date))
    }

    // ---------- Propojení s ViewModelem ----------

    /** Jakmile uživatel pole upraví, jeho chyba zmizí. */
    private fun setupErrorClearing() = with(binding) {
        etKm.doAfterTextChanged { viewModel.clearError { it.copy(km = null) } }
        etPrice.doAfterTextChanged { viewModel.clearError { it.copy(price = null) } }
    }

    /** Sleduje ViewModel, ale jen když je obrazovka vidět (STARTED). */
    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                // Každé sledování běží ve vlastní coroutine
                launch { viewModel.items.collect { showItems(it) } }
                launch { viewModel.errors.collect { showErrors(it) } }
                launch { viewModel.textsToFill.collect { fillForm(it) } }
                launch { viewModel.events.collect { handleEvent(it) } }
            }
        }
    }

    /** Zareaguje na jednorázovou událost z ViewModelu. */
    private fun handleEvent(event: RecordFormEvent) {
        when (event) {
            RecordFormEvent.CLOSE -> close()
            RecordFormEvent.INVALID -> focusFirstError(viewModel.errors.value)
        }
    }

    // ---------- Pole formuláře ----------

    /** Předvyplní textová pole a datum. */
    private fun fillForm(texts: RecordFormInput) = with(binding) {
        etKm.setText(texts.km)
        etPrice.setText(texts.price)
        etNote.setText(texts.note)
        showDate()
    }

    // null hlášku skryje
    private fun showErrors(errors: RecordFormErrors) = with(binding) {
        tilItem.error = errors.item?.let { getString(it) }
        tilKm.error = errors.km?.let { getString(it) }
        tilPrice.error = errors.price?.let { getString(it) }
    }

    /** Přesune kurzor na první chybné pole. */
    private fun focusFirstError(errors: RecordFormErrors) {
        when {
            errors.item != null -> binding.actvItem.requestFocus()
            errors.km != null -> binding.etKm.requestFocus()
            errors.price != null -> binding.etPrice.requestFocus()
        }
    }

    /** Přečte texty ze všech polí. */
    private fun readInput() = RecordFormInput(
        km = textOf(binding.etKm),
        price = textOf(binding.etPrice),
        note = textOf(binding.etNote)
    )

    // trim = odstraní mezery na začátku a na konci
    private fun textOf(field: TextView): String = field.text.toString().trim()

    // ---------- Mazání a zavření ----------

    /** Před smazáním požádá o potvrzení (D1). */
    private fun confirmDelete() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.delete_record_title)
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