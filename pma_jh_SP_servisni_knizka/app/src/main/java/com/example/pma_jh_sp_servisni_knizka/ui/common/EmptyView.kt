package com.example.pma_jh_sp_servisni_knizka.ui.common

import androidx.core.view.isVisible
import com.example.pma_jh_sp_servisni_knizka.databinding.ViewEmptyBinding

/** Naplní a ukáže prázdný stav z view_empty.xml. Všechna čísla jsou ID z R. */
fun ViewEmptyBinding.show(
    icon: Int,
    title: Int,
    text: Int,
    button: Int,
    onClick: () -> Unit
) {
    ivEmpty.setImageResource(icon)
    tvEmptyTitle.setText(title)
    tvEmptyText.setText(text)
    btnEmpty.setText(button)
    btnEmpty.setOnClickListener { onClick() }
    root.isVisible = true
}