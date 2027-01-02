package com.example.pma_jh_sp_servisni_knizka.ui.overview

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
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
import com.example.pma_jh_sp_servisni_knizka.databinding.DialogKmBinding
import com.example.pma_jh_sp_servisni_knizka.databinding.FragmentOverviewBinding
import com.example.pma_jh_sp_servisni_knizka.ui.common.show
import com.example.pma_jh_sp_servisni_knizka.ui.common.showPhoto
import com.example.pma_jh_sp_servisni_knizka.util.CarValidator
import com.example.pma_jh_sp_servisni_knizka.util.Formatters
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

/**
 * S1 Přehled – úvodní obrazovka aplikace.
 * Zobrazuje aktivní auto, nejbližší termíny a rychlé akce.
 */
class OverviewFragment : Fragment() {

    // Binding existuje jen po dobu života view, proto může být null
    private var _binding: FragmentOverviewBinding? = null

    // Pohodlný přístup bez otazníků, používat jen mezi onCreateView a onDestroyView
    private val binding get() = _binding!!

    // ViewModel přežije otočení displeje
    private val viewModel: OverviewViewModel by viewModels { OverviewViewModel.Factory }

    // Klepnutí na termín přepne na záložku Servis
    private val deadlineAdapter = DeadlineAdapter(onClick = { openTab(R.id.serviceFragment) })

    // Vytvoří view z XML layoutu
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOverviewBinding.inflate(inflater, container, false)
        return binding.root
    }

    // View už existuje, můžeme nastavit reakce na klepnutí
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.rvDeadlines.adapter = deadlineAdapter
        binding.btnChangeCar.setOnClickListener { openTab(R.id.garageFragment) }
        binding.btnShowAll.setOnClickListener { openTab(R.id.serviceFragment) }
        binding.btnAddDamage.setOnClickListener { openForm(R.id.damageFormFragment) }

        // Při každé změně stavu překreslí obrazovku
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { render(it) }
            }
        }
    }

    // ---------- Vykreslení ----------

    /** Zobrazí obrazovku podle stavu z ViewModelu. */
    private fun render(state: OverviewUiState) {
        when (state) {
            OverviewUiState.Loading -> Unit // chvilka načítání, nic neukazujeme

            OverviewUiState.NoCar -> {
                binding.content.isVisible = false
                binding.empty.show(
                    icon = R.drawable.ic_garage,
                    title = R.string.no_car_title,
                    text = R.string.no_car_text,
                    button = R.string.add_car,
                    onClick = { openForm(R.id.carFormFragment) }
                )
            }

            is OverviewUiState.Content -> {
                binding.empty.root.isVisible = false
                binding.content.isVisible = true
                renderCar(state.car)
                renderDeadlines(state)
            }
        }
    }

    private fun renderCar(car: Car) = with(binding) {
        ivCar.showPhoto(car.photoPath, R.drawable.ic_directions_car)
        tvCarName.text = car.name
        tvCarSubtitle.text = getString(R.string.car_subtitle, car.brand, car.model, car.year)
        tvCarPlate.text = car.licensePlate
        tvCarKm.text = getString(R.string.km_value, Formatters.number(car.currentKm))
        btnUpdateKm.setOnClickListener { showKmDialog(car) }
    }

    private fun renderDeadlines(state: OverviewUiState.Content) {
        deadlineAdapter.submitList(state.deadlines)
        binding.tvAllGood.isVisible = state.isAllGood
        binding.btnShowAll.isVisible = state.hasItems

        // Bez sledované položky není k čemu servis zapsat, nabídneme ji založit
        val recordTarget =
            if (state.hasItems) R.id.recordFormFragment else R.id.itemFormFragment
        binding.btnAddRecord.setOnClickListener { openForm(recordTarget) }

        // Výzva se ukáže, jen když nemáme žádný termín
        val showHint = state.deadlines.isEmpty()
        binding.tvHint.isVisible = showHint
        binding.btnHint.isVisible = showHint
        binding.tvHint.setText(
            if (state.hasItems) R.string.overview_no_records else R.string.overview_no_items
        )
        binding.btnHint.setText(if (state.hasItems) R.string.add_record else R.string.add_item)
        binding.btnHint.setOnClickListener { openForm(recordTarget) }
    }

    // ---------- Aktualizace tachometru (D2) ----------

    private fun showKmDialog(car: Car) {
        val dialogBinding = DialogKmBinding.inflate(layoutInflater)
        dialogBinding.etKm.setText(car.currentKm.toString())
        dialogBinding.etKm.selectAll() // stačí rovnou psát nové číslo
        dialogBinding.etKm.doAfterTextChanged { dialogBinding.tilKm.error = null }

        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.update_km)
            .setView(dialogBinding.root)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.save, null)
            .show()

        // Vlastní reakce až po zobrazení, jinak by se okno zavřelo i při chybě
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val text = dialogBinding.etKm.text.toString().trim()
            val error = kmError(text, car.currentKm)
            if (error == null) {
                viewModel.updateKm(car, text.toInt())
                dialog.dismiss()
            } else {
                dialogBinding.tilKm.error = error
            }
        }
    }

    /** Vrátí text chyby, nebo null. Snížit tachometr jde jen v úpravě auta (P18). */
    private fun kmError(text: String, currentKm: Int): String? {
        val invalid = CarValidator.km(text)
        return when {
            invalid != null -> getString(invalid)
            text.toInt() < currentKm ->
                getString(R.string.error_km_lower, Formatters.number(currentKm))
            else -> null
        }
    }

    // ---------- Přechody na jiné obrazovky ----------

    /** Přepne záložku stejně, jako by uživatel klepl na spodní lištu. */
    private fun openTab(tabId: Int) {
        requireActivity()
            .findViewById<BottomNavigationView>(R.id.bottomNav)
            .selectedItemId = tabId
    }

    /** Otevře formulář pro nový záznam (všechna ID mají výchozí hodnotu 0). */
    private fun openForm(formId: Int) {
        NavHostFragment.findNavController(this).navigate(formId)
    }

    // View zaniká, uvolněním bindingu předejdeme úniku paměti
    override fun onDestroyView() {
        super.onDestroyView()
        binding.rvDeadlines.adapter = null // adaptér žije déle než view, proto ho odpojíme
        _binding = null
    }
}