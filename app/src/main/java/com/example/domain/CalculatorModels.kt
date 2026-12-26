package com.example.domain

import androidx.annotation.StringRes
import com.example.R

enum class TroopUnit(val label: String, val multiplier: Long) {
    U("U", 1L),
    K("K", 1_000L),
    M("M", 1_000_000L),
    G("G", 1_000_000_000L),
    T("T", 1_000_000_000_000L);

    companion object {
        fun fromMultiplier(multiplier: Long): TroopUnit {
            return entries.firstOrNull { it.multiplier == multiplier } ?: K
        }
    }
}

enum class League(@StringRes val nameRes: Int, val growthFactor: Double) {
    BRONZE(R.string.league_bronze, 1.245),
    SILVER(R.string.league_silver, 1.243),
    GOLD(R.string.league_gold, 1.2400000001),
    PLATINUM(R.string.league_platinum, 1.238),
    DIAMOND(R.string.league_diamond, 1.2450000002),
    LEGEND(R.string.league_legend, 1.2450000001);

    companion object {
        fun fromFactor(factor: Double): League {
            return entries.minByOrNull { kotlin.math.abs(it.growthFactor - factor) } ?: BRONZE
        }
    }
}

enum class Winner {
    ATTACKER,
    DEFENDER,
    INVALID
}

data class LevelUpInputs(
    val initialLevel: String = "1",
    val league: League = League.BRONZE
)

data class LevelUpResult(
    val troopWonNextLevel: String = "0",
    val totalTroopWon: String = "0",
    val vpWonNextLevel: String = "0",
    val necessaryExperience: String = "0",
    val isError: Boolean = false
)

data class FightInputs(
    val attackerTroops: String = "0",
    val attackerUnit: TroopUnit = TroopUnit.K,
    val defenderTroops: String = "0",
    val defenderUnit: TroopUnit = TroopUnit.K,
    val attackerSurvivability: String = "0",
    val defenderSurvivability: String = "0",
    val attackerPercentage: String = "0",
    val defenderPercentage: String = "0",
    val attackerGoldGainPercentage: String = "0",
    val defenderGoldGainPercentage: String = "0",
    val targetCityLevel: String = "100"
)

data class FightResult(
    val winner: Winner = Winner.ATTACKER,
    val winnerText: String = "Attacker",
    val attackerTroopLost: String = "0",
    val defenderTroopLost: String = "0",
    val attackerPermanentLost: String = "0",
    val defenderPermanentLost: String = "0",
    val attackerGoldGain: String = "0",
    val defenderGoldGain: String = "0",
    val attackerEffectivePower: Double = 0.0,
    val defenderEffectivePower: Double = 0.0,
    val isError: Boolean = false
)

data class EnemyInputs(
    val enemyVp: String = "0",
    val enemyVpUnit: TroopUnit = TroopUnit.K,
    val enemyCities: String = "0",
    val averageCityLevel: String = "0",
    val troopsForVp: String = "0",
    val troopsForVpUnit: TroopUnit = TroopUnit.K
)

data class EnemyResult(
    val estimatedEnemyTroops: String = "0",
    val estimatedEnemyTroopsError: Boolean = false,
    val vpFromTroops: String = "0"
)

enum class EnemyToolMode {
    ESTIMATE_TROOPS,
    VP_PER_TROOPS
}

enum class CalculatorTab(@StringRes val labelRes: Int) {
    LEVEL_UP(R.string.tab_level_up),
    FIGHT(R.string.tab_fight),
    ENEMY(R.string.tab_enemy)
}
