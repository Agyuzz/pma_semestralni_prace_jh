package com.example.pma_jh_sp_servisni_knizka.ui.carform

/** Texty tak, jak je uživatel napsal do polí. */
data class CarFormInput(
    val name: String,
    val brand: String,
    val model: String,
    val year: String,
    val plate: String,
    val km: String
)

/** Chyby jednotlivých polí (ID textu ve strings.xml), null = bez chyby. */
data class CarFormErrors(
    val name: Int? = null,
    val brand: Int? = null,
    val model: Int? = null,
    val year: Int? = null,
    val plate: Int? = null,
    val fuel: Int? = null,
    val km: Int? = null
) {
    /** true, pokud má chybu aspoň jedno pole. */
    val hasErrors: Boolean
        get() = listOf(name, brand, model, year, plate, fuel, km).any { it != null }
}

/** Jednorázový výsledek klepnutí na Uložit. */
enum class CarFormEvent { SAVED, INVALID }