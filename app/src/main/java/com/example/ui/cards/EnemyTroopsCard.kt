package com.example.ui.cards

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.EnemyInputs
import com.example.domain.EnemyResult
import com.example.domain.EnemyToolMode
import com.example.domain.TroopUnit
import com.example.ui.components.DarkNumberField
import com.example.ui.components.OutputBox
import com.example.ui.components.SectionLineHeader
import com.example.ui.components.ToolFlipCard
import com.example.ui.components.UnitNumberField
import com.example.ui.theme.DividerGold
import com.example.ui.theme.TextPrimary

@Composable
fun EnemyTroopsCard(
    inputs: EnemyInputs,
    result: EnemyResult,
    mode: EnemyToolMode,
    isFlipped: Boolean,
    onEnemyVpChange: (String) -> Unit,
    onEnemyVpUnitChange: (TroopUnit) -> Unit,
    onEnemyCitiesChange: (String) -> Unit,
    onAverageCityLevelChange: (String) -> Unit,
    onTroopsForVpChange: (String) -> Unit,
    onTroopsForVpUnitChange: (TroopUnit) -> Unit,
    onSwitchMode: (EnemyToolMode) -> Unit,
    onToggleFlip: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    ToolFlipCard(
        title = stringResource(R.string.card_enemy_title),
        bannerRes = R.drawable.banner_enemy_troops,
        bannerContentDescription = stringResource(R.string.cd_banner_enemy),
        tipsText = stringResource(R.string.tips_enemy),
        isFlipped = isFlipped,
        onToggleFlip = onToggleFlip,
        onReset = onReset,
        infoTestTag = "enemy_info_button",
        resetTestTag = "enemy_reset_button",
        modifier = modifier
    ) {
        AnimatedContent(
            targetState = mode,
            transitionSpec = {
                if (targetState == EnemyToolMode.VP_PER_TROOPS) {
                    (slideInHorizontally { it / 3 } + fadeIn()) togetherWith
                        (slideOutHorizontally { -it / 3 } + fadeOut())
                } else {
                    (slideInHorizontally { -it / 3 } + fadeIn()) togetherWith
                        (slideOutHorizontally { it / 3 } + fadeOut())
                }
            },
            label = "enemy_subtool_switch"
        ) { currentMode ->
            if (currentMode == EnemyToolMode.ESTIMATE_TROOPS) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    EnemyFieldRow(label = stringResource(R.string.label_vp_enemy)) {
                        UnitNumberField(
                            value = inputs.enemyVp,
                            onValueChange = onEnemyVpChange,
                            selectedUnit = inputs.enemyVpUnit,
                            onUnitSelected = onEnemyVpUnitChange,
                            testTag = "enemy_vp_input",
                            unitTestTag = "enemy_vp_unit_selector",
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    EnemyFieldRow(label = stringResource(R.string.label_cities_enemy)) {
                        DarkNumberField(
                            value = inputs.enemyCities,
                            onValueChange = onEnemyCitiesChange,
                            allowDecimal = false,
                            testTag = "enemy_cities_input",
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    EnemyFieldRow(label = stringResource(R.string.label_avg_city_level)) {
                        DarkNumberField(
                            value = inputs.averageCityLevel,
                            onValueChange = onAverageCityLevelChange,
                            allowDecimal = false,
                            testTag = "enemy_avg_level_input",
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    SectionLineHeader(label = stringResource(R.string.section_result))
                    Spacer(modifier = Modifier.height(8.dp))

                    EnemyFieldRow(label = stringResource(R.string.label_result_enemy_troops)) {
                        OutputBox(
                            value = result.estimatedEnemyTroops,
                            isError = result.estimatedEnemyTroopsError,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("enemy_troops_result_output")
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(
                            onClick = { onSwitchMode(EnemyToolMode.VP_PER_TROOPS) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("switch_to_vp_per_troops")
                        ) {
                            Text(
                                text = stringResource(R.string.link_vp_per_troops),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = DividerGold,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }
            } else {
                Column(modifier = Modifier.fillMaxWidth()) {
                    EnemyFieldRow(label = stringResource(R.string.label_num_troops)) {
                        UnitNumberField(
                            value = inputs.troopsForVp,
                            onValueChange = onTroopsForVpChange,
                            selectedUnit = inputs.troopsForVpUnit,
                            onUnitSelected = onTroopsForVpUnitChange,
                            testTag = "vp_troops_input",
                            unitTestTag = "vp_troops_unit_selector",
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    SectionLineHeader(label = stringResource(R.string.section_result))
                    Spacer(modifier = Modifier.height(8.dp))

                    EnemyFieldRow(label = stringResource(R.string.label_result_vp)) {
                        OutputBox(
                            value = result.vpFromTroops,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("vp_from_troops_output")
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Start
                    ) {
                        TextButton(
                            onClick = { onSwitchMode(EnemyToolMode.ESTIMATE_TROOPS) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("switch_to_estimate_enemy")
                        ) {
                            Text(
                                text = stringResource(R.string.link_estimate_enemy),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = DividerGold,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EnemyFieldRow(
    label: String,
    content: @Composable () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary),
            modifier = Modifier.weight(1.25f)
        )
        Box(modifier = Modifier.weight(1f)) {
            content()
        }
    }
}
