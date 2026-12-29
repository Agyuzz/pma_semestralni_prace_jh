package com.example.vanocni_aplikace

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.vanocni_aplikace.data.ScoreWithPlayer
import java.text.DateFormat
import java.util.Date

// Řádek + jeho pořadí. Pořadí držíme v datech (ne podle pozice v adapteru).
data class RankedScore(val rank: Int, val data: ScoreWithPlayer)

// Adapter už nepotřebuje žádnou funkci "co se stane po klepnutí": žebříček se jen zobrazuje.
class ScoreAdapter : ListAdapter<RankedScore, ScoreAdapter.ScoreViewHolder>(DiffCallback) {

    // Formát data a času podle jazyka telefonu. Vytvoříme jednou, ne pro každý řádek.
    private val dateFormat = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)

    class ScoreViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val rank: TextView = itemView.findViewById(R.id.itemRank)
        val avatar: TextView = itemView.findViewById(R.id.itemAvatar)
        val name: TextView = itemView.findViewById(R.id.itemName)
        val date: TextView = itemView.findViewById(R.id.itemDate)
        val score: TextView = itemView.findViewById(R.id.itemScore)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ScoreViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_score, parent, false)
        return ScoreViewHolder(view)
    }

    override fun onBindViewHolder(holder: ScoreViewHolder, position: Int) {
        val row = getItem(position)
        val item = row.data

        // Medaile pro 1. až 3. místo, jinak číslo s tečkou
        holder.rank.text = when (row.rank) {
            1 -> "🥇"
            2 -> "🥈"
            3 -> "🥉"
            else -> "${row.rank}."
        }
        holder.avatar.text = item.playerAvatar
        holder.name.text = item.playerName
        holder.date.text = dateFormat.format(Date(item.date))
        holder.score.text = item.score.toString()
    }

    companion object DiffCallback : DiffUtil.ItemCallback<RankedScore>() {
        override fun areItemsTheSame(old: RankedScore, new: RankedScore) =
            old.data.scoreId == new.data.scoreId

        override fun areContentsTheSame(old: RankedScore, new: RankedScore) = old == new
    }
}