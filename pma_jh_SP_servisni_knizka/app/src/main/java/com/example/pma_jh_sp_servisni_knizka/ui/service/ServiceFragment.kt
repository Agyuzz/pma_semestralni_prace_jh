package com.example.pma_jh_sp_servisni_knizka.ui.service

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.NavHostFragment
import com.example.pma_jh_sp_servisni_knizka.R
import com.example.pma_jh_sp_servisni_knizka.databinding.FragmentServiceBinding
import com.example.pma_jh_sp_servisni_knizka.ui.common.show
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

/**
 * S6 Servis – sledované položky a historie aktivního auta.
 */
class ServiceFragment : Fragment() {

    // Binding existuje jen po dobu života view, proto může být null
    private var _binding: FragmentServiceBinding? = null

    // Pohodlný přístup bez otazníků, používat jen mezi onCreateView a onDestroyView
    private val binding get() = _binding!!

    // ViewModel přežije otočení displeje
    private val viewModel: ServiceViewModel by viewModels { ServiceViewModel.Factory }

    // Sekce Sledované položky
    private val itemAdapter = ServiceItemAdapter(
        // Klepnutí na kartu otevře úpravu položky
        onClick = { item -> openItemForm(item.id) },
        // Tlačítko otevře zápis servisu s vybranou položkou
        onRecordClick = { item -> openRecordForm(recordId = 0, presetItemId = item.id) }
    )

    // Sekce Historie, podle druhu řádku otevře servis nebo poškození
    private val historyAdapter = HistoryAdapter(
        onClick = { entry ->
            when (entry) {
                is HistoryEntry.Service ->
                    openRecordForm(recordId = entry.record.id, presetItemId = 0)
                is HistoryEntry.Repair -> openDamageForm(entry.damage.id)
            }
        }
    )

    // Vytvoří view z fragment_service.xml
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentServiceBinding.inflate(inflater, container, false)
        return binding.root
    }

    // View už existuje, můžeme nastavit reakce na klepnutí
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupSectionToggle()

        // Překreslí se při změně dat i při přepnutí sekce
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                combine(viewModel.state, viewModel.showHistory) { state, showHistory ->
                    state to showHistory // dvojice hodnot
                }.collect { (state, showHistory) -> render(state, showHistory) }
            }
        }
    }

    /** Přepínač Sledované položky / Historie. */
    private fun setupSectionToggle() {
        // Po návratu na obrazovku zvýrazní naposledy vybranou sekci
        binding.toggleSection.check(
            if (viewModel.showHistory.value) R.id.btnHistory else R.id.btnItems
        )
        binding.toggleSection.addOnButtonCheckedListener { _, checkedId, isChecked ->
            // Volá se i pro tlačítko, které se právě vypnulo, to nás nezajímá
            if (isChecked) viewModel.setShowHistory(checkedId == R.id.btnHistory)
        }
    }

    /** Zobrazí obrazovku podle stavu z ViewModelu. */
    private fun render(state: ServiceUiState, showHistory: Boolean) {
        when (state) {
            ServiceUiState.Loading -> Unit // chvilka načítání, nic neukazujeme
            ServiceUiState.NoCar -> renderNoCar()
            is ServiceUiState.Content -> {
                binding.toolbar.subtitle = state.carName
                binding.toggleSection.isVisible = true
                if (showHistory) renderHistory(state) else renderItems(state)
            }
        }
    }

    private fun renderNoCar() {
        binding.toolbar.subtitle = null
        binding.toggleSection.isVisible = false
        binding.fabAdd.isVisible = false
        binding.rvService.isVisible = false
        binding.empty.show(
            icon = R.drawable.ic_garage,
            title = R.string.no_car_title,
            text = R.string.no_car_text,
            button = R.string.add_car,
            onClick = { openCarForm() }
        )
    }

    private fun renderItems(state: ServiceUiState.Content) {
        // Adaptér vyměníme, jen když je tam jiný, jinak by seznam skočil nahoru
        if (binding.rvService.adapter !== itemAdapter) binding.rvService.adapter = itemAdapter
        itemAdapter.submitList(state.items)
        binding.rvService.isVisible = state.items.isNotEmpty()

        binding.fabAdd.isVisible = state.items.isNotEmpty()
        binding.fabAdd.contentDescription = getString(R.string.add_item)
        binding.fabAdd.setOnClickListener { openItemForm(itemId = 0) }

        if (state.items.isEmpty()) showNoItems() else binding.empty.root.isVisible = false
    }

    private fun renderHistory(state: ServiceUiState.Content) {
        if (binding.rvService.adapter !== historyAdapter) {
            binding.rvService.adapter = historyAdapter
        }
        historyAdapter.submitList(state.history)
        binding.rvService.isVisible = state.history.isNotEmpty()

        // Bez sledované položky není k čemu servis zapsat
        binding.fabAdd.isVisible = state.history.isNotEmpty() && state.items.isNotEmpty()
        binding.fabAdd.contentDescription = getString(R.string.add_record)
        binding.fabAdd.setOnClickListener { openRecordForm(recordId = 0, presetItemId = 0) }

        when {
            state.history.isNotEmpty() -> binding.empty.root.isVisible = false
            state.items.isEmpty() -> showNoItems() // nejdřív je potřeba založit položku
            else -> binding.empty.show(
                icon = R.drawable.ic_car_repair,
                title = R.string.history_empty_title,
                text = R.string.history_empty_text,
                button = R.string.add_record,
                onClick = { openRecordForm(recordId = 0, presetItemId = 0) }
            )
        }
    }

    /** Prázdný stav s výzvou k založení první položky. */
    private fun showNoItems() {
        binding.empty.show(
            icon = R.drawable.ic_car_repair,
            title = R.string.items_empty_title,
            text = R.string.items_empty_text,
            button = R.string.add_item,
            onClick = { openItemForm(itemId = 0) }
        )
    }

    // ---------- Přechody na jiné obrazovky ----------

    /** Otevře formulář nového auta. */
    private fun openCarForm() {
        NavHostFragment.findNavController(this).navigate(R.id.carFormFragment)
    }

    /** Otevře formulář položky, 0 = nová. */
    private fun openItemForm(itemId: Long) {
        NavHostFragment.findNavController(this)
            .navigate(ServiceFragmentDirections.actionServiceToItemForm(itemId))
    }

    /** Otevře zápis servisu. recordId 0 = nový, presetItemId 0 = nic nepředvybrat. */
    private fun openRecordForm(recordId: Long, presetItemId: Long) {
        NavHostFragment.findNavController(this).navigate(
            ServiceFragmentDirections.actionServiceToRecordForm(
                recordId = recordId,
                presetItemId = presetItemId
            )
        )
    }

    /** Otevře poškození, kterého se oprava týká. */
    private fun openDamageForm(damageId: Long) {
        NavHostFragment.findNavController(this)
            .navigate(ServiceFragmentDirections.actionServiceToDamageForm(damageId))
    }

    // View zaniká, uvolněním bindingu předejdeme úniku paměti
    override fun onDestroyView() {
        super.onDestroyView()
        binding.rvService.adapter = null // adaptéry žijí déle než view, proto je odpojíme
        _binding = null
    }
}