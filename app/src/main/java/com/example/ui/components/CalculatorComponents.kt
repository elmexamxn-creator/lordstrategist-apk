package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.TroopUnit
import com.example.ui.theme.AttackerCoral
import com.example.ui.theme.BannerTitleBadgeBg
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CardCharcoal
import com.example.ui.theme.CardCharcoalElevated
import com.example.ui.theme.DefenderBlue
import com.example.ui.theme.DividerGold
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.InputBlack
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ToolFlipCard(
    title: String,
    @DrawableRes bannerRes: Int,
    bannerContentDescription: String,
    bannerAlignment: Alignment = Alignment.Center,
    tipsText: String,
    isFlipped: Boolean,
    onToggleFlip: () -> Unit,
    onReset: () -> Unit,
    infoTestTag: String,
    resetTestTag: String,
    modifier: Modifier = Modifier,
    frontContent: @Composable ColumnScope.() -> Unit
) {
    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        label = "card_flip_rotation"
    )
    val density = LocalDensity.current.density

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12f * density
            },
        shape = RoundedCornerShape(14.dp),
        color = CardCharcoal,
        border = BorderStroke(1.dp, GlassBorder),
        tonalElevation = 4.dp,
        shadowElevation = 10.dp
    ) {
        val showBack = rotation > 90f
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    // Counter-mirror the card contents when showing the back face
                    rotationY = if (showBack) 180f else 0f
                }
        ) {
            // Card Artwork Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(116.dp)
            ) {
                Image(
                    painter = painterResource(id = bannerRes),
                    contentDescription = bannerContentDescription,
                    contentScale = ContentScale.Crop,
                    alignment = bannerAlignment,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.25f),
                                    Color.Black.copy(alpha = 0.1f),
                                    CardCharcoal.copy(alpha = 0.85f)
                                )
                            )
                        )
                )

                // Title badge matching the original black-bordered translucent box
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = 12.dp, top = 12.dp)
                        .background(BannerTitleBadgeBg, RoundedCornerShape(4.dp))
                        .border(2.dp, InputBlack, RoundedCornerShape(4.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            color = InputBlack,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    )
                }

                // Action buttons on top right: Reset + Info/Flip
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!showBack) {
                        IconButton(
                            onClick = onReset,
                            modifier = Modifier.testTag(resetTestTag)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .background(Color.Black.copy(alpha = 0.55f), CircleShape)
                                    .border(1.dp, Color.White.copy(alpha = 0.45f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Refresh,
                                    contentDescription = stringResource(R.string.cd_reset_card),
                                    tint = TextPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = onToggleFlip,
                        modifier = Modifier.testTag(infoTestTag)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(Color.White.copy(alpha = 0.72f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (showBack) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = stringResource(R.string.action_back_to_calc),
                                    tint = InputBlack,
                                    modifier = Modifier.size(20.dp)
                                )
                            } else {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_info_btn),
                                    contentDescription = stringResource(R.string.cd_info_flip, title),
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Front (Calculator) or Back (Tips)
            if (!showBack) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    content = frontContent
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    SectionLineHeader(label = stringResource(R.string.section_tips))
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = tipsText,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            color = TextPrimary,
                            lineHeight = 24.sp
                        ),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    TextButton(
                        onClick = onToggleFlip,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("${infoTestTag}_back")
                    ) {
                        Text(
                            text = stringResource(R.string.action_back_to_calc),
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = DividerGold
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SectionLineHeader(
    label: String? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(2.dp)
                .background(DividerGold)
        )
        if (!label.isNullOrBlank()) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall.copy(
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.4.sp
                ),
                modifier = Modifier.padding(horizontal = 12.dp)
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(2.dp)
                    .background(DividerGold)
            )
        }
    }
}

@Composable
fun DarkNumberField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    borderColor: Color = BorderSubtle,
    allowDecimal: Boolean = false,
    placeholder: String = "0",
    testTag: String? = null
) {
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle = TextStyle(
            fontFamily = MaterialTheme.typography.bodyLarge.fontFamily,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = TextPrimary,
            textAlign = TextAlign.Center,
            fontFeatureSettings = "tnum"
        ),
        keyboardOptions = KeyboardOptions(
            keyboardType = if (allowDecimal) KeyboardType.Decimal else KeyboardType.Number
        ),
        cursorBrush = SolidColor(TextPrimary),
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(InputBlack)
            .border(1.5.dp, borderColor, RoundedCornerShape(10.dp))
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        decorationBox = { innerTextField ->
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 12.dp)
            ) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            color = TextSecondary.copy(alpha = 0.4f),
                            textAlign = TextAlign.Center
                        )
                    )
                }
                innerTextField()
            }
        }
    )
}

@Composable
fun UnitNumberField(
    value: String,
    onValueChange: (String) -> Unit,
    selectedUnit: TroopUnit,
    onUnitSelected: (TroopUnit) -> Unit,
    modifier: Modifier = Modifier,
    borderColor: Color = BorderSubtle,
    testTag: String? = null,
    unitTestTag: String? = null
) {
    var expanded by remember { mutableStateOf(false) }

    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(InputBlack)
            .border(1.5.dp, borderColor, RoundedCornerShape(10.dp)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = TextStyle(
                fontFamily = MaterialTheme.typography.bodyLarge.fontFamily,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = TextPrimary,
                textAlign = TextAlign.Center,
                fontFeatureSettings = "tnum"
            ),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            cursorBrush = SolidColor(TextPrimary),
            modifier = Modifier
                .weight(1f)
                .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
            decorationBox = { innerTextField ->
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 8.dp, end = 2.dp, top = 12.dp, bottom = 12.dp)
                ) {
                    if (value.isEmpty()) {
                        Text(
                            text = "0",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                color = TextSecondary.copy(alpha = 0.4f),
                                textAlign = TextAlign.Center
                            )
                        )
                    }
                    innerTextField()
                }
            }
        )

        Box(
            modifier = Modifier
                .width(1.dp)
                .height(24.dp)
                .background(Color.White.copy(alpha = 0.16f))
        )

        Box {
            Row(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clickable(role = Role.DropdownList) { expanded = true }
                    .padding(start = 8.dp, end = 4.dp)
                    .then(if (unitTestTag != null) Modifier.testTag(unitTestTag) else Modifier),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = selectedUnit.label,
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                )
                Icon(
                    imageVector = Icons.Filled.ArrowDropDown,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                containerColor = CardCharcoalElevated
            ) {
                TroopUnit.entries.forEach { unit ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = unit.label,
                                fontWeight = if (unit == selectedUnit) FontWeight.Bold else FontWeight.Normal,
                                color = if (unit == selectedUnit) DividerGold else TextPrimary
                            )
                        },
                        onClick = {
                            onUnitSelected(unit)
                            expanded = false
                        },
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun OutputBox(
    value: String,
    modifier: Modifier = Modifier,
    borderColor: Color = Color.White,
    textColor: Color = TextPrimary,
    isError: Boolean = false
) {
    val effectiveBorder = if (isError) ErrorRed else borderColor
    val effectiveText = if (isError) ErrorRed else textColor
    Box(
        modifier = modifier
            .heightIn(min = 44.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Color.Black.copy(alpha = 0.22f))
            .border(2.dp, effectiveBorder, RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge.copy(
                color = effectiveText,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                fontFeatureSettings = "tnum"
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun PowerComparisonBar(
    attackerPower: Double,
    defenderPower: Double,
    modifier: Modifier = Modifier
) {
    val total = attackerPower + defenderPower
    val attackerFraction = if (total > 0.0 && total.isFinite()) {
        (attackerPower / total).toFloat().coerceIn(0.05f, 0.95f)
    } else {
        0.5f
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = if (total > 0.0) {
                    "${stringResource(R.string.col_attacker)} ${(attackerFraction * 100).toInt()}%"
                } else {
                    stringResource(R.string.col_attacker)
                },
                style = MaterialTheme.typography.labelSmall.copy(
                    color = AttackerCoral,
                    fontWeight = FontWeight.SemiBold
                )
            )
            Text(
                text = stringResource(R.string.label_battle_summary),
                style = MaterialTheme.typography.labelSmall
            )
            Text(
                text = if (total > 0.0) {
                    "${((1f - attackerFraction) * 100).toInt()}% ${stringResource(R.string.col_defender)}"
                } else {
                    stringResource(R.string.col_defender)
                },
                style = MaterialTheme.typography.labelSmall.copy(
                    color = DefenderBlue,
                    fontWeight = FontWeight.SemiBold
                )
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(InputBlack)
        ) {
            Box(
                modifier = Modifier
                    .weight(attackerFraction)
                    .fillMaxHeight()
                    .background(AttackerCoral)
            )
            Box(
                modifier = Modifier
                    .weight((1f - attackerFraction).coerceAtLeast(0.05f))
                    .fillMaxHeight()
                    .background(DefenderBlue)
            )
        }
    }
}
