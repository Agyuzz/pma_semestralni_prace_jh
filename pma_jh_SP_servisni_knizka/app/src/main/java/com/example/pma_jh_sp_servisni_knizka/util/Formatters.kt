package com.example.pma_jh_sp_servisni_knizka.util

import java.text.NumberFormat
import java.util.Locale
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.math.BigDecimal

/** Převod hodnot na text pro uživatele. */
object Formatters {

    /** Oddělí tisíce podle jazyka telefonu, česky 120000 -> "120 000". */
    fun number(value: Int): String = NumberFormat.getIntegerInstance().format(value)

    /** Objem v cm³ jako litry, česky 1400 -> "1,4". */
    fun liters(ccm: Int): String =
        String.format(Locale.getDefault(), "%.1f", ccm / 1000.0)

    /** Datum podle jazyka telefonu, česky "2. 1. 2027". */
    fun date(value: LocalDate): String =
        value.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))

    /** Částka s nejvýše 2 desetinnými místy, česky 8500.5 -> "8 500,5". */
    fun price(value: Double): String =
        NumberFormat.getNumberInstance().apply { maximumFractionDigits = 2 }.format(value)

    /** Částka do políčka, bez mezer mezi tisíci: 8500.5 -> "8500,5". */
    fun priceForInput(value: Double): String =
        BigDecimal.valueOf(value).stripTrailingZeros().toPlainString().replace('.', ',')
}