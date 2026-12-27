package com.example.vanocni_aplikace.data
import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Jedna sdílená DataStore pro celou aplikaci. Jméno souboru změníme na "settings",
// protože už neukládá profil, ale nastavení aplikace. Starý soubor "profile"
// s testovacím jménem zůstane nepoužitý a nikomu nevadí.
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

// Tahle třída si pamatuje jedinou věc: KDO PRÁVĚ HRAJE (id aktivního hráče).
// Samotný hráč (jméno, avatar) je uložený v databázi Room.
class ProfileRepository(private val context: Context) {

    // Klíč, pod kterým je id uložené. longPreferencesKey, protože id hráče je Long.
    private val activePlayerKey = longPreferencesKey("active_player_id")

    // Proud s id aktivního hráče. Je to Long? (nullable): null znamená,
    // že ještě žádný hráč vybraný není (např. při prvním spuštění).
    val activePlayerId: Flow<Long?> = context.dataStore.data.map { prefs ->
        prefs[activePlayerKey]
    }

    // Nastaví aktivního hráče (suspend = volá se z korutiny).
    suspend fun setActivePlayer(id: Long) {
        context.dataStore.edit { prefs ->
            prefs[activePlayerKey] = id
        }
    }

    // Zruší výběr (využijeme, když se smaže aktivní hráč a žádný další nezbyde).
    suspend fun clearActivePlayer() {
        context.dataStore.edit { prefs ->
            prefs.remove(activePlayerKey)
        }
    }
}