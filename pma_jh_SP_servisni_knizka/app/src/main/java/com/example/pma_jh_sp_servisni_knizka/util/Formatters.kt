package com.example.pma_jh_sp_servisni_knizka.util

import java.text.NumberFormat
import java.util.Locale

/** Převod hodnot na text pro uživatele. */
object Formatters {

    /** Oddělí tisíce podle jazyka telefonu, česky 120000 -> "120 000". */
    fun number(value: Int): String = NumberFormat.getIntegerInstance().format(value)

    /** Objem v cm³ jako litry, česky 1400 -> "1,4". */
    fun liters(ccm: Int): String =
        String.format(Locale.getDefault(), "%.1f", ccm / 1000.0)
}