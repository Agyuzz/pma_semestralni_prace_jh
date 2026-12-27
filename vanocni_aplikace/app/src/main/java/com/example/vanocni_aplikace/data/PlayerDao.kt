package com.example.vanocni_aplikace.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

// DAO = Data Access Object. Jen popíšeš metody, SQL kód vygeneruje Room.
@Dao
interface PlayerDao {

    // CREATE: vloží hráče a vrátí jeho nové id.
    // suspend = běží mimo hlavní vlákno (volá se z korutiny).
    @Insert
    suspend fun insert(player: PlayerEntity): Long

    // UPDATE: najde řádek podle id a přepíše ho novými hodnotami.
    @Update
    suspend fun update(player: PlayerEntity)

    // DELETE: smaže hráče (díky CASCADE i jeho výsledky).
    @Delete
    suspend fun delete(player: PlayerEntity)

    // READ: všichni hráči seřazení podle jména (bez ohledu na velikost písmen).
    // Vrací Flow: seznam se sám obnoví vždy, když se tabulka změní,
    // takže obrazovka se aktualizuje bez ručního načítání.
    @Query("SELECT * FROM players ORDER BY name COLLATE NOCASE")
    fun getAll(): Flow<List<PlayerEntity>>

    // READ: jeden hráč podle id (null, pokud neexistuje).
    // :id v dotazu se naplní parametrem funkce.
    @Query("SELECT * FROM players WHERE id = :id")
    fun observeById(id: Long): Flow<PlayerEntity?>

    @Query("SELECT * FROM players WHERE id = :id")
    suspend fun getById(id: Long): PlayerEntity?
}