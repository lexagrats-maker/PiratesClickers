package com.example.piratesclickers.data.local.db.entities


import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "game_state")
data class GameStateEntity(
    @PrimaryKey val userId: Int, // Связь с пользователем
    val balance: Int = 0,
    val clickPower: Int = 1,
    val xpPower: Int = 1, // Новое: сколько XP за клик
    val playerLevel: Int = 1,
    val playerXp: Int = 0,
    val upgradesString: String = "1,1,1,1,1,1,1,1,1" // Уровни прокачек
)