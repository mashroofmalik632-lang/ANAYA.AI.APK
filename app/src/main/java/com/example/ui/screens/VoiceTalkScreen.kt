package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.GirlVoiceProfile
import com.example.model.MessageSender
import com.example.model.VoiceGender
import com.example.model.safeEnum
import com.example.ui.components.AuroraPillMode
import com.example.ui.components.AuroraStatusPill
import com.example.ui.components.CharacterPortraitVisual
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
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun VoiceTalkScreen(
    viewModel: AnayaViewModel,
    voiceManager: VoiceManager,
    onOpenFullCall: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val messagesState by viewModel.messagesState.collectAsStateWithLifecycle()
    val chatAiState by viewModel.chatAiState.collectAsStateWithLifecycle()
    val listenState by voiceManager.listenState.collectAsStateWithLifecycle()
    val rmsLevel by voiceManager.rmsLevel.collectAsStateWithLifecycle()
    val isSpeaking by voiceManager.isSpeaking.collectAsStateWithLifecycle()
    val partialTranscript by voiceManager.partialTranscript.collectAsStateWithLifecycle()
    val activeVoiceEngine by voiceManager.activeVoiceEngine.collectAsStateWithLifecycle()

    val profile = (profileState as? StreamUiState.Success)?.data
    val activeVoice = safeEnum(profile?.voiceProfile, GirlVoiceProfile.KAVYA)
    val voiceLanguage = profile?.voiceLanguage ?: "ur-PK"
    val voicePitch = (profile?.voicePitch ?: activeVoice.defaultPitch.toDouble()).toFloat()
    val voiceRate = (profile?.voiceRate ?: activeVoice.defaultRate.toDouble()).toFloat()
    val activeElevenVoiceId = profile?.activeElevenVoiceId?.takeIf { it.isNotBlank() }
    val animationsEnabled = profile?.animationsEnabled ?: true
    val hapticsEnabled = profile?.hapticsEnabled ?: true

    var continuousTalk by remember { mutableStateOf(true) }
    var isSpeakerMuted by remember { mutableStateOf(false) }
    var showTypeInput by remember { mutableStateOf(false) }
    var typedInput by remember { mutableStateOf("") }

    val isListening = listenState is VoiceListenState.Listening
    val isThinking = chatAiState is AiGenerationState.Thinking
    val accent = Color(activeVoice.accentHex)

    val latestContinuousTalk by rememberUpdatedState(continuousTalk)
    val latestSpeakerMuted by rememberUpdatedState(isSpeakerMuted)
    val latestVoiceLanguage by rememberUpdatedState(voiceLanguage)

    val triggerVoiceTurn: (String) -> Unit = remember {
        fun dispatch(spoken: String) {
            viewModel.sendChatMessage(spoken) { reply, pitch, rate, lang, vp, overrideId ->
                if (!latestSpeakerMuted) {
                    val onReplyDone: () -> Unit = {
                        if (latestContinuousTalk) {
                            voiceManager.startListening(
                                localeTag = latestVoiceLanguage.ifBlank { lang },
                                onError = { err -> onShowMessage(err) },
                                onFinalResult = { nextSpoken ->
                                    dispatch(nextSpoken)
                                }
                            )
                        }
                    }
                    if (vp == GirlVoiceProfile.KAVYA && overrideId.isNullOrBlank() &&
                        (reply == vp.switchAckUrdu || reply == vp.switchAckRoman)
                    ) {
                        voiceManager.playGirlIntroSample(vp, lang, overrideId, reply, onReplyDone)
                    } else {
                        voiceManager.speak(
                            text = reply,
                            pitch = pitch,
                            rate = rate,
                            languageCode = lang,
                            voiceProfile = vp,
                            overrideElevenVoiceId = overrideId,
                            onFinished = onReplyDone
                        )
                    }
                }
            }
        }
        ::dispatch
    }

    val beginListening: () -> Unit = {
        if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        voiceManager.stopSpeaking()
        voiceManager.startListening(
            localeTag = voiceLanguage,
            onError = { err -> onShowMessage(err) },
            onFinalResult = { spoken -> triggerVoiceTurn(spoken) }
        )
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            beginListening()
        } else {
            onShowMessage("Microphone permission is required for Voice Talk.")
        }
    }

    val toggleMic: () -> Unit = {
        if (isListening) {
            voiceManager.stopListening()
        } else {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
            if (granted) {
                beginListening()
            } else {
                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            voiceManager.stopListening()
        }
    }

    val messages = (messagesState as? StreamUiState.Success)?.data.orEmpty()
    val latestUserText = messages.lastOrNull { it.sender == MessageSender.USER.name }?.text
    val latestAiText = when (val ai = chatAiState) {
        is AiGenerationState.Streaming -> ai.text.replace(Regex("\\[\\[ACTION:[^\\]]*\\]?\\]?"), "").trim()
        else -> messages.lastOrNull { it.sender == MessageSender.ANAYA.name }?.text
    }

    val visibleVoices = remember(activeVoice.gender) {
        if (activeVoice.gender == VoiceGender.FEMALE) GirlVoiceProfile.girls() else GirlVoiceProfile.boys()
    }

    val backdropTop by animateColorAsState(
        targetValue = if (activeVoice.gender == VoiceGender.FEMALE) {
            accent.copy(alpha = 0.14f)
        } else {
            accent.copy(alpha = 0.16f)
        },
        animationSpec = tween(420),
        label = "talk_bg"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        backdropTop,
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header + Girls / Boys Mode Switcher
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (activeVoice.gender == VoiceGender.FEMALE) {
                        "Voice Talk • Girls Studio"
                    } else {
                        "Voice Talk • Boys Studio"
                    },
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "${activeVoice.displayName} (${activeVoice.urduName}) • $activeVoiceEngine",
                    style = MaterialTheme.typography.labelMedium,
                    color = accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Surface(
                onClick = onOpenFullCall,
                shape = RoundedCornerShape(50),
                color = accent.copy(alpha = 0.18f),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
                modifier = Modifier.testTag("voice_talk_full_call_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Icon(Icons.Rounded.Call, contentDescription = "Full screen call", tint = accent, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Live Call", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = accent)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Dedicated Girls Talk vs Boys Talk Mode Toggle
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            val isGirlMode = activeVoice.gender == VoiceGender.FEMALE
            Surface(
                onClick = {
                    if (!isGirlMode) {
                        if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        viewModel.selectGirlVoice(GirlVoiceProfile.KAVYA) { ack, _, _, lang, vp, override ->
                            if (!isSpeakerMuted) voiceManager.playGirlIntroSample(vp, lang, override, ack)
                        }
                    }
                },
                shape = RoundedCornerShape(16.dp),
                color = if (isGirlMode) RoseGold.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.2.dp, if (isGirlMode) RoseGold else MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("voice_talk_girls_mode")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(horizontal = 10.dp)
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = RoseGold, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "♀ Girls Talk (${GirlVoiceProfile.girls().size})",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (isGirlMode) RoseGold else MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Surface(
                onClick = {
                    if (isGirlMode) {
                        if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        viewModel.selectGirlVoice(GirlVoiceProfile.ZAIN) { ack, _, _, lang, vp, override ->
                            if (!isSpeakerMuted) voiceManager.playGirlIntroSample(vp, lang, override, ack)
                        }
                    }
                },
                shape = RoundedCornerShape(16.dp),
                color = if (!isGirlMode) CyanPulse.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.2.dp, if (!isGirlMode) CyanPulse else MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("voice_talk_boys_mode")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(horizontal = 10.dp)
                ) {
                    Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = CyanPulse, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "♂ Boys Talk (${GirlVoiceProfile.boys().size})",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (!isGirlMode) CyanPulse else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Avatar Portrait Selector Strip for Active Gender
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
        ) {
            visibleVoices.forEach { character ->
                val isSelected = character == activeVoice
                val charAccent = Color(character.accentHex)
                Surface(
                    onClick = {
                        if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        voiceManager.stopListening()
                        viewModel.selectGirlVoice(character) { ack, _, _, lang, vp, override ->
                            if (!isSpeakerMuted) {
                                voiceManager.playGirlIntroSample(vp, lang, override, ack)
                            }
                        }
                    },
                    shape = RoundedCornerShape(18.dp),
                    color = if (isSelected) charAccent.copy(alpha = 0.20f) else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, if (isSelected) charAccent else MaterialTheme.colorScheme.outline),
                    modifier = Modifier.testTag("voice_talk_char_${character.name.lowercase()}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                    ) {
                        CharacterPortraitVisual(
                            profile = character,
                            compact = true,
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .border(1.5.dp, charAccent, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = character.displayName,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) charAccent else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = character.urduName,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Bespoke Per-Character Animated Voice Stage
        CharacterVoiceStageAnimation(
            profile = activeVoice,
            isListening = isListening,
            isSpeaking = isSpeaking,
            isThinking = isThinking,
            rmsLevel = rmsLevel,
            animationsEnabled = animationsEnabled,
            onTapOrb = toggleMic
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Active Character Mode & Status Pill
        when {
            isThinking -> {
                AuroraStatusPill(
                    label = "${activeVoice.displayName} Thinking…",
                    mode = AuroraPillMode.THINKING
                )
            }
            isListening -> {
                AuroraStatusPill(
                    label = "${activeVoice.displayName} Listening…",
                    mode = AuroraPillMode.PLANNING
                )
            }
            isSpeaking -> {
                AuroraStatusPill(
                    label = "${activeVoice.displayName} Speaking…",
                    mode = AuroraPillMode.BUILDING
                )
            }
            else -> {
                Surface(
                    color = accent.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = "${activeVoice.animationSignatureLabel()} • Tap Orb to Talk",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Language, Auto-Continue & Mute Row
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                FilterChip(
                    selected = voiceLanguage.startsWith("ur"),
                    onClick = {
                        val nextLang = if (voiceLanguage.startsWith("ur")) "en-US" else "ur-PK"
                        viewModel.updateVoiceSettings(true, voicePitch.toDouble(), voiceRate.toDouble(), nextLang)
                    },
                    label = { Text(if (voiceLanguage.startsWith("ur")) "اردو / Hindi" else "English US") }
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Auto Loop", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.width(6.dp))
                    Switch(checked = continuousTalk, onCheckedChange = { continuousTalk = it })
                }

                IconButton(
                    onClick = {
                        isSpeakerMuted = !isSpeakerMuted
                        if (isSpeakerMuted) voiceManager.stopSpeaking()
                    }
                ) {
                    Icon(
                        imageVector = if (isSpeakerMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "Mute voice output",
                        tint = if (isSpeakerMuted) MaterialTheme.colorScheme.onSurfaceVariant else accent
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Primary Talk / Interrupt / Type Controls
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedButton(
                onClick = { showTypeInput = !showTypeInput },
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                modifier = Modifier.height(52.dp)
            ) {
                Icon(Icons.Rounded.Keyboard, contentDescription = "Type message", modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Type")
            }

            Surface(
                onClick = toggleMic,
                shape = RoundedCornerShape(18.dp),
                color = if (isListening) RoseGold else accent,
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .testTag("voice_talk_mic_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(horizontal = 14.dp)
                ) {
                    Icon(
                        imageVector = if (isListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                        contentDescription = if (isListening) "Stop listening" else "Talk now",
                        tint = ObsidianBase,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isListening) "Stop Mic" else "Talk to ${activeVoice.displayName}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = ObsidianBase
                    )
                }
            }

            if (isSpeaking) {
                OutlinedButton(
                    onClick = { voiceManager.stopSpeaking() },
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                    modifier = Modifier.height(52.dp)
                ) {
                    Icon(Icons.Rounded.Stop, contentDescription = "Stop speaking", tint = RoseGold, modifier = Modifier.size(18.dp))
                }
            }
        }

        AnimatedVisibility(visible = showTypeInput) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    OutlinedTextField(
                        value = typedInput,
                        onValueChange = { typedInput = it },
                        placeholder = { Text("Ask ${activeVoice.displayName} anything…") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = {
                            val clean = typedInput.trim()
                            if (clean.isNotEmpty()) {
                                typedInput = ""
                                triggerVoiceTurn(clean)
                            }
                        },
                        enabled = typedInput.isNotBlank() && !isThinking,
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(accent)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send", tint = ObsidianBase)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Live Dialogue Output Card
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.RecordVoiceOver, contentDescription = null, tint = accent, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${activeVoice.displayName} • ${activeVoice.dressTitle}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = accent
                    )
                }

                if (partialTranscript.isNotBlank()) {
                    Text(
                        text = "You: “$partialTranscript”",
                        style = MaterialTheme.typography.bodyMedium,
                        color = RoseGold
                    )
                } else if (!latestUserText.isNullOrBlank()) {
                    Text(
                        text = "You: $latestUserText",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = latestAiText ?: if (voiceLanguage.startsWith("ur")) {
                        activeVoice.switchAckUrdu
                    } else {
                        activeVoice.switchAckRoman
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

private fun GirlVoiceProfile.animationSignatureLabel(): String = when (this) {
    GirlVoiceProfile.ANAYA -> "Prism Silk Constellation"
    GirlVoiceProfile.KAVYA -> "Rose-Gold Lotus Bloom"
    GirlVoiceProfile.JAVERIA -> "Emerald Silk Spirals"
    GirlVoiceProfile.ZOYA -> "Violet Starburst Crown"
    GirlVoiceProfile.MAHIRA -> "Champagne Pearl Aura"
    GirlVoiceProfile.SANA -> "Sapphire Infinity Ribbons"
    GirlVoiceProfile.AYESHA -> "Ruby Velvet Eclipse"
    GirlVoiceProfile.NOOR -> "Moonlight Aurora Halo"
    GirlVoiceProfile.RIDA -> "Coral Equalizer Petals"
    GirlVoiceProfile.ZAIN -> "Cyberpunk Hex Radar"
    GirlVoiceProfile.AARAV -> "Indigo Harmonic Towers"
    GirlVoiceProfile.HAMZA -> "Emerald Tactical Turbine"
    GirlVoiceProfile.KABIR -> "Amber Matrix Gyroscope"
    GirlVoiceProfile.DANYAL -> "Titanium Jarvis HUD"
}

@Composable
private fun CharacterVoiceStageAnimation(
    profile: GirlVoiceProfile,
    isListening: Boolean,
    isSpeaking: Boolean,
    isThinking: Boolean,
    rmsLevel: Float,
    animationsEnabled: Boolean,
    onTapOrb: () -> Unit
) {
    val accent = Color(profile.accentHex)
    val secondary = if (profile.gender == VoiceGender.FEMALE) RoseGold else CyanPulse
    val transition = rememberInfiniteTransition(label = "voice_stage_${profile.name}")

    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "stage_phase"
    )
    val spinDeg by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "stage_spin"
    )
    val breath by transition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1150, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "stage_breath"
    )

    val energy = if (!animationsEnabled) {
        0.15f
    } else when {
        isListening -> (0.48f + rmsLevel * 0.52f).coerceIn(0.35f, 1.0f)
        isSpeaking -> (0.45f + 0.45f * abs(sin(phase * 2.2f))).coerceIn(0.35f, 1.0f)
        isThinking -> 0.42f
        else -> 0.22f
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(286.dp)
            .clickable(onClick = onTapOrb)
            .testTag("voice_talk_stage_orb")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val baseR = size.minDimension * 0.30f

            // Ambient backdrop aura tuned per gender & character accent
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        accent.copy(alpha = 0.30f * energy + 0.14f),
                        secondary.copy(alpha = 0.16f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = size.minDimension * 0.50f
                ),
                radius = size.minDimension * 0.50f,
                center = center
            )

            if (animationsEnabled) {
                when (profile) {
                    GirlVoiceProfile.ANAYA -> drawAnayaConstellation(center, baseR, phase, spinDeg, energy, accent)
                    GirlVoiceProfile.KAVYA -> drawKavyaLotusBloom(center, baseR, phase, spinDeg, energy, accent)
                    GirlVoiceProfile.JAVERIA -> drawJaveriaSilkSpirals(center, baseR, phase, spinDeg, energy, accent)
                    GirlVoiceProfile.ZOYA -> drawZoyaStarburst(center, baseR, phase, spinDeg, energy, accent)
                    GirlVoiceProfile.MAHIRA -> drawMahiraPearlAura(center, baseR, phase, spinDeg, energy, accent)
                    GirlVoiceProfile.SANA -> drawSanaInfinityRibbons(center, baseR, phase, spinDeg, energy, accent)
                    GirlVoiceProfile.AYESHA -> drawAyeshaVelvetEclipse(center, baseR, phase, spinDeg, energy, accent)
                    GirlVoiceProfile.NOOR -> drawNoorMoonAurora(center, baseR, phase, spinDeg, energy, accent)
                    GirlVoiceProfile.RIDA -> drawRidaCoralPetals(center, baseR, phase, spinDeg, energy, accent)
                    GirlVoiceProfile.ZAIN -> drawZainHexRadar(center, baseR, phase, spinDeg, energy, accent)
                    GirlVoiceProfile.AARAV -> drawAaravHarmonicTowers(center, baseR, phase, spinDeg, energy, accent)
                    GirlVoiceProfile.HAMZA -> drawHamzaTacticalTurbine(center, baseR, phase, spinDeg, energy, accent)
                    GirlVoiceProfile.KABIR -> drawKabirMatrixGyro(center, baseR, phase, spinDeg, energy, accent)
                    GirlVoiceProfile.DANYAL -> drawDanyalJarvisHud(center, baseR, phase, spinDeg, energy, accent)
                }
            }
        }

        // Floating 3D Character Portrait Core
        CharacterPortraitVisual(
            profile = profile,
            compact = true,
            modifier = Modifier
                .size(154.dp)
                .scale(if (animationsEnabled && (isListening || isSpeaking)) breath else 1f)
                .graphicsLayer {
                    rotationY = if (animationsEnabled) {
                        if (profile.gender == VoiceGender.FEMALE) sin(phase) * 11f else cos(phase) * 9f
                    } else 0f
                    rotationX = if (animationsEnabled && (isSpeaking || isListening)) sin(phase * 1.5f) * 4f else 0f
                    cameraDistance = 14f * density
                }
                .clip(CircleShape)
                .border(
                    width = 3.dp,
                    brush = Brush.sweepGradient(listOf(accent, secondary, ElectricViolet, accent)),
                    shape = CircleShape
                )
        )
    }
}

// --- 9 UNIQUE GIRLS ANIMATIONS ---

private fun DrawScope.drawAnayaConstellation(
    center: Offset, baseR: Float, phase: Float, spinDeg: Float, energy: Float, accent: Color
) {
    repeat(2) { idx ->
        val path = Path()
        val steps = 72
        for (i in 0..steps) {
            val a = (i.toFloat() / steps) * 2f * PI.toFloat()
            val r = baseR + (14 + idx * 12).dp.toPx() + sin(a * (4 + idx) + phase * (idx + 1)) * (7.dp.toPx() * energy)
            val x = center.x + r * cos(a)
            val y = center.y + r * sin(a)
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        drawPath(path, color = (if (idx == 0) accent else RoseGold).copy(alpha = 0.72f), style = Stroke(2.4.dp.toPx()))
    }
    for (i in 0 until 8) {
        val a = Math.toRadians((spinDeg + i * 45f).toDouble()).toFloat()
        val r = baseR + 36.dp.toPx() + sin(phase * 2f + i) * 5.dp.toPx()
        drawCircle(
            color = if (i % 2 == 0) accent else RoseGold,
            radius = (2.5f + energy * 2.2f).dp.toPx(),
            center = Offset(center.x + r * cos(a), center.y + r * sin(a))
        )
    }
}

private fun DrawScope.drawKavyaLotusBloom(
    center: Offset, baseR: Float, phase: Float, spinDeg: Float, energy: Float, accent: Color
) {
    rotate(spinDeg * 0.45f, pivot = center) {
        val petals = 12
        for (i in 0 until petals) {
            val angle = i * (2f * PI.toFloat() / petals)
            val tipR = baseR + 26.dp.toPx() + (16.dp.toPx() * energy) * abs(sin(phase + i * 0.5f))
            val sideSpread = 0.24f
            val path = Path().apply {
                moveTo(center.x + baseR * cos(angle - sideSpread), center.y + baseR * sin(angle - sideSpread))
                quadraticBezierTo(
                    center.x + tipR * cos(angle),
                    center.y + tipR * sin(angle),
                    center.x + baseR * cos(angle + sideSpread),
                    center.y + baseR * sin(angle + sideSpread)
                )
            }
            drawPath(
                path = path,
                color = (if (i % 2 == 0) accent else Color(0xFFFFB27D)).copy(alpha = 0.65f),
                style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
            )
        }
    }
    drawCircle(
        color = accent.copy(alpha = 0.42f),
        radius = baseR + 14.dp.toPx() * energy,
        center = center,
        style = Stroke(1.6.dp.toPx())
    )
}

private fun DrawScope.drawJaveriaSilkSpirals(
    center: Offset, baseR: Float, phase: Float, spinDeg: Float, energy: Float, accent: Color
) {
    rotate(spinDeg * 0.8f, pivot = center) {
        repeat(3) { arm ->
            val path = Path()
            val startA = arm * (2f * PI.toFloat() / 3f)
            for (s in 0..36) {
                val t = s / 36f
                val a = startA + t * PI.toFloat() * 1.15f + phase * 0.4f
                val r = baseR + (t * 36.dp.toPx()) + sin(t * 6f + phase) * 5.dp.toPx() * energy
                val p = Offset(center.x + r * cos(a), center.y + r * sin(a))
                if (s == 0) path.moveTo(p.x, p.y) else path.lineTo(p.x, p.y)
            }
            drawPath(
                path = path,
                brush = Brush.linearGradient(listOf(accent, RoseGold)),
                style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
            )
        }
    }
}

private fun DrawScope.drawZoyaStarburst(
    center: Offset, baseR: Float, phase: Float, spinDeg: Float, energy: Float, accent: Color
) {
    val rays = 18
    for (i in 0 until rays) {
        val a = Math.toRadians((spinDeg + i * (360f / rays)).toDouble()).toFloat()
        val len = baseR + 10.dp.toPx() + (28.dp.toPx() * energy) * ((sin(phase * 2f + i * 0.8f) + 1f) / 2f)
        drawLine(
            color = if (i % 2 == 0) accent else RoseGold,
            start = Offset(center.x + baseR * cos(a), center.y + baseR * sin(a)),
            end = Offset(center.x + len * cos(a), center.y + len * sin(a)),
            strokeWidth = 3.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
    drawCircle(
        color = accent.copy(alpha = 0.5f),
        radius = baseR + 22.dp.toPx() * energy,
        center = center,
        style = Stroke(1.8.dp.toPx())
    )
}

private fun DrawScope.drawMahiraPearlAura(
    center: Offset, baseR: Float, phase: Float, spinDeg: Float, energy: Float, accent: Color
) {
    for (ring in 0..2) {
        val r = baseR + (10 + ring * 13).dp.toPx() + sin(phase + ring) * 4.dp.toPx() * energy
        drawCircle(
            color = (if (ring % 2 == 0) accent else Color.White).copy(alpha = 0.45f - ring * 0.1f),
            radius = r,
            center = center,
            style = Stroke(1.8.dp.toPx())
        )
        val count = 6 + ring * 3
        for (j in 0 until count) {
            val a = Math.toRadians((spinDeg * (if (ring % 2 == 0) 1f else -0.7f) + j * (360f / count)).toDouble()).toFloat()
            drawCircle(
                color = if (j % 2 == 0) Color.White else accent,
                radius = (2.8f + energy * 1.4f).dp.toPx(),
                center = Offset(center.x + r * cos(a), center.y + r * sin(a))
            )
        }
    }
}

private fun DrawScope.drawSanaInfinityRibbons(
    center: Offset, baseR: Float, phase: Float, spinDeg: Float, energy: Float, accent: Color
) {
    rotate(spinDeg * 0.5f, pivot = center) {
        repeat(2) { idx ->
            val path = Path()
            val tilt = idx * (PI.toFloat() / 2f)
            val steps = 80
            for (i in 0..steps) {
                val t = (i.toFloat() / steps) * 2f * PI.toFloat()
                val rx = baseR + 34.dp.toPx() * energy
                val ry = baseR * 0.62f + 14.dp.toPx() * abs(sin(phase + t))
                val x0 = rx * cos(t)
                val y0 = ry * sin(2f * t + phase) * 0.45f + baseR * 0.88f * sin(t)
                val x = center.x + x0 * cos(tilt) - y0 * sin(tilt)
                val y = center.y + x0 * sin(tilt) + y0 * cos(tilt)
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
            drawPath(
                path = path,
                color = (if (idx == 0) accent else CyanPulse).copy(alpha = 0.72f),
                style = Stroke(2.3.dp.toPx())
            )
        }
    }
}

private fun DrawScope.drawAyeshaVelvetEclipse(
    center: Offset, baseR: Float, phase: Float, spinDeg: Float, energy: Float, accent: Color
) {
    rotate(spinDeg, pivot = center) {
        val r1 = baseR + 18.dp.toPx() + 8.dp.toPx() * energy
        drawArc(
            brush = Brush.sweepGradient(listOf(accent, RoseGold, Color.Transparent, accent)),
            startAngle = 0f,
            sweepAngle = 250f,
            useCenter = false,
            topLeft = Offset(center.x - r1, center.y - r1),
            size = Size(r1 * 2f, r1 * 2f),
            style = Stroke(4.dp.toPx(), cap = StrokeCap.Round)
        )
    }
    rotate(-spinDeg * 0.7f, pivot = center) {
        val r2 = baseR + 30.dp.toPx()
        drawArc(
            color = RoseGold.copy(alpha = 0.75f),
            startAngle = 30f,
            sweepAngle = 140f + 60f * energy,
            useCenter = false,
            topLeft = Offset(center.x - r2, center.y - r2),
            size = Size(r2 * 2f, r2 * 2f),
            style = Stroke(2.2.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

private fun DrawScope.drawNoorMoonAurora(
    center: Offset, baseR: Float, phase: Float, spinDeg: Float, energy: Float, accent: Color
) {
    repeat(3) { layer ->
        val r = baseR + (12 + layer * 10).dp.toPx() + 6.dp.toPx() * sin(phase + layer * 0.9f) * energy
        drawCircle(
            brush = Brush.sweepGradient(
                listOf(accent.copy(alpha = 0.75f), CyanPulse.copy(alpha = 0.35f), accent.copy(alpha = 0.75f))
            ),
            radius = r,
            center = center,
            style = Stroke((2.6f - layer * 0.5f).dp.toPx())
        )
    }
    val moonAngle = Math.toRadians(spinDeg.toDouble()).toFloat()
    val orbit = baseR + 34.dp.toPx()
    drawCircle(
        color = Color.White,
        radius = (4f + energy * 2f).dp.toPx(),
        center = Offset(center.x + orbit * cos(moonAngle), center.y + orbit * sin(moonAngle))
    )
}

private fun DrawScope.drawRidaCoralPetals(
    center: Offset, baseR: Float, phase: Float, spinDeg: Float, energy: Float, accent: Color
) {
    val lobes = 24
    for (i in 0 until lobes) {
        val a = Math.toRadians((spinDeg * 0.6f + i * (360f / lobes)).toDouble()).toFloat()
        val wave = (sin(phase * 3f + i * 0.9f) + 1f) / 2f
        val rStart = baseR + 6.dp.toPx()
        val rEnd = rStart + (12f + 22f * energy * wave).dp.toPx()
        drawLine(
            color = if (i % 3 == 0) RoseGold else accent,
            start = Offset(center.x + rStart * cos(a), center.y + rStart * sin(a)),
            end = Offset(center.x + rEnd * cos(a), center.y + rEnd * sin(a)),
            strokeWidth = 4.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

// --- 5 UNIQUE BOYS ANIMATIONS ---

private fun DrawScope.drawZainHexRadar(
    center: Offset, baseR: Float, phase: Float, spinDeg: Float, energy: Float, accent: Color
) {
    repeat(2) { ring ->
        val rot = if (ring == 0) spinDeg * 0.6f else -spinDeg * 0.9f
        val r = baseR + (16 + ring * 16).dp.toPx() + (8.dp.toPx() * energy)
        rotate(rot, pivot = center) {
            val hex = Path()
            for (v in 0..5) {
                val a = (v * 60f) * (PI.toFloat() / 180f)
                val x = center.x + r * cos(a)
                val y = center.y + r * sin(a)
                if (v == 0) hex.moveTo(x, y) else hex.lineTo(x, y)
            }
            hex.close()
            drawPath(
                path = hex,
                color = (if (ring == 0) accent else CyanPulse).copy(alpha = 0.78f),
                style = Stroke(width = 2.4.dp.toPx())
            )
        }
    }
    // Sweeping sonar line
    val sweepA = Math.toRadians((spinDeg * 2f).toDouble()).toFloat()
    val endR = baseR + 36.dp.toPx()
    drawLine(
        color = accent,
        start = center,
        end = Offset(center.x + endR * cos(sweepA), center.y + endR * sin(sweepA)),
        strokeWidth = 2.dp.toPx()
    )
}

private fun DrawScope.drawAaravHarmonicTowers(
    center: Offset, baseR: Float, phase: Float, spinDeg: Float, energy: Float, accent: Color
) {
    val bars = 36
    for (i in 0 until bars) {
        val a = Math.toRadians((i * (360f / bars) + spinDeg * 0.25f).toDouble()).toFloat()
        val spike = abs(sin(phase * 2.5f + i * 0.45f))
        val h = (6f + 26f * energy * spike).dp.toPx()
        val r0 = baseR + 8.dp.toPx()
        drawLine(
            color = if (i % 2 == 0) accent else Color(0xFF93C5FD),
            start = Offset(center.x + r0 * cos(a), center.y + r0 * sin(a)),
            end = Offset(center.x + (r0 + h) * cos(a), center.y + (r0 + h) * sin(a)),
            strokeWidth = 3.2.dp.toPx(),
            cap = StrokeCap.Butt
        )
    }
}

private fun DrawScope.drawHamzaTacticalTurbine(
    center: Offset, baseR: Float, phase: Float, spinDeg: Float, energy: Float, accent: Color
) {
    val blades = 6
    val rInner = baseR + 12.dp.toPx()
    val rOuter = baseR + 30.dp.toPx() + 8.dp.toPx() * energy
    rotate(spinDeg * 1.1f, pivot = center) {
        for (i in 0 until blades) {
            val startDeg = i * 60f
            drawArc(
                color = accent,
                startAngle = startDeg,
                sweepAngle = 38f,
                useCenter = false,
                topLeft = Offset(center.x - rInner, center.y - rInner),
                size = Size(rInner * 2f, rInner * 2f),
                style = Stroke(4.5.dp.toPx(), cap = StrokeCap.Butt)
            )
        }
    }
    rotate(-spinDeg * 0.8f, pivot = center) {
        for (i in 0 until blades) {
            val startDeg = i * 60f + 15f
            drawArc(
                color = CyanPulse.copy(alpha = 0.72f),
                startAngle = startDeg,
                sweepAngle = 28f,
                useCenter = false,
                topLeft = Offset(center.x - rOuter, center.y - rOuter),
                size = Size(rOuter * 2f, rOuter * 2f),
                style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Butt)
            )
        }
    }
}

private fun DrawScope.drawKabirMatrixGyro(
    center: Offset, baseR: Float, phase: Float, spinDeg: Float, energy: Float, accent: Color
) {
    repeat(3) { idx ->
        rotate(spinDeg * (if (idx % 2 == 0) 0.9f else -1.1f) + idx * 55f, pivot = center) {
            val rx = baseR + 32.dp.toPx() + energy * 6.dp.toPx()
            val ry = baseR + 10.dp.toPx()
            drawOval(
                color = (if (idx == 0) accent else CyanPulse).copy(alpha = 0.75f),
                topLeft = Offset(center.x - rx, center.y - ry),
                size = Size(rx * 2f, ry * 2f),
                style = Stroke(2.dp.toPx())
            )
            val nodeA = phase * (idx + 1)
            drawCircle(
                color = accent,
                radius = 4.dp.toPx(),
                center = Offset(center.x + rx * cos(nodeA), center.y + ry * sin(nodeA))
            )
        }
    }
}

private fun DrawScope.drawDanyalJarvisHud(
    center: Offset, baseR: Float, phase: Float, spinDeg: Float, energy: Float, accent: Color
) {
    val r1 = baseR + 14.dp.toPx()
    val r2 = baseR + 28.dp.toPx() + 8.dp.toPx() * energy
    // Precision reticle ticks
    for (t in 0 until 24) {
        val a = Math.toRadians((t * 15f + spinDeg * 0.3f).toDouble()).toFloat()
        val tickLen = if (t % 3 == 0) 9.dp.toPx() else 4.dp.toPx()
        drawLine(
            color = if (t % 3 == 0) CyanPulse else accent.copy(alpha = 0.65f),
            start = Offset(center.x + r2 * cos(a), center.y + r2 * sin(a)),
            end = Offset(center.x + (r2 + tickLen) * cos(a), center.y + (r2 + tickLen) * sin(a)),
            strokeWidth = 1.8.dp.toPx()
        )
    }
    rotate(spinDeg, pivot = center) {
        drawArc(
            brush = Brush.sweepGradient(listOf(accent, CyanPulse, ElectricViolet, accent)),
            startAngle = 0f,
            sweepAngle = 220f,
            useCenter = false,
            topLeft = Offset(center.x - r1, center.y - r1),
            size = Size(r1 * 2f, r1 * 2f),
            style = Stroke(3.2.dp.toPx(), cap = StrokeCap.Round)
        )
    }
    rotate(-spinDeg * 1.3f, pivot = center) {
        drawArc(
            color = CyanPulse.copy(alpha = 0.8f),
            startAngle = 45f,
            sweepAngle = 120f,
            useCenter = false,
            topLeft = Offset(center.x - (r1 + 8.dp.toPx()), center.y - (r1 + 8.dp.toPx())),
            size = Size((r1 + 8.dp.toPx()) * 2f, (r1 + 8.dp.toPx()) * 2f),
            style = Stroke(2.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}
