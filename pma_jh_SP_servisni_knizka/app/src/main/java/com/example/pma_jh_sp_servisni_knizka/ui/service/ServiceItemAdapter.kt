package com.example.pma_jh_sp_servisni_knizka.ui.service

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.pma_jh_sp_servisni_knizka.R
import com.example.pma_jh_sp_servisni_knizka.data.entity.ServiceItem
import com.example.pma_jh_sp_servisni_knizka.databinding.ItemServiceItemBinding
import com.example.pma_jh_sp_servisni_knizka.domain.model.ServiceItemStatus
import com.example.pma_jh_sp_servisni_knizka.ui.common.dueText
import com.example.pma_jh_sp_servisni_knizka.ui.common.showState
import com.example.pma_jh_sp_servisni_knizka.util.Formatters

/**
 * Plní karty sledovaných položek včetně stavu a termínu.
 * @param onClick klepnutí na kartu (úprava položky)
 * @param onRecordClick klepnutí na "Zapsat servis"
 */
class ServiceItemAdapter(
    private val onClick: (ServiceItem) -> Unit,
    private val onRecordClick: (ServiceItem) -> Unit
) : ListAdapter<ServiceItemStatus, ServiceItemAdapter.ItemViewHolder>(DiffCallback) {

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

        fun bind(status: ServiceItemStatus) {
            val context = binding.root.context
            val item = status.item

            binding.tvState.showState(status.state)
            binding.tvName.text = item.name
            binding.tvDue.text = status.dueText(context)

            // Bez intervalu by řádek jen opakoval, co říká štítek
            binding.tvInterval.isVisible =
                item.intervalKm != null || item.intervalMonths != null
            binding.tvInterval.text = intervalText(context, item)

            // Poslední servis se ukáže, jen když nějaký je
            binding.tvLast.isVisible = status.lastRecord != null
            status.lastRecord?.let {
                binding.tvLast.text = context.getString(
                    R.string.last_service, Formatters.date(it.date), Formatters.number(it.km)
                )
            }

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
            return context.getString(R.string.interval_every, parts.joinToString(" / "))
        }
    }

    /** Porovná starý a nový seznam, aby se překreslily jen změněné karty. */
    private object DiffCallback : DiffUtil.ItemCallback<ServiceItemStatus>() {
        override fun areItemsTheSame(oldItem: ServiceItemStatus, newItem: ServiceItemStatus) =
            oldItem.item.id == newItem.item.id

        override fun areContentsTheSame(oldItem: ServiceItemStatus, newItem: ServiceItemStatus) =
            oldItem == newItem
    }
}