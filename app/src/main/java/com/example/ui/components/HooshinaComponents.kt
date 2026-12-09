package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.audio.SoundEngine
import com.example.ui.theme.DarkRoyalBlue
import com.example.ui.theme.DarkRoyalBlueDeep
import com.example.ui.theme.HooshinaSpectrumBrush
import com.example.ui.theme.LocalHooshinaColors
import com.example.ui.theme.LogoViolet
import com.example.ui.theme.LogoVioletBright
import com.example.ui.theme.PlayfulCoral
import com.example.ui.theme.RobotCyanGlow
import com.example.ui.theme.StreakOrange
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.XpGold
import com.example.util.toPersianDigits
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Chunky 3D Duolingo-style button with springy press physics (translation + scale) and tactile SFX/haptics.
 */
@Composable
fun ChunkyButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = DarkRoyalBlue,
    shadowColor: Color = DarkRoyalBlueDeep,
    contentColor: Color = Color.White,
    brush: Brush? = null,
    height: Dp = 54.dp,
    cornerRadius: Dp = 18.dp,
    testTag: String? = null,
    content: @Composable RowScope.() -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val lipHeight = 5.dp
    val pressOffset by animateDpAsState(
        targetValue = if (isPressed && enabled) lipHeight else 0.dp,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 950f),
        label = "button_press",
    )
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.982f else 1f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 950f),
        label = "button_scale",
    )

    val actualBrush = when {
        !enabled -> SolidColor(MaterialTheme.colorScheme.surfaceVariant)
        brush != null -> brush
        else -> SolidColor(containerColor)
    }
    val actualShadow = if (enabled) shadowColor else MaterialTheme.colorScheme.outline
    val actualContent = if (enabled) contentColor else LocalHooshinaColors.current.mutedText

    Box(
        modifier = modifier
            .height(height + lipHeight)
            .width(IntrinsicSize.Max)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = {
                    SoundEngine.playTap()
                    onClick()
                },
            ),
    ) {
        // Bottom 3D shadow lip
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .align(Alignment.BottomCenter)
                .clip(RoundedCornerShape(cornerRadius))
                .background(actualShadow)
        )
        // Top interactive face (uses graphicsLayer translationY to avoid relayout jank)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .graphicsLayer { translationY = pressOffset.toPx() }
                .clip(RoundedCornerShape(cornerRadius))
                .background(actualBrush)
                .padding(horizontal = 20.dp),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                CompositionLocalProvider(LocalContentColor provides actualContent) {
                    content()
                }
            }
        }
    }
}

/**
 * Tactile 3D button-style option container for quiz choices, word chips, and onboarding options.
 */
@Composable
fun ChunkyOptionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    selected: Boolean = false,
    fillMaxWidth: Boolean = true,
    minHeight: Dp = 48.dp,
    fillBrush: Brush? = null,
    containerColor: Color = if (selected) LocalHooshinaColors.current.primarySoft else MaterialTheme.colorScheme.surface,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    borderColor: Color = if (selected) LocalHooshinaColors.current.optionSelectedBorder else LocalHooshinaColors.current.cardBorder,
    lipColor: Color = if (selected) LocalHooshinaColors.current.optionSelectedLip else LocalHooshinaColors.current.cardBorder,
    cornerRadius: Dp = 18.dp,
    lipHeight: Dp = 4.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
    useChipSound: Boolean = false,
    testTag: String? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressOffset by animateDpAsState(
        targetValue = if (isPressed && enabled) lipHeight else 0.dp,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 950f),
        label = "option_press",
    )
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.982f else 1f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 950f),
        label = "option_scale",
    )

    val topBrush = fillBrush ?: SolidColor(containerColor)
    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = {
                    if (useChipSound) SoundEngine.playChipTap() else SoundEngine.playTap()
                    onClick()
                },
            ),
    ) {
        // Bottom 3D lip shadow matching the option box dimensions
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(top = lipHeight)
                .clip(shape)
                .background(lipColor),
        )
        // Top interactive face
        Box(
            modifier = Modifier
                .padding(bottom = lipHeight)
                .graphicsLayer { translationY = pressOffset.toPx() }
                .then(if (fillMaxWidth) Modifier.fillMaxWidth() else Modifier)
                .defaultMinSize(minHeight = minHeight)
                .clip(shape)
                .background(topBrush)
                .border(if (selected) 2.dp else 1.5.dp, borderColor, shape)
                .padding(contentPadding),
        ) {
            CompositionLocalProvider(LocalContentColor provides contentColor) {
                content()
            }
        }
    }
}

/**
 * Subtle futuristic neural-network / circuit backdrop with gently drifting synaptic pulses.
 */
@Composable
fun NeuralNetworkBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val hooshinaColors = LocalHooshinaColors.current
    val tint = hooshinaColors.circuitTint
    val pulseColor = if (hooshinaColors.isDark) RobotCyanGlow.copy(alpha = 0.28f) else LogoViolet.copy(alpha = 0.16f)
    val bg = MaterialTheme.colorScheme.background

    val infiniteTransition = rememberInfiniteTransition(label = "neural_pulse")
    val pulsePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "synapse_flow",
    )

    Box(modifier = modifier.fillMaxSize().background(bg)) {
        // Subtle logo-harmonized aura in Black (Dark) & White (Light) themes
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = if (hooshinaColors.isDark) {
                            listOf(
                                LogoViolet.copy(alpha = 0.09f),
                                Color.Transparent,
                                DarkRoyalBlue.copy(alpha = 0.15f),
                            )
                        } else {
                            listOf(
                                RobotCyanGlow.copy(alpha = 0.06f),
                                Color.Transparent,
                                LogoVioletBright.copy(alpha = 0.05f),
                            )
                        }
                    )
                )
        )
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val nodes = listOf(
                Offset(w * 0.12f, h * 0.10f),
                Offset(w * 0.45f, h * 0.06f),
                Offset(w * 0.85f, h * 0.14f),
                Offset(w * 0.22f, h * 0.28f),
                Offset(w * 0.72f, h * 0.30f),
                Offset(w * 0.14f, h * 0.52f),
                Offset(w * 0.88f, h * 0.54f),
                Offset(w * 0.30f, h * 0.75f),
                Offset(w * 0.76f, h * 0.78f),
                Offset(w * 0.50f, h * 0.92f),
            )
            val edges = listOf(
                0 to 1, 1 to 2, 0 to 3, 1 to 3, 1 to 4, 2 to 4,
                3 to 4, 3 to 5, 4 to 6, 5 to 7, 6 to 8, 7 to 8, 7 to 9, 8 to 9,
            )
            for ((a, b) in edges) {
                drawLine(
                    color = tint,
                    start = nodes[a],
                    end = nodes[b],
                    strokeWidth = 2.dp.toPx(),
                )
            }
            for (n in nodes) {
                drawCircle(color = tint, radius = 6.dp.toPx(), center = n)
                drawCircle(color = tint.copy(alpha = tint.alpha * 1.4f), radius = 2.5.dp.toPx(), center = n)
            }
            // Flowing synaptic data sparks on selected edges
            val activeEdges = listOf(0, 3, 6, 9, 12)
            activeEdges.forEachIndexed { i, edgeIdx ->
                val (a, b) = edges[edgeIdx]
                val t = (pulsePhase + i * 0.2f) % 1f
                val p = Offset(
                    x = nodes[a].x + (nodes[b].x - nodes[a].x) * t,
                    y = nodes[a].y + (nodes[b].y - nodes[a].y) * t,
                )
                drawCircle(color = pulseColor, radius = 3.2.dp.toPx(), center = p)
            }
        }
        content()
    }
}

/**
 * Duolingo-style speech bubble card with a soft border & crisp look.
 */
@Composable
fun HoshiSpeechBubble(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = LocalHooshinaColors.current.cardBorder,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomEnd = 20.dp, bottomStart = 6.dp),
        color = containerColor,
        border = BorderStroke(1.5.dp, borderColor),
        tonalElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            content = content,
        )
    }
}

/**
 * Rounded bordered Material 3 card following Hooshina's spacious 16-24dp aesthetic.
 */
@Composable
fun HooshinaCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = LocalHooshinaColors.current.cardBorder,
    cornerRadius: Dp = 20.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier.then(
            if (onClick != null) Modifier.clickable {
                SoundEngine.playTap()
                onClick()
            } else Modifier
        ),
        shape = RoundedCornerShape(cornerRadius),
        color = containerColor,
        border = BorderStroke(1.5.dp, borderColor),
        tonalElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content,
        )
    }
}

/**
 * Animated Duolingo-style glossy 3D progress bar with spring fill & specular shine highlight.
 */
@Composable
fun HooshinaProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    trackColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    fillColor: Color = SuccessGreen,
    useSpectrum: Boolean = true,
    height: Dp = 15.dp,
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = spring(stiffness = 320f, dampingRatio = 0.76f),
        label = "progress_anim",
    )
    Box(
        modifier = modifier
            .height(height)
            .clip(RoundedCornerShape(height / 2))
            .background(trackColor),
    ) {
        if (animatedProgress > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedProgress)
                    .height(height)
                    .clip(RoundedCornerShape(height / 2))
                    .background(
                        if (useSpectrum) {
                            HooshinaSpectrumBrush
                        } else {
                            Brush.horizontalGradient(
                                listOf(fillColor, fillColor.copy(alpha = 0.85f))
                            )
                        }
                    ),
            ) {
                // Iconic Duolingo candy-bar glossy top highlight
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 2.5.dp)
                        .height((height * 0.28f).coerceAtLeast(3.dp))
                        .clip(RoundedCornerShape(height / 2))
                        .background(Color.White.copy(alpha = 0.30f)),
                )
            }
        }
    }
}

/**
 * Circular XP daily goal progress ring.
 */
@Composable
fun DailyXpRing(
    todayXp: Int,
    goalXp: Int,
    size: Dp = 56.dp,
    modifier: Modifier = Modifier,
) {
    val progress by animateFloatAsState(
        targetValue = (todayXp.toFloat() / goalXp.coerceAtLeast(1)).coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 240f),
        label = "xp_ring",
    )
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val activeColor = if (todayXp >= goalXp) SuccessGreen else LocalHooshinaColors.current.primary

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 6.dp.toPx()
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
            drawArc(
                brush = HooshinaSpectrumBrush,
                startAngle = -90f,
                sweepAngle = 360f * progress,
                useCenter = false,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = toPersianDigits(todayXp),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.ExtraBold,
                color = activeColor,
            )
            Text(
                text = "XP",
                style = MaterialTheme.typography.labelSmall,
                color = LocalHooshinaColors.current.mutedText,
            )
        }
    }
}

/**
 * Animated streak flame badge.
 */
@Composable
fun AnimatedFlameIcon(
    isActive: Boolean,
    size: Dp = 22.dp,
    modifier: Modifier = Modifier,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "flame")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isActive) 1.18f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "flame_scale",
    )
    Icon(
        imageVector = Icons.Rounded.LocalFireDepartment,
        contentDescription = "شعله استریک",
        tint = if (isActive) StreakOrange else LocalHooshinaColors.current.mutedText,
        modifier = modifier.size(size).scale(scale),
    )
}

/**
 * Rich multi-shape Confetti celebration overlay using Compose Canvas particles.
 */
@Composable
fun ConfettiOverlay(
    modifier: Modifier = Modifier,
) {
    val particles = remember {
        val colors = listOf(LogoVioletBright, RobotCyanGlow, XpGold, SuccessGreen, PlayfulCoral, StreakOrange)
        List(72) { idx ->
            ConfettiParticle(
                xRatio = Random.nextFloat(),
                startY = -Random.nextFloat() * 0.45f,
                speed = 0.55f + Random.nextFloat() * 0.75f,
                wobbleAmp = 0.02f + Random.nextFloat() * 0.045f,
                phase = Random.nextFloat() * 6.28f,
                sizeDp = 6f + Random.nextFloat() * 7f,
                color = colors[idx % colors.size],
                shapeType = idx % 3,
            )
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "confetti")
    val progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "confetti_fall",
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        for (p in particles) {
            val yRatio = (p.startY + progress * p.speed * 1.4f) % 1.15f
            val x = (p.xRatio + sin(progress * 10f + p.phase) * p.wobbleAmp) * w
            val y = yRatio * h
            val rot = cos(progress * 12f + p.phase)
            val s = p.sizeDp.dp.toPx()
            when (p.shapeType) {
                0 -> drawCircle(
                    color = p.color,
                    radius = s * 0.45f,
                    center = Offset(x, y),
                )
                1 -> drawRect(
                    color = p.color,
                    topLeft = Offset(x, y),
                    size = androidx.compose.ui.geometry.Size(s, s * (0.45f + 0.55f * abs(rot))),
                )
                else -> {
                    val diamond = Path().apply {
                        moveTo(x, y - s * 0.55f)
                        lineTo(x + s * 0.45f, y)
                        lineTo(x, y + s * 0.55f)
                        lineTo(x - s * 0.45f, y)
                        close()
                    }
                    drawPath(diamond, p.color)
                }
            }
        }
    }
}

private data class ConfettiParticle(
    val xRatio: Float,
    val startY: Float,
    val speed: Float,
    val wobbleAmp: Float,
    val phase: Float,
    val sizeDp: Float,
    val color: Color,
    val shapeType: Int,
)
