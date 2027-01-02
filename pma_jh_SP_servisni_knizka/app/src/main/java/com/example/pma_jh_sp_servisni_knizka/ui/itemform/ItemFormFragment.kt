package com.example.pma_jh_sp_servisni_knizka.ui.itemform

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
import com.example.pma_jh_sp_servisni_knizka.databinding.FragmentItemFormBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

/**
 * S7 Formulář položky – založení a úprava sledované položky.
 */
class ItemFormFragment : Fragment() {

    // Binding existuje jen po dobu života view, proto může být null
    private var _binding: FragmentItemFormBinding? = null

    // Pohodlný přístup bez otazníků, používat jen mezi onCreateView a onDestroyView
    private val binding get() = _binding!!

    // ViewModel přežije otočení displeje
    private val viewModel: ItemFormViewModel by viewModels { ItemFormViewModel.Factory }

    // Vytvoří view z fragment_item_form.xml
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentItemFormBinding.inflate(inflater, container, false)
        return binding.root
    }

    // View už existuje, můžeme nastavit reakce na klepnutí
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupToolbar()
        setupErrorClearing()
        observeViewModel()
    }

    private fun setupToolbar() = with(binding.toolbar) {
        setTitle(
            if (viewModel.isEditing) R.string.item_form_title_edit else R.string.item_form_title_new
        )
        // Novou položku není co mazat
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

    /** Jakmile uživatel pole upraví, jeho chyba zmizí. */
    private fun setupErrorClearing() = with(binding) {
        etName.doAfterTextChanged { viewModel.clearError { it.copy(name = null) } }
        etIntervalKm.doAfterTextChanged { viewModel.clearError { it.copy(intervalKm = null) } }
        etIntervalMonths.doAfterTextChanged {
            viewModel.clearError { it.copy(intervalMonths = null) }
        }
    }

    /** Sleduje ViewModel, ale jen když je obrazovka vidět (STARTED). */
    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                // Každé sledování běží ve vlastní coroutine
                launch { viewModel.errors.collect { showErrors(it) } }
                launch { viewModel.itemToFill.collect { fillForm(it) } }
                launch { viewModel.events.collect { handleEvent(it) } }
            }
        }
    }

    /** Zareaguje na jednorázovou událost z ViewModelu. */
    private fun handleEvent(event: ItemFormEvent) {
        when (event) {
            ItemFormEvent.CLOSE -> close()
            ItemFormEvent.INVALID -> focusFirstError(viewModel.errors.value)
        }
    }

    /** Předvyplní pole údaji upravované položky. */
    private fun fillForm(item: ServiceItem) = with(binding) {
        etName.setText(item.name)
        etIntervalKm.setText(item.intervalKm?.toString().orEmpty())
        etIntervalMonths.setText(item.intervalMonths?.toString().orEmpty())
    }

    // null hlášku skryje
    private fun showErrors(errors: ItemFormErrors) = with(binding) {
        tilName.error = errors.name?.let { getString(it) }
        tilIntervalKm.error = errors.intervalKm?.let { getString(it) }
        tilIntervalMonths.error = errors.intervalMonths?.let { getString(it) }
    }

    /** Přesune kurzor na první chybné pole. */
    private fun focusFirstError(errors: ItemFormErrors) {
        when {
            errors.name != null -> binding.etName.requestFocus()
            errors.intervalKm != null -> binding.etIntervalKm.requestFocus()
            errors.intervalMonths != null -> binding.etIntervalMonths.requestFocus()
        }
    }

    /** Přečte texty ze všech polí. */
    private fun readInput() = ItemFormInput(
        name = textOf(binding.etName),
        intervalKm = textOf(binding.etIntervalKm),
        intervalMonths = textOf(binding.etIntervalMonths)
    )

    // trim = odstraní mezery na začátku a na konci
    private fun textOf(field: TextView): String = field.text.toString().trim()

    /** Zjistí počet záznamů a požádá o potvrzení (D1). */
    private fun confirmDelete() {
        viewLifecycleOwner.lifecycleScope.launch {
            val records = viewModel.countRecords()
            MaterialAlertDialogBuilder(requireContext())
                .setTitle(getString(R.string.delete_item_title, textOf(binding.etName)))
                .setMessage(getString(R.string.delete_item_message, records))
                .setNegativeButton(R.string.cancel, null) // null = jen zavře okno
                .setPositiveButton(R.string.delete) { _, _ -> viewModel.delete() }
                .show()
        }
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