package com.example.pma_jh_sp_servisni_knizka.ui.carform

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.NavHostFragment
import com.example.pma_jh_sp_servisni_knizka.databinding.FragmentCarFormBinding

/**
 * S3 Formulář auta – založení a úprava auta.
 */
class CarFormFragment : Fragment() {

    // Binding existuje jen po dobu života view, proto může být null
    private var _binding: FragmentCarFormBinding? = null

    // Pohodlný přístup bez otazníků, používat jen mezi onCreateView a onDestroyView
    private val binding get() = _binding!!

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

        // Křížek zavře formulář a vrátí uživatele tam, odkud přišel
        binding.toolbar.setNavigationOnClickListener {
            NavHostFragment.findNavController(this).popBackStack()
        }
    }

    // View zaniká, uvolněním bindingu předejdeme úniku paměti
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}