package com.example.vanocni_aplikace.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ScoreDao {

    // CREATE: uloží nový výsledek hry a vrátí jeho id.
    @Insert
    suspend fun insert(score: ScoreEntity): Long

    // Nejlepší skóre daného hráče (null, pokud ještě nemá žádný výsledek).
    @Query("SELECT MAX(score) FROM scores WHERE playerId = :playerId")
    suspend fun getBestScore(playerId: Long): Int?

    // READ: žebříček. INNER JOIN spojí každý výsledek s jeho hráčem.
    // "AS ..." pojmenuje sloupce tak, aby seděly na vlastnosti ScoreWithPlayer.
    // Řazení: nejvyšší skóre první, při shodě dřívější výsledek první.
    // LIMIT 50 = zobrazíme jen padesát nejlepších.
    // Vrací Flow, takže se seznam sám obnoví při každé změně v tabulkách scores i players.
    @Query(
        """
        SELECT scores.id AS scoreId,
               scores.score AS score,
               scores.date AS date,
               players.name AS playerName,
               players.avatar AS playerAvatar
        FROM scores
        INNER JOIN players ON scores.playerId = players.id
        ORDER BY scores.score DESC, scores.date ASC
        LIMIT 50
        """
    )
    fun getLeaderboard(): Flow<List<ScoreWithPlayer>>

    // DELETE: smaže jeden výsledek podle id.
    @Query("DELETE FROM scores WHERE id = :scoreId")
    suspend fun deleteById(scoreId: Long)
}