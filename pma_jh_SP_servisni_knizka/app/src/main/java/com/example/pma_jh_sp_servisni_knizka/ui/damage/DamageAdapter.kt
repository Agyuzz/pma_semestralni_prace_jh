package com.example.pma_jh_sp_servisni_knizka.ui.damage

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.pma_jh_sp_servisni_knizka.R
import com.example.pma_jh_sp_servisni_knizka.data.entity.DamageRecord
import com.example.pma_jh_sp_servisni_knizka.databinding.ItemDamageBinding
import com.example.pma_jh_sp_servisni_knizka.util.Formatters
import com.example.pma_jh_sp_servisni_knizka.ui.common.showPhoto

/**
 * Plní karty poškození daty.
 * @param onClick co se má stát po klepnutí na kartu
 */
class DamageAdapter(
    private val onClick: (DamageRecord) -> Unit
) : ListAdapter<DamageRecord, DamageAdapter.DamageViewHolder>(DiffCallback) {

    /** Vytvoří prázdnou kartu. */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DamageViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return DamageViewHolder(ItemDamageBinding.inflate(inflater, parent, false))
    }

    /** Naplní kartu daty na dané pozici. */
    override fun onBindViewHolder(holder: DamageViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    /** Drží jednu kartu a přístup k jejím prvkům. */
    inner class DamageViewHolder(
        private val binding: ItemDamageBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(damage: DamageRecord) {
            val context = binding.root.context
            binding.ivPhoto.showPhoto(damage.photoPath, R.drawable.ic_car_crash)

            binding.tvTitle.text = damage.title
            binding.tvDate.text = Formatters.date(damage.date)

            // Cena se ukáže, jen když je vyplněná
            binding.tvCost.isVisible = damage.repairCost != null
            damage.repairCost?.let {
                binding.tvCost.text = context.getString(R.string.price_value, Formatters.price(it))
            }

            bindStatus(damage)
            binding.root.setOnClickListener { onClick(damage) }
        }

        /** Štítek: zelený s datem opravy, nebo oranžový "Neopraveno". */
        private fun bindStatus(damage: DamageRecord) {
            val context = binding.root.context
            val repairDate = damage.repairDate

            val textColor: Int
            val backgroundColor: Int
            if (repairDate != null) {
                binding.tvStatus.text =
                    context.getString(R.string.damage_repaired, Formatters.date(repairDate))
                textColor = R.color.status_ok
                backgroundColor = R.color.status_ok_container
            } else {
                binding.tvStatus.setText(R.string.damage_not_repaired)
                textColor = R.color.status_soon
                backgroundColor = R.color.status_soon_container
            }
            binding.tvStatus.setTextColor(ContextCompat.getColor(context, textColor))
            // Tint přebarví pozadí štítku, tvar z bg_badge zůstane
            binding.tvStatus.backgroundTintList =
                ContextCompat.getColorStateList(context, backgroundColor)
        }
    }

    /** Porovná starý a nový seznam, aby se překreslily jen změněné karty. */
    private object DiffCallback : DiffUtil.ItemCallback<DamageRecord>() {
        override fun areItemsTheSame(oldItem: DamageRecord, newItem: DamageRecord) =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: DamageRecord, newItem: DamageRecord) =
            oldItem == newItem
    }
}