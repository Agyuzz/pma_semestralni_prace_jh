package com.example.vanocni_aplikace

import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

// Rozšiřující funkce: přidá se k jakémukoli View a odsadí jeho obsah od lišt systému.
// Pozadí view zůstane vykreslené i pod lištami, jen obsah se posune.
fun View.applySystemBarsPadding() {
    // Zapamatujeme si původní odsazení z layoutu (u nás třeba 24dp), ať ho nepřepíšeme
    val left = paddingLeft
    val top = paddingTop
    val right = paddingRight
    val bottom = paddingBottom

    ViewCompat.setOnApplyWindowInsetsListener(this) { view, windowInsets ->
        // "Insets" = okraje obrazovky zabrané systémem. Bereme tři druhy:
        // lišty, výřez kamery a klávesnici (aby formulář v Profilu nezakryla).
        val insets = windowInsets.getInsets(
            WindowInsetsCompat.Type.systemBars()
                    or WindowInsetsCompat.Type.displayCutout()
                    or WindowInsetsCompat.Type.ime()
        )
        // Nové odsazení = původní + místo zabrané systémem
        view.setPadding(
            left + insets.left,
            top + insets.top,
            right + insets.right,
            bottom + insets.bottom
        )
        windowInsets
    }
    // Požádáme systém, ať okraje pošle (kdyby je view už dostalo dřív)
    ViewCompat.requestApplyInsets(this)
}