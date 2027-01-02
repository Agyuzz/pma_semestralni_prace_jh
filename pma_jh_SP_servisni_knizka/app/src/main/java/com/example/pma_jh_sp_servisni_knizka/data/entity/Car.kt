package com.example.pma_jh_sp_servisni_knizka.data.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.pma_jh_sp_servisni_knizka.domain.model.FuelType

/**
 * Tabulka aut. Jedna instance = jeden řádek.
 */
@Entity(
    tableName = "car",
    // Unikátní index: databáze nedovolí dvě auta se stejnou SPZ
    indices = [Index(value = ["licensePlate"], unique = true)]
)
data class Car(
    // 0 = nové auto, skutečné ID přidělí databáze
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val brand: String,
    val model: String,
    val year: Int,
    val licensePlate: String,       // velká písmena bez mezer
    val fuelType: FuelType,
    val currentKm: Int,
    val vin: String? = null,        // 17 znaků, null = neuvedeno
    val engineCcm: Int? = null,     // obsah motoru v cm³, null = neuvedeno
    val powerKw: Int? = null,       // výkon motoru v kW, null = neuvedeno
    val photoPath: String? = null   // ? = nepovinné, cesta k souboru s fotkou
)