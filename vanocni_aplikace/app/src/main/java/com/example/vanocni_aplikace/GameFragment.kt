package com.example.vanocni_aplikace

import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updateLayoutParams
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.vanocni_aplikace.data.AppDatabase
import com.example.vanocni_aplikace.data.ProfileRepository
import com.example.vanocni_aplikace.data.ScoreEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class GameFragment : Fragment(R.layout.fragment_game) {

    private lateinit var gameView: GameView

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        gameView = view.findViewById(R.id.gameView)
        val exitButton = view.findViewById<View>(R.id.exitButton)

        // ---------- Lišty systému ----------
        // Hra se kreslí na celou plochu. Šipka zpět a texty se posunou pod stavovou lištu.
        val baseTopMargin = (exitButton.layoutParams as ViewGroup.MarginLayoutParams).topMargin
        ViewCompat.setOnApplyWindowInsetsListener(view) { _, windowInsets ->
            val bars = windowInsets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            // Šipka: původní odsazení 12dp + výška stavové lišty
            exitButton.updateLayoutParams<ViewGroup.MarginLayoutParams> {
                topMargin = baseTopMargin + bars.top
            }
            // Texty ve hře
            gameView.topInset = bars.top.toFloat()
            windowInsets
        }
        ViewCompat.requestApplyInsets(view)

        // ---------- Konec hry: uložení výsledku a obrazovka Konec hry ----------
        gameView.onGameOver = { score ->
            viewLifecycleOwner.lifecycleScope.launch {
                val database = AppDatabase.getInstance(requireContext())
                val scoreDao = database.scoreDao()

                // Kdo právě hrál? (id aktivního hráče z DataStore)
                val playerId = ProfileRepository(requireContext().applicationContext)
                    .activePlayerId.first()

                var best = score
                var isRecord = false

                // Uložit jen když hráč existuje (cizí klíč by jinak odmítl vložení)
                if (playerId != null && database.playerDao().getById(playerId) != null) {
                    val previousBest = scoreDao.getBestScore(playerId) ?: 0

                    // Nulové skóre neukládáme
                    if (score > 0) {
                        scoreDao.insert(
                            ScoreEntity(
                                playerId = playerId,
                                score = score,
                                date = System.currentTimeMillis()
                            )
                        )
                    }
                    isRecord = score > previousBest
                    best = maxOf(previousBest, score)
                }

                findNavController().navigate(
                    R.id.action_game_to_game_over,
                    bundleOf(
                        GameOverFragment.ARG_SCORE to score,
                        GameOverFragment.ARG_BEST to best,
                        GameOverFragment.ARG_IS_RECORD to isRecord
                    )
                )
            }
        }

        exitButton.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    override fun onResume() {
        super.onResume()
        gameView.start()
    }

    override fun onPause() {
        gameView.stop()
        super.onPause()
    }
}