package com.example.piratesclickers.ui.viewmodel


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.piratesclickers.data.local.db.dao.GameDao
import com.example.piratesclickers.data.local.db.entities.GameStateEntity
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

// Тип прокачки
enum class UpgradeType { COIN, XP }

data class UpgradeItem(
    val id: Int,
    val name: String,
    val description: String,
    val baseCost: Int,
    val multiplierIncrease: Int,
    val type: UpgradeType,
    val level: Int = 1
)

class GameViewModel(private val gameDao: GameDao, private val userId: Int) : ViewModel() {
    val MAX_LEVEL = 5

    private val _balance = MutableStateFlow(0)
    val balance = _balance.asStateFlow()

    private val _clickPower = MutableStateFlow(1)
    val clickPower = _clickPower.asStateFlow()

    private val _xpPower = MutableStateFlow(1) // Новое: XP за клик
    val xpPower = _xpPower.asStateFlow()

    private val _playerLevel = MutableStateFlow(1)
    val playerLevel = _playerLevel.asStateFlow()

    private val _playerXp = MutableStateFlow(0)
    val playerXp = _playerXp.asStateFlow()

    val xpToNextLevel: Int get() = _playerLevel.value * 100

    // Обновленный список прокачек (4 на монеты, 5 на опыт)
    private val _upgrades = MutableStateFlow(
        listOf(
            UpgradeItem(0, "Деревянный клик", "+1 монета", 10, 1, UpgradeType.COIN),
            UpgradeItem(1, "Стальной клинок", "+2 монеты", 50, 2, UpgradeType.COIN),
            UpgradeItem(2, "Мушкет", "+5 монет", 150, 5, UpgradeType.COIN),
            UpgradeItem(3, "Черная жемчужина", "+15 монет", 1000, 15, UpgradeType.COIN),
            UpgradeItem(4, "Старая карта", "+1 XP", 20, 1, UpgradeType.XP),
            UpgradeItem(5, "Компас Джека", "+2 XP", 100, 2, UpgradeType.XP),
            UpgradeItem(6, "Проклятое золото", "+5 XP", 500, 5, UpgradeType.XP),
            UpgradeItem(7, "Сундук мертвеца", "+10 XP", 2000, 10, UpgradeType.XP),
            UpgradeItem(8, "Сердце Дэйви Джонса", "+20 XP", 5000, 20, UpgradeType.XP)
        )
    )
    val upgrades = _upgrades.asStateFlow()

    init {
        // Слушаем БД через Flow (ПР 22-23)
        viewModelScope.launch {
            gameDao.getGameStateFlow(userId).collect { savedState ->
                if (savedState != null) {
                    _balance.value = savedState.balance
                    _clickPower.value = savedState.clickPower
                    _xpPower.value = savedState.xpPower
                    _playerLevel.value = savedState.playerLevel
                    _playerXp.value = savedState.playerXp

                    val currentUpgrades = _upgrades.value.toMutableList()
                    val levels = savedState.upgradesString.split(",").map { it.toIntOrNull() ?: 1 }
                    levels.forEachIndexed { index, level ->
                        if (index < currentUpgrades.size) {
                            currentUpgrades[index] = currentUpgrades[index].copy(level = level)
                        }
                    }
                    _upgrades.value = currentUpgrades
                } else {
                    // Если прогресса нет - создаем базовый (Create)
                    saveProgress()
                }
            }
        }
    }

    fun onPirateClicked() {
        _balance.value += _clickPower.value
        addXp(_xpPower.value) // Даем XP
        saveProgress()
    }

    private fun addXp(amount: Int) {
        _playerXp.value += amount
        while (_playerXp.value >= xpToNextLevel) {
            _playerXp.value -= xpToNextLevel
            _playerLevel.value += 1
        }
    }

    fun buyUpgrade(upgradeId: Int) {
        val currentUpgrades = _upgrades.value.toMutableList()
        val itemIndex = currentUpgrades.indexOfFirst { it.id == upgradeId }
        if (itemIndex == -1) return

        val item = currentUpgrades[itemIndex]
        if (item.level >= MAX_LEVEL) return

        val currentCost = item.baseCost * item.level
        if (_balance.value >= currentCost) {
            _balance.value -= currentCost

            // Увеличиваем нужный параметр
            if (item.type == UpgradeType.COIN) {
                _clickPower.value += item.multiplierIncrease
            } else {
                _xpPower.value += item.multiplierIncrease
            }

            currentUpgrades[itemIndex] = item.copy(level = item.level + 1)
            _upgrades.value = currentUpgrades.toList()
            saveProgress()
        }
    }

    private fun saveProgress() {
        viewModelScope.launch {
            val levelsString = _upgrades.value.map { it.level }.joinToString(",")
            val state = GameStateEntity(
                userId = userId,
                balance = _balance.value,
                clickPower = _clickPower.value,
                xpPower = _xpPower.value,
                playerLevel = _playerLevel.value,
                playerXp = _playerXp.value,
                upgradesString = levelsString
            )
            gameDao.saveGameState(state) // Сохранение в SQLite
        }
    }
}