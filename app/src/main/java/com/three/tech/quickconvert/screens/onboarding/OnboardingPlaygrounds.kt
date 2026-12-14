package com.three.tech.quickconvert.screens.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CurrencyExchange
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.MonitorWeight
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.three.tech.quickconvert.R
import com.three.tech.quickconvert.util.vibratePhone
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
internal fun WelcomeInteractiveShowcase(
    onExploreClick: (Int) -> Unit,
) {
    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme
    var selectedPillar by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .widthIn(max = 520.dp)
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            PillarToggleButton(
                selected = selectedPillar == 0,
                label = "Currency",
                icon = Icons.Rounded.CurrencyExchange,
                selectedContainer = colorScheme.primaryContainer,
                selectedContent = colorScheme.onPrimaryContainer,
            ) {
                vibratePhone(context, 4)
                selectedPillar = 0
            }
            PillarToggleButton(
                selected = selectedPillar == 1,
                label = "Health",
                icon = Icons.Rounded.FavoriteBorder,
                selectedContainer = colorScheme.tertiaryContainer,
                selectedContent = colorScheme.onTertiaryContainer,
            ) {
                vibratePhone(context, 4)
                selectedPillar = 1
            }
        }

        WelcomePillarHighlightCard(
            selectedPillar = selectedPillar,
            onExploreClick = onExploreClick,
        )
    }
}

@Composable
private fun PillarToggleButton(
    selected: Boolean,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selectedContainer: Color,
    selectedContent: Color,
    onClick: () -> Unit,
) {
    if (selected) {
        FilledTonalButton(
            onClick = onClick,
            modifier = Modifier.defaultMinSize(minHeight = 48.dp),
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = selectedContainer,
                contentColor = selectedContent,
            ),
        ) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    } else {
        OutlinedButton(
            onClick = onClick,
            modifier = Modifier.defaultMinSize(minHeight = 48.dp),
        ) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun WelcomePillarHighlightCard(
    selectedPillar: Int,
    onExploreClick: (Int) -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        AnimatedContent(
            targetState = selectedPillar,
            transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(180)) },
            label = "welcome_pillar_card",
        ) { pillar ->
            val isCurrency = pillar == 0
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isCurrency) "170+ Global Currencies" else "Instant BMI Gauge",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (isCurrency) {
                            "Fast conversion with live market rates"
                        } else {
                            "Clear weight-to-height range insights"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant,
                    )
                }
                FilledTonalIconButton(
                    onClick = { onExploreClick(if (isCurrency) 1 else 2) },
                    modifier = Modifier.size(48.dp),
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = if (isCurrency) colorScheme.primaryContainer else colorScheme.tertiaryContainer,
                        contentColor = if (isCurrency) colorScheme.onPrimaryContainer else colorScheme.onTertiaryContainer,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = if (isCurrency) "Preview Currency Converter" else "Preview BMI Calculator",
                    )
                }
            }
        }
    }
}

@Composable
internal fun CurrencyPlaygroundCard() {
    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme

    val targets = remember {
        listOf("EUR" to 0.92, "GBP" to 0.79, "INR" to 84.50, "JPY" to 153.20)
    }
    val amounts = remember { listOf(10, 50, 100) }

    var selectedTargetIndex by remember { mutableIntStateOf(0) }
    var selectedAmountIndex by remember { mutableIntStateOf(2) }
    var isReversed by remember { mutableStateOf(value = false) }

    val swapRotation by animateFloatAsState(
        targetValue = if (isReversed) 180f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "swap_rotation",
    )

    val (targetCode, rateToUsd) = targets[selectedTargetIndex]
    val baseAmount = amounts[selectedAmountIndex]
    val fromCode = if (isReversed) targetCode else "USD"
    val toCode = if (isReversed) "USD" else targetCode
    val convertedValue = if (isReversed) baseAmount / rateToUsd else baseAmount * rateToUsd

    Surface(
        modifier = Modifier
            .widthIn(max = 520.dp)
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        shape = RoundedCornerShape(20.dp),
        color = colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.6f)),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.qc_onboarding_sample_rates),
                style = MaterialTheme.typography.labelMedium,
                color = colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
            )

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                amounts.forEachIndexed { idx, amt ->
                    SegmentedButton(
                        selected = idx == selectedAmountIndex,
                        onClick = {
                            vibratePhone(context, 4)
                            selectedAmountIndex = idx
                        },
                        shape = SegmentedButtonDefaults.itemShape(index = idx, count = amounts.size),
                        label = {
                            Text(
                                text = amt.toString(),
                                maxLines = 1,
                                style = MaterialTheme.typography.labelMedium,
                            )
                        },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CurrencyAmountColumn(
                    code = fromCode,
                    amount = String.format(Locale.US, "%.2f", baseAmount.toDouble()),
                    valueColor = colorScheme.onSurface,
                    alignment = Alignment.Start,
                    modifier = Modifier.weight(1f),
                )

                FilledTonalIconButton(
                    onClick = {
                        vibratePhone(context, 5)
                        isReversed = !isReversed
                    },
                    modifier = Modifier.size(48.dp),
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = colorScheme.primaryContainer,
                        contentColor = colorScheme.onPrimaryContainer,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SwapHoriz,
                        contentDescription = stringResource(R.string.qc_onboarding_tap_swap),
                        modifier = Modifier.rotate(swapRotation),
                    )
                }

                CurrencyAmountColumn(
                    code = toCode,
                    amount = String.format(Locale.US, "%.2f", convertedValue),
                    valueColor = colorScheme.primary,
                    alignment = Alignment.End,
                    modifier = Modifier.weight(1f),
                )
            }

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                targets.forEachIndexed { index, (code, _) ->
                    SegmentedButton(
                        selected = index == selectedTargetIndex,
                        onClick = {
                            vibratePhone(context, 4)
                            selectedTargetIndex = index
                        },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = targets.size),
                        icon = {},
                        label = {
                            Text(
                                text = code,
                                maxLines = 1,
                                style = MaterialTheme.typography.labelMedium,
                            )
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun CurrencyAmountColumn(
    code: String,
    amount: String,
    valueColor: Color,
    alignment: Alignment.Horizontal,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, horizontalAlignment = alignment) {
        Text(
            text = code,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = amount,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
internal fun BmiSpectrumPlaygroundCard() {
    val colorScheme = MaterialTheme.colorScheme
    var bmiValue by remember { mutableFloatStateOf(21.8f) }

    val (categoryLabel, badgeContainer, badgeContent) = when {
        bmiValue < 18.5f -> Triple("Underweight", colorScheme.tertiaryContainer, colorScheme.onTertiaryContainer)
        bmiValue < 25f -> Triple("Healthy", colorScheme.primaryContainer, colorScheme.onPrimaryContainer)
        bmiValue < 30f -> Triple("Overweight", colorScheme.secondaryContainer, colorScheme.onSecondaryContainer)
        else -> Triple("Obese", colorScheme.errorContainer, colorScheme.onErrorContainer)
    }

    val animatedBadgeColor by animateColorAsState(
        targetValue = badgeContainer,
        animationSpec = tween(220),
        label = "bmi_badge_bg",
    )

    Surface(
        modifier = Modifier
            .widthIn(max = 520.dp)
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        shape = RoundedCornerShape(20.dp),
        color = colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.6f)),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MonitorWeight,
                        contentDescription = null,
                        tint = colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = stringResource(R.string.qc_onboarding_sample_bmi),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Surface(shape = CircleShape, color = animatedBadgeColor) {
                    Text(
                        text = "$categoryLabel • ${String.format(Locale.US, "%.1f", bmiValue)}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = badgeContent,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    )
                }
            }

            Slider(
                value = bmiValue,
                onValueChange = { bmiValue = it },
                valueRange = 15f..35f,
                modifier = Modifier.padding(horizontal = 4.dp),
                colors = SliderDefaults.colors(
                    thumbColor = colorScheme.primary,
                    activeTrackColor = colorScheme.primary,
                    inactiveTrackColor = colorScheme.surfaceContainerHighest,
                ),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                listOf("15", "18.5", "25", "30+").forEach { marker ->
                    Text(
                        text = marker,
                        style = MaterialTheme.typography.labelSmall,
                        color = colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

private data class GeometricHeroPalette(
    val primaryColor: Color,
    val tertiaryColor: Color,
    val cardTopColor: Color,
    val cardBottomColor: Color,
    val fgSecondary: Color,
    val coralLight: Color,
    val coralDeep: Color,
)

@Composable
internal fun WelcomeGeometricHero(
    pageOffsetProvider: () -> Float,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme
    val coroutineScope = rememberCoroutineScope()
    val tapPulse = remember { Animatable(0f) }

    val backdropTop = lerp(colorScheme.surfaceContainerHigh, colorScheme.primaryContainer, 0.22f)
    val backdropBottom = lerp(colorScheme.surfaceContainerLow, colorScheme.tertiaryContainer, 0.16f)
    val coralLight = lerp(colorScheme.tertiaryContainer, Color(0xFFECB196), 0.30f)
    val coralDeep = lerp(colorScheme.tertiary, Color(0xFFDD957A), 0.30f)
    val sageLight = lerp(colorScheme.primaryContainer, Color(0xFFA2B8AD), 0.25f)
    val sageDeep = lerp(colorScheme.primary, Color(0xFF8EA59A), 0.30f)
    val heroPalette = GeometricHeroPalette(
        primaryColor = colorScheme.primary,
        tertiaryColor = colorScheme.tertiary,
        cardTopColor = colorScheme.surfaceContainerLowest.copy(alpha = 0.94f),
        cardBottomColor = colorScheme.surfaceContainerLow.copy(alpha = 0.88f),
        fgSecondary = lerp(colorScheme.secondaryContainer, Color(0xFF99AFA4), 0.25f),
        coralLight = coralLight,
        coralDeep = coralDeep,
    )

    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(26.dp))
            .semantics {
                contentDescription = "Interactive Currency and Health geometric illustration"
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClickLabel = "Animate illustration",
                onClick = {
                    vibratePhone(context, 4)
                    coroutineScope.launch {
                        tapPulse.snapTo(1f)
                        tapPulse.animateTo(
                            targetValue = 0f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessLow,
                            ),
                        )
                    }
                },
            ),
    ) {
        val w = size.width
        val h = size.height
        val shift = pageOffsetProvider() * 28.dp.toPx()
        val pulseScale = 1f + (tapPulse.value * 0.08f)

        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(backdropTop, backdropBottom),
                start = Offset(0f, 0f),
                end = Offset(w, h),
            ),
        )
        drawDotMatrix(colorScheme.primary.copy(alpha = 0.10f))
        drawOrbitalRings(
            center = Offset((w / 2f) - (shift * 0.15f), h * 0.52f),
            minDim = minOf(w, h),
            pulseScale = pulseScale,
            primaryColor = colorScheme.primary,
            tertiaryColor = colorScheme.tertiary,
        )
        drawGlowingOrb(
            center = Offset((w * 0.28f) - (shift * 0.6f), h * 0.55f),
            radius = minOf(w, h) * 0.23f * pulseScale,
            lightColor = coralLight,
            deepColor = coralDeep,
        )
        drawCircle(
            color = sageLight,
            radius = minOf(w, h) * 0.14f * pulseScale,
            center = Offset((w * 0.73f) - (shift * 0.4f), h * 0.38f),
        )
        drawGlowingOrb(
            center = Offset((w * 0.70f) - (shift * 0.5f), h * 0.70f),
            radius = minOf(w, h) * 0.21f * pulseScale,
            lightColor = sageLight,
            deepColor = sageDeep,
        )
        drawGlassMonolithCard(
            shift = shift,
            pulseScale = pulseScale,
            palette = heroPalette,
        )
    }
}

private fun DrawScope.drawDotMatrix(gridColor: Color) {
    val step = 22.dp.toPx()
    var gx = step
    while (gx < size.width) {
        var gy = step
        while (gy < size.height) {
            drawCircle(color = gridColor, radius = 1.1.dp.toPx(), center = Offset(gx, gy))
            gy += step
        }
        gx += step
    }
}

private fun DrawScope.drawOrbitalRings(
    center: Offset,
    minDim: Float,
    pulseScale: Float,
    primaryColor: Color,
    tertiaryColor: Color,
) {
    drawCircle(
        color = primaryColor.copy(alpha = 0.30f),
        radius = minDim * 0.42f * pulseScale,
        center = center,
        style = Stroke(width = 1.4.dp.toPx()),
    )
    val arcRadius = minDim * 0.34f
    drawArc(
        brush = Brush.sweepGradient(
            colors = listOf(
                primaryColor.copy(alpha = 0.85f),
                tertiaryColor.copy(alpha = 0.55f),
                Color.Transparent,
                primaryColor.copy(alpha = 0.85f),
            ),
        ),
        startAngle = -35f,
        sweepAngle = 210f,
        useCenter = false,
        topLeft = center - Offset(arcRadius, arcRadius),
        size = Size(arcRadius * 2f, arcRadius * 2f),
        style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round),
    )
}

private fun DrawScope.drawGlowingOrb(
    center: Offset,
    radius: Float,
    lightColor: Color,
    deepColor: Color,
) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(deepColor.copy(alpha = 0.32f), Color.Transparent),
            center = center,
            radius = radius * 1.45f,
        ),
        radius = radius * 1.45f,
        center = center,
    )
    drawCircle(
        brush = Brush.linearGradient(
            colors = listOf(lightColor, deepColor),
            start = center - Offset(radius, radius),
            end = center + Offset(radius, radius),
        ),
        radius = radius,
        center = center,
    )
}

private fun DrawScope.drawGlassMonolithCard(
    shift: Float,
    pulseScale: Float,
    palette: GeometricHeroPalette,
) {
    val w = size.width
    val h = size.height
    val cardW = w * 0.38f
    val cardH = h * 0.64f
    val cardLeft = ((w - cardW) / 2f) - (shift * 0.15f)
    val cardTop = h * 0.20f
    val cornerRadius = CornerRadius(14.dp.toPx())

    drawRoundRect(
        color = Color(0x26000000),
        topLeft = Offset(cardLeft + 2.dp.toPx(), cardTop + 8.dp.toPx()),
        size = Size(cardW, cardH),
        cornerRadius = cornerRadius,
    )
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(palette.cardTopColor, palette.cardBottomColor),
            startY = cardTop,
            endY = cardTop + cardH,
        ),
        topLeft = Offset(cardLeft, cardTop),
        size = Size(cardW, cardH),
        cornerRadius = cornerRadius,
    )
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(
                palette.primaryColor.copy(alpha = 0.75f),
                palette.tertiaryColor.copy(alpha = 0.45f),
            ),
        ),
        topLeft = Offset(cardLeft, cardTop),
        size = Size(cardW, cardH),
        cornerRadius = cornerRadius,
        style = Stroke(width = 1.4.dp.toPx()),
    )

    val barPath = Path().apply {
        val leftX = cardLeft + cardW * 0.38f
        val midY = cardTop + cardH * 0.50f
        moveTo(leftX, midY)
        lineTo(leftX + cardW * 0.12f, midY)
        lineTo(leftX + cardW * 0.19f, midY - cardH * 0.11f)
        lineTo(leftX + cardW * 0.28f, midY + cardH * 0.11f)
        lineTo(leftX + cardW * 0.35f, midY)
        lineTo(leftX + cardW * 0.48f, midY)
    }
    drawPath(
        path = barPath,
        color = palette.primaryColor.copy(alpha = 0.75f),
        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
    )

    drawCircle(
        color = palette.fgSecondary,
        radius = minOf(w, h) * 0.082f * pulseScale,
        center = Offset((cardLeft + (cardW * 0.18f)) - (shift * 0.25f), cardTop + cardH * 0.36f),
    )

    val fgCoralCenter = Offset((cardLeft + (cardW * 0.30f)) - (shift * 0.2f), cardTop + cardH * 0.65f)
    val fgCoralRadius = minOf(w, h) * 0.092f * pulseScale
    drawCircle(
        brush = Brush.linearGradient(
            colors = listOf(palette.coralLight, palette.coralDeep),
            start = fgCoralCenter - Offset(fgCoralRadius, fgCoralRadius),
            end = fgCoralCenter + Offset(fgCoralRadius, fgCoralRadius),
        ),
        radius = fgCoralRadius,
        center = fgCoralCenter,
    )
}
