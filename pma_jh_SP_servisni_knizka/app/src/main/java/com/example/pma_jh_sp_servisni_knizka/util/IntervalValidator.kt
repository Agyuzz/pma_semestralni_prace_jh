package com.example.pma_jh_sp_servisni_knizka.util

import com.example.pma_jh_sp_servisni_knizka.R

/** Kontrola intervalů sledované položky. Obě pole jsou nepovinná. */
object IntervalValidator {

    fun km(value: String): Int? = check(value, max = 1_000_000)

    fun months(value: String): Int? = check(value, max = 240)

    // Prázdné je v pořádku, jinak celé číslo od 1 do max
    private fun check(value: String, max: Int): Int? {
        if (value.isEmpty()) return null
        val number = value.toIntOrNull()
        return if (number == null || number !in 1..max) R.string.error_interval else null
    }
}