package com.example.vanocni_aplikace.data

// Jeden řádek žebříčku: výsledek hry + údaje o hráči, který ho získal.
// Není to tabulka (nemá @Entity), jen tvar výsledku dotazu.
// Názvy vlastností musí odpovídat aliasům (AS ...) v SQL dotazu v ScoreDao.
data class ScoreWithPlayer(
    val scoreId: Long,
    val score: Int,
    val date: Long,
    val playerName: String,
    val playerAvatar: String
)