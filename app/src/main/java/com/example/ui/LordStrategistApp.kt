package com.example.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.MilitaryTech
import androidx.compose.material.icons.outlined.OpenInBrowser
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.domain.CalculatorTab
import com.example.ui.cards.EnemyTroopsCard
import com.example.ui.cards.FightCard
import com.example.ui.cards.LevelUpCard
import com.example.ui.theme.AccentGold
import com.example.ui.theme.CardCharcoalElevated
import com.example.ui.theme.CosmicNavy
import com.example.ui.theme.CosmicNavyOverlay
import com.example.ui.theme.DividerGold
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassWhite
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private data class ExternalLink(
    @StringRes val labelRes: Int,
    val url: String
)

private data class LanguageOption(
    @StringRes val labelRes: Int,
    @DrawableRes val flagRes: Int,
    val url: String?
)

private val HEADER_LINKS = listOf(
    ExternalLink(R.string.nav_tools, "https://lordstrategist.com/en/million-lords/tools"),
    ExternalLink(R.string.nav_gift_code, "https://lordstrategist.com/en/million-lords/gift-code"),
    ExternalLink(R.string.nav_game, "https://lordstrategist.com/en/game"),
    ExternalLink(R.string.nav_discord_bot, "https://lordstrategist.com/en/bot")
)

private val FOOTER_LINKS = listOf(
    ExternalLink(R.string.footer_privacy, "https://lordstrategist.com/privacy-policy"),
    ExternalLink(R.string.footer_terms, "https://lordstrategist.com/terms"),
    ExternalLink(R.string.footer_patch, "https://lordstrategist.com/patch-note")
)

private val LANGUAGE_OPTIONS = listOf(
    LanguageOption(R.string.lang_en, R.drawable.flag_gb, null),
    LanguageOption(R.string.lang_fr, R.drawable.flag_fr, "https://lordstrategist.com/fr/million-lords/tools/fight"),
    LanguageOption(R.string.lang_de, R.drawable.flag_de, "https://lordstrategist.com/de/million-lords/tools/fight"),
    LanguageOption(R.string.lang_tr, R.drawable.flag_tr, "https://lordstrategist.com/tr/million-lords/tools/fight")
)

private const val DISCORD_INVITE_URL = "https://discord.gg/CcKQPGkQUR"

@Composable
fun LordStrategistApp(
    viewModel: CalculatorViewModel,
    isExpandedScreen: Boolean
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Box(modifier = Modifier.fillMaxSize()) {
        // Starfield background image preserved from original app
        Image(
            painter = painterResource(id = R.drawable.bg_starfield),
            contentDescription = stringResource(R.string.cd_starfield_bg),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        // Translucent cosmic navy gradient overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.2f),
                            CosmicNavyOverlay,
                            CosmicNavyOverlay,
                            CosmicNavy.copy(alpha = 0.95f)
                        )
                    )
                )
        )

        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                GlassHeaderBar(
                    isExpanded = isExpandedScreen,
                    onOpenUrl = { url -> openExternalUrl(context, url) }
                )
            },
            bottomBar = {
                if (!isExpandedScreen) {
                    NavigationBar(
                        containerColor = CosmicNavy.copy(alpha = 0.92f),
                        contentColor = TextPrimary,
                        windowInsets = WindowInsets.navigationBars,
                        tonalElevation = 0.dp,
                        modifier = Modifier.testTag("bottom_navigation_bar")
                    ) {
                        CalculatorTab.entries.forEach { tab ->
                            val selected = state.selectedTab == tab
                            val (filledIcon, outlinedIcon) = when (tab) {
                                CalculatorTab.LEVEL_UP -> Icons.Filled.TrendingUp to Icons.Outlined.TrendingUp
                                CalculatorTab.FIGHT -> Icons.Filled.MilitaryTech to Icons.Outlined.MilitaryTech
                                CalculatorTab.ENEMY -> Icons.Filled.Groups to Icons.Outlined.Groups
                            }
                            val testTag = when (tab) {
                                CalculatorTab.LEVEL_UP -> "nav_tab_level_up"
                                CalculatorTab.FIGHT -> "nav_tab_fight"
                                CalculatorTab.ENEMY -> "nav_tab_enemy"
                            }
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) filledIcon else outlinedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(tab.labelRes),
                                        maxLines = 1,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = CosmicNavy,
                                    selectedTextColor = AccentGold,
                                    indicatorColor = AccentGold,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                ),
                                modifier = Modifier.testTag(testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(14.dp))

                HeroBanner(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .widthIn(max = 820.dp)
                )

                Spacer(modifier = Modifier.height(18.dp))

                if (isExpandedScreen) {
                    // Tablet / Wide layout: all 3 cards side-by-side
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 1280.dp)
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        LevelUpCard(
                            inputs = state.levelUpInputs,
                            result = state.levelUpResult,
                            isFlipped = state.isLevelUpFlipped,
                            onLevelChange = viewModel::updateLevelUpLevel,
                            onLeagueChange = viewModel::updateLevelUpLeague,
                            onToggleFlip = viewModel::toggleLevelUpTips,
                            onReset = viewModel::resetLevelUp,
                            modifier = Modifier.weight(1f)
                        )
                        FightCard(
                            inputs = state.fightInputs,
                            result = state.fightResult,
                            isFlipped = state.isFightFlipped,
                            onAttackerTroopsChange = viewModel::setAttackerTroops,
                            onAttackerUnitChange = viewModel::setAttackerUnit,
                            onDefenderTroopsChange = viewModel::setDefenderTroops,
                            onDefenderUnitChange = viewModel::setDefenderUnit,
                            onAttackerSurvivabilityChange = viewModel::setAttackerSurvivability,
                            onDefenderSurvivabilityChange = viewModel::setDefenderSurvivability,
                            onAttackerPercentageChange = viewModel::setAttackerPercentage,
                            onDefenderPercentageChange = viewModel::setDefenderPercentage,
                            onAttackerGoldGainChange = viewModel::setAttackerGoldGain,
                            onDefenderGoldGainChange = viewModel::setDefenderGoldGain,
                            onTargetCityLevelChange = viewModel::setTargetCityLevel,
                            onToggleFlip = viewModel::toggleFightTips,
                            onReset = viewModel::resetFight,
                            modifier = Modifier.weight(1.15f)
                        )
                        EnemyTroopsCard(
                            inputs = state.enemyInputs,
                            result = state.enemyResult,
                            mode = state.enemyToolMode,
                            isFlipped = state.isEnemyFlipped,
                            onEnemyVpChange = viewModel::setEnemyVp,
                            onEnemyVpUnitChange = viewModel::setEnemyVpUnit,
                            onEnemyCitiesChange = viewModel::setEnemyCities,
                            onAverageCityLevelChange = viewModel::setAverageCityLevel,
                            onTroopsForVpChange = viewModel::setTroopsForVp,
                            onTroopsForVpUnitChange = viewModel::setTroopsForVpUnit,
                            onSwitchMode = viewModel::setEnemyToolMode,
                            onToggleFlip = viewModel::toggleEnemyTips,
                            onReset = viewModel::resetEnemy,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    // Phone / Compact layout: focused single card with smooth crossfade
                    Crossfade(
                        targetState = state.selectedTab,
                        label = "tab_card_transition",
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 560.dp)
                            .padding(horizontal = 16.dp)
                    ) { tab ->
                        when (tab) {
                            CalculatorTab.LEVEL_UP -> LevelUpCard(
                                inputs = state.levelUpInputs,
                                result = state.levelUpResult,
                                isFlipped = state.isLevelUpFlipped,
                                onLevelChange = viewModel::updateLevelUpLevel,
                                onLeagueChange = viewModel::updateLevelUpLeague,
                                onToggleFlip = viewModel::toggleLevelUpTips,
                                onReset = viewModel::resetLevelUp
                            )
                            CalculatorTab.FIGHT -> FightCard(
                                inputs = state.fightInputs,
                                result = state.fightResult,
                                isFlipped = state.isFightFlipped,
                                onAttackerTroopsChange = viewModel::setAttackerTroops,
                                onAttackerUnitChange = viewModel::setAttackerUnit,
                                onDefenderTroopsChange = viewModel::setDefenderTroops,
                                onDefenderUnitChange = viewModel::setDefenderUnit,
                                onAttackerSurvivabilityChange = viewModel::setAttackerSurvivability,
                                onDefenderSurvivabilityChange = viewModel::setDefenderSurvivability,
                                onAttackerPercentageChange = viewModel::setAttackerPercentage,
                                onDefenderPercentageChange = viewModel::setDefenderPercentage,
                                onAttackerGoldGainChange = viewModel::setAttackerGoldGain,
                                onDefenderGoldGainChange = viewModel::setDefenderGoldGain,
                                onTargetCityLevelChange = viewModel::setTargetCityLevel,
                                onToggleFlip = viewModel::toggleFightTips,
                                onReset = viewModel::resetFight
                            )
                            CalculatorTab.ENEMY -> EnemyTroopsCard(
                                inputs = state.enemyInputs,
                                result = state.enemyResult,
                                mode = state.enemyToolMode,
                                isFlipped = state.isEnemyFlipped,
                                onEnemyVpChange = viewModel::setEnemyVp,
                                onEnemyVpUnitChange = viewModel::setEnemyVpUnit,
                                onEnemyCitiesChange = viewModel::setEnemyCities,
                                onAverageCityLevelChange = viewModel::setAverageCityLevel,
                                onTroopsForVpChange = viewModel::setTroopsForVp,
                                onTroopsForVpUnitChange = viewModel::setTroopsForVpUnit,
                                onSwitchMode = viewModel::setEnemyToolMode,
                                onToggleFlip = viewModel::toggleEnemyTips,
                                onReset = viewModel::resetEnemy
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                LordStrategistFooter(
                    onOpenUrl = { url -> openExternalUrl(context, url) }
                )
            }
        }
    }
}

@Composable
private fun GlassHeaderBar(
    isExpanded: Boolean,
    onOpenUrl: (String) -> Unit
) {
    var linksMenuExpanded by remember { mutableStateOf(false) }
    var langMenuExpanded by remember { mutableStateOf(false) }

    Surface(
        color = Color.White.copy(alpha = 0.06f),
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 64.dp)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.logo_lst),
                        contentDescription = stringResource(R.string.cd_logo_lst),
                        modifier = Modifier.size(46.dp)
                    )
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                    )

                    if (isExpanded) {
                        Spacer(modifier = Modifier.width(12.dp))
                        HEADER_LINKS.forEach { link ->
                            TextButton(
                                onClick = { onOpenUrl(link.url) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text(
                                    text = stringResource(link.labelRes).uppercase(),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = TextPrimary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                            }
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Language flag dropdown (matching header flag switcher)
                    Box {
                        IconButton(
                            onClick = { langMenuExpanded = true },
                            modifier = Modifier.testTag("language_selector_button")
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.flag_gb),
                                contentDescription = stringResource(R.string.cd_language_selector),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(width = 30.dp, height = 20.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .border(1.dp, GlassBorder, RoundedCornerShape(3.dp))
                            )
                        }
                        DropdownMenu(
                            expanded = langMenuExpanded,
                            onDismissRequest = { langMenuExpanded = false },
                            containerColor = CardCharcoalElevated
                        ) {
                            LANGUAGE_OPTIONS.forEach { option ->
                                DropdownMenuItem(
                                    leadingIcon = {
                                        Image(
                                            painter = painterResource(id = option.flagRes),
                                            contentDescription = null,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(width = 24.dp, height = 16.dp)
                                                .clip(RoundedCornerShape(2.dp))
                                        )
                                    },
                                    text = {
                                        Text(
                                            text = stringResource(option.labelRes),
                                            color = if (option.url == null) DividerGold else TextPrimary,
                                            fontWeight = if (option.url == null) FontWeight.Bold else FontWeight.Normal
                                        )
                                    },
                                    onClick = {
                                        langMenuExpanded = false
                                        option.url?.let(onOpenUrl)
                                    },
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }

                    // External navigation links menu on compact screens
                    if (!isExpanded) {
                        Box {
                            IconButton(
                                onClick = { linksMenuExpanded = true },
                                modifier = Modifier.testTag("header_links_menu_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Menu,
                                    contentDescription = stringResource(R.string.cd_external_links),
                                    tint = TextPrimary
                                )
                            }
                            DropdownMenu(
                                expanded = linksMenuExpanded,
                                onDismissRequest = { linksMenuExpanded = false },
                                containerColor = CardCharcoalElevated
                            ) {
                                HEADER_LINKS.forEach { link ->
                                    DropdownMenuItem(
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Outlined.OpenInBrowser,
                                                contentDescription = null,
                                                tint = TextSecondary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        },
                                        text = {
                                            Text(
                                                text = stringResource(link.labelRes),
                                                color = TextPrimary
                                            )
                                        },
                                        onClick = {
                                            linksMenuExpanded = false
                                            onOpenUrl(link.url)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
            HorizontalDivider(color = GlassBorder, thickness = 1.dp)
        }
    }
}

@Composable
private fun HeroBanner(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = GlassWhite,
        border = BorderStroke(1.dp, GlassBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.hero_title),
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontSize = 22.sp,
                    lineHeight = 28.sp
                ),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.hero_description),
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    color = TextSecondary
                ),
                textAlign = TextAlign.Center
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LordStrategistFooter(
    onOpenUrl: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color.Transparent, CosmicNavy.copy(alpha = 0.96f))
                )
            )
            .padding(horizontal = 20.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 820.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onOpenUrl(DISCORD_INVITE_URL) }
                    .testTag("footer_discord_button"),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_discord),
                    contentDescription = stringResource(R.string.cd_discord),
                    modifier = Modifier.size(30.dp)
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.End),
                verticalArrangement = Arrangement.Center
            ) {
                FOOTER_LINKS.forEach { link ->
                    TextButton(
                        onClick = { onOpenUrl(link.url) },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text(
                            text = stringResource(link.labelRes),
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = TextSecondary
                            )
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        HorizontalDivider(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 820.dp),
            color = TextPrimary.copy(alpha = 0.65f),
            thickness = 1.dp
        )
        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = stringResource(R.string.footer_copyright),
            style = MaterialTheme.typography.labelSmall.copy(
                color = TextMuted,
                lineHeight = 16.sp
            ),
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 760.dp)
        )
    }
}

private fun openExternalUrl(context: Context, url: String) {
    runCatching {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}
