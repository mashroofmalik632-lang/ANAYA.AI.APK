package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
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
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.GirlVoiceProfile
import com.example.model.VoiceGender
import com.example.model.safeEnum
import com.example.ui.components.AuroraPillMode
import com.example.ui.components.AuroraStatusPill
import com.example.ui.components.CharacterPortraitVisual
import com.example.ui.components.PrismaticCapsuleButton
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.ObsidianBase
import com.example.ui.theme.RoseGold
import com.example.viewmodel.AnayaViewModel
import com.example.viewmodel.StreamUiState
import com.example.voice.ElevenLabsVoiceOption
import com.example.voice.VoiceGenderFilter
import com.example.voice.VoiceManager
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun VoicesProfilesScreen(
    viewModel: AnayaViewModel,
    voiceManager: VoiceManager,
    onStartVoiceCall: () -> Unit,
    onOpenPlans: () -> Unit,
    onNavigateToChat: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val isSpeaking by voiceManager.isSpeaking.collectAsStateWithLifecycle()
    val activeVoiceEngine by voiceManager.activeVoiceEngine.collectAsStateWithLifecycle()
    val elevenVoices by voiceManager.elevenLabsVoices.collectAsStateWithLifecycle()
    val sharedElevenVoices by voiceManager.sharedElevenVoices.collectAsStateWithLifecycle()
    val loadingEleven by voiceManager.loadingElevenVoices.collectAsStateWithLifecycle()
    val voiceDiagnostic by voiceManager.voiceDiagnostic.collectAsStateWithLifecycle()

    val profile = (profileState as? StreamUiState.Success)?.data
    val activeGirl = safeEnum(profile?.voiceProfile, GirlVoiceProfile.KAVYA)
    val voiceLanguage = profile?.voiceLanguage ?: "ur-PK"
    val activeElevenOverride = profile?.activeElevenVoiceId?.takeIf { it.isNotBlank() }
    val activeElevenLabel = profile?.activeElevenVoiceLabel?.takeIf { it.isNotBlank() }
    val animationsEnabled = profile?.animationsEnabled ?: true
    val hapticsEnabled = profile?.hapticsEnabled ?: true

    var inspectedGirl by remember(activeGirl) { mutableStateOf(activeGirl) }
    var selectedGenderTab by remember { mutableStateOf<VoiceGender?>(null) }
    var libraryGenderFilter by remember { mutableStateOf(VoiceGenderFilter.ALL) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onStartVoiceCall()
        } else {
            onShowMessage("Microphone permission is needed to start a live voice call.")
        }
    }

    fun startCallWithSelectedGirl(girl: GirlVoiceProfile) {
        if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        if (girl != activeGirl) {
            viewModel.selectGirlVoice(girl)
        }
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            onStartVoiceCall()
        } else {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    fun previewGirlVoice(girl: GirlVoiceProfile) {
        if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        val line = if (voiceLanguage.startsWith("ur")) girl.switchAckUrdu else girl.switchAckRoman
        val overrideId = if (girl == activeGirl) activeElevenOverride else null
        voiceManager.playGirlIntroSample(
            voiceProfile = girl,
            languageCode = voiceLanguage,
            overrideElevenVoiceId = overrideId,
            fallbackText = line
        )
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Screen Header + Plans quick chip
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "3D Profiles • Girls & Boys Voices",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "14 built-in Girls & Boys 3D profiles + unlimited ElevenLabs Hindi/Urdu community voices.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    onClick = onOpenPlans,
                    shape = RoundedCornerShape(50),
                    color = RoseGold.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, RoseGold.copy(alpha = 0.5f)),
                    modifier = Modifier.testTag("open_plans_from_profiles")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WorkspacePremium,
                            contentDescription = "Plans & Payments",
                            tint = RoseGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Plans",
                            style = MaterialTheme.typography.labelLarge,
                            color = RoseGold
                        )
                    }
                }
            }
        }

        // Interactive 3D Stage Showcase for the inspected / active character
        item {
            Interactive3DShowcaseCard(
                girl = inspectedGirl,
                isActiveProfile = inspectedGirl == activeGirl,
                isSpeaking = isSpeaking && inspectedGirl == activeGirl,
                activeVoiceEngine = activeVoiceEngine,
                customVoiceBound = if (inspectedGirl == activeGirl) {
                    activeElevenLabel ?: activeElevenOverride
                } else null,
                animationsEnabled = animationsEnabled,
                onPreviewVoice = { previewGirlVoice(inspectedGirl) },
                onPlayStudioSample = {
                    if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    voiceManager.playKavyaStudioSample()
                },
                onActivateProfile = {
                    if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    viewModel.selectGirlVoice(inspectedGirl) { ack, _, _, lang, vp, override ->
                        voiceManager.playGirlIntroSample(
                            voiceProfile = vp,
                            languageCode = lang,
                            overrideElevenVoiceId = override,
                            fallbackText = ack
                        )
                    }
                },
                onCallGirl = { startCallWithSelectedGirl(inspectedGirl) },
                onOpenChat = {
                    if (inspectedGirl != activeGirl) {
                        viewModel.selectGirlVoice(inspectedGirl)
                    }
                    onNavigateToChat()
                }
            )
        }

        // Quick Character Strip Selector
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
            ) {
                GirlVoiceProfile.entries.forEach { girl ->
                    val accent = Color(girl.accentHex)
                    val selected = girl == inspectedGirl
                    FilterChip(
                        selected = selected,
                        onClick = {
                            if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            inspectedGirl = girl
                        },
                        leadingIcon = if (girl == activeGirl) {
                            {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = EmeraldOnline,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        } else null,
                        label = {
                            Text("${girl.displayName} (${girl.urduName})")
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = accent.copy(alpha = 0.22f),
                            selectedLabelColor = accent
                        )
                    )
                }
            }
        }

        // Gender Filter + Full Profile Cards for All 14 Girls & Boys
        val displayedProfiles = when (selectedGenderTab) {
            null -> GirlVoiceProfile.entries
            VoiceGender.FEMALE -> GirlVoiceProfile.girls()
            VoiceGender.MALE -> GirlVoiceProfile.boys()
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "All ${GirlVoiceProfile.entries.size} Companion Voices (${GirlVoiceProfile.girls().size} Girls • ${GirlVoiceProfile.boys().size} Boys)",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = selectedGenderTab == null,
                        onClick = { selectedGenderTab = null },
                        label = { Text("All (${GirlVoiceProfile.entries.size})") }
                    )
                    FilterChip(
                        selected = selectedGenderTab == VoiceGender.FEMALE,
                        onClick = { selectedGenderTab = VoiceGender.FEMALE },
                        label = { Text("Girls (${GirlVoiceProfile.girls().size})") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RoseGold.copy(alpha = 0.24f),
                            selectedLabelColor = RoseGold
                        )
                    )
                    FilterChip(
                        selected = selectedGenderTab == VoiceGender.MALE,
                        onClick = { selectedGenderTab = VoiceGender.MALE },
                        label = { Text("Boys (${GirlVoiceProfile.boys().size})") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyanPulse.copy(alpha = 0.24f),
                            selectedLabelColor = CyanPulse
                        )
                    )
                }
            }
        }

        items(displayedProfiles, key = { it.name }) { girl ->
            GirlGlamProfileCard(
                girl = girl,
                isActive = girl == activeGirl,
                isInspected = girl == inspectedGirl,
                animationsEnabled = animationsEnabled,
                onInspect = { inspectedGirl = girl },
                onPreview = { previewGirlVoice(girl) },
                onSelect = {
                    if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    inspectedGirl = girl
                    viewModel.selectGirlVoice(girl) { ack, _, _, lang, vp, override ->
                        voiceManager.playGirlIntroSample(
                            voiceProfile = vp,
                            languageCode = lang,
                            overrideElevenVoiceId = override,
                            fallbackText = ack
                        )
                    }
                },
                onCall = { startCallWithSelectedGirl(girl) }
            )
        }

        // Unlimited ElevenLabs Girls & Boys Voice Library + Community Search
        item {
            ElevenLabsUnlimitedVoiceDirectoryCard(
                activeGirl = activeGirl,
                activeVoiceId = activeElevenOverride ?: activeGirl.elevenLabsVoiceId,
                isConfigured = voiceManager.isElevenLabsConfigured,
                voices = elevenVoices,
                sharedVoices = sharedElevenVoices,
                selectedFilter = libraryGenderFilter,
                isLoading = loadingEleven,
                diagnostic = voiceDiagnostic,
                onSelectFilter = { filter ->
                    libraryGenderFilter = filter
                    voiceManager.refreshElevenLabsVoicesCatalog(filter)
                },
                onRefresh = { voiceManager.refreshElevenLabsVoicesCatalog(libraryGenderFilter) },
                onSearchUnlimited = { query ->
                    voiceManager.searchUnlimitedElevenVoices(query, libraryGenderFilter)
                },
                onPreviewCustomVoice = { option ->
                    if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    val sample = if (voiceLanguage.startsWith("ur")) {
                        "اوکے باس! اب میں ${activeGirl.urduName} نئی الیون لیبز آواز میں بول رہی ہوں، بتاؤ کیسی لگی؟"
                    } else {
                        "Ok boss! Main ${activeGirl.displayName} ab ElevenLabs ki ${option.name} voice mein bol rahi hoon!"
                    }
                    voiceManager.speak(
                        text = sample,
                        pitch = activeGirl.defaultPitch,
                        rate = activeGirl.defaultRate,
                        languageCode = voiceLanguage,
                        voiceProfile = activeGirl,
                        overrideElevenVoiceId = option.voiceId
                    )
                },
                onBindCustomVoice = { option ->
                    if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    viewModel.setCustomElevenVoice(option.voiceId, option.name)
                },
                onResetSignatureVoice = {
                    viewModel.setCustomElevenVoice("", activeGirl.elevenLabsVoiceLabel)
                }
            )
        }
    }
}

@Composable
private fun Interactive3DShowcaseCard(
    girl: GirlVoiceProfile,
    isActiveProfile: Boolean,
    isSpeaking: Boolean,
    activeVoiceEngine: String,
    customVoiceBound: String?,
    animationsEnabled: Boolean,
    onPreviewVoice: () -> Unit,
    onPlayStudioSample: () -> Unit,
    onActivateProfile: () -> Unit,
    onCallGirl: () -> Unit,
    onOpenChat: () -> Unit
) {
    val accent = Color(girl.accentHex)
    var dragTiltX by remember(girl) { mutableFloatStateOf(0f) }
    var dragTiltY by remember(girl) { mutableFloatStateOf(0f) }

    val infiniteTransition = rememberInfiniteTransition(label = "showcase_3d")
    val autoYaw by infiniteTransition.animateFloat(
        initialValue = -7f,
        targetValue = 7f,
        animationSpec = infiniteRepeatable(
            animation = tween(3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "auto_yaw"
    )
    val autoOrbit by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(5200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "auto_orbit"
    )
    val glowPulse by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.03f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_pulse"
    )

    val animatedRotY by animateFloatAsState(
        targetValue = (if (animationsEnabled) autoYaw else 0f) + dragTiltY,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "rotY"
    )
    val animatedRotX by animateFloatAsState(
        targetValue = dragTiltX,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "rotX"
    )

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(28.dp),
        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.6f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("3d_showcase_card")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Diamond,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${girl.displayName} (${girl.urduName})",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Surface(
                    color = if (isActiveProfile) EmeraldOnline.copy(alpha = 0.18f) else accent.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = if (isActiveProfile) "ACTIVE VOICE" else girl.originTag,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isActiveProfile) EmeraldOnline else accent,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 3D Interactive Portrait Frame (Drag to tilt 3D card!)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(290.dp)
                    .pointerInput(girl) {
                        detectDragGestures(
                            onDragEnd = {
                                dragTiltX = 0f
                                dragTiltY = 0f
                            },
                            onDragCancel = {
                                dragTiltX = 0f
                                dragTiltY = 0f
                            }
                        ) { change, dragAmount ->
                            change.consume()
                            dragTiltY = (dragTiltY + dragAmount.x * 0.12f).coerceIn(-18f, 18f)
                            dragTiltX = (dragTiltX - dragAmount.y * 0.10f).coerceIn(-14f, 14f)
                        }
                    }
            ) {
                // Orbiting 3D Halo Background Canvas
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val radius = size.minDimension * 0.45f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                accent.copy(alpha = if (isSpeaking) 0.44f else 0.28f),
                                ElectricViolet.copy(alpha = 0.16f),
                                Color.Transparent
                            ),
                            center = center,
                            radius = radius * 1.18f
                        ),
                        radius = radius * 1.18f,
                        center = center
                    )
                    drawCircle(
                        color = accent.copy(alpha = 0.35f),
                        radius = radius,
                        center = center,
                        style = Stroke(width = 1.5.dp.toPx())
                    )
                    if (animationsEnabled) {
                        for (i in 0 until 3) {
                            val angle = autoOrbit + i * (2f * PI.toFloat() / 3f)
                            val px = center.x + radius * cos(angle)
                            val py = center.y + (radius * 0.55f) * sin(angle)
                            drawCircle(
                                color = if (i % 2 == 0) accent else RoseGold,
                                radius = 4.dp.toPx(),
                                center = Offset(px, py)
                            )
                        }
                    }
                }

                // True 3D Perspective Rotating Portrait Card
                Box(
                    modifier = Modifier
                        .height(266.dp)
                        .aspectRatio(0.75f)
                        .graphicsLayer {
                            rotationY = animatedRotY
                            rotationX = animatedRotX
                            scaleX = if (animationsEnabled) glowPulse else 1f
                            scaleY = if (animationsEnabled) glowPulse else 1f
                            cameraDistance = 14f * density
                        }
                        .clip(RoundedCornerShape(24.dp))
                        .border(
                            width = 2.dp,
                            brush = Brush.linearGradient(listOf(accent, RoseGold, CyanPulse)),
                            shape = RoundedCornerShape(24.dp)
                        )
                ) {
                    CharacterPortraitVisual(
                        profile = girl,
                        compact = false,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Bottom Gradient Couture Dress Label
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, ObsidianBase.copy(alpha = 0.92f))
                                )
                            )
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Column {
                            Text(
                                text = girl.dressTitle,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = accent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (customVoiceBound != null) {
                                    "Custom Voice ID • $customVoiceBound"
                                } else {
                                    girl.elevenLabsVoiceLabel
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.88f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Drag hint badge
                    Surface(
                        color = ObsidianBase.copy(alpha = 0.72f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.TouchApp,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "3D Drag",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = girl.dressDescription,
                style = MaterialTheme.typography.bodySmall,
                color = accent
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = girl.profileBio,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Audio Engine: $activeVoiceEngine • Pitch ${"%.2f".format(girl.defaultPitch)}x",
                style = MaterialTheme.typography.labelSmall,
                color = CyanPulse
            )

            if (girl == GirlVoiceProfile.KAVYA) {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onPlayStudioSample,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    modifier = Modifier.height(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.GraphicEq,
                        contentDescription = null,
                        tint = RoseGold,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Play Kaaya Studio Reference Clip",
                        style = MaterialTheme.typography.labelSmall,
                        color = RoseGold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                PrismaticCapsuleButton(
                    label = "Test Voice",
                    icon = Icons.AutoMirrored.Rounded.VolumeUp,
                    onClick = onPreviewVoice,
                    isActive = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("showcase_preview_voice")
                )

                Button(
                    onClick = if (isActiveProfile) onOpenChat else onActivateProfile,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accent,
                        contentColor = ObsidianBase
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("showcase_activate_profile")
                ) {
                    Text(
                        text = if (isActiveProfile) "Chat Now" else "Activate",
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }

                Surface(
                    onClick = onCallGirl,
                    shape = CircleShape,
                    color = RoseGold,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("showcase_call_girl")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Call,
                            contentDescription = "Live Call ${girl.displayName}",
                            tint = ObsidianBase,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GirlGlamProfileCard(
    girl: GirlVoiceProfile,
    isActive: Boolean,
    isInspected: Boolean,
    animationsEnabled: Boolean,
    onInspect: () -> Unit,
    onPreview: () -> Unit,
    onSelect: () -> Unit,
    onCall: () -> Unit
) {
    val accent = Color(girl.accentHex)
    val infiniteTransition = rememberInfiniteTransition(label = "card_${girl.name}")
    val gentleTilt by infiniteTransition.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400 + girl.preferredSlot * 300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "card_tilt"
    )

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(
            width = if (isActive || isInspected) 1.5.dp else 1.dp,
            color = if (isActive) EmeraldOnline else accent.copy(alpha = if (isInspected) 0.75f else 0.3f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onInspect)
            .testTag("profile_card_${girl.name.lowercase()}")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(12.dp)
        ) {
            // 3D Floating Designer-Dress Portrait
            Box(
                modifier = Modifier
                    .width(92.dp)
                    .height(124.dp)
                    .graphicsLayer {
                        rotationY = if (animationsEnabled) gentleTilt else 0f
                        cameraDistance = 12f * density
                    }
                    .clip(RoundedCornerShape(16.dp))
                    .border(
                        width = 1.5.dp,
                        color = accent.copy(alpha = 0.75f),
                        shape = RoundedCornerShape(16.dp)
                    )
            ) {
                CharacterPortraitVisual(
                    profile = girl,
                    compact = true,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "${girl.displayName} • ${girl.urduName}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (isActive) {
                        Surface(
                            color = EmeraldOnline.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = "Active",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldOnline,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                Text(
                    text = girl.originTag,
                    style = MaterialTheme.typography.labelMedium,
                    color = accent
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = girl.dressTitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = RoseGold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = girl.elevenLabsVoiceLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = CyanPulse,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = girl.profileBio,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(
                        onClick = onPreview,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.GraphicEq,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Hear", style = MaterialTheme.typography.labelSmall, color = accent)
                    }

                    Button(
                        onClick = onSelect,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isActive) EmeraldOnline else accent,
                            contentColor = ObsidianBase
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(36.dp)
                    ) {
                        Text(
                            text = if (isActive) "Selected" else "Select",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Surface(
                        onClick = onCall,
                        shape = RoundedCornerShape(10.dp),
                        color = RoseGold.copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, RoseGold.copy(alpha = 0.55f)),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Call,
                                contentDescription = "Call ${girl.displayName}",
                                tint = RoseGold,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ElevenLabsUnlimitedVoiceDirectoryCard(
    activeGirl: GirlVoiceProfile,
    activeVoiceId: String,
    isConfigured: Boolean,
    voices: List<ElevenLabsVoiceOption>,
    sharedVoices: List<ElevenLabsVoiceOption>,
    selectedFilter: VoiceGenderFilter,
    isLoading: Boolean,
    diagnostic: String?,
    onSelectFilter: (VoiceGenderFilter) -> Unit,
    onRefresh: () -> Unit,
    onSearchUnlimited: (String) -> Unit,
    onPreviewCustomVoice: (ElevenLabsVoiceOption) -> Unit,
    onBindCustomVoice: (ElevenLabsVoiceOption) -> Unit,
    onResetSignatureVoice: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("urdu") }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, CyanPulse.copy(alpha = 0.38f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = CyanPulse,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "ElevenLabs Unlimited Girls & Boys Voices",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = CyanPulse
                    )
                }
                if (isConfigured) {
                    OutlinedButton(
                        onClick = onRefresh,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Sync ElevenLabs voices", modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Sync", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            Text(
                text = if (isConfigured) {
                    "ElevenLabs Cloud HD connected! Browse unlimited Girls & Boys voices or search the shared community library for Hindi/Urdu/English voices."
                } else {
                    "Add ELEVENLABS_API_KEY in AI Studio Secrets to unlock unlimited ElevenLabs Girls & Boys community voices. All 14 built-in Girls & Boys presets work immediately:"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Gender Filter Chips
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                VoiceGenderFilter.entries.forEach { filter ->
                    FilterChip(
                        selected = filter == selectedFilter,
                        onClick = { onSelectFilter(filter) },
                        label = {
                            Text(
                                when (filter) {
                                    VoiceGenderFilter.ALL -> "All Voices"
                                    VoiceGenderFilter.FEMALE -> "Girls"
                                    VoiceGenderFilter.MALE -> "Boys"
                                }
                            )
                        }
                    )
                }
            }

            // Search Unlimited Community Library
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Search Unlimited Library (e.g. Urdu, Hindi, Boy, Girl)") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("eleven_unlimited_search_input")
                )
                Button(
                    onClick = { onSearchUnlimited(searchQuery) },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CyanPulse, contentColor = ObsidianBase),
                    modifier = Modifier.height(52.dp).testTag("eleven_unlimited_search_button")
                ) {
                    Icon(Icons.Rounded.Search, contentDescription = "Search voices", modifier = Modifier.size(18.dp))
                }
            }

            if (isLoading) {
                AuroraStatusPill(
                    label = "Searching…",
                    mode = AuroraPillMode.SEARCHING,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (!diagnostic.isNullOrBlank()) {
                Text(
                    text = diagnostic,
                    style = MaterialTheme.typography.bodySmall,
                    color = RoseGold
                )
            }

            OutlinedButton(
                onClick = onResetSignatureVoice,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Use ${activeGirl.displayName}'s Signature Preset",
                    style = MaterialTheme.typography.labelMedium,
                    color = RoseGold
                )
            }

            val builtInFallback = GirlVoiceProfile.entries
                .filter { profile ->
                    when (selectedFilter) {
                        VoiceGenderFilter.ALL -> true
                        VoiceGenderFilter.FEMALE -> profile.gender == VoiceGender.FEMALE
                        VoiceGenderFilter.MALE -> profile.gender == VoiceGender.MALE
                    }
                }
                .map {
                    ElevenLabsVoiceOption(
                        voiceId = it.elevenLabsVoiceId,
                        name = "${it.displayName} • ${it.elevenLabsVoiceLabel.substringAfter("• ").trim()}",
                        category = if (it.gender == VoiceGender.MALE) "Boy Preset" else "Girl Preset",
                        accent = it.originTag,
                        gender = if (it.gender == VoiceGender.MALE) "male" else "female",
                        description = it.tagline
                    )
                }

            val combined = (sharedVoices + voices).distinctBy { it.voiceId }
            val displayList = if (combined.isNotEmpty()) combined.take(25) else builtInFallback

            displayList.forEach { option ->
                val isBound = option.voiceId == activeVoiceId
                val genderTag = if (option.gender == "male") "Boy" else "Girl"
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (isBound) 0.85f else 0.48f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(
                        1.dp,
                        if (isBound) EmeraldOnline else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Text(
                                text = option.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (isBound) EmeraldOnline else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "$genderTag • ${option.accent} • ${option.category}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(
                                onClick = { onPreviewCustomVoice(option) },
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.height(34.dp)
                            ) {
                                Text("Play", style = MaterialTheme.typography.labelSmall)
                            }
                            Button(
                                onClick = { onBindCustomVoice(option) },
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isBound) EmeraldOnline else CyanPulse,
                                    contentColor = ObsidianBase
                                ),
                                modifier = Modifier.height(34.dp)
                            ) {
                                Text(
                                    text = if (isBound) "Active" else "Bind",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
