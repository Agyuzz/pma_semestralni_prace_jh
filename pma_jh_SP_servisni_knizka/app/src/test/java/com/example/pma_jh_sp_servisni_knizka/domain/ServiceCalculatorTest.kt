package com.example.pma_jh_sp_servisni_knizka.domain

import com.example.pma_jh_sp_servisni_knizka.data.entity.ServiceItem
import com.example.pma_jh_sp_servisni_knizka.data.entity.ServiceRecord
import com.example.pma_jh_sp_servisni_knizka.domain.model.ItemState
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

/** Ověřuje výpočet termínů na příkladech ze specifikace (kapitola 3.9). */
class ServiceCalculatorTest {

    // "Dnešek" pro všechny testy, aby vyšly stejně i za rok
    private val today = LocalDate.of(2027, 1, 1)

    // Pomocné funkce, ať se v testech neopakuje totéž
    private fun item(km: Int? = null, months: Int? = null) =
        ServiceItem(id = 1, carId = 1, name = "Test", intervalKm = km, intervalMonths = months)

    private fun record(date: LocalDate, km: Int) =
        ServiceRecord(serviceItemId = 1, date = date, km = km)

    @Test
    fun `olej se blizi kvuli kilometrum`() {
        val status = ServiceCalculator.calculate(
            item(km = 15_000, months = 12),
            listOf(record(LocalDate.of(2026, 3, 10), 120_000)),
            currentKm = 134_500,
            today = today
        )
        assertEquals(500, status.kmLeft)
        assertEquals(68L, status.daysLeft)
        assertEquals(ItemState.SOON, status.state) // datum je v pořádku, km ne
    }

    @Test
    fun `STK je po terminu`() {
        val status = ServiceCalculator.calculate(
            item(months = 24),
            listOf(record(LocalDate.of(2024, 11, 15), 100_000)),
            currentKm = 134_500,
            today = today
        )
        assertEquals(-47L, status.daysLeft)
        assertEquals(ItemState.OVERDUE, status.state)
    }

    @Test
    fun `hranice stavu podle kilometru`() {
        // Poslední servis při 0 km, interval 10 000 km
        fun stateAt(currentKm: Int) = ServiceCalculator.calculate(
            item(km = 10_000), listOf(record(today, 0)), currentKm, today
        ).state

        assertEquals(ItemState.OK, stateAt(8_999))        // zbývá 1 001
        assertEquals(ItemState.SOON, stateAt(9_000))      // zbývá 1 000
        assertEquals(ItemState.SOON, stateAt(10_000))     // zbývá 0
        assertEquals(ItemState.OVERDUE, stateAt(10_001))  // přejeto o 1
    }

    @Test
    fun `konec mesice se posune na posledni den`() {
        val status = ServiceCalculator.calculate(
            item(months = 6),
            listOf(record(LocalDate.of(2026, 8, 31), 0)),
            currentKm = 0,
            today = today
        )
        assertEquals(LocalDate.of(2027, 2, 28), status.nextDate)
    }

    @Test
    fun `pocita se z nejnovejsiho zaznamu`() {
        val status = ServiceCalculator.calculate(
            item(km = 10_000),
            listOf(
                record(LocalDate.of(2026, 6, 1), 50_000),
                record(LocalDate.of(2025, 6, 1), 40_000)
            ),
            currentKm = 52_000,
            today = today
        )
        assertEquals(8_000, status.kmLeft)
    }

    @Test
    fun `polozka bez zaznamu a bez intervalu`() {
        val noRecord = ServiceCalculator.calculate(item(km = 10_000), emptyList(), 0, today)
        val noInterval = ServiceCalculator.calculate(item(), emptyList(), 0, today)

        assertEquals(ItemState.NOT_RECORDED, noRecord.state)
        assertEquals(ItemState.NO_INTERVAL, noInterval.state)
    }
}