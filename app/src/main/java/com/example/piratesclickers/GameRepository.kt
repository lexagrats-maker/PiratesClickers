package com.example.piratesclickers
import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "pirate_clicker_db")

data class SavedGameState(
    val balance: Int,
    val clickPower: Int,
    val upgradeLevels: List<Int>,
    val playerLevel: Int, // НОВОЕ
    val playerXp: Int     // НОВОЕ
)

class GameRepository(private val context: Context) {
    private val BALANCE_KEY = intPreferencesKey("balance")
    private val CLICK_POWER_KEY = intPreferencesKey("click_power")
    private val UPGRADES_KEY = stringPreferencesKey("upgrades_levels")
    private val LEVEL_KEY = intPreferencesKey("player_level") // НОВОЕ
    private val XP_KEY = intPreferencesKey("player_xp")       // НОВОЕ

    val gameStateFlow: Flow<SavedGameState> = context.dataStore.data.map { preferences ->
        val balance = preferences[BALANCE_KEY] ?: 0
        val clickPower = preferences[CLICK_POWER_KEY] ?: 1
        val upgradesString = preferences[UPGRADES_KEY] ?: "1,1,1,1,1,1,1,1,1"
        val upgradeLevels = upgradesString.split(",").map { it.toIntOrNull() ?: 1 }
        val playerLevel = preferences[LEVEL_KEY] ?: 1
        val playerXp = preferences[XP_KEY] ?: 0

        SavedGameState(balance, clickPower, upgradeLevels, playerLevel, playerXp)
    }

    suspend fun saveGameState(balance: Int, clickPower: Int, upgrades: List<Int>, level: Int, xp: Int) {
        context.dataStore.edit { preferences ->
            preferences[BALANCE_KEY] = balance
            preferences[CLICK_POWER_KEY] = clickPower
            preferences[UPGRADES_KEY] = upgrades.joinToString(",")
            preferences[LEVEL_KEY] = level
            preferences[XP_KEY] = xp
        }
    }
}