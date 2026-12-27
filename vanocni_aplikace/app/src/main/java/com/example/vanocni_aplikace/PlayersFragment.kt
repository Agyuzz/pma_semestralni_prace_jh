package com.example.vanocni_aplikace
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.vanocni_aplikace.data.AppDatabase
import com.example.vanocni_aplikace.data.ProfileRepository
import kotlinx.coroutines.launch

class PlayersFragment : Fragment(R.layout.fragment_players) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val playerDao = AppDatabase.getInstance(requireContext()).playerDao()
        val repository = ProfileRepository(requireContext().applicationContext)

        val playersList = view.findViewById<RecyclerView>(R.id.playersList)
        val emptyText = view.findViewById<TextView>(R.id.emptyText)

        // Adapter: po klepnutí na hráče ho uložíme jako aktivního
        val adapter = PlayerAdapter { player ->
            viewLifecycleOwner.lifecycleScope.launch {
                repository.setActivePlayer(player.id)
            }
        }
        // LayoutManager: řádky pod sebe
        playersList.layoutManager = LinearLayoutManager(requireContext())
        playersList.adapter = adapter

        // Sledování dat. repeatOnLifecycle(STARTED): sleduje se jen, dokud je
        // obrazovka viditelná, a po odchodu se sledování samo zastaví.
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {

                // 1) Seznam hráčů z Roomu (Flow se obnoví při každé změně tabulky)
                launch {
                    playerDao.getAll().collect { players ->
                        adapter.submitList(players)
                        // Prázdný seznam: ukaž nápovědu
                        emptyText.visibility = if (players.isEmpty()) View.VISIBLE else View.GONE
                    }
                }

                // 2) Id aktivního hráče z DataStore (pro zvýraznění řádku)
                launch {
                    repository.activePlayerId.collect { id ->
                        adapter.setActiveId(id)
                    }
                }
            }
        }

        // Nový hráč: otevře formulář
        view.findViewById<Button>(R.id.newPlayerButton).setOnClickListener {
            findNavController().navigate(R.id.action_players_to_profile)
        }

        view.findViewById<Button>(R.id.backButton).setOnClickListener {
            findNavController().popBackStack()
        }
    }
}