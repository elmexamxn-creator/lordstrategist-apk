package com.example.ui.cards

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.FightInputs
import com.example.domain.FightResult
import com.example.domain.TroopUnit
import com.example.domain.Winner
import com.example.ui.components.DarkNumberField
import com.example.ui.components.OutputBox
import com.example.ui.components.PowerComparisonBar
import com.example.ui.components.SectionLineHeader
import com.example.ui.components.ToolFlipCard
import com.example.ui.components.UnitNumberField
import com.example.ui.theme.AttackerCoral
import com.example.ui.theme.DefenderBlue
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary

@Composable
fun FightCard(
    inputs: FightInputs,
    result: FightResult,
    isFlipped: Boolean,
    onAttackerTroopsChange: (String) -> Unit,
    onAttackerUnitChange: (TroopUnit) -> Unit,
    onDefenderTroopsChange: (String) -> Unit,
    onDefenderUnitChange: (TroopUnit) -> Unit,
    onAttackerSurvivabilityChange: (String) -> Unit,
    onDefenderSurvivabilityChange: (String) -> Unit,
    onAttackerPercentageChange: (String) -> Unit,
    onDefenderPercentageChange: (String) -> Unit,
    onAttackerGoldGainChange: (String) -> Unit,
    onDefenderGoldGainChange: (String) -> Unit,
    onTargetCityLevelChange: (String) -> Unit,
    onToggleFlip: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    val winnerBorder = when (result.winner) {
        Winner.DEFENDER -> DefenderBlue
        Winner.ATTACKER -> AttackerCoral
        Winner.INVALID -> ErrorRed
    }

    ToolFlipCard(
        title = stringResource(R.string.card_fight_title),
        bannerRes = R.drawable.banner_fight,
        bannerContentDescription = stringResource(R.string.cd_banner_fight),
        tipsText = stringResource(R.string.tips_fight),
        isFlipped = isFlipped,
        onToggleFlip = onToggleFlip,
        onReset = onReset,
        infoTestTag = "fight_info_button",
        resetTestTag = "fight_reset_button",
        modifier = modifier
    ) {
        // Column headers for Attacker vs Defender
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.col_attacker),
                style = MaterialTheme.typography.titleSmall.copy(
                    color = AttackerCoral,
                    fontWeight = FontWeight.Bold
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = stringResource(R.string.col_defender),
                style = MaterialTheme.typography.titleSmall.copy(
                    color = DefenderBlue,
                    fontWeight = FontWeight.Bold
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Number of troops (full-width paired unit fields for comfortable touch input)
        Text(
            text = stringResource(R.string.label_num_troops),
            style = MaterialTheme.typography.labelMedium.copy(color = TextPrimary),
            modifier = Modifier.padding(bottom = 4.dp)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            UnitNumberField(
                value = inputs.attackerTroops,
                onValueChange = onAttackerTroopsChange,
                selectedUnit = inputs.attackerUnit,
                onUnitSelected = onAttackerUnitChange,
                borderColor = AttackerCoral,
                testTag = "fight_attacker_troops_input",
                unitTestTag = "fight_attacker_unit_selector",
                modifier = Modifier.weight(1f)
            )
            UnitNumberField(
                value = inputs.defenderTroops,
                onValueChange = onDefenderTroopsChange,
                selectedUnit = inputs.defenderUnit,
                onUnitSelected = onDefenderUnitChange,
                borderColor = DefenderBlue,
                testTag = "fight_defender_troops_input",
                unitTestTag = "fight_defender_unit_selector",
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Fearless / Bravery (0-90%)
        DualInputRow(
            label = stringResource(R.string.label_survivability),
            hint = stringResource(R.string.hint_percent_range),
            attackerValue = inputs.attackerSurvivability,
            onAttackerChange = onAttackerSurvivabilityChange,
            defenderValue = inputs.defenderSurvivability,
            onDefenderChange = onDefenderSurvivabilityChange,
            attackerTag = "fight_attacker_survivability_input",
            defenderTag = "fight_defender_survivability_input"
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Warrior / Guardian
        DualInputRow(
            label = stringResource(R.string.label_percentage),
            attackerValue = inputs.attackerPercentage,
            onAttackerChange = onAttackerPercentageChange,
            defenderValue = inputs.defenderPercentage,
            onDefenderChange = onDefenderPercentageChange,
            attackerTag = "fight_attacker_percentage_input",
            defenderTag = "fight_defender_percentage_input"
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Scavenger / Recycler
        DualInputRow(
            label = stringResource(R.string.label_gold_gain_pct),
            attackerValue = inputs.attackerGoldGainPercentage,
            onAttackerChange = onAttackerGoldGainChange,
            defenderValue = inputs.defenderGoldGainPercentage,
            onDefenderChange = onDefenderGoldGainChange,
            attackerTag = "fight_attacker_gold_pct_input",
            defenderTag = "fight_defender_gold_pct_input"
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Target city level
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.label_target_city_level),
                style = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary),
                modifier = Modifier.weight(1.3f)
            )
            DarkNumberField(
                value = inputs.targetCityLevel,
                onValueChange = onTargetCityLevelChange,
                allowDecimal = false,
                placeholder = "100",
                testTag = "fight_target_city_level_input",
                modifier = Modifier.weight(1f)
            )
        }

        if (result.isError) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.error_invalid_range),
                style = MaterialTheme.typography.bodySmall.copy(color = ErrorRed),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
        SectionLineHeader(label = stringResource(R.string.section_result))
        Spacer(modifier = Modifier.height(8.dp))

        // Winner highlight row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.label_winner_is),
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = TextPrimary,
                    fontWeight = FontWeight.Medium
                ),
                modifier = Modifier.weight(1.1f)
            )
            OutputBox(
                value = result.winnerText,
                borderColor = winnerBorder,
                textColor = if (result.isError) ErrorRed else winnerBorder,
                isError = result.isError,
                modifier = Modifier
                    .weight(1f)
                    .testTag("fight_winner_output")
            )
        }

        if (!result.isError) {
            Spacer(modifier = Modifier.height(12.dp))
            PowerComparisonBar(
                attackerPower = result.attackerEffectivePower,
                defenderPower = result.defenderEffectivePower
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        SectionLineHeader(label = null)
        Spacer(modifier = Modifier.height(6.dp))

        // Output table header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Spacer(modifier = Modifier.weight(1.25f))
            Text(
                text = stringResource(R.string.col_attacker),
                style = MaterialTheme.typography.labelMedium.copy(
                    color = AttackerCoral,
                    fontWeight = FontWeight.SemiBold
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = stringResource(R.string.col_defender),
                style = MaterialTheme.typography.labelMedium.copy(
                    color = DefenderBlue,
                    fontWeight = FontWeight.SemiBold
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        DualOutputRow(
            label = stringResource(R.string.label_troops_lost),
            attackerValue = result.attackerTroopLost,
            defenderValue = result.defenderTroopLost,
            isError = result.isError,
            attackerTag = "fight_attacker_lost_output",
            defenderTag = "fight_defender_lost_output"
        )

        Spacer(modifier = Modifier.height(8.dp))

        DualOutputRow(
            label = stringResource(R.string.label_perm_troops_lost),
            attackerValue = result.attackerPermanentLost,
            defenderValue = result.defenderPermanentLost,
            isError = result.isError,
            attackerTag = "fight_attacker_perm_lost_output",
            defenderTag = "fight_defender_perm_lost_output"
        )

        Spacer(modifier = Modifier.height(8.dp))

        DualOutputRow(
            label = stringResource(R.string.label_total_gold_gain),
            attackerValue = result.attackerGoldGain,
            defenderValue = result.defenderGoldGain,
            isError = result.isError,
            attackerTag = "fight_attacker_gold_output",
            defenderTag = "fight_defender_gold_output"
        )
    }
}

@Composable
private fun DualInputRow(
    label: String,
    attackerValue: String,
    onAttackerChange: (String) -> Unit,
    defenderValue: String,
    onDefenderChange: (String) -> Unit,
    attackerTag: String,
    defenderTag: String,
    hint: String? = null
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(color = TextPrimary)
            )
            if (hint != null) {
                Text(
                    text = hint,
                    style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            DarkNumberField(
                value = attackerValue,
                onValueChange = onAttackerChange,
                borderColor = AttackerCoral,
                allowDecimal = false,
                testTag = attackerTag,
                modifier = Modifier.weight(1f)
            )
            DarkNumberField(
                value = defenderValue,
                onValueChange = onDefenderChange,
                borderColor = DefenderBlue,
                allowDecimal = false,
                testTag = defenderTag,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun DualOutputRow(
    label: String,
    attackerValue: String,
    defenderValue: String,
    isError: Boolean,
    attackerTag: String,
    defenderTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary),
            modifier = Modifier.weight(1.25f)
        )
        Box(modifier = Modifier.weight(1f)) {
            OutputBox(
                value = attackerValue,
                borderColor = AttackerCoral,
                textColor = TextPrimary,
                isError = isError,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(attackerTag)
            )
        }
        Box(modifier = Modifier.weight(1f)) {
            OutputBox(
                value = defenderValue,
                borderColor = DefenderBlue,
                textColor = TextPrimary,
                isError = isError,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(defenderTag)
            )
        }
    }
}
