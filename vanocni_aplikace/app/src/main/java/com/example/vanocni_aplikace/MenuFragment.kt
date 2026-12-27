package com.example.vanocni_aplikace

import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController

// Fragment = jedna "obrazovka" uvnitř Activity.
// Do závorky dáváme layout, který se má zobrazit:
// R.layout.fragment_menu odkazuje na soubor fragment_menu.xml z kroku 4.
class MenuFragment : Fragment(R.layout.fragment_menu){
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val playButton = view.findViewById<Button>(R.id.playButton)

        //Po kliknutí projdeme "šipkou" z nav_graph: menu -> hra
        playButton.setOnClickListener {
            findNavController().navigate(R.id.action_menu_to_game)
        }
    }
}