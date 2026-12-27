package com.example.vanocni_aplikace

import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController

class GameFragment : Fragment(R.layout.fragment_game) {

    // onViewCreated se zavolá ve chvíli, kdy je layout hotový a "nafouknutý".
    // Teprve tady můžeme hledat prvky (tlačítka, texty) a nastavovat jim chování.
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        //Najdeme tlačítko podle ID z XML...(@+id/backButton)
        val backButton = view.findViewById<Button>(R.id.backButton)

        //Po kliknutí se vrátíme na předchozí obrazovku - popBackStack() = vrať se o krok zpět.
        backButton.setOnClickListener {
            findNavController().popBackStack()
        }
    }

}