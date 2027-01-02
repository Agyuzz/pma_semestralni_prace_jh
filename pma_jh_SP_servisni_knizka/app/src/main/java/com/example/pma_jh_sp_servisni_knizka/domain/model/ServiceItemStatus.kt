package com.example.pma_jh_sp_servisni_knizka.domain.model

import com.example.pma_jh_sp_servisni_knizka.data.entity.ServiceItem
import com.example.pma_jh_sp_servisni_knizka.data.entity.ServiceRecord
import java.time.LocalDate

/**
 * Stav položky. Pořadí je důležité: od nejnaléhavějšího,
 * podle něj se vybírá horší stav a řadí seznam.
 */
enum class ItemState { OVERDUE, SOON, OK, NOT_RECORDED, NO_INTERVAL }

/**
 * Výsledek výpočtu pro jednu položku. Neukládá se, počítá se vždy znovu.
 */
data class ServiceItemStatus(
    val item: ServiceItem,
    val state: ItemState,
    val lastRecord: ServiceRecord? = null,
    val kmLeft: Int? = null,         // záporné = přejeto, null = km se nehlídají
    val nextDate: LocalDate? = null, // null = čas se nehlídá
    val daysLeft: Long? = null,      // záporné = po termínu
    val usage: Double = 0.0          // jaká část intervalu uběhla, 1.0 = celý
)