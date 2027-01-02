package com.example.pma_jh_sp_servisni_knizka.ui.service

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.pma_jh_sp_servisni_knizka.R
import com.example.pma_jh_sp_servisni_knizka.databinding.ItemHistoryBinding
import com.example.pma_jh_sp_servisni_knizka.util.Formatters

/**
 * Plní řádky historie: servisy i opravy poškození.
 * @param onClick co se má stát po klepnutí na řádek
 */
class HistoryAdapter(
    private val onClick: (HistoryEntry) -> Unit
) : ListAdapter<HistoryEntry, HistoryAdapter.HistoryViewHolder>(DiffCallback) {

    /** Vytvoří prázdný řádek. */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoryViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return HistoryViewHolder(ItemHistoryBinding.inflate(inflater, parent, false))
    }

    /** Naplní řádek daty na dané pozici. */
    override fun onBindViewHolder(holder: HistoryViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    /** Drží jeden řádek a přístup k jeho prvkům. */
    inner class HistoryViewHolder(
        private val binding: ItemHistoryBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(entry: HistoryEntry) {
            when (entry) {
                is HistoryEntry.Service -> bindService(entry)
                is HistoryEntry.Repair -> bindRepair(entry)
            }
            binding.root.setOnClickListener { onClick(entry) }
        }

        private fun bindService(entry: HistoryEntry.Service) {
            val context = binding.root.context
            binding.ivType.setImageResource(R.drawable.ic_car_repair)
            binding.tvTitle.text = entry.itemName
            binding.tvDetail.text = context.getString(
                R.string.history_date_km,
                Formatters.date(entry.date),
                Formatters.number(entry.record.km)
            )
            bindPrice(entry.record.price)
        }

        private fun bindRepair(entry: HistoryEntry.Repair) {
            val context = binding.root.context
            binding.ivType.setImageResource(R.drawable.ic_car_crash)
            binding.tvTitle.text = context.getString(R.string.history_repair, entry.damage.title)
            binding.tvDetail.text = Formatters.date(entry.date) // poškození nemá tachometr
            bindPrice(entry.damage.repairCost)
        }

        /** Cena se ukáže, jen když je vyplněná. */
        private fun bindPrice(price: Double?) {
            binding.tvPrice.isVisible = price != null
            if (price != null) {
                binding.tvPrice.text = binding.root.context
                    .getString(R.string.price_value, Formatters.price(price))
            }
        }
    }

    /** Porovná starý a nový seznam, aby se překreslily jen změněné řádky. */
    private object DiffCallback : DiffUtil.ItemCallback<HistoryEntry>() {

        // Stejný řádek = stejný druh a stejné ID
        override fun areItemsTheSame(oldItem: HistoryEntry, newItem: HistoryEntry): Boolean =
            when (oldItem) {
                is HistoryEntry.Service ->
                    newItem is HistoryEntry.Service && oldItem.record.id == newItem.record.id
                is HistoryEntry.Repair ->
                    newItem is HistoryEntry.Repair && oldItem.damage.id == newItem.damage.id
            }

        override fun areContentsTheSame(oldItem: HistoryEntry, newItem: HistoryEntry): Boolean =
            oldItem == newItem
    }
}