package com.example.vanocni_aplikace

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController

// Obrazovka s výsledkem. Data dostává v argumentech (Bundle) od GameFragmentu.
class GameOverFragment : Fragment(R.layout.fragment_game_over) {

    companion object {
        // Názvy argumentů, aby se odesílatel a příjemce nepřeklepli
        const val ARG_SCORE = "score"
        const val ARG_BEST = "best"
        const val ARG_IS_RECORD = "isRecord"
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.applySystemBarsPadding()

        // Přečtení argumentů. "?:" = výchozí hodnota, kdyby argument chyběl.
        val score = arguments?.getInt(ARG_SCORE, 0) ?: 0
        val best = arguments?.getInt(ARG_BEST, 0) ?: 0
        val isRecord = arguments?.getBoolean(ARG_IS_RECORD, false) ?: false

        view.findViewById<TextView>(R.id.scoreText).text = score.toString()
        view.findViewById<TextView>(R.id.bestText).text = getString(R.string.game_over_best, best)
        // Hláška o rekordu jen když opravdu je rekord
        view.findViewById<TextView>(R.id.recordText).visibility =
            if (isRecord) View.VISIBLE else View.GONE

        // Hrát znovu: nová hra (akce z mapy, viz níže)
        view.findViewById<Button>(R.id.playAgainButton).setOnClickListener {
            findNavController().navigate(R.id.action_game_over_to_game)
        }

        // Menu: vrať se o obrazovku zpět, tj. do menu
        view.findViewById<Button>(R.id.menuButton).setOnClickListener {
            findNavController().popBackStack()
        }
    }
}