package com.example.pma_jh_sp_servisni_knizka.ui.overview

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.pma_jh_sp_servisni_knizka.databinding.ItemDeadlineBinding
import com.example.pma_jh_sp_servisni_knizka.domain.model.ServiceItemStatus
import com.example.pma_jh_sp_servisni_knizka.ui.common.dueText
import com.example.pma_jh_sp_servisni_knizka.ui.common.showState

/**
 * Plní karty nejbližších termínů na Přehledu.
 * @param onClick co se má stát po klepnutí na kartu
 */
class DeadlineAdapter(
    private val onClick: () -> Unit
) : ListAdapter<ServiceItemStatus, DeadlineAdapter.DeadlineViewHolder>(DiffCallback) {

    /** Vytvoří prázdnou kartu. */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DeadlineViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return DeadlineViewHolder(ItemDeadlineBinding.inflate(inflater, parent, false))
    }

    /** Naplní kartu daty na dané pozici. */
    override fun onBindViewHolder(holder: DeadlineViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    /** Drží jednu kartu a přístup k jejím prvkům. */
    inner class DeadlineViewHolder(
        private val binding: ItemDeadlineBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(status: ServiceItemStatus) {
            binding.tvName.text = status.item.name
            binding.tvDue.text = status.dueText(binding.root.context)
            binding.tvState.showState(status.state)
            binding.root.setOnClickListener { onClick() }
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