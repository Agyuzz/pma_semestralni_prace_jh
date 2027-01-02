package com.example.pma_jh_sp_servisni_knizka.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDate

/**
 * Jeden provedený servis. Auto se zjistí přes položku, proto tu není carId.
 */
@Entity(
    tableName = "service_record",
    foreignKeys = [
        // Záznam patří položce. Se smazáním položky zmizí i její záznamy
        ForeignKey(
            entity = ServiceItem::class,
            parentColumns = ["id"],
            childColumns = ["serviceItemId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("serviceItemId")]
)
data class ServiceRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val serviceItemId: Long,
    val date: LocalDate,         // datum provedení
    val km: Int,                 // stav km při servisu
    val price: Double? = null,   // cena v Kč, null = neuvedeno
    val note: String? = null
)