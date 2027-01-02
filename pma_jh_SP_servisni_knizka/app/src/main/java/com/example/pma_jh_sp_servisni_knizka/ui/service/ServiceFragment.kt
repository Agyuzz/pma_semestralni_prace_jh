package com.example.pma_jh_sp_servisni_knizka.ui.service

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.pma_jh_sp_servisni_knizka.databinding.FragmentServiceBinding


class ServiceFragment : Fragment() {

    // Binding existuje jen po dobu života view, proto může být null
    private var _binding: FragmentServiceBinding? = null

    // Pohodlný přístup bez otazníků, používat jen mezi onCreateView a onDestroyView
    private val binding get() = _binding!!

    // Vytvoří view z fragment_garage.xml
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentServiceBinding.inflate(inflater, container, false)
        return binding.root
    }

    // View zaniká, uvolněním bindingu předejdeme úniku paměti
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}