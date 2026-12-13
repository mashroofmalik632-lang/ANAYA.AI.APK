package com.example.ui.components

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.ObsidianBase
import com.example.ui.theme.RoseGold
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Video 1 Inspired: Liquid-Glass / Frosted Jelly Dark<->Light Morph Toggle Pill.
 * Features a glowing translucent glass droplet bubble with spring stretch and Sun/Moon icon.
 */
@Composable
fun LiquidGlassThemeToggle(
    isDarkTheme: Boolean,
    onToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val knobOffsetX by animateDpAsState(
        targetValue = if (isDarkTheme) 56.dp else 4.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "liquid_knob_x"
    )
    val trackColor by animateColorAsState(
        targetValue = if (isDarkTheme) Color(0xFF171A26) else Color(0xFFDDE6F8),
        animationSpec = tween(260),
        label = "track_bg"
    )
    val textColor by animateColorAsState(
        targetValue = if (isDarkTheme) Color.White else Color(0xFF151B34),
        animationSpec = tween(260),
        label = "track_fg"
    )
    val stretchScale by animateFloatAsState(
        targetValue = if (isDarkTheme) 1.0f else 1.04f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessLow),
        label = "stretch_scale"
    )

    Box(
        contentAlignment = Alignment.CenterStart,
        modifier = modifier
            .width(108.dp)
            .height(48.dp)
            .clip(RoundedCornerShape(50))
            .background(trackColor)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Switch
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onToggle(!isDarkTheme)
            }
            .testTag("liquid_glass_theme_toggle")
    ) {
        // Subtle specular rim around capsule track
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = if (isDarkTheme) 0.22f else 0.75f),
                        Color.White.copy(alpha = 0.04f),
                        CyanPulse.copy(alpha = 0.24f)
                    )
                ),
                cornerRadius = CornerRadius(size.height / 2f, size.height / 2f),
                style = Stroke(width = 1.2.dp.toPx())
            )
        }

        // Dynamic Dark / Light text pinned on the opposite side of the sliding glass bubble
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = if (isDarkTheme) Arrangement.Start else Arrangement.End,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp)
        ) {
            Text(
                text = if (isDarkTheme) "Dark" else "Light",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.2.sp
                ),
                color = textColor
            )
        }

        // Sliding Liquid Glass Bubble with inner specular highlight & Sun/Moon icon
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .offset(x = knobOffsetX)
                .size(44.dp)
                .graphicsLayer {
                    scaleX = stretchScale
                }
                .clip(CircleShape)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val radius = size.minDimension / 2f
                // Translucent glass drop fill
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = if (isDarkTheme) {
                            listOf(
                                Color.White.copy(alpha = 0.28f),
                                Color(0xFF3E4B6E).copy(alpha = 0.38f),
                                Color(0xFF10131E).copy(alpha = 0.72f)
                            )
                        } else {
                            listOf(
                                Color.White.copy(alpha = 0.92f),
                                Color(0xFF9EB9F8).copy(alpha = 0.42f),
                                Color(0xFF28355C).copy(alpha = 0.68f)
                            )
                        },
                        center = Offset(center.x - radius * 0.25f, center.y - radius * 0.25f),
                        radius = radius * 1.2f
                    ),
                    radius = radius,
                    center = center
                )
                // Glossy top-left refraction crescent
                drawArc(
                    brush = Brush.linearGradient(
                        listOf(
                            Color.White.copy(alpha = 0.85f),
                            Color.Transparent
                        )
                    ),
                    startAngle = 200f,
                    sweepAngle = 110f,
                    useCenter = false,
                    topLeft = Offset(3.dp.toPx(), 3.dp.toPx()),
                    size = Size(size.width - 6.dp.toPx(), size.height - 6.dp.toPx()),
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                )
                // Outer glass rim
                drawCircle(
                    color = Color.White.copy(alpha = if (isDarkTheme) 0.48f else 0.78f),
                    radius = radius - 1.dp.toPx(),
                    center = center,
                    style = Stroke(width = 1.dp.toPx())
                )
            }
            Icon(
                imageVector = if (isDarkTheme) Icons.Rounded.WbSunny else Icons.Rounded.DarkMode,
                contentDescription = if (isDarkTheme) "Dark mode active, tap for Light mode" else "Light mode active, tap for Dark mode",
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

enum class AuroraPillMode(val defaultLabel: String) {
    THINKING("Thinking…"),
    SEARCHING("Searching…"),
    PLANNING("Planning…"),
    BUILDING("Building…")
}

/**
 * Video 2 Inspired: Iridescent Frosted Aurora Pill for Thinking / Searching / Planning states.
 */
@Composable
fun AuroraStatusPill(
    label: String,
    mode: AuroraPillMode = AuroraPillMode.THINKING,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "aurora_pill")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "aurora_phase"
    )
    val shimmer by transition.animateFloat(
        initialValue = -0.3f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "aurora_shimmer"
    )

    val (blobA, blobB, blobC) = when (mode) {
        AuroraPillMode.THINKING -> Triple(CyanPulse, Color(0xFFFF4D9E), Color(0xFFFFB44C))
        AuroraPillMode.SEARCHING -> Triple(Color(0xFFD59B6A), Color(0xFF9DB4D0), Color(0xFF4F5D73))
        AuroraPillMode.PLANNING -> Triple(Color(0xFF17C8FF), Color(0xFFFF2F45), ElectricViolet)
        AuroraPillMode.BUILDING -> Triple(ElectricViolet, CyanPulse, RoseGold)
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(50))
            .background(Color(0xFF0E121D))
            .testTag("aurora_status_pill")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val corner = CornerRadius(h / 2f, h / 2f)

            // Flowing radial aurora blobs clipped inside the pill
            val x1 = w * (0.25f + 0.18f * cos(phase))
            val y1 = h * (0.65f + 0.15f * sin(phase))
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(blobA.copy(alpha = 0.85f), Color.Transparent),
                    center = Offset(x1, y1),
                    radius = w * 0.45f
                ),
                radius = w * 0.45f,
                center = Offset(x1, y1)
            )

            val x2 = w * (0.72f + 0.18f * cos(phase + 2.1f))
            val y2 = h * (0.55f + 0.2f * sin(phase + 1.4f))
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(blobB.copy(alpha = 0.82f), Color.Transparent),
                    center = Offset(x2, y2),
                    radius = w * 0.48f
                ),
                radius = w * 0.48f,
                center = Offset(x2, y2)
            )

            val x3 = w * (0.5f + 0.24f * sin(phase * 0.8f))
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(blobC.copy(alpha = 0.65f), Color.Transparent),
                    center = Offset(x3, h * 0.82f),
                    radius = w * 0.40f
                ),
                radius = w * 0.40f,
                center = Offset(x3, h * 0.82f)
            )

            // Diagonal light sweep like "Searching..."
            val sweepX = w * shimmer
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.White.copy(alpha = 0.24f),
                        Color.Transparent
                    ),
                    start = Offset(sweepX - 36.dp.toPx(), 0f),
                    end = Offset(sweepX + 36.dp.toPx(), h)
                )
            )

            // Frosted pill inner edge highlight
            drawRoundRect(
                brush = Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = 0.45f),
                        Color.White.copy(alpha = 0.08f),
                        Color.White.copy(alpha = 0.35f)
                    )
                ),
                cornerRadius = corner,
                style = Stroke(width = 1.4.dp.toPx())
            )
        }

        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.3.sp
            ),
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 24.dp)
        )
    }
}

/**
 * Video 3 Inspired: Circular icon badge ringed by a rotating prismatic chromatic diffraction halo.
 */
@Composable
fun PrismaticOrbIcon(
    icon: ImageVector,
    contentDescription: String?,
    isSelected: Boolean = true,
    size: Dp = 36.dp,
    tint: Color = Color.White
) {
    val transition = rememberInfiniteTransition(label = "prismatic_halo")
    val spin by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "halo_spin"
    )

    val rainbowColors = remember {
        listOf(
            Color(0xFF00F0FF),
            Color(0xFF8E54E9),
            Color(0xFFFF3D9A),
            Color(0xFFFFC107),
            Color(0xFF34E89E),
            Color(0xFF00F0FF)
        )
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(size)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = this.size.minDimension / 2f
            val center = Offset(this.size.width / 2f, this.size.height / 2f)

            drawCircle(
                color = if (isSelected) Color(0xFF1A1E2E) else Color(0xFF141722).copy(alpha = 0.72f),
                radius = radius - 2.dp.toPx(),
                center = center
            )

            if (isSelected) {
                rotate(degrees = spin, pivot = center) {
                    drawCircle(
                        brush = Brush.sweepGradient(colors = rainbowColors, center = center),
                        radius = radius - 1.5.dp.toPx(),
                        center = center,
                        style = Stroke(width = 2.4.dp.toPx())
                    )
                }
                // Warm white specular flare on top-right edge
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White.copy(alpha = 0.85f), Color.Transparent),
                        center = Offset(center.x + radius * 0.62f, center.y - radius * 0.56f),
                        radius = radius * 0.45f
                    ),
                    radius = radius * 0.45f,
                    center = Offset(center.x + radius * 0.62f, center.y - radius * 0.56f)
                )
            } else {
                drawCircle(
                    color = Color.White.copy(alpha = 0.22f),
                    radius = radius - 1.5.dp.toPx(),
                    center = center,
                    style = Stroke(width = 1.dp.toPx())
                )
            }
        }

        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (isSelected) tint else tint.copy(alpha = 0.72f),
            modifier = Modifier.size(size * 0.48f)
        )
    }
}

/**
 * Video 3 Inspired: Floating Prismatic Capsule Action Button.
 */
@Composable
fun PrismaticCapsuleButton(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isActive: Boolean = true
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = Color(0xFF121521).copy(alpha = 0.92f),
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.horizontalGradient(
                listOf(
                    Color.White.copy(alpha = if (isActive) 0.42f else 0.16f),
                    CyanPulse.copy(alpha = if (isActive) 0.35f else 0.12f),
                    RoseGold.copy(alpha = if (isActive) 0.35f else 0.12f)
                )
            )
        ),
        modifier = modifier.height(48.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = 6.dp, end = 16.dp, top = 4.dp, bottom = 4.dp)
        ) {
            PrismaticOrbIcon(
                icon = icon,
                contentDescription = null,
                isSelected = isActive,
                size = 34.dp
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

data class PrismaticNavItem<T>(
    val key: T,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

/**
 * Video 3 Inspired: Floating Bottom Navigation Dock with Prismatic Halo Orbs & safe navigationBar insets.
 */
@Composable
fun <T> PrismaticFloatingNavBar(
    items: List<PrismaticNavItem<T>>,
    selectedKey: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Surface(
            color = Color(0xFF0E111B).copy(alpha = 0.94f),
            shape = RoundedCornerShape(50),
            border = BorderStroke(
                width = 1.dp,
                brush = Brush.horizontalGradient(
                    listOf(
                        CyanPulse.copy(alpha = 0.4f),
                        Color.White.copy(alpha = 0.25f),
                        RoseGold.copy(alpha = 0.4f)
                    )
                )
            ),
            shadowElevation = 10.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            val compactMode = items.size >= 6
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = if (compactMode) 4.dp else 6.dp, vertical = 6.dp)
            ) {
                items.forEach { item ->
                    val isSelected = item.key == selectedKey
                    val pillBg by animateColorAsState(
                        targetValue = if (isSelected) Color(0xFF1F263D) else Color.Transparent,
                        animationSpec = tween(220),
                        label = "nav_pill_bg"
                    )
                    Surface(
                        onClick = { onSelect(item.key) },
                        shape = RoundedCornerShape(50),
                        color = pillBg,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("nav_tab_${item.label.lowercase().replace(" ", "_")}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(
                                start = if (compactMode) 4.dp else 6.dp,
                                end = if (isSelected) (if (compactMode) 9.dp else 12.dp) else (if (compactMode) 4.dp else 6.dp),
                                top = 4.dp,
                                bottom = 4.dp
                            )
                        ) {
                            PrismaticOrbIcon(
                                icon = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                contentDescription = item.label,
                                isSelected = isSelected,
                                size = if (compactMode) 31.dp else 34.dp,
                                tint = if (isSelected) Color.White else Color(0xFFB5C2DF)
                            )
                            if (isSelected) {
                                Spacer(modifier = Modifier.width(if (compactMode) 4.dp else 6.dp))
                                Text(
                                    text = item.label,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = if (compactMode) 11.sp else 12.sp
                                    ),
                                    color = Color.White,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
