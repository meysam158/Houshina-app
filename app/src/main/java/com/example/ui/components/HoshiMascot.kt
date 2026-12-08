package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.DarkRoyalBlue
import com.example.ui.theme.DarkRoyalBlueDeep
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.LogoViolet
import com.example.ui.theme.LogoVioletBright
import com.example.ui.theme.RobotCyan
import com.example.ui.theme.RobotCyanDark
import com.example.ui.theme.RobotCyanGlow
import com.example.ui.theme.StreakOrange
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.XpGold
import kotlinx.coroutines.delay

enum class HoshiMood {
    HAPPY,
    THINKING,
    SAD,
    CELEBRATING,
    WINKING,
}

enum class HoshiOutfit(val id: String, val titleFa: String, val priceGems: Int) {
    NONE("none", "لباس پیش‌فرض", 0),
    GLASSES("glasses", "عینک هوشمند", 50),
    CROWN("crown", "تاج پادشاهی", 90),
    WIZARD_HAT("wizard_hat", "کلاه جادوگر داده", 110),
    HEADPHONES("headphones", "هدفون نوری", 75),
    SUPER_CAPE("super_cape", "شنل قهرمان هوش", 130),
}

/**
 * Original cute round robot mascot "Hoshi" (هوشی) rendered with high-contrast Compose Canvas graphics.
 * Includes a vibrant circular medallion halo so Hoshi stands out clearly on both White and Black themes.
 */
@Composable
fun HoshiMascot(
    mood: HoshiMood = HoshiMood.HAPPY,
    outfitId: String = HoshiOutfit.NONE.id,
    size: Dp = 110.dp,
    showBackdrop: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "hoshi_float")
    val bobOffset by infiniteTransition.animateFloat(
        initialValue = -0.028f,
        targetValue = 0.028f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (mood == HoshiMood.CELEBRATING) 520 else 1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "bob",
    )
    val tiltDeg by infiniteTransition.animateFloat(
        initialValue = when (mood) {
            HoshiMood.CELEBRATING -> -4.5f
            HoshiMood.THINKING -> -3f
            else -> -1.5f
        },
        targetValue = when (mood) {
            HoshiMood.CELEBRATING -> 4.5f
            HoshiMood.THINKING -> 2f
            else -> 1.5f
        },
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (mood == HoshiMood.CELEBRATING) 600 else 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "tilt",
    )
    val antennaGlow by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "antenna",
    )

    var isBlinking by remember { mutableStateOf(false) }
    LaunchedEffect(mood) {
        while (true) {
            delay(3100)
            isBlinking = true
            delay(130)
            isBlinking = false
        }
    }

    val description = when (mood) {
        HoshiMood.HAPPY -> "ربات هوشی با لبخند خوشحال"
        HoshiMood.THINKING -> "ربات هوشی در حال فکر کردن"
        HoshiMood.SAD -> "ربات هوشی ناراحت"
        HoshiMood.CELEBRATING -> "ربات هوشی در حال جشن گرفتن"
        HoshiMood.WINKING -> "ربات هوشی در حال چشمک زدن"
    }

    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = description }
    ) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h * (0.56f + bobOffset)
        val r = w * 0.34f

        // Contrasting circular medallion backdrop matching Hooshina's robot icon palette
        if (showBackdrop) {
            val badgeR = w * 0.45f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        LogoViolet.copy(alpha = 0.24f),
                        RobotCyan.copy(alpha = 0.14f),
                        Color.Transparent,
                    ),
                    center = Offset(cx, h * 0.54f),
                    radius = badgeR * 1.08f,
                ),
                radius = badgeR,
                center = Offset(cx, h * 0.54f),
            )
            drawCircle(
                color = LogoVioletBright.copy(alpha = 0.22f),
                radius = badgeR * 0.94f,
                center = Offset(cx, h * 0.54f),
                style = Stroke(width = (w * 0.018f).coerceAtLeast(1.5f)),
            )
        }

        // Ground shadow breathing subtly with bob
        val shadowScale = 1f - bobOffset * 2.2f
        drawOval(
            color = Color.Black.copy(alpha = 0.20f),
            topLeft = Offset(cx - r * 0.72f * shadowScale, h * 0.90f),
            size = Size(r * 1.44f * shadowScale, h * 0.07f),
        )

        // Floating golden stars when celebrating
        if (mood == HoshiMood.CELEBRATING) {
            val sAlpha = 0.60f + 0.40f * antennaGlow
            drawSparkleStar(Offset(cx - r * 1.22f, cy - r * 0.84f), r * 0.16f, XpGold.copy(alpha = sAlpha))
            drawSparkleStar(Offset(cx + r * 1.24f, cy - r * 0.72f), r * 0.14f, RobotCyanGlow.copy(alpha = sAlpha))
            drawSparkleStar(Offset(cx + r * 0.92f, cy - r * 1.25f), r * 0.11f, LogoVioletBright.copy(alpha = sAlpha))
        }

        rotate(degrees = tiltDeg, pivot = Offset(cx, cy)) {
            // Super cape behind robot if equipped
            if (outfitId == HoshiOutfit.SUPER_CAPE.id) {
                val capePath = Path().apply {
                    moveTo(cx - r * 0.72f, cy + r * 0.10f)
                    lineTo(cx - r * 1.15f, cy + r * 0.95f)
                    quadraticTo(cx, cy + r * 1.12f, cx + r * 1.15f, cy + r * 0.95f)
                    lineTo(cx + r * 0.72f, cy + r * 0.10f)
                    close()
                }
                drawPath(
                    path = capePath,
                    brush = Brush.verticalGradient(listOf(ErrorRed, StreakOrange)),
                )
            }

            // Cute expressive arms
            val armColor = LogoVioletBright
            val leftArmY = when (mood) {
                HoshiMood.CELEBRATING -> cy - r * 0.42f
                HoshiMood.WINKING -> cy - r * 0.30f
                HoshiMood.SAD -> cy + r * 0.25f
                else -> cy + r * 0.10f
            }
            val rightArmY = when (mood) {
                HoshiMood.CELEBRATING -> cy - r * 0.42f
                HoshiMood.THINKING -> cy - r * 0.10f
                HoshiMood.SAD -> cy + r * 0.25f
                else -> cy + r * 0.10f
            }
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(armColor, LogoViolet)),
                topLeft = Offset(cx - r * 1.18f, leftArmY),
                size = Size(r * 0.34f, r * 0.23f),
                cornerRadius = CornerRadius(r * 0.12f),
            )
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(armColor, LogoViolet)),
                topLeft = Offset(cx + r * 0.84f, rightArmY),
                size = Size(r * 0.34f, r * 0.23f),
                cornerRadius = CornerRadius(r * 0.12f),
            )

            // Antenna (unless covered by wizard hat / crown)
            if (outfitId != HoshiOutfit.WIZARD_HAT.id && outfitId != HoshiOutfit.CROWN.id) {
                drawLine(
                    color = DarkRoyalBlue,
                    start = Offset(cx, cy - r * 0.96f),
                    end = Offset(cx, cy - r * 1.30f),
                    strokeWidth = w * 0.036f,
                    cap = StrokeCap.Round,
                )
                val bulbColor = when (mood) {
                    HoshiMood.SAD -> ErrorRed
                    HoshiMood.CELEBRATING -> XpGold
                    else -> RobotCyanGlow
                }
                drawCircle(
                    color = bulbColor.copy(alpha = 0.36f * antennaGlow),
                    radius = w * 0.098f,
                    center = Offset(cx, cy - r * 1.36f),
                )
                drawCircle(
                    color = bulbColor,
                    radius = w * 0.056f,
                    center = Offset(cx, cy - r * 1.36f),
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.85f),
                    radius = w * 0.019f,
                    center = Offset(cx - w * 0.015f, cy - r * 1.375f),
                )
            }

            // Earpods / side bolts
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(RobotCyanGlow, RobotCyanDark)),
                topLeft = Offset(cx - r * 1.07f, cy - r * 0.22f),
                size = Size(r * 0.19f, r * 0.44f),
                cornerRadius = CornerRadius(r * 0.09f),
            )
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(RobotCyanGlow, RobotCyanDark)),
                topLeft = Offset(cx + r * 0.88f, cy - r * 0.22f),
                size = Size(r * 0.19f, r * 0.44f),
                cornerRadius = CornerRadius(r * 0.09f),
            )

            // Main round glossy body/head with crisp contrast border
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFFFFF), Color(0xFFE0F2FE), Color(0xFF93C5FD)),
                    center = Offset(cx - r * 0.28f, cy - r * 0.35f),
                    radius = r * 1.35f,
                ),
                radius = r,
                center = Offset(cx, cy),
            )
            drawCircle(
                color = DarkRoyalBlue.copy(alpha = 0.85f),
                radius = r,
                center = Offset(cx, cy),
                style = Stroke(width = w * 0.040f),
            )
            drawCircle(
                color = RobotCyanGlow,
                radius = r * 0.965f,
                center = Offset(cx, cy),
                style = Stroke(width = w * 0.022f),
            )

            // Top specular shell highlight
            drawOval(
                color = Color.White.copy(alpha = 0.65f),
                topLeft = Offset(cx - r * 0.48f, cy - r * 0.85f),
                size = Size(r * 0.70f, r * 0.22f),
            )

            // Face visor screen
            val visorWidth = r * 1.50f
            val visorHeight = r * 1.00f
            val visorTopLeft = Offset(cx - visorWidth / 2f, cy - visorHeight / 2f + r * 0.04f)
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF0B1120), Color(0xFF1E293B))),
                topLeft = visorTopLeft,
                size = Size(visorWidth, visorHeight),
                cornerRadius = CornerRadius(r * 0.42f),
            )
            drawRoundRect(
                color = RobotCyanGlow.copy(alpha = 0.35f),
                topLeft = visorTopLeft,
                size = Size(visorWidth, visorHeight),
                cornerRadius = CornerRadius(r * 0.42f),
                style = Stroke(width = w * 0.015f),
            )
            // Visor glass reflection sheen
            val sheenPath = Path().apply {
                moveTo(visorTopLeft.x + visorWidth * 0.14f, visorTopLeft.y + visorHeight * 0.14f)
                lineTo(visorTopLeft.x + visorWidth * 0.42f, visorTopLeft.y + visorHeight * 0.14f)
                lineTo(visorTopLeft.x + visorWidth * 0.22f, visorTopLeft.y + visorHeight * 0.46f)
                lineTo(visorTopLeft.x + visorWidth * 0.08f, visorTopLeft.y + visorHeight * 0.46f)
                close()
            }
            drawPath(sheenPath, Color.White.copy(alpha = 0.11f))

            // Eyes & expressions inside visor
            val eyeY = cy - r * 0.08f
            val leftEyeX = cx - r * 0.31f
            val rightEyeX = cx + r * 0.31f
            val eyeRadius = r * 0.165f

            val eyeColor = when (mood) {
                HoshiMood.SAD -> Color(0xFFFCA5A5)
                HoshiMood.CELEBRATING -> XpGold
                else -> RobotCyanGlow
            }

            if (isBlinking && mood != HoshiMood.CELEBRATING) {
                drawLine(
                    color = eyeColor,
                    start = Offset(leftEyeX - eyeRadius, eyeY),
                    end = Offset(leftEyeX + eyeRadius, eyeY),
                    strokeWidth = w * 0.036f,
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = eyeColor,
                    start = Offset(rightEyeX - eyeRadius, eyeY),
                    end = Offset(rightEyeX + eyeRadius, eyeY),
                    strokeWidth = w * 0.036f,
                    cap = StrokeCap.Round,
                )
            } else {
                when (mood) {
                    HoshiMood.CELEBRATING -> {
                        drawHappyArcEye(leftEyeX, eyeY, eyeRadius, eyeColor, w * 0.038f)
                        drawHappyArcEye(rightEyeX, eyeY, eyeRadius, eyeColor, w * 0.038f)
                    }
                    HoshiMood.WINKING -> {
                        drawGlowEye(leftEyeX, eyeY, eyeRadius, eyeColor)
                        drawHappyArcEye(rightEyeX, eyeY, eyeRadius, eyeColor, w * 0.036f)
                    }
                    HoshiMood.THINKING -> {
                        drawGlowEye(leftEyeX, eyeY - r * 0.04f, eyeRadius * 1.05f, eyeColor)
                        drawGlowEye(rightEyeX, eyeY + r * 0.02f, eyeRadius * 0.78f, eyeColor)
                    }
                    HoshiMood.SAD -> {
                        drawGlowEye(leftEyeX, eyeY + r * 0.04f, eyeRadius * 0.92f, eyeColor)
                        drawGlowEye(rightEyeX, eyeY + r * 0.04f, eyeRadius * 0.92f, eyeColor)
                        drawLine(
                            color = eyeColor,
                            start = Offset(leftEyeX - eyeRadius, eyeY - r * 0.14f),
                            end = Offset(leftEyeX + eyeRadius * 0.7f, eyeY - r * 0.22f),
                            strokeWidth = w * 0.028f,
                            cap = StrokeCap.Round,
                        )
                        drawLine(
                            color = eyeColor,
                            start = Offset(rightEyeX + eyeRadius, eyeY - r * 0.14f),
                            end = Offset(rightEyeX - eyeRadius * 0.7f, eyeY - r * 0.22f),
                            strokeWidth = w * 0.028f,
                            cap = StrokeCap.Round,
                        )
                    }
                    HoshiMood.HAPPY -> {
                        drawGlowEye(leftEyeX, eyeY, eyeRadius, eyeColor)
                        drawGlowEye(rightEyeX, eyeY, eyeRadius, eyeColor)
                    }
                }
            }

            // Cheeks
            if (mood == HoshiMood.HAPPY || mood == HoshiMood.CELEBRATING || mood == HoshiMood.WINKING) {
                drawCircle(
                    color = Color(0xFFF472B6).copy(alpha = 0.52f),
                    radius = r * 0.095f,
                    center = Offset(cx - r * 0.48f, cy + r * 0.15f),
                )
                drawCircle(
                    color = Color(0xFFF472B6).copy(alpha = 0.52f),
                    radius = r * 0.095f,
                    center = Offset(cx + r * 0.48f, cy + r * 0.15f),
                )
            }

            // Mouth
            val mouthY = cy + r * 0.24f
            val mouthPath = Path()
            when (mood) {
                HoshiMood.HAPPY, HoshiMood.WINKING -> {
                    mouthPath.moveTo(cx - r * 0.21f, mouthY)
                    mouthPath.quadraticTo(cx, mouthY + r * 0.19f, cx + r * 0.21f, mouthY)
                    drawPath(mouthPath, eyeColor, style = Stroke(width = w * 0.032f, cap = StrokeCap.Round))
                }
                HoshiMood.CELEBRATING -> {
                    mouthPath.moveTo(cx - r * 0.25f, mouthY - r * 0.02f)
                    mouthPath.quadraticTo(cx, mouthY + r * 0.26f, cx + r * 0.25f, mouthY - r * 0.02f)
                    mouthPath.close()
                    drawPath(mouthPath, SuccessGreen)
                }
                HoshiMood.THINKING -> {
                    drawLine(
                        color = eyeColor,
                        start = Offset(cx - r * 0.15f, mouthY + r * 0.04f),
                        end = Offset(cx + r * 0.15f, mouthY),
                        strokeWidth = w * 0.030f,
                        cap = StrokeCap.Round,
                    )
                }
                HoshiMood.SAD -> {
                    mouthPath.moveTo(cx - r * 0.19f, mouthY + r * 0.12f)
                    mouthPath.quadraticTo(cx, mouthY - r * 0.04f, cx + r * 0.19f, mouthY + r * 0.12f)
                    drawPath(mouthPath, eyeColor, style = Stroke(width = w * 0.030f, cap = StrokeCap.Round))
                }
            }

            // Lower AI chest core LED emblem
            drawCircle(
                color = LogoViolet,
                radius = r * 0.115f,
                center = Offset(cx, cy + r * 0.74f),
            )
            drawCircle(
                color = RobotCyanGlow.copy(alpha = 0.85f * antennaGlow),
                radius = r * 0.058f,
                center = Offset(cx, cy + r * 0.74f),
            )

            // Outfits on top of face/head
            when (outfitId) {
                HoshiOutfit.GLASSES.id -> {
                    val gStroke = Stroke(width = w * 0.028f)
                    drawRoundRect(
                        color = XpGold,
                        topLeft = Offset(leftEyeX - eyeRadius * 1.40f, eyeY - eyeRadius * 1.20f),
                        size = Size(eyeRadius * 2.8f, eyeRadius * 2.3f),
                        cornerRadius = CornerRadius(r * 0.1f),
                        style = gStroke,
                    )
                    drawRoundRect(
                        color = XpGold,
                        topLeft = Offset(rightEyeX - eyeRadius * 1.40f, eyeY - eyeRadius * 1.20f),
                        size = Size(eyeRadius * 2.8f, eyeRadius * 2.3f),
                        cornerRadius = CornerRadius(r * 0.1f),
                        style = gStroke,
                    )
                    drawLine(
                        color = XpGold,
                        start = Offset(leftEyeX + eyeRadius * 1.40f, eyeY),
                        end = Offset(rightEyeX - eyeRadius * 1.40f, eyeY),
                        strokeWidth = w * 0.026f,
                    )
                }
                HoshiOutfit.CROWN.id -> {
                    val crownPath = Path().apply {
                        moveTo(cx - r * 0.48f, cy - r * 0.88f)
                        lineTo(cx - r * 0.56f, cy - r * 1.32f)
                        lineTo(cx - r * 0.22f, cy - r * 1.08f)
                        lineTo(cx, cy - r * 1.42f)
                        lineTo(cx + r * 0.22f, cy - r * 1.08f)
                        lineTo(cx + r * 0.56f, cy - r * 1.32f)
                        lineTo(cx + r * 0.48f, cy - r * 0.88f)
                        close()
                    }
                    drawPath(crownPath, XpGold)
                    drawPath(crownPath, StreakOrange, style = Stroke(width = w * 0.022f, join = StrokeJoin.Round))
                }
                HoshiOutfit.WIZARD_HAT.id -> {
                    val brimY = cy - r * 0.88f
                    drawOval(
                        color = DarkRoyalBlueDeep,
                        topLeft = Offset(cx - r * 0.72f, brimY - r * 0.12f),
                        size = Size(r * 1.44f, r * 0.24f),
                    )
                    val hatCone = Path().apply {
                        moveTo(cx - r * 0.46f, brimY)
                        lineTo(cx + r * 0.12f, cy - r * 1.62f)
                        lineTo(cx + r * 0.46f, brimY)
                        close()
                    }
                    drawPath(hatCone, DarkRoyalBlue)
                    drawCircle(XpGold, radius = r * 0.08f, center = Offset(cx, cy - r * 1.18f))
                }
                HoshiOutfit.HEADPHONES.id -> {
                    drawArc(
                        color = StreakOrange,
                        startAngle = 190f,
                        sweepAngle = 160f,
                        useCenter = false,
                        topLeft = Offset(cx - r * 1.08f, cy - r * 1.08f),
                        size = Size(r * 2.16f, r * 2.0f),
                        style = Stroke(width = w * 0.048f, cap = StrokeCap.Round),
                    )
                    drawRoundRect(
                        color = StreakOrange,
                        topLeft = Offset(cx - r * 1.20f, cy - r * 0.28f),
                        size = Size(r * 0.26f, r * 0.56f),
                        cornerRadius = CornerRadius(r * 0.13f),
                    )
                    drawRoundRect(
                        color = StreakOrange,
                        topLeft = Offset(cx + r * 0.94f, cy - r * 0.28f),
                        size = Size(r * 0.26f, r * 0.56f),
                        cornerRadius = CornerRadius(r * 0.13f),
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawGlowEye(cx: Float, cy: Float, radius: Float, color: Color) {
    drawCircle(color = color.copy(alpha = 0.30f), radius = radius * 1.50f, center = Offset(cx, cy))
    drawCircle(color = color, radius = radius, center = Offset(cx, cy))
    drawCircle(
        color = Color.White,
        radius = radius * 0.38f,
        center = Offset(cx - radius * 0.28f, cy - radius * 0.28f),
    )
}

private fun DrawScope.drawHappyArcEye(cx: Float, cy: Float, radius: Float, color: Color, strokeWidth: Float) {
    val path = Path().apply {
        moveTo(cx - radius, cy + radius * 0.25f)
        quadraticTo(cx, cy - radius * 0.85f, cx + radius, cy + radius * 0.25f)
    }
    drawPath(path, color, style = Stroke(width = strokeWidth, cap = StrokeCap.Round))
}

private fun DrawScope.drawSparkleStar(center: Offset, radius: Float, color: Color) {
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        quadraticTo(center.x, center.y, center.x + radius, center.y)
        quadraticTo(center.x, center.y, center.x, center.y + radius)
        quadraticTo(center.x, center.y, center.x - radius, center.y)
        quadraticTo(center.x, center.y, center.x, center.y - radius)
        close()
    }
    drawPath(path, color)
}
