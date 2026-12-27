package com.example.vanocni_aplikace

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.vanocni_aplikace.data.PlayerEntity

// Adapter dostává tři "co se má stát" funkce od fragmentu:
// klepnutí na řádek (výběr), na ✏️ (úprava) a na 🗑 (smazání).
// Adapter sám nic nemění, jen oznámí, že uživatel klepl.
class PlayerAdapter(
    private val onPlayerClick: (PlayerEntity) -> Unit,
    private val onEditClick: (PlayerEntity) -> Unit,
    private val onDeleteClick: (PlayerEntity) -> Unit
) : ListAdapter<PlayerEntity, PlayerAdapter.PlayerViewHolder>(DiffCallback) {

    private var activeId: Long? = null

    fun setActiveId(id: Long?) {
        activeId = id
        notifyDataSetChanged()
    }

    class PlayerViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val avatar: TextView = itemView.findViewById(R.id.itemAvatar)
        val name: TextView = itemView.findViewById(R.id.itemName)
        val activeMark: TextView = itemView.findViewById(R.id.itemActive)
        val editButton: TextView = itemView.findViewById(R.id.itemEdit)
        val deleteButton: TextView = itemView.findViewById(R.id.itemDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PlayerViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_player, parent, false)
        return PlayerViewHolder(view)
    }

    override fun onBindViewHolder(holder: PlayerViewHolder, position: Int) {
        val player = getItem(position)
        val isActive = player.id == activeId

        holder.avatar.text = player.avatar
        holder.name.text = player.name
        holder.itemView.setBackgroundResource(
            if (isActive) R.drawable.bg_avatar_selected else R.drawable.bg_player_item
        )
        holder.activeMark.visibility = if (isActive) View.VISIBLE else View.GONE

        // Tři oddělená klepnutí. Klepnutí na ikonku se nepředá celému řádku,
        // takže ✏️ a 🗑 nezpůsobí zároveň výběr hráče.
        holder.itemView.setOnClickListener { onPlayerClick(player) }
        holder.editButton.setOnClickListener { onEditClick(player) }
        holder.deleteButton.setOnClickListener { onDeleteClick(player) }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<PlayerEntity>() {
        override fun areItemsTheSame(old: PlayerEntity, new: PlayerEntity) = old.id == new.id
        override fun areContentsTheSame(old: PlayerEntity, new: PlayerEntity) = old == new
    }
}