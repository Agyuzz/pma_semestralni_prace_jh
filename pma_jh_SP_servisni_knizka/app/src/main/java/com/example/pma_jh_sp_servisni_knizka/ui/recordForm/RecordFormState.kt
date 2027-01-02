package com.example.pma_jh_sp_servisni_knizka.ui.recordform

/** Texty v polích. Používá se při ukládání i při předvyplnění. */
data class RecordFormInput(
    val km: String,
    val price: String,
    val note: String
)

/** Chyby polí (ID textu ve strings.xml), null = bez chyby. */
data class RecordFormErrors(
    val item: Int? = null,
    val km: Int? = null,
    val price: Int? = null
) {
    val hasErrors: Boolean
        get() = listOf(item, km, price).any { it != null }
}

/** CLOSE = uloženo nebo smazáno, INVALID = formulář má chyby. */
enum class RecordFormEvent { CLOSE, INVALID }