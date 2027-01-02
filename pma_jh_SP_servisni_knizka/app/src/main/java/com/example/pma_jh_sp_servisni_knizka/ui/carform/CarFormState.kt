package com.example.pma_jh_sp_servisni_knizka.ui.carform

/** Texty tak, jak je uživatel napsal do polí. */
data class CarFormInput(
    val name: String,
    val brand: String,
    val model: String,
    val year: String,
    val plate: String,
    val km: String,
    val vin: String,
    val engine: String,
    val power: String,
)

/** Chyby jednotlivých polí (ID textu ve strings.xml), null = bez chyby. */
data class CarFormErrors(
    val name: Int? = null,
    val brand: Int? = null,
    val model: Int? = null,
    val year: Int? = null,
    val plate: Int? = null,
    val fuel: Int? = null,
    val km: Int? = null,
    val vin: Int? = null,
    val engine: Int? = null,
    val power: Int? = null,
) {
    /** true, pokud má chybu aspoň jedno pole. */
    val hasErrors: Boolean
        get() = listOf(name, brand, model, year, plate, vin, fuel, engine, power, km)
            .any { it != null }
}

/** SAVED = uloženo, INVALID = formulář má chyby, PHOTO_ERROR = fotka nešla načíst. */
enum class CarFormEvent { SAVED, INVALID, PHOTO_ERROR }