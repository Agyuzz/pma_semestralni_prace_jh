package com.example.pma_jh_sp_servisni_knizka.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDate

/**
 * Poškození auta, např. po bouračce.
 */
@Entity(
    tableName = "damage_record",
    foreignKeys = [
        // Poškození patří autu. Se smazáním auta zmizí i jeho poškození
        ForeignKey(
            entity = Car::class,
            parentColumns = ["id"],
            childColumns = ["carId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("carId")]
)
data class DamageRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val carId: Long,
    val date: LocalDate,                // kdy se to stalo
    val title: String,
    val description: String? = null,    // co všechno je poškozené
    val repairDate: LocalDate? = null,  // null = zatím neopraveno
    val repairCost: Double? = null,     // cena opravy v Kč
    val photoPath: String? = null
)