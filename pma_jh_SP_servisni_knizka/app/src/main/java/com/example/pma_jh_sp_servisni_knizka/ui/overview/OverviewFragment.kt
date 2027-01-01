package com.example.pma_jh_sp_servisni_knizka.ui.overview

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.pma_jh_sp_servisni_knizka.databinding.FragmentOverviewBinding

/**
 * S1 Přehled – úvodní obrazovka aplikace.
 * Později zobrazí aktivní auto, nejbližší termíny a rychlé akce.
 */
class OverviewFragment : Fragment() {

    // Binding existuje jen po dobu života view, proto může být null
    private var _binding: FragmentOverviewBinding? = null

    // Pohodlný přístup bez otazníků, používat jen mezi onCreateView a onDestroyView
    private val binding get() = _binding!!

    // Vytvoří view z XML layoutu
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOverviewBinding.inflate(inflater, container, false)
        return binding.root
    }

    // View zaniká, fragment ale může žít dál. Uvolněním bindingu předejdeme úniku paměti
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}