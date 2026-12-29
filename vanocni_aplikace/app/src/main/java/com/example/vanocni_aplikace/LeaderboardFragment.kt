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
import kotlinx.coroutines.launch

class LeaderboardFragment : Fragment(R.layout.fragment_leaderboard) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.applySystemBarsPadding()


        val scoreDao = AppDatabase.getInstance(requireContext()).scoreDao()

        val leaderboardList = view.findViewById<RecyclerView>(R.id.leaderboardList)
        val emptyText = view.findViewById<TextView>(R.id.emptyText)

        // Adapter bez parametrů (žebříček se jen zobrazuje)
        val adapter = ScoreAdapter()
        leaderboardList.layoutManager = LinearLayoutManager(requireContext())
        leaderboardList.adapter = adapter

        // Sleduj žebříček, dokud je obrazovka vidět
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                scoreDao.getLeaderboard().collect { scores ->
                    // Přidáme pořadí: první v seznamu = 1., druhý = 2. atd.
                    adapter.submitList(
                        scores.mapIndexed { index, score -> RankedScore(index + 1, score) }
                    )
                    emptyText.visibility = if (scores.isEmpty()) View.VISIBLE else View.GONE
                }
            }
        }

        view.findViewById<Button>(R.id.backButton).setOnClickListener {
            findNavController().popBackStack()
        }
    }
}