package com.example.pma_jh_sp_servisni_knizka.ui.service

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.pma_jh_sp_servisni_knizka.R
import com.example.pma_jh_sp_servisni_knizka.data.entity.ServiceItem
import com.example.pma_jh_sp_servisni_knizka.databinding.ItemServiceItemBinding
import com.example.pma_jh_sp_servisni_knizka.util.Formatters

/**
 * Plní karty sledovaných položek.
 * @param onClick klepnutí na kartu (úprava položky)
 * @param onRecordClick klepnutí na "Zapsat servis"
 */
class ServiceItemAdapter(
    private val onClick: (ServiceItem) -> Unit,
    private val onRecordClick: (ServiceItem) -> Unit
) : ListAdapter<ServiceItem, ServiceItemAdapter.ItemViewHolder>(DiffCallback) {

    /** Vytvoří prázdnou kartu. */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ItemViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return ItemViewHolder(ItemServiceItemBinding.inflate(inflater, parent, false))
    }

    /** Naplní kartu daty na dané pozici. */
    override fun onBindViewHolder(holder: ItemViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    /** Drží jednu kartu a přístup k jejím prvkům. */
    inner class ItemViewHolder(
        private val binding: ItemServiceItemBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: ServiceItem) {
            binding.tvName.text = item.name
            binding.tvInterval.text = intervalText(binding.root.context, item)
            binding.root.setOnClickListener { onClick(item) }
            binding.btnRecord.setOnClickListener { onRecordClick(item) }
        }

        /** Složí text intervalu, např. "Každých 15 000 km / 12 měs." */
        private fun intervalText(context: Context, item: ServiceItem): String {
            // listOfNotNull vynechá to, co není vyplněné
            val parts = listOfNotNull(
                item.intervalKm?.let {
                    context.getString(R.string.km_value, Formatters.number(it))
                },
                item.intervalMonths?.let { context.getString(R.string.interval_months, it) }
            )
            return if (parts.isEmpty()) {
                context.getString(R.string.interval_none)
            } else {
                context.getString(R.string.interval_every, parts.joinToString(" / "))
            }
        }
    }

    /** Porovná starý a nový seznam, aby se překreslily jen změněné karty. */
    private object DiffCallback : DiffUtil.ItemCallback<ServiceItem>() {
        override fun areItemsTheSame(oldItem: ServiceItem, newItem: ServiceItem) =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: ServiceItem, newItem: ServiceItem) =
            oldItem == newItem
    }
}