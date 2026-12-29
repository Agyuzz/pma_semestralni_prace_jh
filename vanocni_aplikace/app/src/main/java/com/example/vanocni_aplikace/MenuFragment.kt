package com.example.vanocni_aplikace

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.example.vanocni_aplikace.data.AppDatabase
import com.example.vanocni_aplikace.data.PlayerEntity
import com.example.vanocni_aplikace.data.ProfileRepository
import kotlinx.coroutines.launch

class MenuFragment : Fragment(R.layout.fragment_menu) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.applySystemBarsPadding()

        val playerDao = AppDatabase.getInstance(requireContext()).playerDao()
        val repository = ProfileRepository(requireContext().applicationContext)

        val playerChip = view.findViewById<TextView>(R.id.playerChip)

        // Právě aktivní hráč (null = žádný). Slouží i tlačítku Hrát.
        var currentPlayer: PlayerEntity? = null

        // Sleduj id aktivního hráče a podle něj načti hráče z databáze.
        // repeatOnLifecycle(STARTED): sleduje se, dokud je menu vidět. Když se vrátíš
        // ze seznamu hráčů (kde jsi třeba hráče přejmenoval), sledování se rozběhne
        // znovu, takže štítek ukáže vždy aktuální údaje.
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                repository.activePlayerId.collect { id ->
                    // id == null: nikdo není vybraný. getById vrátí null, když hráč neexistuje.
                    currentPlayer = if (id != null) playerDao.getById(id) else null

                    val player = currentPlayer
                    playerChip.text = if (player != null) {
                        getString(R.string.menu_playing_as, player.avatar, player.name)
                    } else {
                        getString(R.string.menu_no_player)
                    }
                }
            }
        }

        // Klepnutí na štítek: seznam hráčů (přepnutí, úprava, nový hráč)
        playerChip.setOnClickListener {
            findNavController().navigate(R.id.action_menu_to_players)
        }

        // Hrát: bez hráče nejde hrát (výsledek by neměl komu patřit)
        view.findViewById<Button>(R.id.playButton).setOnClickListener {
            if (currentPlayer == null) {
                Toast.makeText(requireContext(), R.string.menu_need_player, Toast.LENGTH_SHORT).show()
                findNavController().navigate(R.id.action_menu_to_players)
            } else {
                findNavController().navigate(R.id.action_menu_to_game)
            }
        }

        view.findViewById<Button>(R.id.leaderboardButton).setOnClickListener {
            findNavController().navigate(R.id.action_menu_to_leaderboard)
        }

        // Tlačítko "Hráči" (id zůstalo profileButton)
        view.findViewById<Button>(R.id.profileButton).setOnClickListener {
            findNavController().navigate(R.id.action_menu_to_players)
        }
    }
}