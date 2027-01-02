package com.example.pma_jh_sp_servisni_knizka.ui.service

import com.example.pma_jh_sp_servisni_knizka.data.entity.DamageRecord
import com.example.pma_jh_sp_servisni_knizka.data.entity.ServiceRecord
import java.time.LocalDate

/**
 * Jeden řádek historie. Je to buď servis, nebo oprava poškození.
 * Společné mají datum, podle něj se řadí.
 */
sealed interface HistoryEntry {
    val date: LocalDate

    /** Provedený servis, např. výměna oleje. */
    data class Service(
        val record: ServiceRecord,
        val itemName: String
    ) : HistoryEntry {
        override val date: LocalDate get() = record.date
    }

    /** Opravené poškození. Data zůstávají v tabulce poškození, tady se jen ukazují. */
    data class Repair(
        val damage: DamageRecord,
        override val date: LocalDate // datum opravy
    ) : HistoryEntry
}