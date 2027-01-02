package com.example.pma_jh_sp_servisni_knizka.ui.garage

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.pma_jh_sp_servisni_knizka.R
import com.example.pma_jh_sp_servisni_knizka.data.entity.Car
import com.example.pma_jh_sp_servisni_knizka.databinding.ItemCarBinding
import com.example.pma_jh_sp_servisni_knizka.util.Formatters
import androidx.appcompat.widget.PopupMenu
import com.example.pma_jh_sp_servisni_knizka.ui.common.showPhoto

/**
 * Plní karty aut daty.
 * @param onCarClick co se má stát po klepnutí na kartu (rozhoduje fragment)
 */
class CarAdapter(
    private val onCarClick: (Car) -> Unit,
    private val onEditClick: (Car) -> Unit,
    private val onDeleteClick: (Car) -> Unit
) : ListAdapter<CarListItem, CarAdapter.CarViewHolder>(DiffCallback) {

    /** Vytvoří prázdnou kartu. Karty se při posouvání používají opakovaně. */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CarViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return CarViewHolder(ItemCarBinding.inflate(inflater, parent, false))
    }

    /** Naplní kartu daty auta na dané pozici. */
    override fun onBindViewHolder(holder: CarViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    /** Drží jednu kartu a přístup k jejím prvkům. */
    inner class CarViewHolder(
        private val binding: ItemCarBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: CarListItem) {
            val car = item.car
            val context = binding.root.context
            binding.ivPhoto.showPhoto(car.photoPath, R.drawable.ic_directions_car)

            binding.tvActive.isVisible = item.isActive
            binding.tvName.text = car.name
            binding.tvSubtitle.text =
                context.getString(R.string.car_subtitle, car.brand, car.model, car.year)
            binding.tvPlate.text = car.licensePlate
            binding.tvKm.text =
                context.getString(R.string.km_value, Formatters.number(car.currentKm))

            binding.root.setOnClickListener { onCarClick(car) }
            binding.btnMenu.setOnClickListener { showMenu(car) }
        }
        /** Otevře menu u tří teček. */
        private fun showMenu(car: Car) {
            val popup = PopupMenu(binding.root.context, binding.btnMenu)
            popup.inflate(R.menu.car_item_menu)
            popup.setOnMenuItemClickListener { menuItem ->
                when (menuItem.itemId) {
                    R.id.action_edit -> {
                        onEditClick(car)
                        true // klepnutí jsme zpracovali
                    }
                    R.id.action_delete -> {
                        onDeleteClick(car)
                        true
                    }
                    else -> false
                }
            }
            popup.show()
        }
    }

    /** Porovná starý a nový seznam, aby se překreslily jen změněné karty. */
    private object DiffCallback : DiffUtil.ItemCallback<CarListItem>() {

        // Je to stejné auto?
        override fun areItemsTheSame(oldItem: CarListItem, newItem: CarListItem) =
            oldItem.car.id == newItem.car.id

        // Změnilo se na něm něco?
        override fun areContentsTheSame(oldItem: CarListItem, newItem: CarListItem) =
            oldItem == newItem
    }
}