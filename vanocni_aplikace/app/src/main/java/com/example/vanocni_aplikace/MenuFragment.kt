package com.example.vanocni_aplikace
import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController

class MenuFragment : Fragment(R.layout.fragment_menu) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Hrát: menu -> hra
        view.findViewById<Button>(R.id.playButton).setOnClickListener {
            findNavController().navigate(R.id.action_menu_to_game)
        }

        // Žebříček: menu -> žebříček
        view.findViewById<Button>(R.id.leaderboardButton).setOnClickListener {
            findNavController().navigate(R.id.action_menu_to_leaderboard)
        }

        // NOVÉ, Profil: menu -> profil
        view.findViewById<Button>(R.id.profileButton).setOnClickListener {
            findNavController().navigate(R.id.action_menu_to_profile)
        }
    }
}