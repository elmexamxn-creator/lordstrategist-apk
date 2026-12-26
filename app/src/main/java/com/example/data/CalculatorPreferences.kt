package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.domain.EnemyInputs
import com.example.domain.FightInputs
import com.example.domain.FightCalculators
import com.example.domain.League
import com.example.domain.LevelUpInputs
import com.example.domain.TroopUnit
import java.math.BigDecimal
import kotlin.math.floor

/**
 * Local key-value persistence mirroring the original LocalStorageManager keys.
 */
class CalculatorPreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadLevelUpInputs(): LevelUpInputs {
        val level = prefs.getString(KEY_LEVEL_UP_INITIAL_LEVEL, null) ?: "1"
        val leagueRaw = prefs.getString(KEY_LEVEL_UP_LEAGUE, null)?.toDoubleOrNull()
        val league = if (leagueRaw != null) League.fromFactor(leagueRaw) else League.BRONZE
        return LevelUpInputs(initialLevel = level, league = league)
    }

    fun saveLevelUpInputs(inputs: LevelUpInputs) {
        prefs.edit()
            .putString(KEY_LEVEL_UP_INITIAL_LEVEL, inputs.initialLevel)
            .putString(KEY_LEVEL_UP_LEAGUE, inputs.league.growthFactor.toString())
            .apply()
    }

    fun loadFightInputs(): FightInputs {
        return FightInputs(
            attackerTroops = prefs.getString(KEY_FIGHT_ATT_TROOPS, null) ?: "0",
            attackerUnit = TroopUnit.fromMultiplier(
                prefs.getLong(KEY_FIGHT_ATT_UNIT, TroopUnit.K.multiplier)
            ),
            defenderTroops = prefs.getString(KEY_FIGHT_DEF_TROOPS, null) ?: "0",
            defenderUnit = TroopUnit.fromMultiplier(
                prefs.getLong(KEY_FIGHT_DEF_UNIT, TroopUnit.K.multiplier)
            ),
            attackerSurvivability = prefs.getString(KEY_FIGHT_ATT_SURV, null) ?: "0",
            defenderSurvivability = prefs.getString(KEY_FIGHT_DEF_SURV, null) ?: "0",
            attackerPercentage = prefs.getString(KEY_FIGHT_ATT_PCT, null) ?: "0",
            defenderPercentage = prefs.getString(KEY_FIGHT_DEF_PCT, null) ?: "0",
            attackerGoldGainPercentage = prefs.getString(KEY_FIGHT_ATT_GOLD_PCT, null) ?: "0",
            defenderGoldGainPercentage = prefs.getString(KEY_FIGHT_DEF_GOLD_PCT, null) ?: "0",
            targetCityLevel = prefs.getString(KEY_FIGHT_CITY_LEVEL, null) ?: "100"
        )
    }

    fun saveFightInputs(inputs: FightInputs) {
        prefs.edit()
            .putString(KEY_FIGHT_ATT_TROOPS, inputs.attackerTroops)
            .putLong(KEY_FIGHT_ATT_UNIT, inputs.attackerUnit.multiplier)
            .putString(KEY_FIGHT_DEF_TROOPS, inputs.defenderTroops)
            .putLong(KEY_FIGHT_DEF_UNIT, inputs.defenderUnit.multiplier)
            .putString(KEY_FIGHT_ATT_SURV, inputs.attackerSurvivability)
            .putString(KEY_FIGHT_DEF_SURV, inputs.defenderSurvivability)
            .putString(KEY_FIGHT_ATT_PCT, inputs.attackerPercentage)
            .putString(KEY_FIGHT_DEF_PCT, inputs.defenderPercentage)
            .putString(KEY_FIGHT_ATT_GOLD_PCT, inputs.attackerGoldGainPercentage)
            .putString(KEY_FIGHT_DEF_GOLD_PCT, inputs.defenderGoldGainPercentage)
            .putString(KEY_FIGHT_CITY_LEVEL, inputs.targetCityLevel)
            .apply()
    }

    fun loadEnemyInputs(): EnemyInputs {
        val vpUnit = TroopUnit.fromMultiplier(
            prefs.getLong(KEY_ENEMY_VP_COEF, TroopUnit.K.multiplier)
        )
        val rawVpStored = prefs.getString(KEY_ENEMY_VP, null)
        val displayVp = rawVpStored?.toDoubleOrNull()?.let {
            formatDivided(it, vpUnit.multiplier.toDouble())
        } ?: "0"

        val troopsUnit = TroopUnit.fromMultiplier(
            prefs.getLong(KEY_ENEMY_TROOPS_COEF, TroopUnit.K.multiplier)
        )
        val rawTroopsStored = prefs.getString(KEY_ENEMY_TROOPS, null)
        val displayTroops = rawTroopsStored?.toDoubleOrNull()?.let {
            formatDivided(it, troopsUnit.multiplier.toDouble())
        } ?: "0"

        return EnemyInputs(
            enemyVp = displayVp,
            enemyVpUnit = vpUnit,
            enemyCities = prefs.getString(KEY_ENEMY_CITIES, null) ?: "0",
            averageCityLevel = prefs.getString(KEY_ENEMY_AVG_LEVEL, null) ?: "0",
            troopsForVp = displayTroops,
            troopsForVpUnit = troopsUnit
        )
    }

    fun saveEnemyInputs(inputs: EnemyInputs) {
        val vpTotal = FightCalculators.parseJsFloat(inputs.enemyVp) * inputs.enemyVpUnit.multiplier
        val troopsTotal = FightCalculators.parseJsFloat(inputs.troopsForVp) * inputs.troopsForVpUnit.multiplier
        prefs.edit()
            .putLong(KEY_ENEMY_VP_COEF, inputs.enemyVpUnit.multiplier)
            .putString(KEY_ENEMY_VP, vpTotal.toString())
            .putString(KEY_ENEMY_CITIES, inputs.enemyCities)
            .putString(KEY_ENEMY_AVG_LEVEL, inputs.averageCityLevel)
            .putLong(KEY_ENEMY_TROOPS_COEF, inputs.troopsForVpUnit.multiplier)
            .putString(KEY_ENEMY_TROOPS, troopsTotal.toString())
            .apply()
    }

    private fun formatDivided(value: Double, divisor: Double): String {
        val safeDiv = if (divisor < 1.0) 1.0 else divisor
        val result = value / safeDiv
        if (!result.isFinite() || result == 0.0) return "0"
        return if (result == floor(result) && kotlin.math.abs(result) < 1e15) {
            result.toLong().toString()
        } else {
            BigDecimal.valueOf(result).stripTrailingZeros().toPlainString()
        }
    }

    companion object {
        private const val PREFS_NAME = "lordstrategist_prefs"

        private const val KEY_LEVEL_UP_INITIAL_LEVEL = "LevelUp_initialLevel"
        private const val KEY_LEVEL_UP_LEAGUE = "LevelUp_leagueValue"

        private const val KEY_FIGHT_ATT_TROOPS = "fight_attackerNbOfTroops"
        private const val KEY_FIGHT_ATT_UNIT = "fight_attackerUnitSelected"
        private const val KEY_FIGHT_DEF_TROOPS = "fight_defenderNbOfTroops"
        private const val KEY_FIGHT_DEF_UNIT = "fight_defenderUnitSelected"
        private const val KEY_FIGHT_ATT_SURV = "fight_attackerSurvivability"
        private const val KEY_FIGHT_DEF_SURV = "fight_defenderSurvivability"
        private const val KEY_FIGHT_ATT_PCT = "fight_attackerPercentage"
        private const val KEY_FIGHT_DEF_PCT = "fight_defenderPercentage"
        private const val KEY_FIGHT_ATT_GOLD_PCT = "fight_attackerGoldGainPercentage"
        private const val KEY_FIGHT_DEF_GOLD_PCT = "fight_defenderGoldGainPercentage"
        private const val KEY_FIGHT_CITY_LEVEL = "fight_targetCityLevel"

        private const val KEY_ENEMY_VP_COEF = "enemyTroop_numberOfVPEnemy_coef"
        private const val KEY_ENEMY_VP = "enemyTroop_numberOfVPEnemy"
        private const val KEY_ENEMY_CITIES = "enemyTroop_numberOfCitiesEnemy"
        private const val KEY_ENEMY_AVG_LEVEL = "enemyTroop_averageLevelOfCities"
        private const val KEY_ENEMY_TROOPS_COEF = "enemyTroop_numberOfTroops_coef"
        private const val KEY_ENEMY_TROOPS = "enemyTroop_numberOfTroops"
    }
}
