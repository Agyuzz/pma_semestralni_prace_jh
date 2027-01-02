package com.example.pma_jh_sp_servisni_knizka.domain

import com.example.pma_jh_sp_servisni_knizka.data.entity.ServiceItem
import com.example.pma_jh_sp_servisni_knizka.data.entity.ServiceRecord
import com.example.pma_jh_sp_servisni_knizka.domain.model.ItemState
import com.example.pma_jh_sp_servisni_knizka.domain.model.ServiceItemStatus
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * Počítá, kdy je sledovaná položka znovu na řadě.
 * Nezná databázi ani obrazovku: dostane údaje, vrátí výsledek.
 */
object ServiceCalculator {

    // Od kdy upozorňovat, že se termín blíží
    const val SOON_KM = 1_000
    const val SOON_DAYS = 30L

    /**
     * @param records záznamy této položky v libovolném pořadí
     * @param currentKm aktuální tachometr auta
     * @param today dnešek, předává se zvenku, aby šel v testech nastavit
     */
    fun calculate(
        item: ServiceItem,
        records: List<ServiceRecord>,
        currentKm: Int,
        today: LocalDate
    ): ServiceItemStatus {
        val last = lastRecord(records)

        // Zvláštní stavy, kdy není z čeho počítat
        if (item.intervalKm == null && item.intervalMonths == null) {
            return ServiceItemStatus(item, ItemState.NO_INTERVAL, last)
        }
        if (last == null) {
            return ServiceItemStatus(item, ItemState.NOT_RECORDED)
        }

        // Kilometry: poslední servis + interval - tachometr
        val kmLeft = item.intervalKm?.let { last.km + it - currentKm }

        // Datum: poslední servis + počet měsíců
        val nextDate = item.intervalMonths?.let { last.date.plusMonths(it.toLong()) }
        val daysLeft = nextDate?.let { ChronoUnit.DAYS.between(today, it) }

        // Stav podle km a podle data, null = to kritérium se nehlídá
        val states = listOfNotNull(
            kmLeft?.let { stateFor(it.toLong(), SOON_KM.toLong()) },
            daysLeft?.let { stateFor(it, SOON_DAYS) }
        )

        return ServiceItemStatus(
            item = item,
            state = states.min(), // první v pořadí enumu = ten horší
            lastRecord = last,
            kmLeft = kmLeft,
            nextDate = nextDate,
            daysLeft = daysLeft,
            usage = usage(item, last, currentKm, nextDate, today)
        )
    }

    /** Poslední servis: nejnovější datum, při shodě vyšší km, pak vyšší ID. */
    private fun lastRecord(records: List<ServiceRecord>): ServiceRecord? =
        records.maxWithOrNull(
            compareBy<ServiceRecord> { it.date }.thenBy { it.km }.thenBy { it.id }
        )

    /** Stejné pravidlo pro km i dny, liší se jen hranice. */
    private fun stateFor(left: Long, soonLimit: Long): ItemState = when {
        left < 0 -> ItemState.OVERDUE
        left <= soonLimit -> ItemState.SOON
        else -> ItemState.OK
    }

    /** Jaká část intervalu uběhla. Ze dvou kritérií se bere větší, slouží k řazení. */
    private fun usage(
        item: ServiceItem,
        last: ServiceRecord,
        currentKm: Int,
        nextDate: LocalDate?,
        today: LocalDate
    ): Double {
        val byKm = item.intervalKm?.let { (currentKm - last.km).toDouble() / it } ?: 0.0
        val byDate = nextDate?.let {
            val passed = ChronoUnit.DAYS.between(last.date, today).toDouble()
            val total = ChronoUnit.DAYS.between(last.date, it)
            passed / total
        } ?: 0.0
        return maxOf(byKm, byDate, 0.0) // nikdy méně než 0
    }
}