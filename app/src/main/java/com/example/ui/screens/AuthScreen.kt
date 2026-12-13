package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.TextButton
import androidx.credentials.CredentialManager
import coil.compose.AsyncImage
import com.example.R
import com.example.auth.getAppSigningFingerprints
import com.example.auth.onGoogleSignInClicked
import com.example.device.DeviceBridge
import com.example.ui.components.AuroraPillMode
import com.example.ui.components.AuroraStatusPill
import com.example.ui.components.PrismaticOrbIcon
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.ObsidianBase
import com.example.ui.theme.RoseGold
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    val signingInfo = remember(context) { getAppSigningFingerprints(context) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showShaDiagnostics by remember { mutableStateOf(false) }
    var copiedNotice by remember { mutableStateOf<String?>(null) }

    val welcomePhrases = remember {
        listOf(
            "Assalam-o-Alaikum • Welcome to Anaya",
            "14 Girls & Boys 3D Voices Ready",
            "Google • Gmail • Termux • Supabase"
        )
    }
    var phraseIdx by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(2600L)
            phraseIdx = (phraseIdx + 1) % welcomePhrases.size
        }
    }

    val transition = rememberInfiniteTransition(label = "auth_anim")
    val spinDeg by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(5600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "auth_spin"
    )
    val shimmerX by transition.animateFloat(
        initialValue = -0.4f,
        targetValue = 1.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "google_btn_shimmer"
    )
    val floatPulse by transition.animateFloat(
        initialValue = 0.97f,
        targetValue = 1.03f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "auth_pulse"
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
            alpha = 0.34f,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            ObsidianBase.copy(alpha = 0.62f),
                            ObsidianBase.copy(alpha = 0.84f),
                            ObsidianBase
                        )
                    )
                )
        )

        // Subtle animated aurora backdrop glows
        Canvas(modifier = Modifier.fillMaxSize()) {
            val phaseRad = Math.toRadians(spinDeg.toDouble()).toFloat()
            val c1 = Offset(size.width * (0.28f + 0.14f * cos(phaseRad)), size.height * 0.22f)
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(CyanPulse.copy(alpha = 0.18f), Color.Transparent),
                    center = c1,
                    radius = size.width * 0.55f
                ),
                radius = size.width * 0.55f,
                center = c1
            )
            val c2 = Offset(size.width * (0.72f + 0.14f * sin(phaseRad)), size.height * 0.72f)
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(RoseGold.copy(alpha = 0.16f), Color.Transparent),
                    center = c2,
                    radius = size.width * 0.52f
                ),
                radius = size.width * 0.52f,
                center = c2
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Column(
                modifier = Modifier.widthIn(max = 520.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Live Animated Welcome Status Badge
                Surface(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.82f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, EmeraldOnline.copy(alpha = 0.45f)),
                    modifier = Modifier.testTag("auth_welcome_status_pill")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .scale(floatPulse)
                                .clip(CircleShape)
                                .background(EmeraldOnline)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        AnimatedContent(
                            targetState = welcomePhrases[phraseIdx],
                            transitionSpec = { fadeIn(tween(300)) togetherWith fadeOut(tween(240)) },
                            label = "auth_welcome_phrase"
                        ) { phrase ->
                            Text(
                                text = phrase,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = CyanPulse
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Rotating Prismatic Halo + 3D Avatar + New App Logo Badge
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(190.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val c = Offset(size.width / 2f, size.height / 2f)
                        val outerR = size.minDimension * 0.47f
                        rotate(spinDeg, pivot = c) {
                            drawCircle(
                                brush = Brush.sweepGradient(listOf(CyanPulse, RoseGold, ElectricViolet, EmeraldOnline, CyanPulse)),
                                radius = outerR,
                                center = c,
                                style = Stroke(width = 2.8.dp.toPx())
                            )
                        }
                        val orbitA = Math.toRadians(spinDeg.toDouble()).toFloat()
                        drawCircle(
                            color = CyanPulse,
                            radius = 4.dp.toPx(),
                            center = Offset(c.x + outerR * cos(orbitA), c.y + outerR * sin(orbitA))
                        )
                        drawCircle(
                            color = RoseGold,
                            radius = 4.dp.toPx(),
                            center = Offset(c.x - outerR * cos(orbitA), c.y - outerR * sin(orbitA))
                        )
                    }

                    Box(contentAlignment = Alignment.BottomEnd) {
                        AsyncImage(
                            model = R.drawable.img_anaya_avatar,
                            contentDescription = "Anaya 3D Companion Portrait",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(148.dp)
                                .scale(floatPulse)
                                .graphicsLayer {
                                    rotationY = sin(Math.toRadians(spinDeg.toDouble())).toFloat() * 8f
                                    cameraDistance = 12f * density
                                }
                                .clip(CircleShape)
                                .border(
                                    width = 2.5.dp,
                                    brush = Brush.linearGradient(listOf(CyanPulse, RoseGold)),
                                    shape = CircleShape
                                )
                        )
                        Surface(
                            shape = CircleShape,
                            color = ObsidianBase,
                            border = BorderStroke(1.8.dp, CyanPulse),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_anaya_launcher),
                                contentDescription = "Anaya emblem",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(2.dp)
                                    .clip(CircleShape)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "Hey, I’m Anaya",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.sign_in_subtitle),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(18.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FeaturePill(Icons.Rounded.RecordVoiceOver, "Girls & Boys Voice Talk")
                    FeaturePill(Icons.Rounded.Favorite, "14 3D Characters")
                    FeaturePill(Icons.Rounded.Code, "Termux • GitHub • Supabase")
                    FeaturePill(Icons.Rounded.AccountBalanceWallet, "EasyPaisa • Banks")
                }

                Spacer(modifier = Modifier.height(26.dp))

                if (errorMessage != null || showShaDiagnostics) {
                    Surface(
                        color = if (errorMessage != null) {
                            MaterialTheme.colorScheme.errorContainer
                        } else {
                            MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
                        },
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, CyanPulse.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp)
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(14.dp)
                        ) {
                            if (errorMessage != null) {
                                Text(
                                    text = errorMessage.orEmpty(),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            } else {
                                Text(
                                    text = "Termux APK Google Login SHA-1 Guard",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = CyanPulse
                                )
                            }
                            Text(
                                text = "Package: ${signingInfo.packageName}\nSHA-1: ${signingInfo.sha1Colon}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (errorMessage != null) {
                                    MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.9f)
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        DeviceBridge.copyToClipboard(context, "App SHA-1", signingInfo.sha1Colon)
                                        copiedNotice = "SHA-1 copied! Add in Firebase Console → Android App."
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f).testTag("auth_copy_sha1_button")
                                ) {
                                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Copy SHA-1", style = MaterialTheme.typography.labelSmall)
                                }
                                OutlinedButton(
                                    onClick = { DeviceBridge.openFirebaseConsole(context) },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f).testTag("auth_open_firebase_button")
                                ) {
                                    Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Firebase", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                            if (copiedNotice != null) {
                                Text(
                                    text = copiedNotice.orEmpty(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldOnline
                                )
                            }
                        }
                    }
                }

                // Unique Prismatic Animated Google Sign-In Capsule
                if (isLoading) {
                    AuroraStatusPill(
                        label = "Verifying Google & Gmail Session…",
                        mode = AuroraPillMode.PLANNING,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                            .testTag("google_sign_in_loading")
                    )
                } else {
                    Surface(
                        shape = RoundedCornerShape(30.dp),
                        color = Color(0xFF101528),
                        shadowElevation = 10.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(62.dp)
                            .clip(RoundedCornerShape(30.dp))
                            .clickable {
                                errorMessage = null
                                isLoading = true
                                onGoogleSignInClicked(
                                    context = context,
                                    credentialManager = credentialManager,
                                    onAuthSuccess = {
                                        isLoading = false
                                        onAuthSuccess()
                                    },
                                    onAuthError = { msg ->
                                        isLoading = false
                                        errorMessage = msg
                                    },
                                    scope = scope,
                                    onAuthCancelled = {
                                        isLoading = false
                                    }
                                )
                            }
                            .testTag("google_sign_in_button")
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val w = size.width
                                val h = size.height
                                // Diagonal luminous shimmer sweep
                                val sweep = w * shimmerX
                                drawRect(
                                    brush = Brush.linearGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            CyanPulse.copy(alpha = 0.22f),
                                            Color.White.copy(alpha = 0.16f),
                                            RoseGold.copy(alpha = 0.18f),
                                            Color.Transparent
                                        ),
                                        start = Offset(sweep - 64.dp.toPx(), 0f),
                                        end = Offset(sweep + 64.dp.toPx(), h)
                                    )
                                )
                                // Animated rainbow capsule border
                                drawRoundRect(
                                    brush = Brush.horizontalGradient(
                                        listOf(CyanPulse, ElectricViolet, RoseGold, CyanPulse)
                                    ),
                                    cornerRadius = CornerRadius(h / 2f, h / 2f),
                                    style = Stroke(width = 1.8.dp.toPx())
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 10.dp)
                            ) {
                                // Google Multi-Color G Badge inside Prismatic Halo
                                Box(contentAlignment = Alignment.Center) {
                                    PrismaticOrbIcon(
                                        icon = Icons.Rounded.GraphicEq,
                                        contentDescription = null,
                                        isSelected = true,
                                        size = 42.dp
                                    )
                                    Surface(
                                        color = Color.White,
                                        shape = CircleShape,
                                        modifier = Modifier.size(30.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = "G",
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                                color = Color(0xFF4285F4)
                                            )
                                        }
                                    }
                                }

                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = stringResource(R.string.sign_in_google),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "Sync Gmail • Cloud Memory • Voices",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CyanPulse
                                    )
                                }

                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(CyanPulse.copy(alpha = 0.22f))
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = null,
                                        tint = CyanPulse,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                TextButton(
                    onClick = { showShaDiagnostics = !showShaDiagnostics },
                    modifier = Modifier.testTag("auth_toggle_sha_button")
                ) {
                    Icon(Icons.Rounded.Key, contentDescription = null, tint = CyanPulse, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = if (showShaDiagnostics) "Hide Termux APK SHA-1" else "Termux APK Built? View SHA-1 Fix",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyanPulse
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = EmeraldOnline,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Protected by Google Sign-In & Firebase App Check • By Mashroof Malik",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun FeaturePill(icon: ImageVector, label: String) {
    Surface(
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, CyanPulse.copy(alpha = 0.3f))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = RoseGold,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
