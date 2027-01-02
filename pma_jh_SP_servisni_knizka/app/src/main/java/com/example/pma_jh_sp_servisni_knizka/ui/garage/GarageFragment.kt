package com.example.pma_jh_sp_servisni_knizka.ui.garage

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
import com.example.pma_jh_sp_servisni_knizka.data.entity.Car
import com.example.pma_jh_sp_servisni_knizka.databinding.FragmentGarageBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

/**
 * S2 Garáž – seznam aut a výběr aktivního auta.
 */
class GarageFragment : Fragment() {

    // Binding existuje jen po dobu života view, proto může být null
    private var _binding: FragmentGarageBinding? = null

    // Pohodlný přístup bez otazníků, používat jen mezi onCreateView a onDestroyView
    private val binding get() = _binding!!

    // ViewModel přežije otočení displeje
    private val viewModel: GarageViewModel by viewModels { GarageViewModel.Factory }

    // Vytvoří view z fragment_garage.xml
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentGarageBinding.inflate(inflater, container, false)
        return binding.root
    }

    // View už existuje, můžeme nastavit reakce na klepnutí
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Tlačítko + otevře formulář nového auta
        binding.fabAddCar.setOnClickListener { openCarForm(carId = 0) }
        setupEmptyState()

        val adapter = CarAdapter(
            // Klepnutí na kartu nastaví auto jako aktivní
            onCarClick = { car -> viewModel.setActive(car) },
            // Upravit v menu otevře formulář s tímto autem
            onEditClick = { car -> openCarForm(car.id) },
            // Smazat se nejdřív zeptá
            onDeleteClick = { car -> confirmDelete(car) }
        )
        binding.rvCars.adapter = adapter

        // Při každé změně pošle adaptéru nový seznam
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.cars.collect { cars ->
                    if (cars == null) return@collect // ještě se načítá
                    adapter.submitList(cars)
                    // Bez aut ukáže prázdný stav, ten má vlastní tlačítko místo +
                    binding.empty.root.isVisible = cars.isEmpty()
                    binding.fabAddCar.isVisible = cars.isNotEmpty()
                }
            }
        }
    }

    /** Doplní obsah společného prázdného stavu. */
    private fun setupEmptyState() = with(binding.empty) {
        ivEmpty.setImageResource(R.drawable.ic_garage)
        tvEmptyTitle.setText(R.string.garage_empty_title)
        tvEmptyText.setText(R.string.garage_empty_text)
        btnEmpty.setText(R.string.add_car)
        btnEmpty.setOnClickListener { openCarForm(carId = 0) }
    }

    /** Zjistí, co všechno se smaže, a požádá o potvrzení (D1). */
    private fun confirmDelete(car: Car) {
        viewLifecycleOwner.lifecycleScope.launch {
            val counts = viewModel.getCounts(car)
            MaterialAlertDialogBuilder(requireContext())
                .setTitle(getString(R.string.delete_car_title, car.name))
                .setMessage(
                    getString(
                        R.string.delete_car_message,
                        counts.items, counts.records, counts.damages
                    )
                )
                .setNegativeButton(R.string.cancel, null) // null = jen zavře okno
                .setPositiveButton(R.string.delete) { _, _ -> viewModel.delete(car) }
                .show()
        }
    }

    /** Otevře formulář auta, 0 = nové auto. */
    private fun openCarForm(carId: Long) {
        NavHostFragment.findNavController(this)
            .navigate(GarageFragmentDirections.actionGarageToCarForm(carId))
    }

    // View zaniká, uvolněním bindingu předejdeme úniku paměti
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}