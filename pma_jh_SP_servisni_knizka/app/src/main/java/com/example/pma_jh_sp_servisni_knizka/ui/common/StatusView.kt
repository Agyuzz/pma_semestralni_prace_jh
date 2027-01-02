package com.example.pma_jh_sp_servisni_knizka.ui.common

import android.content.Context
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.example.pma_jh_sp_servisni_knizka.R
import com.example.pma_jh_sp_servisni_knizka.domain.model.ItemState
import com.example.pma_jh_sp_servisni_knizka.domain.model.ServiceItemStatus
import com.example.pma_jh_sp_servisni_knizka.util.Formatters
import kotlin.math.abs

/** Jak vypadá štítek jednoho stavu. Všechna čísla jsou ID z R. */
private class StateStyle(val text: Int, val icon: Int, val color: Int, val background: Int)

private fun styleOf(state: ItemState): StateStyle = when (state) {
    ItemState.OK -> StateStyle(
        R.string.state_ok, R.drawable.ic_check_circle,
        R.color.status_ok, R.color.status_ok_container
    )
    ItemState.SOON -> StateStyle(
        R.string.state_soon, R.drawable.ic_schedule,
        R.color.status_soon, R.color.status_soon_container
    )
    ItemState.OVERDUE -> StateStyle(
        R.string.state_overdue, R.drawable.ic_error,
        R.color.status_overdue, R.color.status_overdue_container
    )
    ItemState.NOT_RECORDED -> StateStyle(
        R.string.state_not_recorded, R.drawable.ic_info,
        R.color.status_neutral, R.color.status_neutral_container
    )
    ItemState.NO_INTERVAL -> StateStyle(
        R.string.state_no_interval, R.drawable.ic_info,
        R.color.status_neutral, R.color.status_neutral_container
    )
}

/** Ukáže stav textem, ikonou i barvou, aby nezáleželo jen na barvě. */
fun TextView.showState(state: ItemState) {
    val style = styleOf(state)
    val color = ContextCompat.getColor(context, style.color)

    setText(style.text)
    setTextColor(color)
    backgroundTintList = ContextCompat.getColorStateList(context, style.background)

    // mutate = vlastní kopie ikony, přebarvení neovlivní ostatní místa
    val icon = ContextCompat.getDrawable(context, style.icon)?.mutate()
    val size = (16 * resources.displayMetrics.density).toInt() // 16 dp v pixelech
    icon?.setBounds(0, 0, size, size)
    icon?.setTint(color)
    setCompoundDrawablesRelative(icon, null, null, null) // ikona před textem
}

/** Kdy je položka na řadě, např. "Zbývá 500 km · do 10. 3. 2027". */
fun ServiceItemStatus.dueText(context: Context): String = when (state) {
    ItemState.NOT_RECORDED -> context.getString(R.string.due_not_recorded)
    ItemState.NO_INTERVAL -> context.getString(R.string.due_no_interval)
    else -> listOfNotNull(kmText(context), dateText(context))
        .joinToString(" · ")
        .replaceFirstChar { it.uppercase() }
}

private fun ServiceItemStatus.kmText(context: Context): String? = kmLeft?.let {
    val text = if (it >= 0) R.string.due_km_left else R.string.due_km_over
    context.getString(text, Formatters.number(abs(it))) // abs = bez znaménka minus
}

private fun ServiceItemStatus.dateText(context: Context): String? = nextDate?.let {
    val isOver = (daysLeft ?: 0) < 0
    val text = if (isOver) R.string.due_date_over else R.string.due_date
    context.getString(text, Formatters.date(it))
}