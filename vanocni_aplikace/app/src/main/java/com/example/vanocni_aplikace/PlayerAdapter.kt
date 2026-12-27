package com.example.vanocni_aplikace
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.vanocni_aplikace.data.PlayerEntity

// Adapter propojí seznam hráčů s řádky na obrazovce.
// ListAdapter + DiffUtil: při změně seznamu spočítá, co se skutečně změnilo,
// a překreslí jen to (plynulejší než překreslovat všechno).
// onPlayerClick = co se má stát po klepnutí na hráče (předá fragment).
class PlayerAdapter(
    private val onPlayerClick: (PlayerEntity) -> Unit
) : ListAdapter<PlayerEntity, PlayerAdapter.PlayerViewHolder>(DiffCallback) {

    // Id aktivního hráče, aby adapter věděl, který řádek zvýraznit
    private var activeId: Long? = null

    fun setActiveId(id: Long?) {
        activeId = id
        // U krátkého seznamu stačí překreslit vše
        notifyDataSetChanged()
    }

    // ViewHolder drží odkazy na prvky jednoho řádku,
    // aby se nemusely pokaždé znovu hledat přes findViewById.
    class PlayerViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val avatar: TextView = itemView.findViewById(R.id.itemAvatar)
        val name: TextView = itemView.findViewById(R.id.itemName)
        val activeMark: TextView = itemView.findViewById(R.id.itemActive)
    }

    // Vytvoří prázdný řádek z item_player.xml
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PlayerViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_player, parent, false)
        return PlayerViewHolder(view)
    }

    // Naplní řádek daty hráče na pozici "position"
    override fun onBindViewHolder(holder: PlayerViewHolder, position: Int) {
        val player = getItem(position)
        val isActive = player.id == activeId

        holder.avatar.text = player.avatar
        holder.name.text = player.name
        // Aktivní hráč: zlatý rámeček a ✔, ostatní: běžné pozadí
        holder.itemView.setBackgroundResource(
            if (isActive) R.drawable.bg_avatar_selected else R.drawable.bg_player_item
        )
        holder.activeMark.visibility = if (isActive) View.VISIBLE else View.GONE

        holder.itemView.setOnClickListener { onPlayerClick(player) }
    }

    // Jak poznat, že jde o stejného hráče / že se změnil obsah
    companion object DiffCallback : DiffUtil.ItemCallback<PlayerEntity>() {
        override fun areItemsTheSame(old: PlayerEntity, new: PlayerEntity) = old.id == new.id
        override fun areContentsTheSame(old: PlayerEntity, new: PlayerEntity) = old == new
    }
}