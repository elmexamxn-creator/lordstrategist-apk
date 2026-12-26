package com.example.domain

import java.math.BigDecimal
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.round

/**
 * Exact client-side port of the formulas from app.js.
 */
object FightCalculators {

    /**
     * Port of Convert.convertUnit(value): 3 significant digits, no space.
     */
    fun convertUnit(value: Double): String {
        if (!value.isFinite()) return "NaN"

        val unit: String
        var num: Double

        when {
            value >= 1_000_000_000_000.0 -> {
                unit = "T"
                num = value / 1_000_000_000_000.0
            }
            value >= 1_000_000_000.0 -> {
                unit = "G"
                num = value / 1_000_000_000.0
            }
            value >= 1_000_000.0 -> {
                unit = "M"
                num = value / 1_000_000.0
            }
            value >= 1_000.0 -> {
                unit = "K"
                num = value / 1_000.0
            }
            else -> {
                unit = ""
                num = value
            }
        }

        num = when {
            num >= 100.0 -> round(num)
            num >= 10.0 -> round(num * 10.0) / 10.0
            else -> round(num * 100.0) / 100.0
        }

        if (!num.isFinite()) return "NaN"
        if (num == 0.0) return "0$unit"

        val formatted = if (num == floor(num) && kotlin.math.abs(num) < 1e15) {
            num.toLong().toString()
        } else {
            BigDecimal.valueOf(num).stripTrailingZeros().toPlainString()
        }

        return "$formatted$unit"
    }

    /**
     * Parses a user-entered decimal string similarly to JavaScript parseFloat(...) || 0.
     */
    fun parseJsFloat(raw: String): Double {
        val cleaned = raw.trim().replace(',', '.')
        if (cleaned.isEmpty()) return 0.0
        return cleaned.toDoubleOrNull() ?: 0.0
    }

    /**
     * Parses a user-entered integer string similarly to JavaScript parseInt(..., 10) || 0.
     */
    fun parseJsInt(raw: String): Int {
        val cleaned = raw.trim().replace(',', '.')
        if (cleaned.isEmpty()) return 0
        cleaned.toIntOrNull()?.let { return it }
        return cleaned.toDoubleOrNull()?.toInt() ?: 0
    }

    fun calculateLevelUp(inputs: LevelUpInputs): LevelUpResult {
        val initialLevel = parseJsInt(inputs.initialLevel)
        val leagueValue = inputs.league.growthFactor

        if (initialLevel < 1) {
            return LevelUpResult(
                troopWonNextLevel = "NaN",
                totalTroopWon = "NaN",
                vpWonNextLevel = "NaN",
                necessaryExperience = "NaN",
                isError = true
            )
        }

        return try {
            val p = leagueValue.pow(initialLevel - 1)
            val necessaryExperience = floor(50.0 * 1.3.pow(initialLevel - 1))
            val troopWon = floor(50.0 * p)
            val totalTroopWon = if (initialLevel > 1) {
                floor(50.0 * (p - 1.0) / (leagueValue * (leagueValue - 1.0)))
            } else {
                0.0
            }
            val vpWon = floor(troopWon / 600.0)

            val hasInvalid = !p.isFinite() ||
                !necessaryExperience.isFinite() ||
                !troopWon.isFinite() ||
                !totalTroopWon.isFinite() ||
                !vpWon.isFinite()

            if (hasInvalid) {
                LevelUpResult("NaN", "NaN", "NaN", "NaN", isError = true)
            } else {
                LevelUpResult(
                    troopWonNextLevel = convertUnit(troopWon),
                    totalTroopWon = convertUnit(totalTroopWon),
                    vpWonNextLevel = convertUnit(vpWon),
                    necessaryExperience = convertUnit(necessaryExperience),
                    isError = false
                )
            }
        } catch (_: Exception) {
            LevelUpResult("NaN", "NaN", "NaN", "NaN", isError = true)
        }
    }

    fun calculateFight(inputs: FightInputs): FightResult {
        val rawAttackerTroops = parseJsFloat(inputs.attackerTroops)
        val rawDefenderTroops = parseJsFloat(inputs.defenderTroops)
        val attackerSurvivability = parseJsInt(inputs.attackerSurvivability)
        val defenderSurvivability = parseJsInt(inputs.defenderSurvivability)
        val attackerPercentage = parseJsInt(inputs.attackerPercentage)
        val defenderPercentage = parseJsInt(inputs.defenderPercentage)
        val attackerGoldGainPercentage = parseJsInt(inputs.attackerGoldGainPercentage)
        val defenderGoldGainPercentage = parseJsInt(inputs.defenderGoldGainPercentage)
        val targetCityLevel = parseJsInt(inputs.targetCityLevel)

        val errorResult = FightResult(
            winner = Winner.INVALID,
            winnerText = "NaN",
            attackerTroopLost = "NaN",
            defenderTroopLost = "NaN",
            attackerPermanentLost = "NaN",
            defenderPermanentLost = "NaN",
            attackerGoldGain = "NaN",
            defenderGoldGain = "NaN",
            isError = true
        )

        return try {
            val a = rawAttackerTroops * inputs.attackerUnit.multiplier.toDouble()
            val d = rawDefenderTroops * inputs.defenderUnit.multiplier.toDouble()

            if (a < 0.0 || d < 0.0 || targetCityLevel < 0 ||
                attackerSurvivability < 0 || attackerSurvivability > 90 ||
                defenderSurvivability < 0 || defenderSurvivability > 90 ||
                attackerPercentage < 0 || defenderPercentage < 0 ||
                attackerGoldGainPercentage < 0 || defenderGoldGainPercentage < 0
            ) {
                return errorResult
            }

            val pa = 1.0 + attackerPercentage / 100.0
            val pd = 1.0 + defenderPercentage / 100.0
            val city = targetCityLevel.toDouble()
            val m0 = 1.0 + 0.03 * city
            val goldFactor = m0 + (pd - 1.0)
            val k = (175.0 / 3.0) * 1.2.pow(city)

            if (!k.isFinite() || !a.isFinite() || !d.isFinite()) {
                return errorResult
            }

            val winner: Winner
            val winnerText: String
            val attackerTroopLost: Double
            val defenderTroopLost: Double
            val attackerGoldGain: Double
            val defenderGoldGain: Double
            val ae: Double
            val de: Double

            if (d <= 0.0) {
                de = k
                ae = a * pa
                if (ae > de) {
                    winner = Winner.ATTACKER
                    winnerText = "Attacker"
                    attackerTroopLost = if (ae > 0.0) {
                        floor((0.3 * de + (0.7 * de * de) / ae) / pa)
                    } else {
                        a
                    }
                } else {
                    winner = Winner.DEFENDER
                    winnerText = "Defender"
                    attackerTroopLost = a
                }
                defenderTroopLost = 0.0
                attackerGoldGain = 0.0
                defenderGoldGain = 0.0
            } else {
                val f = goldFactor + k / d
                ae = a * pa
                de = d * f

                if (ae > de) {
                    winner = Winner.ATTACKER
                    winnerText = "Attacker"
                    attackerTroopLost = if (ae > 0.0) {
                        floor((0.3 * de + (0.7 * de * de) / ae) / pa)
                    } else {
                        a
                    }
                    defenderTroopLost = d
                } else {
                    winner = Winner.DEFENDER
                    winnerText = "Defender"
                    attackerTroopLost = a
                    defenderTroopLost = if (de > 0.0) {
                        floor((0.3 * ae + (0.7 * ae * ae) / de) / f)
                    } else {
                        d
                    }
                }

                attackerGoldGain = floor(defenderTroopLost * attackerGoldGainPercentage / 100.0)
                defenderGoldGain = floor(attackerTroopLost * (goldFactor / f) * defenderGoldGainPercentage / 100.0)
            }

            val attackerPermanentLost = floor(attackerTroopLost * (1.0 - attackerSurvivability / 100.0))
            val defenderPermanentLost = floor(defenderTroopLost * (1.0 - defenderSurvivability / 100.0))

            FightResult(
                winner = winner,
                winnerText = winnerText,
                attackerTroopLost = convertUnit(attackerTroopLost),
                defenderTroopLost = convertUnit(defenderTroopLost),
                attackerPermanentLost = convertUnit(attackerPermanentLost),
                defenderPermanentLost = convertUnit(defenderPermanentLost),
                attackerGoldGain = convertUnit(attackerGoldGain),
                defenderGoldGain = convertUnit(defenderGoldGain),
                attackerEffectivePower = if (ae.isFinite()) ae else 0.0,
                defenderEffectivePower = if (de.isFinite()) de else 0.0,
                isError = false
            )
        } catch (_: Exception) {
            errorResult
        }
    }

    fun calculateEnemy(inputs: EnemyInputs): EnemyResult {
        // Estimate enemy troops from VP, city count, and average city level
        val vp = parseJsFloat(inputs.enemyVp) * inputs.enemyVpUnit.multiplier.toDouble()
        val cities = parseJsInt(inputs.enemyCities)
        val level = parseJsInt(inputs.averageCityLevel)

        val (estimatedTroops, enemyError) = try {
            if (vp < 0.0) {
                "NaN" to true
            } else {
                val decay = ceil(cities * 12000.0 * 1.115.pow(level - 1))
                val result = vp * 600.0 - decay
                if (result < 0.0 || !result.isFinite()) {
                    "NaN" to true
                } else {
                    convertUnit(result) to false
                }
            }
        } catch (_: Exception) {
            "NaN" to true
        }

        // VP per troops
        val troops = parseJsFloat(inputs.troopsForVp) * inputs.troopsForVpUnit.multiplier.toDouble()
        val vpFromTroops = if (troops <= 0.0) {
            "0"
        } else {
            try {
                convertUnit(floor(troops / 600.0))
            } catch (_: Exception) {
                "0"
            }
        }

        return EnemyResult(
            estimatedEnemyTroops = estimatedTroops,
            estimatedEnemyTroopsError = enemyError,
            vpFromTroops = vpFromTroops
        )
    }
}
