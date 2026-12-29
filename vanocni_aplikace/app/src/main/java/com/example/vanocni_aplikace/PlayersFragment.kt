package com.example.vanocni_aplikace

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.vanocni_aplikace.data.AppDatabase
import com.example.vanocni_aplikace.data.PlayerEntity
import com.example.vanocni_aplikace.data.ProfileRepository
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class PlayersFragment : Fragment(R.layout.fragment_players) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.applySystemBarsPadding()

        val playerDao = AppDatabase.getInstance(requireContext()).playerDao()
        val repository = ProfileRepository(requireContext().applicationContext)

        val playersList = view.findViewById<RecyclerView>(R.id.playersList)
        val emptyText = view.findViewById<TextView>(R.id.emptyText)

        // Skutečné smazání hráče a oprava aktivního hráče.
        fun deletePlayer(player: PlayerEntity) {
            viewLifecycleOwner.lifecycleScope.launch {
                // Smazali jsme právě toho, kdo hraje? (zjistíme PŘED smazáním)
                val wasActive = repository.activePlayerId.first() == player.id

                playerDao.delete(player)   // díky CASCADE zmizí i jeho výsledky

                if (wasActive) {
                    // Aktivní hráč zmizel, přepni na prvního zbylého (nebo zruš výběr)
                    val remaining = playerDao.getAll().first()
                    if (remaining.isNotEmpty()) {
                        repository.setActivePlayer(remaining.first().id)
                    } else {
                        repository.clearActivePlayer()
                    }
                }
            }
        }

        // Potvrzovací dialog před smazáním (nevratná akce, proto se uživatele zeptáme)
        fun confirmDelete(player: PlayerEntity) {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.players_delete_title)
                // getString s parametrem doplní jméno za %1$s
                .setMessage(getString(R.string.players_delete_message, player.name))
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete) { _, _ -> deletePlayer(player) }
                .show()
        }

        val adapter = PlayerAdapter(
            // Klepnutí na řádek: vyber aktivního hráče
            onPlayerClick = { player ->
                viewLifecycleOwner.lifecycleScope.launch {
                    repository.setActivePlayer(player.id)
                }
            },
            // ✏️: otevři formulář a předej mu id hráče
            onEditClick = { player ->
                findNavController().navigate(
                    R.id.action_players_to_profile,
                    bundleOf(ProfileFragment.ARG_PLAYER_ID to player.id)
                )
            },
            // 🗑: nejdřív se zeptej
            onDeleteClick = { player -> confirmDelete(player) }
        )
        playersList.layoutManager = LinearLayoutManager(requireContext())
        playersList.adapter = adapter

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    playerDao.getAll().collect { players ->
                        adapter.submitList(players)
                        emptyText.visibility = if (players.isEmpty()) View.VISIBLE else View.GONE
                    }
                }
                launch {
                    repository.activePlayerId.collect { id -> adapter.setActiveId(id) }
                }
            }
        }

        view.findViewById<Button>(R.id.newPlayerButton).setOnClickListener {
            // Bez argumentu = režim "nový hráč"
            findNavController().navigate(R.id.action_players_to_profile)
        }

        view.findViewById<Button>(R.id.backButton).setOnClickListener {
            findNavController().popBackStack()
        }
    }
}