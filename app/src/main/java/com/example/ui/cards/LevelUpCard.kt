package com.example.ui.cards

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.League
import com.example.domain.LevelUpInputs
import com.example.domain.LevelUpResult
import com.example.ui.components.DarkNumberField
import com.example.ui.components.OutputBox
import com.example.ui.components.SectionLineHeader
import com.example.ui.components.ToolFlipCard
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CardCharcoalElevated
import com.example.ui.theme.DividerGold
import com.example.ui.theme.InputBlack
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun LevelUpCard(
    inputs: LevelUpInputs,
    result: LevelUpResult,
    isFlipped: Boolean,
    onLevelChange: (String) -> Unit,
    onLeagueChange: (League) -> Unit,
    onToggleFlip: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    ToolFlipCard(
        title = stringResource(R.string.card_level_up_title),
        bannerRes = R.drawable.banner_level_up,
        bannerContentDescription = stringResource(R.string.cd_banner_level_up),
        bannerAlignment = Alignment.TopCenter,
        tipsText = stringResource(R.string.tips_level_up),
        isFlipped = isFlipped,
        onToggleFlip = onToggleFlip,
        onReset = onReset,
        infoTestTag = "level_up_info_button",
        resetTestTag = "level_up_reset_button",
        modifier = modifier
    ) {
        // Input: Current level
        LevelUpRow(label = stringResource(R.string.label_current_level)) {
            DarkNumberField(
                value = inputs.initialLevel,
                onValueChange = onLevelChange,
                allowDecimal = false,
                placeholder = "1",
                testTag = "level_up_level_input",
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Input: Your league
        LevelUpRow(label = stringResource(R.string.label_your_league)) {
            LeagueDropdown(
                selectedLeague = inputs.league,
                onLeagueSelected = onLeagueChange,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
        SectionLineHeader(label = stringResource(R.string.section_result))
        Spacer(modifier = Modifier.height(8.dp))

        // Outputs
        LevelUpRow(label = stringResource(R.string.label_troop_won_next)) {
            OutputBox(
                value = result.troopWonNextLevel,
                isError = result.isError,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("level_up_troop_won_output")
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        LevelUpRow(label = stringResource(R.string.label_total_troop_won)) {
            OutputBox(
                value = result.totalTroopWon,
                isError = result.isError,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("level_up_total_troop_won_output")
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        SectionLineHeader(label = null)
        Spacer(modifier = Modifier.height(8.dp))

        LevelUpRow(label = stringResource(R.string.label_vp_won_next)) {
            OutputBox(
                value = result.vpWonNextLevel,
                isError = result.isError,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("level_up_vp_won_output")
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        LevelUpRow(label = stringResource(R.string.label_necessary_exp)) {
            OutputBox(
                value = result.necessaryExperience,
                isError = result.isError,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("level_up_exp_output")
            )
        }
    }
}

@Composable
private fun LevelUpRow(
    label: String,
    control: @Composable () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary),
            modifier = Modifier.weight(1.4f)
        )
        Box(modifier = Modifier.weight(1f)) {
            control()
        }
    }
}

@Composable
private fun LeagueDropdown(
    selectedLeague: League,
    onLeagueSelected: (League) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(InputBlack)
                .border(1.5.dp, BorderSubtle, RoundedCornerShape(10.dp))
                .clickable(role = Role.DropdownList) { expanded = true }
                .padding(horizontal = 10.dp)
                .testTag("level_up_league_selector"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(selectedLeague.nameRes),
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = TextPrimary,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center
                ),
                maxLines = 1,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.Filled.ArrowDropDown,
                contentDescription = null,
                tint = TextSecondary,
                modifier = Modifier.size(20.dp)
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = CardCharcoalElevated
        ) {
            League.entries.forEach { league ->
                DropdownMenuItem(
                    text = {
                        Column {
                            Text(
                                text = stringResource(league.nameRes),
                                fontWeight = if (league == selectedLeague) FontWeight.Bold else FontWeight.Normal,
                                color = if (league == selectedLeague) DividerGold else TextPrimary
                            )
                        }
                    },
                    onClick = {
                        onLeagueSelected(league)
                        expanded = false
                    },
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp)
                )
            }
        }
    }
}
