package com.example.pma_jh_sp_servisni_knizka.ui.itemform

/** Texty tak, jak je uživatel napsal do polí. */
data class ItemFormInput(
    val name: String,
    val intervalKm: String,
    val intervalMonths: String
)

/** Chyby polí (ID textu ve strings.xml), null = bez chyby. */
data class ItemFormErrors(
    val name: Int? = null,
    val intervalKm: Int? = null,
    val intervalMonths: Int? = null
) {
    val hasErrors: Boolean
        get() = listOf(name, intervalKm, intervalMonths).any { it != null }
}

/** CLOSE = uloženo nebo smazáno, INVALID = formulář má chyby. */
enum class ItemFormEvent { CLOSE, INVALID }