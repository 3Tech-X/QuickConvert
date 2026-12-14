package com.three.tech.quickconvert.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CurrencyExchange
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.three.tech.quickconvert.R
import com.three.tech.quickconvert.ui.theme.QuickConvertTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.time.Duration.Companion.milliseconds

private class SplashAnimationState(
    val emblemScale: Animatable<Float, AnimationVector1D>,
    val ringSweep: Animatable<Float, AnimationVector1D>,
    val orbitConverge: Animatable<Float, AnimationVector1D>,
    val textReveal: Animatable<Float, AnimationVector1D>,
    val exitProgress: Animatable<Float, AnimationVector1D>,
    val progressFill: Animatable<Float, AnimationVector1D>,
    val activePillar: MutableIntState,
)

private data class SplashOrbitState(
    val rotation: Float,
    val pulseRadius: Float,
)

private data class SplashGaugePalette(
    val primaryAccent: Color,
    val secondaryAccent: Color,
    val tertiaryAccent: Color,
    val tickColor: Color,
)

@Composable
fun AnimatedSplashScreen(
    onAnimationComplete: () -> Unit,
) {
    val isPreview = LocalInspectionMode.current
    val colorScheme = MaterialTheme.colorScheme
    val animState = rememberSplashAnimationState(isPreview = isPreview)
    val orbitState = rememberSplashOrbitState()
    var hasCompleted by remember { mutableStateOf(value = false) }

    fun finishSplash() {
        if (!hasCompleted) {
            hasCompleted = true
            onAnimationComplete()
        }
    }

    SplashChoreographyEffect(
        isPreview = isPreview,
        animState = animState,
        onComplete = ::finishSplash,
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colorScheme.background)
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onClick = ::finishSplash,
            )
            .alpha(animState.exitProgress.value)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        SplashAmbientMesh(
            primaryAccent = colorScheme.primary,
            secondaryAccent = colorScheme.secondary,
            tertiaryAccent = colorScheme.tertiary,
        )
        SplashContentLayout(
            isPreview = isPreview,
            animState = animState,
            orbitState = orbitState,
        )
    }
}

@Composable
private fun rememberSplashAnimationState(isPreview: Boolean): SplashAnimationState {
    val emblemScale = remember { Animatable(if (isPreview) 1f else 0.45f) }
    val ringSweep = remember { Animatable(if (isPreview) 1f else 0f) }
    val orbitConverge = remember { Animatable(if (isPreview) 1f else 0f) }
    val textReveal = remember { Animatable(if (isPreview) 1f else 0.01f) }
    val exitProgress = remember { Animatable(1f) }
    val progressFill = remember { Animatable(if (isPreview) 0.65f else 0.05f) }
    val activePillar = remember { mutableIntStateOf(0) }

    return remember(emblemScale, ringSweep, orbitConverge, textReveal, exitProgress, progressFill, activePillar) {
        SplashAnimationState(
            emblemScale = emblemScale,
            ringSweep = ringSweep,
            orbitConverge = orbitConverge,
            textReveal = textReveal,
            exitProgress = exitProgress,
            progressFill = progressFill,
            activePillar = activePillar,
        )
    }
}

@Composable
private fun rememberSplashOrbitState(): SplashOrbitState {
    val infiniteTransition = rememberInfiniteTransition(label = "splash_ambient")
    val continuousRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "orbital_rotation",
    )
    val pulseRadius by infiniteTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.24f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse_radius",
    )
    return SplashOrbitState(rotation = continuousRotation, pulseRadius = pulseRadius)
}

@Composable
private fun SplashChoreographyEffect(
    isPreview: Boolean,
    animState: SplashAnimationState,
    onComplete: () -> Unit,
) {
    if (isPreview) return

    LaunchedEffect(Unit) {
        launch {
            animState.emblemScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow,
                ),
            )
        }
        launch {
            animState.ringSweep.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
            )
        }
        launch {
            animState.orbitConverge.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1100, easing = FastOutSlowInEasing),
            )
        }
        launch {
            delay(220.milliseconds)
            animState.textReveal.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
            )
        }
        launch {
            animState.progressFill.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 2250, easing = LinearEasing),
            )
        }

        delay(1050.milliseconds)
        animState.activePillar.intValue = 1
        delay(1150.milliseconds)

        animState.exitProgress.animateTo(
            targetValue = 0f,
            animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
        )
        onComplete()
    }
}

@Composable
private fun SplashAmbientMesh(
    primaryAccent: Color,
    secondaryAccent: Color,
    tertiaryAccent: Color,
) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        drawRadialGlow(
            color = primaryAccent.copy(alpha = 0.14f),
            center = Offset(size.width / 2f, size.height * 0.43f),
            radius = size.minDimension * 0.65f,
        )
        drawRadialGlow(
            color = tertiaryAccent.copy(alpha = 0.11f),
            center = Offset(size.width * 0.22f, size.height * 0.30f),
            radius = size.minDimension * 0.40f,
        )
        drawRadialGlow(
            color = secondaryAccent.copy(alpha = 0.12f),
            center = Offset(size.width * 0.80f, size.height * 0.56f),
            radius = size.minDimension * 0.42f,
        )
    }
}

private fun DrawScope.drawRadialGlow(
    color: Color,
    center: Offset,
    radius: Float,
) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(color, Color.Transparent),
            center = center,
            radius = radius,
        ),
        center = center,
        radius = radius,
    )
}

@Composable
private fun SplashContentLayout(
    isPreview: Boolean,
    animState: SplashAnimationState,
    orbitState: SplashOrbitState,
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp, vertical = 20.dp),
    ) {
        val isCompactHeight = maxHeight < 500.dp
        val dialSize = if (isCompactHeight) 128.dp else 216.dp
        val emblemSize = if (isCompactHeight) 64.dp else 100.dp
        val emblemIconSize = if (isCompactHeight) 28.dp else 44.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Spacer(modifier = Modifier.height(if (isCompactHeight) 4.dp else 16.dp))

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                SplashOrbitalDial(
                    dialSize = dialSize,
                    emblemSize = emblemSize,
                    emblemIconSize = emblemIconSize,
                    animState = animState,
                    orbitState = orbitState,
                )

                Spacer(modifier = Modifier.height(if (isCompactHeight) 12.dp else 20.dp))

                SplashBrandingHeader(
                    isCompactHeight = isCompactHeight,
                    isPreview = isPreview,
                    textAlpha = animState.textReveal.value,
                )

                Spacer(modifier = Modifier.height(if (isCompactHeight) 12.dp else 24.dp))

                SplashTickerPill(
                    activePillar = animState.activePillar.intValue,
                    textAlpha = animState.textReveal.value,
                )
            }

            SplashProgressIndicator(progress = animState.progressFill.value)
        }
    }
}

@Composable
private fun SplashOrbitalDial(
    dialSize: Dp,
    emblemSize: Dp,
    emblemIconSize: Dp,
    animState: SplashAnimationState,
    orbitState: SplashOrbitState,
) {
    val colorScheme = MaterialTheme.colorScheme
    Box(
        modifier = Modifier.size(dialSize),
        contentAlignment = Alignment.Center,
    ) {
        OrbitalGaugeCanvas(
            sweepFraction = animState.ringSweep.value,
            convergeFraction = animState.orbitConverge.value,
            orbitState = orbitState,
            activePillar = animState.activePillar.intValue,
            palette = SplashGaugePalette(
                primaryAccent = colorScheme.primary,
                secondaryAccent = colorScheme.secondary,
                tertiaryAccent = colorScheme.tertiary,
                tickColor = colorScheme.onBackground.copy(alpha = 0.16f),
            ),
        )

        SplashCentralMedallion(
            emblemSize = emblemSize,
            emblemIconSize = emblemIconSize,
            emblemScale = animState.emblemScale.value,
            activePillar = animState.activePillar.intValue,
        )
    }
}

@Composable
private fun SplashCentralMedallion(
    emblemSize: Dp,
    emblemIconSize: Dp,
    emblemScale: Float,
    activePillar: Int,
) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier
            .size(emblemSize)
            .scale(emblemScale),
        shape = CircleShape,
        color = colorScheme.surfaceContainerLow,
        shadowElevation = 12.dp,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .border(
                    width = 1.5.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            colorScheme.primary.copy(alpha = 0.7f),
                            colorScheme.secondary.copy(alpha = 0.5f),
                            colorScheme.tertiary.copy(alpha = 0.5f),
                        ),
                    ),
                    shape = CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            AnimatedContent(
                targetState = activePillar,
                transitionSpec = {
                    (fadeIn(tween(320)) + slideInVertically { it / 3 }) togetherWith
                        (fadeOut(tween(240)) + slideOutVertically { -it / 3 })
                },
                label = "core_emblem_morph",
            ) { pillar ->
                if (pillar == 0) {
                    Icon(
                        imageVector = Icons.Rounded.CurrencyExchange,
                        contentDescription = "Currency Exchange",
                        tint = colorScheme.primary,
                        modifier = Modifier.size(emblemIconSize),
                    )
                } else {
                    HealthGaugeEmblem(
                        accentColor = colorScheme.tertiary,
                        pulseColor = colorScheme.primary,
                    )
                }
            }
        }
    }
}

@Composable
private fun SplashBrandingHeader(
    isCompactHeight: Boolean,
    isPreview: Boolean,
    textAlpha: Float,
) {
    val colorScheme = MaterialTheme.colorScheme
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = if (isPreview) Modifier else Modifier.alpha(textAlpha),
    ) {
        Text(
            text = stringResource(R.string.app_name),
            style = if (isCompactHeight) {
                MaterialTheme.typography.headlineMedium
            } else {
                MaterialTheme.typography.headlineLarge
            },
            fontWeight = FontWeight.Bold,
            color = colorScheme.onBackground,
            letterSpacing = (-0.5).sp,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.qc_splash_tagline),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun SplashTickerPill(
    activePillar: Int,
    textAlpha: Float,
) {
    val colorScheme = MaterialTheme.colorScheme
    val pillAccent = if (activePillar == 0) colorScheme.primary else colorScheme.tertiary
    Row(
        modifier = Modifier
            .alpha(textAlpha)
            .shadow(elevation = 4.dp, shape = RoundedCornerShape(50))
            .background(color = colorScheme.surfaceContainerLow, shape = RoundedCornerShape(50))
            .border(
                width = 1.dp,
                color = pillAccent.copy(alpha = 0.35f),
                shape = RoundedCornerShape(50),
            )
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Canvas(modifier = Modifier.size(8.dp)) {
            drawCircle(color = pillAccent)
        }
        Text(
            text = if (activePillar == 0) "USD 1.00  ⇄  EUR 0.92" else "BMI  •  21.8  •  Healthy",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = colorScheme.onBackground,
        )
    }
}

@Composable
private fun SplashProgressIndicator(progress: Float) {
    val colorScheme = MaterialTheme.colorScheme
    LinearProgressIndicator(
        progress = { progress },
        modifier = Modifier
            .padding(top = 16.dp, bottom = 12.dp)
            .width(120.dp)
            .height(4.dp)
            .clip(RoundedCornerShape(50)),
        color = colorScheme.primary,
        trackColor = colorScheme.onSurfaceVariant.copy(alpha = 0.18f),
    )
}

private data class GaugeGeometry(
    val center: Offset,
    val outerRadius: Float,
    val innerRadius: Float,
)

@Composable
private fun OrbitalGaugeCanvas(
    sweepFraction: Float,
    convergeFraction: Float,
    orbitState: SplashOrbitState,
    activePillar: Int,
    palette: SplashGaugePalette,
) {
    val nodeColors = listOf(
        palette.primaryAccent,
        palette.tertiaryAccent,
        palette.secondaryAccent,
        palette.primaryAccent,
        palette.tertiaryAccent,
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val geometry = GaugeGeometry(
            center = Offset(size.width / 2f, size.height / 2f),
            outerRadius = size.minDimension * 0.44f,
            innerRadius = size.minDimension * 0.34f,
        )
        val pulseColor = if (activePillar == 0) palette.primaryAccent else palette.tertiaryAccent

        drawCircle(
            color = pulseColor.copy(alpha = 0.14f),
            radius = geometry.innerRadius * orbitState.pulseRadius,
            center = geometry.center,
            style = Stroke(width = 2.dp.toPx()),
        )
        drawGaugeTicks(
            geometry = geometry,
            rotation = orbitState.rotation,
            tickColor = palette.tickColor,
        )
        drawGaugeArcs(
            geometry = geometry,
            rotation = orbitState.rotation,
            sweepFraction = sweepFraction,
            palette = palette,
        )
        drawOrbitalNodes(
            geometry = geometry,
            convergeFraction = convergeFraction,
            rotation = orbitState.rotation,
            nodeColors = nodeColors,
        )
    }
}

private fun DrawScope.drawGaugeTicks(
    geometry: GaugeGeometry,
    rotation: Float,
    tickColor: Color,
) {
    val tickCount = 36
    for (i in 0 until tickCount) {
        val angleDeg = i * (360f / tickCount)
        val angleRad = (angleDeg + (rotation * 0.25f)) * (PI / 180.0)
        val isMajor = (i % 3) == 0
        val startR = geometry.outerRadius + if (isMajor) 2.dp.toPx() else 5.dp.toPx()
        val endR = geometry.outerRadius + 10.dp.toPx()
        drawLine(
            color = tickColor,
            start = Offset(
                geometry.center.x + (startR * cos(angleRad)).toFloat(),
                geometry.center.y + (startR * sin(angleRad)).toFloat(),
            ),
            end = Offset(
                geometry.center.x + (endR * cos(angleRad)).toFloat(),
                geometry.center.y + (endR * sin(angleRad)).toFloat(),
            ),
            strokeWidth = if (isMajor) 2.dp.toPx() else 1.dp.toPx(),
            cap = StrokeCap.Round,
        )
    }
}

private fun DrawScope.drawGaugeArcs(
    geometry: GaugeGeometry,
    rotation: Float,
    sweepFraction: Float,
    palette: SplashGaugePalette,
) {
    drawArc(
        brush = Brush.sweepGradient(
            colors = listOf(
                palette.primaryAccent,
                palette.secondaryAccent,
                palette.tertiaryAccent,
                palette.primaryAccent,
            ),
        ),
        startAngle = -90f + rotation,
        sweepAngle = 260f * sweepFraction,
        useCenter = false,
        topLeft = Offset(
            geometry.center.x - geometry.outerRadius,
            geometry.center.y - geometry.outerRadius,
        ),
        size = Size(geometry.outerRadius * 2f, geometry.outerRadius * 2f),
        style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round),
    )

    drawArc(
        color = palette.secondaryAccent.copy(alpha = 0.45f),
        startAngle = 90f - (rotation * 1.4f),
        sweepAngle = 190f * sweepFraction,
        useCenter = false,
        topLeft = Offset(
            geometry.center.x - geometry.innerRadius,
            geometry.center.y - geometry.innerRadius,
        ),
        size = Size(geometry.innerRadius * 2f, geometry.innerRadius * 2f),
        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
    )
}

private fun DrawScope.drawOrbitalNodes(
    geometry: GaugeGeometry,
    convergeFraction: Float,
    rotation: Float,
    nodeColors: List<Color>,
) {
    val currentOrbitR = geometry.outerRadius * (1.28f - (0.28f * convergeFraction))
    nodeColors.forEachIndexed { index, nodeColor ->
        val angleRad = ((index * 72f) + (rotation * 1.1f)) * (PI / 180.0)
        val nodePos = Offset(
            x = geometry.center.x + (currentOrbitR * cos(angleRad)).toFloat(),
            y = geometry.center.y + (currentOrbitR * sin(angleRad)).toFloat(),
        )
        drawCircle(color = nodeColor.copy(alpha = 0.28f), radius = 7.dp.toPx(), center = nodePos)
        drawCircle(color = nodeColor, radius = 3.5.dp.toPx(), center = nodePos)
    }
}

@Composable
private fun HealthGaugeEmblem(
    accentColor: Color,
    pulseColor: Color,
) {
    Box(contentAlignment = Alignment.Center) {
        Icon(
            imageVector = Icons.Rounded.FavoriteBorder,
            contentDescription = "Health Insights",
            tint = accentColor.copy(alpha = 0.22f),
            modifier = Modifier.size(48.dp),
        )
        Canvas(modifier = Modifier.size(42.dp)) {
            val w = size.width
            val h = size.height
            val pulsePath = Path().apply {
                moveTo(w * 0.08f, h * 0.55f)
                lineTo(w * 0.28f, h * 0.55f)
                lineTo(w * 0.39f, h * 0.24f)
                lineTo(w * 0.52f, h * 0.80f)
                lineTo(w * 0.65f, h * 0.42f)
                lineTo(w * 0.74f, h * 0.55f)
                lineTo(w * 0.92f, h * 0.55f)
            }
            drawPath(
                path = pulsePath,
                brush = Brush.horizontalGradient(listOf(accentColor, pulseColor)),
                style = Stroke(
                    width = 3.2.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                ),
            )
        }
    }
}

@Preview(name = "Splash Screen Light", showSystemUi = true)
@Composable
private fun AnimatedSplashScreenLightPreview() {
    QuickConvertTheme(darkTheme = false, dynamicColor = false) {
        AnimatedSplashScreen {}
    }
}

@Preview(name = "Splash Screen Dark", showSystemUi = true)
@Composable
private fun AnimatedSplashScreenDarkPreview() {
    QuickConvertTheme(darkTheme = true, dynamicColor = false) {
        AnimatedSplashScreen {}
    }
}
