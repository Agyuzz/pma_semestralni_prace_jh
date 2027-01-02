package com.example.pma_jh_sp_servisni_knizka

import android.app.Application
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Spouští se před MainActivity a žije po celou dobu běhu aplikace.
 */
class ServisniKnizkaApp : Application() {

    /** Sdílené objekty. Číst smí kdokoli, nastavit jen tato třída. */
    lateinit var container: AppContainer
        private set

    // Prostor pro práci na pozadí, nezávislý na obrazovkách
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)

        // launch = spustí kód na pozadí, start aplikace na něj nečeká
        applicationScope.launch {
            // Ověří, že uložené aktivní auto stále existuje
            container.carRepository.validateActiveCar()
        }
    }
}