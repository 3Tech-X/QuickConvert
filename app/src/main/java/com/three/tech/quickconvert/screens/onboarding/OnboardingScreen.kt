package com.three.tech.quickconvert.screens.onboarding

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.three.tech.quickconvert.R
import com.three.tech.quickconvert.ui.theme.QuickConvertTheme
import com.three.tech.quickconvert.util.vibratePhone
import kotlinx.coroutines.launch

private data class OnboardingPageModel(
    @param:StringRes val titleRes: Int,
    @param:StringRes val descriptionRes: Int,
    @param:DrawableRes val imageRes: Int? = null,
    val isFullBleedHero: Boolean = false,
)

private val onboardingPages = listOf(
    OnboardingPageModel(
        titleRes = R.string.qc_onboarding_title_1,
        descriptionRes = R.string.qc_onboarding_desc_1,
        imageRes = null,
        isFullBleedHero = true,
    ),
    OnboardingPageModel(
        titleRes = R.string.qc_onboarding_title_2,
        descriptionRes = R.string.qc_onboarding_desc_2,
        imageRes = R.drawable.qc_home_image,
        isFullBleedHero = false,
    ),
    OnboardingPageModel(
        titleRes = R.string.qc_onboarding_title_3,
        descriptionRes = R.string.qc_onboarding_desc_3,
        imageRes = R.drawable.qc_bmi_image,
        isFullBleedHero = false,
    ),
)

@Composable
fun OnboardingScreen(
    onFinishOnboarding: () -> Unit,
    onExitApp: () -> Unit = {},
    initialPage: Int = 0,
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val pagerState = rememberPagerState(
        initialPage = initialPage.coerceIn(0, onboardingPages.lastIndex),
    ) { onboardingPages.size }

    fun navigateToPage(targetPage: Int) {
        vibratePhone(context, 4)
        coroutineScope.launch {
            pagerState.animateScrollToPage(targetPage)
        }
    }

    BackHandler {
        if (pagerState.currentPage > 0) {
            navigateToPage(pagerState.currentPage - 1)
        } else {
            onExitApp()
        }
    }

    val isLastPage = pagerState.currentPage == onboardingPages.lastIndex

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        OnboardingTopBar(
            currentPage = pagerState.currentPage,
            totalPages = onboardingPages.size,
            showSkip = !isLastPage,
            onSkip = {
                vibratePhone(context, 4)
                onFinishOnboarding()
            },
        )

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) { pageIndex ->
            OnboardingPageContent(
                pageIndex = pageIndex,
                page = onboardingPages[pageIndex],
                pageOffsetProvider = {
                    (pagerState.currentPage - pageIndex) + pagerState.currentPageOffsetFraction
                },
                onNavigateToPage = ::navigateToPage,
            )
        }

        OnboardingBottomControls(
            currentPage = pagerState.currentPage,
            totalPages = onboardingPages.size,
            isLastPage = isLastPage,
            onPreviousPage = { navigateToPage(pagerState.currentPage - 1) },
            onPrimaryAction = {
                vibratePhone(context, if (isLastPage) 6 else 4)
                if (isLastPage) {
                    onFinishOnboarding()
                } else {
                    coroutineScope.launch {
                        pagerState.animateScrollToPage(pagerState.currentPage + 1)
                    }
                }
            },
            onSelectPage = ::navigateToPage,
        )
    }
}

@Composable
private fun OnboardingTopBar(
    currentPage: Int,
    totalPages: Int,
    showSkip: Boolean,
    onSkip: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .padding(horizontal = 20.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(shape = CircleShape, color = colorScheme.secondaryContainer) {
            Text(
                text = stringResource(R.string.qc_onboarding_step, currentPage + 1, totalPages),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = colorScheme.onSecondaryContainer,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            )
        }

        if (showSkip) {
            TextButton(
                onClick = onSkip,
                modifier = Modifier.defaultMinSize(minWidth = 64.dp, minHeight = 48.dp),
            ) {
                Text(
                    text = stringResource(R.string.qc_onboarding_skip),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = colorScheme.primary,
                )
            }
        } else {
            Spacer(modifier = Modifier.height(48.dp))
        }
    }
}

@Composable
private fun OnboardingBottomControls(
    currentPage: Int,
    totalPages: Int,
    isLastPage: Boolean,
    onPreviousPage: () -> Unit,
    onPrimaryAction: () -> Unit,
    onSelectPage: (Int) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(top = 8.dp, bottom = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (currentPage > 0) {
                OnboardingBackButton(onClick = onPreviousPage)
            }

            OnboardingFuturisticCtaButton(
                isLastPage = isLastPage,
                onClick = onPrimaryAction,
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        OnboardingPageIndicators(
            currentPage = currentPage,
            pageCount = totalPages,
            onSelectPage = onSelectPage,
        )
    }
}

@Composable
private fun OnboardingBackButton(onClick: () -> Unit) {
    val colorScheme = MaterialTheme.colorScheme
    FilledTonalIconButton(
        onClick = onClick,
        modifier = Modifier
            .size(54.dp)
            .border(
                width = 1.dp,
                color = colorScheme.outlineVariant.copy(alpha = 0.6f),
                shape = CircleShape,
            ),
        colors = IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = colorScheme.surfaceContainerHigh,
            contentColor = colorScheme.onSurface,
        ),
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = "Previous page",
        )
    }
}

@Composable
private fun OnboardingFuturisticCtaButton(
    isLastPage: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val isPreview = LocalInspectionMode.current
    val ctaInfiniteTransition = rememberInfiniteTransition(label = "cta_shimmer")
    val shimmerProgress by ctaInfiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "cta_shimmer_progress",
    )
    val ctaGradientEnd = lerp(colorScheme.primary, colorScheme.tertiary, 0.42f)

    Button(
        onClick = onClick,
        modifier = modifier
            .height(54.dp)
            .shadow(
                elevation = 10.dp,
                shape = RoundedCornerShape(18.dp),
                ambientColor = colorScheme.primary,
                spotColor = colorScheme.primary,
            ),
        shape = RoundedCornerShape(18.dp),
        contentPadding = PaddingValues(0.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = colorScheme.onPrimary,
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 0.dp,
            pressedElevation = 0.dp,
        ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(colorScheme.primary, ctaGradientEnd),
                    ),
                    shape = RoundedCornerShape(18.dp),
                )
                .border(
                    width = 1.2.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.45f),
                            colorScheme.primaryContainer.copy(alpha = 0.25f),
                            Color.White.copy(alpha = 0.22f),
                        ),
                    ),
                    shape = RoundedCornerShape(18.dp),
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (!isPreview) {
                CtaShimmerOverlay(shimmerProgress = shimmerProgress)
            }
            CtaLabelContent(isLastPage = isLastPage)
        }
    }
}

@Composable
private fun CtaShimmerOverlay(shimmerProgress: Float) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val sweepX = size.width * ((shimmerProgress * 1.6f) - 0.3f)
        drawRect(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    Color.White.copy(alpha = 0.14f),
                    Color.Transparent,
                ),
                startX = sweepX - 90.dp.toPx(),
                endX = sweepX + 90.dp.toPx(),
            ),
        )
    }
}

@Composable
private fun CtaLabelContent(isLastPage: Boolean) {
    val colorScheme = MaterialTheme.colorScheme
    AnimatedContent(
        targetState = isLastPage,
        transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(180)) },
        label = "onboarding_cta_text",
    ) { last ->
        Row(
            modifier = Modifier.padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(
                    if (last) R.string.qc_onboarding_get_started
                    else R.string.qc_onboarding_next,
                ),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onPrimary,
            )
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(colorScheme.onPrimary.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = colorScheme.onPrimary,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Composable
private fun OnboardingPageIndicators(
    currentPage: Int,
    pageCount: Int,
    onSelectPage: (Int) -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(pageCount) { index ->
            val isSelected = currentPage == index
            val dotWidth by animateDpAsState(
                targetValue = if (isSelected) 26.dp else 8.dp,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                ),
                label = "dot_width_$index",
            )
            val dotColor by animateColorAsState(
                targetValue = if (isSelected) colorScheme.primary else colorScheme.outlineVariant,
                animationSpec = tween(durationMillis = 220),
                label = "dot_color_$index",
            )
            Box(
                modifier = Modifier
                    .size(width = 48.dp, height = 48.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        role = Role.Tab,
                        onClickLabel = "Go to page ${index + 1}",
                        onClick = { onSelectPage(index) },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(
                    modifier = Modifier
                        .width(dotWidth)
                        .height(8.dp),
                ) {
                    drawRoundRect(
                        color = dotColor,
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                    )
                }
            }
        }
    }
}

@Composable
private fun OnboardingPageContent(
    pageIndex: Int,
    page: OnboardingPageModel,
    pageOffsetProvider: () -> Float,
    onNavigateToPage: (Int) -> Unit,
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideLayout = maxWidth >= 600.dp

        if (isWideLayout) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 28.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(28.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    OnboardingHeroMedia(
                        pageIndex = pageIndex,
                        page = page,
                        pageOffsetProvider = pageOffsetProvider,
                        isCompactHeight = true,
                    )
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    OnboardingTextAndPlayground(
                        pageIndex = pageIndex,
                        page = page,
                        onNavigateToPage = onNavigateToPage,
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                OnboardingHeroMedia(
                    pageIndex = pageIndex,
                    page = page,
                    pageOffsetProvider = pageOffsetProvider,
                    isCompactHeight = false,
                )
                Spacer(modifier = Modifier.height(20.dp))
                OnboardingTextAndPlayground(
                    pageIndex = pageIndex,
                    page = page,
                    onNavigateToPage = onNavigateToPage,
                )
            }
        }
    }
}

@Composable
private fun OnboardingHeroMedia(
    pageIndex: Int,
    page: OnboardingPageModel,
    pageOffsetProvider: () -> Float,
    isCompactHeight: Boolean,
) {
    val colorScheme = MaterialTheme.colorScheme
    val hudBadgeText = when (pageIndex) {
        0 -> "UNIFIED HUB"
        1 -> "LIVE FX ENGINE"
        else -> "BODY METRICS"
    }
    val borderBrush = Brush.linearGradient(
        colors = listOf(
            colorScheme.primary.copy(alpha = 0.65f),
            colorScheme.tertiary.copy(alpha = 0.45f),
            colorScheme.secondary.copy(alpha = 0.60f),
        ),
    )

    ElevatedCard(
        modifier = Modifier
            .widthIn(max = 520.dp)
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .shadow(
                elevation = 10.dp,
                shape = RoundedCornerShape(26.dp),
                ambientColor = colorScheme.primary.copy(alpha = 0.45f),
                spotColor = colorScheme.primary.copy(alpha = 0.45f),
            ),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = colorScheme.surfaceContainerLow),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 0.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .border(width = 1.4.dp, brush = borderBrush, shape = RoundedCornerShape(26.dp))
                .clip(RoundedCornerShape(26.dp)),
        ) {
            HeroMediaBody(
                page = page,
                pageOffsetProvider = pageOffsetProvider,
                isCompactHeight = isCompactHeight,
            )
            HudCornerReticles(
                bracketColor = colorScheme.primary.copy(alpha = 0.72f),
                modifier = Modifier.matchParentSize(),
            )
            HudStatusBadge(
                text = hudBadgeText,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(14.dp),
            )
        }
    }
}

@Composable
private fun HeroMediaBody(
    page: OnboardingPageModel,
    pageOffsetProvider: () -> Float,
    isCompactHeight: Boolean,
) {
    val colorScheme = MaterialTheme.colorScheme
    if (page.isFullBleedHero) {
        WelcomeGeometricHero(
            pageOffsetProvider = pageOffsetProvider,
            modifier = Modifier
                .fillMaxWidth()
                .height(if (isCompactHeight) 220.dp else 210.dp),
        )
    } else if (page.imageRes != null) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = page.imageRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(if (isCompactHeight) 1.75f else 1.72f),
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                colorScheme.surface.copy(alpha = 0.16f),
                                Color.Transparent,
                                colorScheme.surface.copy(alpha = 0.28f),
                            ),
                        ),
                    ),
            )
        }
    }
}

@Composable
private fun HudCornerReticles(
    bracketColor: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val inset = 14.dp.toPx()
        val arm = 16.dp.toPx()
        val stroke = 2.dp.toPx()
        drawLine(bracketColor, Offset(size.width - inset - arm, inset), Offset(size.width - inset, inset), stroke, StrokeCap.Round)
        drawLine(bracketColor, Offset(size.width - inset, inset), Offset(size.width - inset, inset + arm), stroke, StrokeCap.Round)
        drawLine(bracketColor, Offset(inset, size.height - inset - arm), Offset(inset, size.height - inset), stroke, StrokeCap.Round)
        drawLine(bracketColor, Offset(inset, size.height - inset), Offset(inset + arm, size.height - inset), stroke, StrokeCap.Round)
        drawLine(bracketColor, Offset(size.width - inset - arm, size.height - inset), Offset(size.width - inset, size.height - inset), stroke, StrokeCap.Round)
        drawLine(bracketColor, Offset(size.width - inset, size.height - inset - arm), Offset(size.width - inset, size.height - inset), stroke, StrokeCap.Round)
    }
}

@Composable
private fun HudStatusBadge(
    text: String,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = colorScheme.surface.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, colorScheme.primary.copy(alpha = 0.35f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Canvas(modifier = Modifier.size(6.dp)) {
                drawCircle(color = colorScheme.primary)
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun OnboardingTextAndPlayground(
    pageIndex: Int,
    page: OnboardingPageModel,
    onNavigateToPage: (Int) -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    Text(
        text = stringResource(page.titleRes),
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Bold,
        color = colorScheme.onBackground,
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(horizontal = 24.dp),
    )
    Spacer(modifier = Modifier.height(10.dp))
    Text(
        text = stringResource(page.descriptionRes),
        style = MaterialTheme.typography.bodyLarge,
        color = colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .widthIn(max = 440.dp)
            .padding(horizontal = 28.dp),
    )
    Spacer(modifier = Modifier.height(18.dp))

    when (pageIndex) {
        0 -> WelcomeInteractiveShowcase(onExploreClick = onNavigateToPage)
        1 -> CurrencyPlaygroundCard()
        2 -> BmiSpectrumPlaygroundCard()
    }
}

@Preview(name = "Onboarding 1 - Light", showSystemUi = true)
@Composable
private fun OnboardingPage1Preview() {
    QuickConvertTheme(darkTheme = false, dynamicColor = false) {
        OnboardingScreen(onFinishOnboarding = {}, initialPage = 0)
    }
}

@Preview(name = "Onboarding 2 - Dark", showSystemUi = true)
@Composable
private fun OnboardingPage2DarkPreview() {
    QuickConvertTheme(darkTheme = true, dynamicColor = false) {
        OnboardingScreen(onFinishOnboarding = {}, initialPage = 1)
    }
}

@Preview(name = "Onboarding 3 - Light", showSystemUi = true)
@Composable
private fun OnboardingPage3Preview() {
    QuickConvertTheme(darkTheme = false, dynamicColor = false) {
        OnboardingScreen(onFinishOnboarding = {}, initialPage = 2)
    }
}
