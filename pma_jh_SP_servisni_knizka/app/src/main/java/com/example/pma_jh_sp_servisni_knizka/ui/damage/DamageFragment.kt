package com.example.pma_jh_sp_servisni_knizka.ui.damage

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
import com.example.pma_jh_sp_servisni_knizka.databinding.FragmentDamageBinding
import kotlinx.coroutines.launch

/**
 * S4 Poškození – seznam poškození aktivního auta.
 */
class DamageFragment : Fragment() {

    // Binding existuje jen po dobu života view, proto může být null
    private var _binding: FragmentDamageBinding? = null

    // Pohodlný přístup bez otazníků, používat jen mezi onCreateView a onDestroyView
    private val binding get() = _binding!!

    // ViewModel přežije otočení displeje
    private val viewModel: DamageViewModel by viewModels { DamageViewModel.Factory }

    // Klepnutí na kartu otevře poškození
    private val adapter = DamageAdapter(onClick = { damage -> openDamageForm(damage.id) })

    // Vytvoří view z fragment_damage.xml
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDamageBinding.inflate(inflater, container, false)
        return binding.root
    }

    // View už existuje, můžeme nastavit reakce na klepnutí
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.rvDamages.adapter = adapter
        binding.fabAddDamage.setOnClickListener { openDamageForm(damageId = 0) }

        // Při každé změně stavu překreslí obrazovku
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { render(it) }
            }
        }
    }

    /** Zobrazí obrazovku podle stavu z ViewModelu. */
    private fun render(state: DamageUiState) {
        when (state) {
            DamageUiState.Loading -> Unit // chvilka načítání, nic neukazujeme

            DamageUiState.NoCar -> {
                binding.toolbar.subtitle = null
                adapter.submitList(emptyList())
                binding.fabAddDamage.isVisible = false
                showEmpty(
                    icon = R.drawable.ic_garage,
                    title = R.string.no_car_title,
                    text = R.string.no_car_text,
                    button = R.string.add_car,
                    onClick = { openCarForm() }
                )
            }

            is DamageUiState.Content -> {
                binding.toolbar.subtitle = state.carName
                adapter.submitList(state.damages)
                binding.fabAddDamage.isVisible = state.damages.isNotEmpty()
                if (state.damages.isEmpty()) {
                    showEmpty(
                        icon = R.drawable.ic_car_crash,
                        title = R.string.damage_empty_title,
                        text = R.string.damage_empty_text,
                        button = R.string.add_damage,
                        onClick = { openDamageForm(damageId = 0) }
                    )
                } else {
                    binding.empty.root.isVisible = false
                }
            }
        }
    }

    /** Naplní a ukáže společný prázdný stav. */
    private fun showEmpty(icon: Int, title: Int, text: Int, button: Int, onClick: () -> Unit) {
        with(binding.empty) {
            ivEmpty.setImageResource(icon)
            tvEmptyTitle.setText(title)
            tvEmptyText.setText(text)
            btnEmpty.setText(button)
            btnEmpty.setOnClickListener { onClick() }
            root.isVisible = true
        }
    }

    /** Otevře formulář nového auta. */
    private fun openCarForm() {
        NavHostFragment.findNavController(this).navigate(R.id.carFormFragment)
    }

    /** Otevře formulář poškození, 0 = nové. */
    private fun openDamageForm(damageId: Long) {
        NavHostFragment.findNavController(this)
            .navigate(DamageFragmentDirections.actionDamageToDamageForm(damageId))
    }

    // View zaniká, uvolněním bindingu předejdeme úniku paměti
    override fun onDestroyView() {
        super.onDestroyView()
        binding.rvDamages.adapter = null // adaptér žije déle než view, proto ho odpojíme
        _binding = null
    }
}