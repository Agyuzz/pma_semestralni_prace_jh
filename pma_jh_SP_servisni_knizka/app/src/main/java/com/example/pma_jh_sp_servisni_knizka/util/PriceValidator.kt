package com.example.pma_jh_sp_servisni_knizka.util

import com.example.pma_jh_sp_servisni_knizka.R

/** Kontrola a převod částek v Kč. */
object PriceValidator {

    private const val MAX_PRICE = 10_000_000.0

    // Číslice a nejvýše dvě desetinná místa za čárkou nebo tečkou
    private val PRICE_REGEX = Regex("""\d{1,8}([.,]\d{1,2})?""")

    /** "8500,50" -> 8500.5, null = prázdné nebo to není částka. */
    fun parse(value: String): Double? =
        if (PRICE_REGEX.matches(value)) value.replace(',', '.').toDouble() else null

    /** Nepovinná částka: prázdná je v pořádku. */
    fun check(value: String): Int? {
        if (value.isEmpty()) return null
        val price = parse(value)
        return if (price == null || price > MAX_PRICE) R.string.error_price else null
    }
}