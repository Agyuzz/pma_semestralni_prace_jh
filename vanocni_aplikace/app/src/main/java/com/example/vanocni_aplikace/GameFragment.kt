package com.example.vanocni_aplikace

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController

class GameFragment : Fragment(R.layout.fragment_game) {

    // Odkaz na herní view, abychom ho mohli spouštět a zastavovat
    private lateinit var gameView: GameView

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        gameView = view.findViewById(R.id.gameView)

        view.findViewById<View>(R.id.exitButton).setOnClickListener {
            findNavController().popBackStack()
        }
    }

    // onResume: obrazovka je vidět a aktivní => rozjeď hru
    override fun onResume() {
        super.onResume()
        gameView.start()
    }

    // onPause: uživatel odchází (nebo zamkl telefon) => zastav hru, ať nebere baterii
    override fun onPause() {
        gameView.stop()
        super.onPause()
    }
}