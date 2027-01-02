package com.example.pma_jh_sp_servisni_knizka.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Pamatuje si ID aktivního auta v SharedPreferences (malé úložiště klíč–hodnota).
 */
class ActiveCarStore(context: Context) {

    private val prefs =
        context.getSharedPreferences("servisni_knizka_prefs", Context.MODE_PRIVATE)

    // Měnit hodnotu smí jen tato třída...
    private val _activeCarId = MutableStateFlow(readId())

    /** ...ostatní ji jen sledují. null = žádné aktivní auto. */
    val activeCarId: StateFlow<Long?> = _activeCarId.asStateFlow()

    /** Nastaví aktivní auto, uloží ho a dá vědět všem obrazovkám. */
    fun setActiveCar(id: Long?) {
        prefs.edit().putLong(KEY_ACTIVE_CAR, id ?: NO_CAR).apply()
        _activeCarId.value = id
    }

    // SharedPreferences neumí uložit null u čísla, proto -1 znamená "žádné auto"
    private fun readId(): Long? {
        val id = prefs.getLong(KEY_ACTIVE_CAR, NO_CAR)
        return if (id == NO_CAR) null else id
    }

    // Konstanty společné pro celou třídu
    private companion object {
        const val KEY_ACTIVE_CAR = "active_car_id"
        const val NO_CAR = -1L
    }
}