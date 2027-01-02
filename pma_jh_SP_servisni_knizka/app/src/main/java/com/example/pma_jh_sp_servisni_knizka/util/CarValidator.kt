package com.example.pma_jh_sp_servisni_knizka.util

import com.example.pma_jh_sp_servisni_knizka.R

/**
 * Pravidla pro pole formuláře auta.
 * Každá funkce vrací ID chybové hlášky, nebo null, když je hodnota v pořádku.
 */
object CarValidator {

    private const val MIN_YEAR = 1950
    private const val MAX_KM = 2_000_000

    // 5 až 8 znaků, jen velká písmena bez diakritiky a číslice
    private val PLATE_REGEX = Regex("[A-Z0-9]{5,8}")

    /** Povinný text s omezenou délkou. */
    fun text(value: String, maxLength: Int, errorRes: Int): Int? =
        if (value.isBlank() || value.length > maxLength) errorRes else null

    /** Rok od 1950 do příštího roku. toIntOrNull vrátí null, když to není číslo. */
    fun year(value: String, currentYear: Int): Int? {
        val year = value.toIntOrNull()
        return if (year == null || year !in MIN_YEAR..currentYear + 1) {
            R.string.error_car_year
        } else {
            null
        }
    }

    /** Očekává SPZ už upravenou funkcí normalizePlate. */
    fun plate(value: String): Int? =
        if (PLATE_REGEX.matches(value)) null else R.string.error_car_plate

    fun km(value: String): Int? {
        val km = value.toIntOrNull()
        return if (km == null || km !in 0..MAX_KM) R.string.error_car_km else null
    }

    /** Sjednotí zápis SPZ: "1ab 2345" -> "1AB2345". */
    fun normalizePlate(value: String): String =
        value.filterNot { it.isWhitespace() }.uppercase()
}