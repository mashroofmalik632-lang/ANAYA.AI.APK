package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.GirlVoiceProfile
import com.example.ui.components.AuroraPillMode
import com.example.ui.components.AuroraStatusPill
import com.example.ui.components.drawableResId
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.ObsidianBase
import com.example.ui.theme.RoseGold
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun IntroSplashScreen(
    onFinished: () -> Unit
) {
    val totalDurationMs = 5000
    val progressAnim = remember { Animatable(0f) }
    var showContent by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        showContent = true
        progressAnim.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = totalDurationMs, easing = LinearEasing)
        )
        onFinished()
    }

    val remainingSec by remember {
        derivedStateOf {
            ceil(((1f - progressAnim.value) * 5f).toDouble()).toInt().coerceIn(0, 5)
        }
    }
    val showSkip by remember {
        derivedStateOf { progressAnim.value >= 0.15f }
    }
    val welcomeStageIndex by remember {
        derivedStateOf {
            when {
                progressAnim.value < 0.34f -> 0
                progressAnim.value < 0.68f -> 1
                else -> 2
            }
        }
    }
    val welcomeStages = remember {
        listOf(
            "Assalam-o-Alaikum • Welcome Back" to AuroraPillMode.THINKING,
            "Syncing 3D Girls & Boys Voices…" to AuroraPillMode.SEARCHING,
            "Ultra Brain Online • Mashroof Malik" to AuroraPillMode.BUILDING
        )
    }

    val infiniteTransition = rememberInfiniteTransition(label = "intro_rings")
    val outerRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "outer_rot"
    )
    val innerRotation by infiniteTransition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "inner_rot"
    )
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )
    val starPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "star_phase"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBase)
    ) {
        AsyncImage(
            model = R.drawable.img_anaya_splash,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alpha = 0.45f,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            ObsidianBase.copy(alpha = 0.65f),
                            ObsidianBase.copy(alpha = 0.30f),
                            ObsidianBase.copy(alpha = 0.94f)
                        )
                    )
                )
        )

        // Floating Ambient Particle Starfield
        Canvas(modifier = Modifier.fillMaxSize()) {
            for (i in 0 until 18) {
                val fx = ((i * 67 + 19) % 100) / 100f
                val fy = ((i * 43 + 11) % 100) / 100f
                val driftY = sin(starPhase + i * 0.7f) * 14.dp.toPx()
                val driftX = cos(starPhase * 0.7f + i * 1.1f) * 10.dp.toPx()
                val col = when (i % 3) {
                    0 -> CyanPulse
                    1 -> RoseGold
                    else -> ElectricViolet
                }
                drawCircle(
                    color = col.copy(alpha = 0.35f + 0.35f * sin(starPhase * 2f + i).let { (it + 1f) / 2f }),
                    radius = (1.6f + (i % 3) * 0.8f).dp.toPx(),
                    center = Offset(size.width * fx + driftX, size.height * fy + driftY)
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            // Top bar: New App Logo + Boot Counter + Skip Pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.78f))
                        .border(1.dp, CyanPulse.copy(alpha = 0.45f), RoundedCornerShape(50))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_anaya_launcher),
                        contentDescription = "Anaya custom app logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(EmeraldOnline)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "WELCOME • ${remainingSec}s",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = CyanPulse
                    )
                }

                AnimatedVisibility(visible = showSkip, enter = fadeIn()) {
                    OutlinedButton(
                        onClick = onFinished,
                        modifier = Modifier.testTag("skip_intro_button"),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = stringResource(R.string.skip_intro),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            }

            // Center Holographic 3D Portrait + Rotating Logo Halo
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(264.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val outerR = size.minDimension * 0.48f
                        val innerR = size.minDimension * 0.42f

                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    CyanPulse.copy(alpha = 0.28f),
                                    RoseGold.copy(alpha = 0.16f),
                                    Color.Transparent
                                ),
                                center = center,
                                radius = outerR * 1.18f
                            ),
                            radius = outerR * 1.18f,
                            center = center
                        )

                        rotate(outerRotation, pivot = center) {
                            drawArc(
                                brush = Brush.sweepGradient(
                                    listOf(CyanPulse, ElectricViolet, RoseGold, CyanPulse)
                                ),
                                startAngle = 0f,
                                sweepAngle = 225f,
                                useCenter = false,
                                topLeft = Offset(center.x - outerR, center.y - outerR),
                                size = Size(outerR * 2, outerR * 2),
                                style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }

                        rotate(innerRotation, pivot = center) {
                            drawArc(
                                color = RoseGold.copy(alpha = 0.78f),
                                startAngle = 40f,
                                sweepAngle = 150f,
                                useCenter = false,
                                topLeft = Offset(center.x - innerR, center.y - innerR),
                                size = Size(innerR * 2, innerR * 2),
                                style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }

                        val progR = size.minDimension * 0.37f
                        drawArc(
                            color = CyanPulse.copy(alpha = 0.2f),
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = Offset(center.x - progR, center.y - progR),
                            size = Size(progR * 2, progR * 2),
                            style = Stroke(width = 3.dp.toPx())
                        )
                        drawArc(
                            brush = Brush.linearGradient(listOf(CyanPulse, RoseGold)),
                            startAngle = -90f,
                            sweepAngle = 360f * progressAnim.value,
                            useCenter = false,
                            topLeft = Offset(center.x - progR, center.y - progR),
                            size = Size(progR * 2, progR * 2),
                            style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                        )

                        val rad1 = Math.toRadians(outerRotation.toDouble())
                        val rad2 = Math.toRadians((outerRotation + 180f).toDouble())
                        drawCircle(
                            color = CyanPulse,
                            radius = 5.dp.toPx(),
                            center = Offset(
                                center.x + (outerR * cos(rad1)).toFloat(),
                                center.y + (outerR * sin(rad1)).toFloat()
                            )
                        )
                        drawCircle(
                            color = RoseGold,
                            radius = 4.5.dp.toPx(),
                            center = Offset(
                                center.x + (outerR * cos(rad2)).toFloat(),
                                center.y + (outerR * sin(rad2)).toFloat()
                            )
                        )
                    }

                    Box(contentAlignment = Alignment.BottomEnd) {
                        AsyncImage(
                            model = GirlVoiceProfile.ANAYA.drawableResId(),
                            contentDescription = "Anaya 3D portrait",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(170.dp)
                                .scale(pulseScale)
                                .graphicsLayer {
                                    rotationY = sin(Math.toRadians(outerRotation.toDouble())).toFloat() * 11f
                                    cameraDistance = 14f * density
                                }
                                .clip(CircleShape)
                                .border(
                                    width = 2.5.dp,
                                    brush = Brush.linearGradient(listOf(CyanPulse, RoseGold)),
                                    shape = CircleShape
                                )
                        )

                        // Floating Holographic App Logo Seal
                        Surface(
                            shape = CircleShape,
                            color = ObsidianBase,
                            border = BorderStroke(1.8.dp, CyanPulse),
                            modifier = Modifier
                                .size(48.dp)
                                .graphicsLayer { rotationZ = outerRotation * 0.15f }
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_anaya_launcher),
                                contentDescription = "Anaya holographic emblem",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(2.dp)
                                    .clip(CircleShape)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                AnimatedVisibility(
                    visible = showContent,
                    enter = fadeIn(tween(700)) + slideInVertically(tween(700)) { it / 3 }
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "ANAYA",
                            style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.tagline_intro),
                            style = MaterialTheme.typography.titleMedium,
                            color = RoseGold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(14.dp))

                        // Live Animated Welcome Status Pill Cycling Through Boot Stages
                        AnimatedContent(
                            targetState = welcomeStages[welcomeStageIndex],
                            transitionSpec = { fadeIn(tween(320)) togetherWith fadeOut(tween(240)) },
                            label = "welcome_status_anim"
                        ) { (label, mode) ->
                            AuroraStatusPill(
                                label = label,
                                mode = mode,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("intro_welcome_status")
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(
                                1.dp,
                                CyanPulse.copy(alpha = 0.25f)
                            )
                        ) {
                            Text(
                                text = "Girls & Boys 3D Voices • Voice Talk • Mashroof Malik",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
