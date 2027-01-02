package com.example.pma_jh_sp_servisni_knizka.ui.damageform

/** Texty z polí. Data si drží přímo ViewModel. */
data class DamageFormInput(
    val title: String,
    val description: String,
    val cost: String
)

/** Chyby polí (ID textu ve strings.xml), null = bez chyby. */
data class DamageFormErrors(
    val title: Int? = null,
    val repairDate: Int? = null,
    val cost: Int? = null
) {
    val hasErrors: Boolean
        get() = listOf(title, repairDate, cost).any { it != null }
}

/** CLOSE = uloženo nebo smazáno, INVALID = formulář má chyby, PHOTO_ERROR = fotka nešla načíst. */
enum class DamageFormEvent { CLOSE, INVALID, PHOTO_ERROR }