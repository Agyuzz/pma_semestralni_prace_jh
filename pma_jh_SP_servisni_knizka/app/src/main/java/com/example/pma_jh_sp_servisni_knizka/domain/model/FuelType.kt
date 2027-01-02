package com.example.pma_jh_sp_servisni_knizka.domain.model

/**
 * Druh paliva. Enum = pevný seznam možností, nejde uložit nic jiného.
 * Do databáze se ukládá název konstanty (např. "DIESEL"), český text řeší až UI.
 */
enum class FuelType {
    PETROL,   // Benzín
    DIESEL,   // Nafta
    LPG,
    CNG,
    HYBRID,   // Hybrid
    ELECTRIC  // Elektro
}