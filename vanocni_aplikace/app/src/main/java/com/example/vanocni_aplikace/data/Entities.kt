package com.example.vanocni_aplikace.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

// Tabulka "players": jeden řádek = jeden hráč.
@Entity(tableName = "players")
data class PlayerEntity(
    // Primární klíč: jednoznačné číslo hráče.
    // autoGenerate = true => databáze ho přidělí sama (1, 2, 3...).
    // Výchozí hodnota 0 říká "ještě nemá id", při vložení se nahradí skutečným.
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val avatar: String
)

// Tabulka "scores": jeden řádek = jeden výsledek hry.
@Entity(
    tableName = "scores",
    // Cizí klíč: playerId musí odkazovat na existujícího hráče (players.id).
    // onDelete = CASCADE: když se hráč smaže, smažou se automaticky i jeho výsledky.
    foreignKeys = [
        ForeignKey(
            entity = PlayerEntity::class,
            parentColumns = ["id"],
            childColumns = ["playerId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    // Index zrychlí hledání výsledků podle hráče (Room by jinak vypsal varování).
    indices = [Index("playerId")]
)
data class ScoreEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val playerId: Long,     // kdo hrál
    val score: Int,         // kolik nasbíral bodů
    val date: Long          // kdy (čas v milisekundách, System.currentTimeMillis())
)