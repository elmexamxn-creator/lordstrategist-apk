package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.data.CalculatorPreferences
import com.example.domain.CalculatorTab
import com.example.domain.EnemyInputs
import com.example.domain.EnemyResult
import com.example.domain.EnemyToolMode
import com.example.domain.FightCalculators
import com.example.domain.FightInputs
import com.example.domain.FightResult
import com.example.domain.League
import com.example.domain.LevelUpInputs
import com.example.domain.LevelUpResult
import com.example.domain.TroopUnit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class CalculatorUiState(
    val selectedTab: CalculatorTab = CalculatorTab.FIGHT,
    val levelUpInputs: LevelUpInputs = LevelUpInputs(),
    val levelUpResult: LevelUpResult = LevelUpResult(),
    val isLevelUpFlipped: Boolean = false,
    val fightInputs: FightInputs = FightInputs(),
    val fightResult: FightResult = FightResult(),
    val isFightFlipped: Boolean = false,
    val enemyInputs: EnemyInputs = EnemyInputs(),
    val enemyResult: EnemyResult = EnemyResult(),
    val enemyToolMode: EnemyToolMode = EnemyToolMode.ESTIMATE_TROOPS,
    val isEnemyFlipped: Boolean = false
)

class CalculatorViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = CalculatorPreferences(application.applicationContext)

    private val _uiState = MutableStateFlow(loadInitialState())
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    private fun loadInitialState(): CalculatorUiState {
        val levelUpInputs = prefs.loadLevelUpInputs()
        val fightInputs = prefs.loadFightInputs()
        val enemyInputs = prefs.loadEnemyInputs()
        return CalculatorUiState(
            selectedTab = CalculatorTab.FIGHT,
            levelUpInputs = levelUpInputs,
            levelUpResult = FightCalculators.calculateLevelUp(levelUpInputs),
            fightInputs = fightInputs,
            fightResult = FightCalculators.calculateFight(fightInputs),
            enemyInputs = enemyInputs,
            enemyResult = FightCalculators.calculateEnemy(enemyInputs)
        )
    }

    fun selectTab(tab: CalculatorTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    // ---- Level Up ----
    fun updateLevelUpLevel(value: String) {
        updateLevelUp { it.copy(initialLevel = sanitizeNumeric(value, allowDecimal = false, allowMinus = true)) }
    }

    fun updateLevelUpLeague(league: League) {
        updateLevelUp { it.copy(league = league) }
    }

    fun toggleLevelUpTips() {
        _uiState.update { it.copy(isLevelUpFlipped = !it.isLevelUpFlipped) }
    }

    fun resetLevelUp() {
        updateLevelUp { LevelUpInputs() }
    }

    private fun updateLevelUp(transform: (LevelUpInputs) -> LevelUpInputs) {
        _uiState.update { state ->
            val updated = transform(state.levelUpInputs)
            prefs.saveLevelUpInputs(updated)
            state.copy(
                levelUpInputs = updated,
                levelUpResult = FightCalculators.calculateLevelUp(updated)
            )
        }
    }

    // ---- Fight ----
    fun updateFightInputs(transform: (FightInputs) -> FightInputs) {
        _uiState.update { state ->
            val updated = transform(state.fightInputs)
            prefs.saveFightInputs(updated)
            state.copy(
                fightInputs = updated,
                fightResult = FightCalculators.calculateFight(updated)
            )
        }
    }

    fun setAttackerTroops(value: String) =
        updateFightInputs { it.copy(attackerTroops = sanitizeNumeric(value, allowDecimal = true, allowMinus = true)) }

    fun setAttackerUnit(unit: TroopUnit) =
        updateFightInputs { it.copy(attackerUnit = unit) }

    fun setDefenderTroops(value: String) =
        updateFightInputs { it.copy(defenderTroops = sanitizeNumeric(value, allowDecimal = true, allowMinus = true)) }

    fun setDefenderUnit(unit: TroopUnit) =
        updateFightInputs { it.copy(defenderUnit = unit) }

    fun setAttackerSurvivability(value: String) =
        updateFightInputs { it.copy(attackerSurvivability = sanitizeNumeric(value, allowDecimal = false, allowMinus = true)) }

    fun setDefenderSurvivability(value: String) =
        updateFightInputs { it.copy(defenderSurvivability = sanitizeNumeric(value, allowDecimal = false, allowMinus = true)) }

    fun setAttackerPercentage(value: String) =
        updateFightInputs { it.copy(attackerPercentage = sanitizeNumeric(value, allowDecimal = false, allowMinus = true)) }

    fun setDefenderPercentage(value: String) =
        updateFightInputs { it.copy(defenderPercentage = sanitizeNumeric(value, allowDecimal = false, allowMinus = true)) }

    fun setAttackerGoldGain(value: String) =
        updateFightInputs { it.copy(attackerGoldGainPercentage = sanitizeNumeric(value, allowDecimal = false, allowMinus = true)) }

    fun setDefenderGoldGain(value: String) =
        updateFightInputs { it.copy(defenderGoldGainPercentage = sanitizeNumeric(value, allowDecimal = false, allowMinus = true)) }

    fun setTargetCityLevel(value: String) =
        updateFightInputs { it.copy(targetCityLevel = sanitizeNumeric(value, allowDecimal = false, allowMinus = true)) }

    fun toggleFightTips() {
        _uiState.update { it.copy(isFightFlipped = !it.isFightFlipped) }
    }

    fun resetFight() {
        updateFightInputs { FightInputs() }
    }

    // ---- Enemy Troops / VP ----
    private fun updateEnemyInputs(transform: (EnemyInputs) -> EnemyInputs) {
        _uiState.update { state ->
            val updated = transform(state.enemyInputs)
            prefs.saveEnemyInputs(updated)
            state.copy(
                enemyInputs = updated,
                enemyResult = FightCalculators.calculateEnemy(updated)
            )
        }
    }

    fun setEnemyVp(value: String) =
        updateEnemyInputs { it.copy(enemyVp = sanitizeNumeric(value, allowDecimal = true, allowMinus = true)) }

    fun setEnemyVpUnit(unit: TroopUnit) =
        updateEnemyInputs { it.copy(enemyVpUnit = unit) }

    fun setEnemyCities(value: String) =
        updateEnemyInputs { it.copy(enemyCities = sanitizeNumeric(value, allowDecimal = false, allowMinus = true)) }

    fun setAverageCityLevel(value: String) =
        updateEnemyInputs { it.copy(averageCityLevel = sanitizeNumeric(value, allowDecimal = false, allowMinus = true)) }

    fun setTroopsForVp(value: String) =
        updateEnemyInputs { it.copy(troopsForVp = sanitizeNumeric(value, allowDecimal = true, allowMinus = true)) }

    fun setTroopsForVpUnit(unit: TroopUnit) =
        updateEnemyInputs { it.copy(troopsForVpUnit = unit) }

    fun setEnemyToolMode(mode: EnemyToolMode) {
        _uiState.update { it.copy(enemyToolMode = mode) }
    }

    fun toggleEnemyTips() {
        _uiState.update { it.copy(isEnemyFlipped = !it.isEnemyFlipped) }
    }

    fun resetEnemy() {
        updateEnemyInputs {
            if (_uiState.value.enemyToolMode == EnemyToolMode.ESTIMATE_TROOPS) {
                it.copy(enemyVp = "0", enemyVpUnit = TroopUnit.K, enemyCities = "0", averageCityLevel = "0")
            } else {
                it.copy(troopsForVp = "0", troopsForVpUnit = TroopUnit.K)
            }
        }
    }

    private fun sanitizeNumeric(
        input: String,
        allowDecimal: Boolean,
        allowMinus: Boolean
    ): String {
        val sb = StringBuilder()
        var hasDecimal = false
        for ((index, ch) in input.withIndex()) {
            when {
                ch.isDigit() -> sb.append(ch)
                allowMinus && ch == '-' && index == 0 -> sb.append(ch)
                allowDecimal && (ch == '.' || ch == ',') && !hasDecimal -> {
                    sb.append('.')
                    hasDecimal = true
                }
            }
        }
        return sb.toString()
    }
}
