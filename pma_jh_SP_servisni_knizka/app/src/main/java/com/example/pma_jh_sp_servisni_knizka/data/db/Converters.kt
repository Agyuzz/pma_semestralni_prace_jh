package com.example.pma_jh_sp_servisni_knizka.data.db

import androidx.room.TypeConverter
import java.time.LocalDate

/**
 * Převody typů, které SQLite neumí uložit přímo.
 * FuelType tu být nemusí, enum si Room převádí na text sám.
 */
class Converters {

    /** Ukládání: datum -> počet dní od 1. 1. 1970. */
    @TypeConverter
    fun fromLocalDate(date: LocalDate?): Long? = date?.toEpochDay()

    /** Čtení: počet dní -> datum. Prázdná hodnota zůstane prázdná. */
    @TypeConverter
    fun toLocalDate(epochDay: Long?): LocalDate? =
        epochDay?.let { LocalDate.ofEpochDay(it) }
}