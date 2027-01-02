package com.example.pma_jh_sp_servisni_knizka.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Sledovaná položka auta, např. výměna oleje každých 15 000 km / 12 měsíců.
 */
@Entity(
    tableName = "service_item",
    foreignKeys = [
        // Položka patří autu. CASCADE = se smazáním auta se smaže i položka
        ForeignKey(
            entity = Car::class,
            parentColumns = ["id"],      // sloupec v tabulce car
            childColumns = ["carId"],    // sloupec v této tabulce
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("carId")] // zrychlí hledání položek podle auta
)
data class ServiceItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val carId: Long,
    val name: String,
    val intervalKm: Int? = null,     // null = nehlídá se podle km
    val intervalMonths: Int? = null  // null = nehlídá se podle času
)