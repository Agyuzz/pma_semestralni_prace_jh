package com.example.pma_jh_sp_servisni_knizka.ui.garage

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.pma_jh_sp_servisni_knizka.databinding.FragmentGarageBinding
import androidx.navigation.fragment.NavHostFragment
import com.example.pma_jh_sp_servisni_knizka.R

/**
 * S2 Garáž – seznam aut a výběr aktivního auta.
 */
class GarageFragment : Fragment() {

    // Binding existuje jen po dobu života view, proto může být null
    private var _binding: FragmentGarageBinding? = null

    // Pohodlný přístup bez otazníků, používat jen mezi onCreateView a onDestroyView
    private val binding get() = _binding!!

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

        //tlačítko + otevře formulář nového auta
        binding.fabAddCar.setOnClickListener {
            NavHostFragment.findNavController(this)
                .navigate(R.id.action_garage_to_carForm)
        }
    }

    // View zaniká, uvolněním bindingu předejdeme úniku paměti
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}