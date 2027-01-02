package com.example.pma_jh_sp_servisni_knizka.util

import com.example.pma_jh_sp_servisni_knizka.R
import kotlin.math.roundToInt

/**
 * Pravidla pro pole formuláře auta.
 * Každá funkce vrací ID chybové hlášky, nebo null, když je hodnota v pořádku.
 */
object CarValidator {

    private const val MIN_YEAR = 1950
    private const val MAX_KM = 2_000_000

    // VIN nepoužívá písmena I, O, Q, aby se nepletla s 1 a 0
    private val VIN_REGEX = Regex("[A-HJ-NPR-Z0-9]{17}")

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

    /** Nepovinný VIN: prázdný je v pořádku. Očekává hodnotu z normalizeVin. */
    fun vin(value: String): Int? =
        if (value.isEmpty() || VIN_REGEX.matches(value)) null else R.string.error_car_vin

    /** Převede litry na cm³: "1,4" i "1.4" -> 1400. null = není to číslo. */
    fun parseEngine(value: String): Int? =
        value.replace(',', '.').toDoubleOrNull()?.let { (it * 1000).roundToInt() }

    /** Nepovinný objem motoru: prázdný, nebo nejvýše 10 litrů. */
    fun engine(value: String): Int? {
        if (value.isEmpty()) return null
        val ccm = parseEngine(value)
        return if (ccm == null || ccm !in 50..10_000) R.string.error_car_engine else null
    }

    /** Nepovinný výkon: prázdný, nebo 1 až 1500 kW. */
    fun power(value: String): Int? {
        if (value.isEmpty()) return null
        val kw = value.toIntOrNull()
        return if (kw == null || kw !in 1..1500) R.string.error_car_power else null
    }

    /** Odstraní mezery a převede VIN na velká písmena. */
    fun normalizeVin(value: String): String =
        value.filterNot { it.isWhitespace() }.uppercase()
}