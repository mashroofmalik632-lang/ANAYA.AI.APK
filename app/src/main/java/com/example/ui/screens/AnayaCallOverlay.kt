package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.device.DeviceBridge
import com.example.ui.components.AuroraPillMode
import com.example.ui.components.AuroraStatusPill
import com.example.ui.components.CharacterPortraitVisual
import com.example.model.ChatAction
import com.example.model.ChatActionType
import com.example.model.GirlVoiceProfile
import com.example.model.MessageSender
import com.example.model.PersonaMode
import com.example.model.SupportedApp
import com.example.model.safeEnum
import com.example.ui.theme.CoralError
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.ObsidianBase
import com.example.ui.theme.RoseGold
import com.example.viewmodel.AiGenerationState
import com.example.viewmodel.AnayaViewModel
import com.example.viewmodel.StreamUiState
import com.example.voice.VoiceListenState
import com.example.voice.VoiceManager
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun AnayaCallOverlay(
    viewModel: AnayaViewModel,
    voiceManager: VoiceManager,
    onEndCall: () -> Unit
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val messagesState by viewModel.messagesState.collectAsStateWithLifecycle()
    val chatAiState by viewModel.chatAiState.collectAsStateWithLifecycle()
    val latestChatAction by viewModel.latestChatAction.collectAsStateWithLifecycle()
    val pendingAutoAction by viewModel.pendingAutoAction.collectAsStateWithLifecycle()

    val listenState by voiceManager.listenState.collectAsStateWithLifecycle()
    val rmsLevel by voiceManager.rmsLevel.collectAsStateWithLifecycle()
    val isSpeaking by voiceManager.isSpeaking.collectAsStateWithLifecycle()
    val partialTranscript by voiceManager.partialTranscript.collectAsStateWithLifecycle()
    val urduVoiceAvailable by voiceManager.urduVoiceAvailable.collectAsStateWithLifecycle()

    val profile = (profileState as? StreamUiState.Success)?.data
    val currentPersona = safeEnum(profile?.personaMode, PersonaMode.PURE_URDU)
    val currentVoiceProfile = safeEnum(profile?.voiceProfile, GirlVoiceProfile.KAVYA)
    val voicePitch = (profile?.voicePitch ?: currentVoiceProfile.defaultPitch.toDouble()).toFloat()
    val voiceRate = (profile?.voiceRate ?: currentVoiceProfile.defaultRate.toDouble()).toFloat()
    val voiceLanguage = profile?.voiceLanguage ?: "ur-PK"
    val activeElevenVoiceId = profile?.activeElevenVoiceId?.takeIf { it.isNotBlank() }
    val animationsEnabled = profile?.animationsEnabled ?: true
    val hapticsEnabled = profile?.hapticsEnabled ?: true

    var isMicMuted by remember { mutableStateOf(false) }
    var isSpeakerMuted by remember { mutableStateOf(false) }
    var showTypeBar by remember { mutableStateOf(false) }
    var typedText by remember { mutableStateOf("") }
    var callSeconds by remember { mutableIntStateOf(0) }
    var lastSpokenGreeting by remember { mutableStateOf(false) }
    var lastStatusHint by remember { mutableStateOf<String?>(null) }

    val latestMicMuted by rememberUpdatedState(isMicMuted)
    val latestSpeakerMuted by rememberUpdatedState(isSpeakerMuted)
    val latestVoiceLanguage by rememberUpdatedState(voiceLanguage)

    // Stable recursive Siri-style turn-taking handler
    val submitCallTurn: (String) -> Unit = remember {
        fun dispatchTurn(spokenOrTyped: String) {
            lastStatusHint = null
            viewModel.sendChatMessage(spokenOrTyped) { reply, pitch, rate, lang, vp, overrideId ->
                if (!latestSpeakerMuted) {
                    val onTurnDone: () -> Unit = {
                        if (!latestMicMuted) {
                            voiceManager.startListening(
                                localeTag = latestVoiceLanguage.ifBlank { lang },
                                onError = { err -> lastStatusHint = err },
                                onFinalResult = { nextSpoken ->
                                    dispatchTurn(nextSpoken)
                                }
                            )
                        }
                    }
                    if (vp == GirlVoiceProfile.KAVYA && overrideId.isNullOrBlank() &&
                        (reply == vp.switchAckUrdu || reply == vp.switchAckRoman)
                    ) {
                        voiceManager.playGirlIntroSample(vp, lang, overrideId, reply, onTurnDone)
                    } else {
                        voiceManager.speak(
                            text = reply,
                            pitch = pitch,
                            rate = rate,
                            languageCode = lang,
                            voiceProfile = vp,
                            overrideElevenVoiceId = overrideId,
                            onFinished = onTurnDone
                        )
                    }
                } else if (!latestMicMuted) {
                    voiceManager.startListening(
                        localeTag = latestVoiceLanguage.ifBlank { lang },
                        onError = { err -> lastStatusHint = err },
                        onFinalResult = { nextSpoken ->
                            dispatchTurn(nextSpoken)
                        }
                    )
                }
            }
        }
        ::dispatchTurn
    }

    val triggerListenNow: () -> Unit = {
        lastStatusHint = null
        voiceManager.startListening(
            localeTag = voiceLanguage,
            onError = { err -> lastStatusHint = err },
            onFinalResult = { spoken ->
                submitCallTurn(spoken)
            }
        )
    }

    val executeCallAction: (ChatAction) -> Unit = { action ->
        if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        when (action.type) {
            ChatActionType.LAUNCH_APP -> {
                action.app?.let { app ->
                    DeviceBridge.launchSupportedApp(context, app)
                    lastStatusHint = "Opening ${app.label}…"
                }
            }
            ChatActionType.POST_AND_SHARE -> {
                DeviceBridge.copyToClipboard(context, action.label, action.payloadText)
                DeviceBridge.sharePostWithMedia(context, action.payloadText, null, action.app)
                lastStatusHint = "Opening ${action.app?.label ?: "share"} with post ready!"
            }
            ChatActionType.CODE_OR_FILE -> {
                val target = action.app ?: SupportedApp.GITHUB
                if (target == SupportedApp.TERMUX) {
                    val res = DeviceBridge.runTermuxCommand(context, action.payloadText)
                    lastStatusHint = DeviceBridge.termuxResultMessage(res)
                } else {
                    val cleanCode = DeviceBridge.extractShellScript(action.payloadText)
                        .ifBlank { action.payloadText }
                    DeviceBridge.copyToClipboard(context, action.label, cleanCode)
                    DeviceBridge.launchSupportedApp(context, target)
                    lastStatusHint = "Copied & opening ${target.label}!"
                }
            }
            ChatActionType.OPEN_SETTINGS -> {
                voiceManager.stopListening()
                voiceManager.stopSpeaking()
                onEndCall()
            }
            ChatActionType.PICK_FILE -> {
                lastStatusHint = "Exit call to attach a file from Files or Hub."
            }
        }
    }

    LaunchedEffect(pendingAutoAction) {
        val action = pendingAutoAction ?: return@LaunchedEffect
        executeCallAction(action)
        viewModel.consumePendingAutoAction()
    }

    // Call duration timer
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            callSeconds += 1
        }
    }

    // Initial Siri-style greeting on call connect -> auto-listen after greeting finishes
    LaunchedEffect(Unit) {
        if (!lastSpokenGreeting) {
            lastSpokenGreeting = true
            val greeting = if (voiceLanguage.startsWith("ur")) {
                "ہاں جان! میں ${currentVoiceProfile.urduName} بول رہی ہوں، بتاؤ آج کیا حال ہے؟ میں سن رہی ہوں۔"
            } else {
                "Hey jaan, it's ${currentVoiceProfile.displayName}! Tell me everything, I'm listening."
            }
            if (!isSpeakerMuted) {
                if (currentVoiceProfile == GirlVoiceProfile.KAVYA && activeElevenVoiceId.isNullOrBlank()) {
                    voiceManager.playGirlIntroSample(
                        voiceProfile = currentVoiceProfile,
                        languageCode = voiceLanguage,
                        overrideElevenVoiceId = activeElevenVoiceId,
                        fallbackText = greeting,
                        onFinished = {
                            if (!isMicMuted) {
                                triggerListenNow()
                            }
                        }
                    )
                } else {
                    voiceManager.speak(
                        text = greeting,
                        pitch = voicePitch,
                        rate = voiceRate,
                        languageCode = voiceLanguage,
                        voiceProfile = currentVoiceProfile,
                        overrideElevenVoiceId = activeElevenVoiceId,
                        onFinished = {
                            if (!isMicMuted) {
                                triggerListenNow()
                            }
                        }
                    )
                }
            } else if (!isMicMuted) {
                triggerListenNow()
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            voiceManager.stopListening()
            voiceManager.stopSpeaking()
        }
    }

    BackHandler {
        voiceManager.stopListening()
        voiceManager.stopSpeaking()
        onEndCall()
    }

    val messages = (messagesState as? StreamUiState.Success)?.data.orEmpty()
    val lastUserMsg = messages.lastOrNull { it.sender == MessageSender.USER.name }?.text
    val lastAnayaMsg = when (val ai = chatAiState) {
        is AiGenerationState.Streaming -> ai.text.replace(Regex("\\[\\[ACTION:[^\\]]*\\]?\\]?"), "").trim()
        else -> messages.lastOrNull { it.sender == MessageSender.ANAYA.name }?.text
    }

    val isListening = listenState is VoiceListenState.Listening
    val isThinking = chatAiState is AiGenerationState.Thinking

    val infiniteTransition = rememberInfiniteTransition(label = "siri_orb")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase"
    )
    val breathScale by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breath_scale"
    )

    val orbAmplitude = if (!animationsEnabled) {
        0.1f
    } else when {
        isListening -> 0.45f + rmsLevel * 0.55f
        isSpeaking -> 0.4f + (sin(phase * 2f) * 0.25f + 0.25f)
        isThinking -> 0.35f
        else -> 0.14f
    }

    val mins = callSeconds / 60
    val secs = callSeconds % 60
    val timerText = "%02d:%02d".format(mins, secs)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        ObsidianBase,
                        Color(0xFF0E1433),
                        ObsidianBase
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            // Top Call Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, EmeraldOnline.copy(alpha = 0.4f))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(EmeraldOnline)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "LIVE CALL • $timerText",
                            style = MaterialTheme.typography.labelMedium,
                            color = EmeraldOnline
                        )
                    }
                }

                // Language quick toggle (Urdu / English)
                Surface(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, RoseGold.copy(alpha = 0.45f)),
                    modifier = Modifier.clickable {
                        val nextLang = if (voiceLanguage.startsWith("ur")) "en-US" else "ur-PK"
                        viewModel.updateVoiceSettings(true, voicePitch.toDouble(), voiceRate.toDouble(), nextLang)
                    }
                ) {
                    Text(
                        text = if (voiceLanguage.startsWith("ur")) "اردو Voice" else "English Voice",
                        style = MaterialTheme.typography.labelLarge,
                        color = RoseGold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            if (voiceLanguage.startsWith("ur") && !urduVoiceAvailable) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.9f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, RoseGold.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Urdu TTS pack not found on device",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = { voiceManager.openUrduVoiceInstaller(context) }) {
                            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Install Urdu", color = CyanPulse)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Quick Girl Voice Switcher Chips (also switchable via voice e.g. "Mujhe Javeria chahiye")
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
            ) {
                GirlVoiceProfile.entries.forEach { voice ->
                    val isSelected = voice == currentVoiceProfile
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            voiceManager.stopListening()
                            viewModel.selectGirlVoice(voice) { ack, _, _, lang, vp, overrideId ->
                                if (!isSpeakerMuted) {
                                    voiceManager.playGirlIntroSample(
                                        voiceProfile = vp,
                                        languageCode = lang,
                                        overrideElevenVoiceId = overrideId,
                                        fallbackText = ack,
                                        onFinished = {
                                            if (!isMicMuted) {
                                                triggerListenNow()
                                            }
                                        }
                                    )
                                } else if (!isMicMuted) {
                                    triggerListenNow()
                                }
                            }
                        },
                        label = {
                            Text(
                                text = "${voice.displayName} • ${voice.originTag}",
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RoseGold.copy(alpha = 0.25f),
                            selectedLabelColor = RoseGold
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Siri-Style Glowing Holographic Orb + 3D Anaya Avatar
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(230.dp)
                    .clickable {
                        if (isListening) {
                            voiceManager.stopListening()
                        } else {
                            isMicMuted = false
                            triggerListenNow()
                        }
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val baseR = size.minDimension * 0.36f

                    // Outer ambient aura
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                (if (isListening) RoseGold else CyanPulse).copy(alpha = 0.32f * orbAmplitude + 0.12f),
                                ElectricViolet.copy(alpha = 0.18f),
                                Color.Transparent
                            ),
                            center = center,
                            radius = size.minDimension * 0.52f
                        ),
                        radius = size.minDimension * 0.52f,
                        center = center
                    )

                    // 3 Siri-like fluid harmonic wave rings
                    val ringColors = listOf(CyanPulse, RoseGold, ElectricViolet)
                    ringColors.forEachIndexed { idx, ringColor ->
                        val path = Path()
                        val steps = 72
                        val freq = 3 + idx
                        val phaseOffset = phase + idx * 1.1f
                        val ringRadius = baseR + (idx * 8.dp.toPx()) + (orbAmplitude * 14.dp.toPx())
                        for (i in 0..steps) {
                            val angle = (i.toFloat() / steps) * (2f * PI.toFloat())
                            val ripple = sin(angle * freq + phaseOffset) * (5.dp.toPx() * orbAmplitude) +
                                cos(angle * (freq - 1) - phaseOffset) * (3.dp.toPx() * orbAmplitude)
                            val r = ringRadius + ripple
                            val x = center.x + r * cos(angle)
                            val y = center.y + r * sin(angle)
                            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                        }
                        path.close()
                        drawPath(
                            path = path,
                            color = ringColor.copy(alpha = 0.72f),
                            style = Stroke(width = 2.4.dp.toPx())
                        )
                    }

                    // Orbiting luminous nodes when animations enabled
                    if (animationsEnabled) {
                        val particleColors = listOf(CyanPulse, RoseGold, ElectricViolet, CyanPulse)
                        particleColors.forEachIndexed { idx, color ->
                            val a = phase + idx * (PI.toFloat() / 2f)
                            val pr = baseR + 28.dp.toPx() + sin(phase * 2f + idx) * 6.dp.toPx()
                            drawCircle(
                                color = color.copy(alpha = 0.85f),
                                radius = 3.5.dp.toPx(),
                                center = Offset(center.x + pr * cos(a), center.y + pr * sin(a))
                            )
                        }
                    }
                }

                CharacterPortraitVisual(
                    profile = currentVoiceProfile,
                    compact = true,
                    modifier = Modifier
                        .size(138.dp)
                        .scale(if (animationsEnabled && (isListening || isSpeaking)) breathScale else 1f)
                        .graphicsLayer {
                            rotationY = if (animationsEnabled) sin(phase) * 9f else 0f
                            cameraDistance = 14f * density
                        }
                        .clip(CircleShape)
                        .border(
                            width = 2.5.dp,
                            brush = Brush.linearGradient(listOf(Color(currentVoiceProfile.accentHex), RoseGold, CyanPulse)),
                            shape = CircleShape
                        )
                )
            }

            if (isThinking) {
                AuroraStatusPill(
                    label = "${currentVoiceProfile.displayName} Planning…",
                    mode = AuroraPillMode.PLANNING
                )
                Spacer(modifier = Modifier.height(6.dp))
            } else if (isListening) {
                AuroraStatusPill(
                    label = "${currentVoiceProfile.displayName} Listening…",
                    mode = AuroraPillMode.THINKING
                )
                Spacer(modifier = Modifier.height(6.dp))
            }

            Text(
                text = when {
                    isListening -> "Speak freely in Urdu or English"
                    isThinking -> "Crafting realistic reply…"
                    isSpeaking -> "${currentVoiceProfile.displayName} is speaking…"
                    isMicMuted -> "Mic paused • Tap orb to talk"
                    else -> "Say e.g. “Mujhe Javeria ya Zain chahiye”"
                },
                style = MaterialTheme.typography.titleMedium,
                color = if (isListening) RoseGold else CyanPulse,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )

            if (!lastStatusHint.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = lastStatusHint.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Hybrid Siri-Style Live Text + Voice Transcript Card
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp)
                ) {
                    if (partialTranscript.isNotBlank()) {
                        Surface(
                            color = RoseGold.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "You: “$partialTranscript”",
                                style = MaterialTheme.typography.bodyLarge,
                                color = RoseGold,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    } else if (!lastUserMsg.isNullOrBlank()) {
                        Text(
                            text = "You: $lastUserMsg",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (!lastAnayaMsg.isNullOrBlank()) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, CyanPulse.copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "${currentVoiceProfile.displayName} (${currentVoiceProfile.originTag})",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CyanPulse
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = lastAnayaMsg,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    } else {
                        Text(
                            text = if (voiceLanguage.startsWith("ur")) {
                                "ہاں جان! میں ${currentVoiceProfile.urduName} بول رہی ہوں — کسی بھی لڑکی کا نام لیں جیسے ”مجھے جویریہ چاہیے“ یا دل کھول کر بات کریں۔"
                            } else {
                                "Hey jaan, I'm ${currentVoiceProfile.displayName} — talk freely or say e.g. “Mujhe Javeria chahiye” to switch voices anytime."
                            },
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Optional "Type to Siri/Anaya" Hybrid Input Bar
            AnimatedVisibility(visible = showTypeBar) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, CyanPulse.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        OutlinedTextField(
                            value = typedText,
                            onValueChange = { typedText = it },
                            placeholder = { Text(stringResource(R.string.type_to_anaya)) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color.Transparent,
                                unfocusedBorderColor = Color.Transparent
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("call_type_input")
                        )
                        IconButton(
                            onClick = {
                                val msg = typedText.trim()
                                if (msg.isNotEmpty()) {
                                    typedText = ""
                                    voiceManager.stopListening()
                                    submitCallTurn(msg)
                                }
                            },
                            enabled = typedText.isNotBlank() && !isThinking,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(CyanPulse)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = "Send in call",
                                tint = ObsidianBase
                            )
                        }
                    }
                }
            }

            // Mid-call Action Banner when Anaya triggers an app/post/code action
            AnimatedVisibility(visible = latestChatAction != null) {
                latestChatAction?.let { action ->
                    Surface(
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, CyanPulse.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Button(
                                onClick = { executeCallAction(action) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CyanPulse,
                                    contentColor = ObsidianBase
                                )
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(action.label.ifBlank { "Run Action" }, fontWeight = FontWeight.Bold)
                            }
                            IconButton(onClick = { viewModel.clearLatestChatAction() }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Dismiss call action",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Siri / Phone Call Control Dock
            Row(
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                CallControlCircle(
                    icon = if (isMicMuted) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                    label = if (isMicMuted) "Unmute" else "Mute",
                    active = !isMicMuted,
                    onClick = {
                        isMicMuted = !isMicMuted
                        if (isMicMuted) {
                            voiceManager.stopListening()
                        } else {
                            triggerListenNow()
                        }
                    }
                )

                CallControlCircle(
                    icon = if (isSpeakerMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                    label = if (isSpeakerMuted) "Muted" else "Speaker",
                    active = !isSpeakerMuted,
                    onClick = {
                        isSpeakerMuted = !isSpeakerMuted
                        if (isSpeakerMuted) voiceManager.stopSpeaking()
                    }
                )

                // Central Siri-style Speak / Interrupt Orb Button
                Surface(
                    onClick = {
                        isMicMuted = false
                        triggerListenNow()
                    },
                    shape = CircleShape,
                    color = if (isListening) RoseGold else CyanPulse,
                    modifier = Modifier
                        .size(68.dp)
                        .testTag("call_orb_mic_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Mic,
                            contentDescription = "Tap to speak",
                            tint = ObsidianBase,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }

                CallControlCircle(
                    icon = Icons.Rounded.Keyboard,
                    label = "Type",
                    active = showTypeBar,
                    onClick = { showTypeBar = !showTypeBar }
                )

                Surface(
                    onClick = {
                        voiceManager.stopListening()
                        voiceManager.stopSpeaking()
                        onEndCall()
                    },
                    shape = CircleShape,
                    color = CoralError,
                    modifier = Modifier
                        .size(56.dp)
                        .testTag("end_call_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.CallEnd,
                            contentDescription = stringResource(R.string.end_call),
                            tint = ObsidianBase,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CallControlCircle(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            onClick = onClick,
            shape = CircleShape,
            color = if (active) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.size(48.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (active) CyanPulse else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
