package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.SaveAlt
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.device.DeviceBridge
import com.example.ui.components.AuroraPillMode
import com.example.ui.components.AuroraStatusPill
import com.example.ui.components.CharacterPortraitVisual
import com.example.ui.components.LiquidGlassThemeToggle
import com.example.model.ChatAction
import com.example.model.ChatActionType
import com.example.model.ChatMessage
import com.example.model.DraftCategory
import com.example.model.GirlVoiceProfile
import com.example.model.MessageSender
import com.example.model.PersonaMode
import com.example.model.SupportedApp
import com.example.model.UserProfile
import com.example.model.VoiceGender
import com.example.model.safeEnum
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
import kotlin.math.cos
import kotlin.math.sin

private val quickStripApps = listOf(
    SupportedApp.TERMUX,
    SupportedApp.GITHUB,
    SupportedApp.SUPABASE,
    SupportedApp.FIREBASE_CONSOLE,
    SupportedApp.GMAIL,
    SupportedApp.GOOGLE_SEARCH,
    SupportedApp.WHATSAPP,
    SupportedApp.INSTAGRAM,
    SupportedApp.FACEBOOK,
    SupportedApp.CHROME
)

@Composable
fun CompanionScreen(
    viewModel: AnayaViewModel,
    voiceManager: VoiceManager,
    isDarkTheme: Boolean = true,
    onToggleDarkTheme: (Boolean) -> Unit = {},
    onStartVoiceCall: () -> Unit,
    onOpenVoiceTalk: () -> Unit = {},
    onOpenProfiles: () -> Unit,
    onOpenSettings: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val messagesState by viewModel.messagesState.collectAsStateWithLifecycle()
    val chatAiState by viewModel.chatAiState.collectAsStateWithLifecycle()
    val attachedImage by viewModel.attachedImage.collectAsStateWithLifecycle()
    val attachedFile by viewModel.attachedFile.collectAsStateWithLifecycle()
    val latestChatAction by viewModel.latestChatAction.collectAsStateWithLifecycle()
    val pendingAutoAction by viewModel.pendingAutoAction.collectAsStateWithLifecycle()

    val listenState by voiceManager.listenState.collectAsStateWithLifecycle()
    val rmsLevel by voiceManager.rmsLevel.collectAsStateWithLifecycle()
    val isSpeaking by voiceManager.isSpeaking.collectAsStateWithLifecycle()
    val partialTranscript by voiceManager.partialTranscript.collectAsStateWithLifecycle()
    val urduVoiceAvailable by voiceManager.urduVoiceAvailable.collectAsStateWithLifecycle()
    val activeVoiceEngine by voiceManager.activeVoiceEngine.collectAsStateWithLifecycle()
    val ultraBrainEnabled by viewModel.ultraBrainEnabled.collectAsStateWithLifecycle()

    val profile = (profileState as? StreamUiState.Success)?.data
    val currentPersona = safeEnum(profile?.personaMode, PersonaMode.PURE_URDU)
    val currentVoiceProfile = safeEnum(profile?.voiceProfile, GirlVoiceProfile.KAVYA)
    val voiceEnabled = profile?.voiceEnabled ?: true
    val voicePitch = (profile?.voicePitch ?: currentVoiceProfile.defaultPitch.toDouble()).toFloat()
    val voiceRate = (profile?.voiceRate ?: currentVoiceProfile.defaultRate.toDouble()).toFloat()
    val voiceLanguage = profile?.voiceLanguage ?: "ur-PK"
    val activeElevenVoiceId = profile?.activeElevenVoiceId?.takeIf { it.isNotBlank() }
    val animationsEnabled = profile?.animationsEnabled ?: true
    val hapticsEnabled = profile?.hapticsEnabled ?: true

    var inputText by remember { mutableStateOf("") }
    var showVoiceSettings by remember { mutableStateOf(false) }
    var pendingCallAfterPermission by remember { mutableStateOf(false) }
    var pendingPostAction by remember { mutableStateOf<ChatAction?>(null) }
    var pendingSaveContent by remember { mutableStateOf<String?>(null) }
    val listState = rememberLazyListState()

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val bmp = DeviceBridge.decodeBitmap(context, uri)
            if (bmp != null) {
                viewModel.attachImage(bmp)
            } else {
                onShowMessage("Could not load that image.")
            }
        }
    }

    val postMediaPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        val action = pendingPostAction
        pendingPostAction = null
        if (uri != null && action != null) {
            DeviceBridge.copyToClipboard(context, action.label, action.payloadText)
            DeviceBridge.sharePostWithMedia(context, action.payloadText, uri, action.app)
            onShowMessage("Caption copied & uploading photo to ${action.app?.label ?: "app"}!")
        }
    }

    val saveFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
        val contentToSave = pendingSaveContent
        pendingSaveContent = null
        if (uri != null && contentToSave != null) {
            val saved = DeviceBridge.writeTextToUri(context, uri, contentToSave)
            onShowMessage(if (saved) "Saved file to your device storage!" else "Could not write file.")
        }
    }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val pair = DeviceBridge.readDocumentSnippet(context, uri)
            if (pair != null && pair.second.isNotBlank()) {
                viewModel.attachFile(pair)
                onShowMessage("Attached '${pair.first}' — tap Send or ask Anaya!")
            } else {
                onShowMessage("Selected file had no readable text.")
            }
        }
    }

    val executeChatAction: (ChatAction) -> Unit = { action ->
        if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        when (action.type) {
            ChatActionType.LAUNCH_APP -> {
                val app = action.app
                if (app != null) {
                    val openedNative = DeviceBridge.launchSupportedApp(context, app)
                    onShowMessage(
                        if (openedNative) "Opening ${app.label}…"
                        else "Opening ${app.label} via browser…"
                    )
                }
            }
            ChatActionType.POST_AND_SHARE -> {
                DeviceBridge.copyToClipboard(context, action.label, action.payloadText)
                DeviceBridge.sharePostWithMedia(context, action.payloadText, null, action.app)
                onShowMessage("Copied & opening ${action.app?.label ?: "share sheet"} to upload post!")
            }
            ChatActionType.CODE_OR_FILE -> {
                val target = action.app ?: SupportedApp.GITHUB
                if (target == SupportedApp.TERMUX) {
                    val res = DeviceBridge.runTermuxCommand(context, action.payloadText)
                    onShowMessage(DeviceBridge.termuxResultMessage(res))
                } else {
                    val cleanCode = DeviceBridge.extractShellScript(action.payloadText)
                        .ifBlank { action.payloadText }
                    DeviceBridge.copyToClipboard(context, action.label, cleanCode)
                    DeviceBridge.launchSupportedApp(context, target)
                    onShowMessage("Code copied & opening ${target.label}!")
                }
            }
            ChatActionType.PICK_FILE -> {
                filePickerLauncher.launch(arrayOf("text/*", "application/json", "*/*"))
            }
            ChatActionType.OPEN_SETTINGS -> {
                onOpenSettings()
            }
        }
    }

    LaunchedEffect(pendingAutoAction) {
        val action = pendingAutoAction ?: return@LaunchedEffect
        executeChatAction(action)
        viewModel.consumePendingAutoAction()
    }

    val startVoiceCapture: () -> Unit = {
        if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        voiceManager.startListening(localeTag = voiceLanguage) { spokenText ->
            viewModel.sendChatMessage(spokenText) { reply, pitch, rate, lang, voiceProf, overrideId ->
                if (voiceProf == GirlVoiceProfile.KAVYA && overrideId.isNullOrBlank() &&
                    (reply == voiceProf.switchAckUrdu || reply == voiceProf.switchAckRoman)
                ) {
                    voiceManager.playGirlIntroSample(voiceProf, lang, overrideId, reply)
                } else {
                    voiceManager.speak(reply, pitch, rate, lang, voiceProf, overrideId)
                }
            }
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            if (pendingCallAfterPermission) {
                pendingCallAfterPermission = false
                onStartVoiceCall()
            } else {
                startVoiceCapture()
            }
        } else {
            pendingCallAfterPermission = false
            onShowMessage("Microphone permission is needed to talk to Anaya by voice.")
        }
    }

    LaunchedEffect(listenState) {
        if (listenState is VoiceListenState.Error) {
            onShowMessage((listenState as VoiceListenState.Error).message)
            voiceManager.clearListenError()
        }
    }

    val messages = (messagesState as? StreamUiState.Success)?.data.orEmpty()
    LaunchedEffect(messages.size, chatAiState) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(6.dp))

        // Animated Welcome Status Banner
        AnimatedWelcomeStatusBanner(
            userName = profile?.displayName ?: "Mashroof Malik",
            activeCharacter = currentVoiceProfile,
            animationsEnabled = animationsEnabled,
            onOpenVoiceTalk = onOpenVoiceTalk
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Hero Anaya 3D Presence Card
        AnayaHeroPresenceCard(
            currentPersona = currentPersona,
            currentVoiceProfile = currentVoiceProfile,
            isListening = listenState is VoiceListenState.Listening,
            isSpeaking = isSpeaking,
            rmsLevel = rmsLevel,
            voiceEnabled = voiceEnabled,
            animationsEnabled = animationsEnabled,
            ultraBrainEnabled = ultraBrainEnabled,
            isDarkTheme = isDarkTheme,
            activeVoiceEngine = activeVoiceEngine,
            partialTranscript = partialTranscript,
            onToggleDarkTheme = onToggleDarkTheme,
            onToggleUltraBrain = { viewModel.setUltraBrainEnabled(!ultraBrainEnabled) },
            onToggleVoice = {
                if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                if (isSpeaking) voiceManager.stopSpeaking()
                viewModel.updateVoiceSettings(!voiceEnabled, voicePitch.toDouble(), voiceRate.toDouble(), voiceLanguage)
            },
            onOpenVoiceSettings = { showVoiceSettings = true },
            onOpenVoiceTalk = onOpenVoiceTalk,
            onOpenProfilesScreen = onOpenProfiles,
            onOpenSettingsScreen = onOpenSettings,
            onSelectPersona = {
                if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                viewModel.setPersonaMode(it)
            },
            onSelectGirlVoice = { selectedVoice ->
                if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                viewModel.selectGirlVoice(selectedVoice) { ack, _, _, lang, vp, overrideId ->
                    voiceManager.playGirlIntroSample(vp, lang, overrideId, ack)
                }
            },
            onClearChat = { viewModel.clearChatHistory() },
            onStartCall = {
                if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                val granted = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.RECORD_AUDIO
                ) == PackageManager.PERMISSION_GRANTED
                if (granted) {
                    onStartVoiceCall()
                } else {
                    pendingCallAfterPermission = true
                    micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                }
            },
            onQuickLaunchApp = { app ->
                executeChatAction(
                    ChatAction(
                        type = ChatActionType.LAUNCH_APP,
                        app = app,
                        label = "Open ${app.label}"
                    )
                )
            },
            onQuickPickFile = {
                filePickerLauncher.launch(arrayOf("text/*", "application/json", "*/*"))
            }
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Conversation Feed
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when (val state = messagesState) {
                is StreamUiState.Loading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = CyanPulse)
                    }
                }
                is StreamUiState.Error -> {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.align(Alignment.Center)
                    ) {
                        Text(
                            text = state.message,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
                is StreamUiState.Success -> {
                    if (state.data.isEmpty() && chatAiState is AiGenerationState.Idle) {
                        EmptyCompanionStarter(
                            personaMode = currentPersona,
                            onQuickPrompt = { prompt ->
                                viewModel.sendChatMessage(prompt) { reply, pitch, rate, lang, vp, overrideId ->
                                    if (vp == GirlVoiceProfile.KAVYA && overrideId.isNullOrBlank() &&
                                        (reply == vp.switchAckUrdu || reply == vp.switchAckRoman)
                                    ) {
                                        voiceManager.playGirlIntroSample(vp, lang, overrideId, reply)
                                    } else {
                                        voiceManager.speak(reply, pitch, rate, lang, vp, overrideId)
                                    }
                                }
                            }
                        )
                    } else {
                        LazyColumn(
                            state = listState,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(vertical = 8.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(state.data, key = { it.id }) { msg ->
                                ChatBubbleItem(
                                    message = msg,
                                    activeGirl = currentVoiceProfile,
                                    onSpeak = {
                                        voiceManager.speak(
                                            text = msg.text,
                                            pitch = voicePitch,
                                            rate = voiceRate,
                                            languageCode = voiceLanguage,
                                            voiceProfile = currentVoiceProfile,
                                            overrideElevenVoiceId = activeElevenVoiceId
                                        )
                                    },
                                    onCopy = {
                                        DeviceBridge.copyToClipboard(context, "Anaya reply", msg.text)
                                        onShowMessage("Copied to clipboard")
                                    },
                                    onShare = {
                                        DeviceBridge.shareText(context, msg.text)
                                    }
                                )
                            }

                            when (val aiState = chatAiState) {
                                is AiGenerationState.Thinking -> {
                                    item(key = "ai_thinking") {
                                        AnayaThinkingBubble(currentVoiceProfile)
                                    }
                                }
                                is AiGenerationState.Streaming -> {
                                    item(key = "ai_streaming") {
                                        val cleanStreaming = aiState.text
                                            .replace(Regex("\\[\\[ACTION:[^\\]]*\\]?\\]?"), "")
                                            .trim()
                                        ChatBubbleItem(
                                            message = ChatMessage(
                                                id = "streaming",
                                                sender = MessageSender.ANAYA.name,
                                                text = cleanStreaming.ifBlank { aiState.text }
                                            ),
                                            activeGirl = currentVoiceProfile,
                                            onSpeak = {},
                                            onCopy = {},
                                            onShare = {},
                                            isStreaming = true
                                        )
                                    }
                                }
                                is AiGenerationState.Error -> {
                                    item(key = "ai_error") {
                                        Surface(
                                            color = MaterialTheme.colorScheme.errorContainer,
                                            shape = RoundedCornerShape(16.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(12.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    text = aiState.message,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                TextButton(onClick = { viewModel.clearChatError() }) {
                                                    Text("Dismiss")
                                                }
                                            }
                                        }
                                    }
                                }
                                AiGenerationState.Idle -> {}
                            }
                        }
                    }
                }
            }
        }

        // Interactive Chat Action Banner (App Launch / Upload w/ Photo / Save Code File)
        AnimatedVisibility(visible = latestChatAction != null) {
            latestChatAction?.let { action ->
                ChatActionBanner(
                    action = action,
                    onRunAction = { executeChatAction(action) },
                    onUploadWithPhoto = {
                        pendingPostAction = action
                        postMediaPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onSaveFile = {
                        val isTermuxScript = action.app == SupportedApp.TERMUX
                        pendingSaveContent = if (isTermuxScript) {
                            DeviceBridge.extractShellScript(action.payloadText).ifBlank { action.payloadText }
                        } else {
                            action.payloadText
                        }
                        val ext = if (isTermuxScript) "sh" else "txt"
                        saveFileLauncher.launch("anaya_output_${System.currentTimeMillis()}.$ext")
                    },
                    onSaveVault = {
                        val cat = when (action.app) {
                            SupportedApp.WHATSAPP -> DraftCategory.WHATSAPP
                            SupportedApp.INSTAGRAM -> DraftCategory.INSTAGRAM
                            SupportedApp.FACEBOOK -> DraftCategory.FACEBOOK
                            SupportedApp.TERMUX -> DraftCategory.TERMUX
                            else -> DraftCategory.GITHUB
                        }
                        viewModel.saveQuickDraft(
                            category = cat,
                            title = action.label,
                            content = action.payloadText
                        )
                    },
                    onDismiss = { viewModel.clearLatestChatAction() }
                )
            }
        }

        // Attachment Preview Chip
        AnimatedVisibility(visible = attachedImage != null || attachedFile != null) {
            AttachmentPreviewBar(
                image = attachedImage,
                fileName = attachedFile?.first,
                onClearImage = { viewModel.attachImage(null) },
                onClearFile = { viewModel.attachFile(null) }
            )
        }

        // Bottom Voice + Text Composer
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp, bottom = 8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                IconButton(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.testTag("pick_photo_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Image,
                        contentDescription = "Attach photo for Anaya to see",
                        tint = RoseGold
                    )
                }

                IconButton(
                    onClick = {
                        filePickerLauncher.launch(arrayOf("text/*", "application/json", "*/*"))
                    },
                    modifier = Modifier.testTag("pick_file_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AttachFile,
                        contentDescription = "Attach code or text file",
                        tint = CyanPulse
                    )
                }

                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = {
                        Text(
                            text = stringResource(R.string.input_placeholder),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    singleLine = false,
                    maxLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chat_input")
                )

                val isListeningNow = listenState is VoiceListenState.Listening
                IconButton(
                    onClick = {
                        if (isListeningNow) {
                            voiceManager.stopListening()
                        } else {
                            val granted = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.RECORD_AUDIO
                            ) == PackageManager.PERMISSION_GRANTED
                            if (granted) {
                                startVoiceCapture()
                            } else {
                                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        }
                    },
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(if (isListeningNow) RoseGold else MaterialTheme.colorScheme.surfaceVariant)
                        .testTag("voice_mic_button")
                ) {
                    Icon(
                        imageVector = if (isListeningNow) Icons.Rounded.Stop else Icons.Rounded.Mic,
                        contentDescription = if (isListeningNow) "Stop listening" else "Talk to Anaya",
                        tint = if (isListeningNow) ObsidianBase else RoseGold
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

                IconButton(
                    onClick = {
                        val outgoing = inputText
                        inputText = ""
                        viewModel.sendChatMessage(outgoing) { reply, pitch, rate, lang, vp, overrideId ->
                            if (vp == GirlVoiceProfile.KAVYA && overrideId.isNullOrBlank() &&
                                (reply == vp.switchAckUrdu || reply == vp.switchAckRoman)
                            ) {
                                voiceManager.playGirlIntroSample(vp, lang, overrideId, reply)
                            } else {
                                voiceManager.speak(reply, pitch, rate, lang, vp, overrideId)
                            }
                        }
                    },
                    enabled = (inputText.isNotBlank() || attachedImage != null || attachedFile != null) &&
                        chatAiState !is AiGenerationState.Thinking,
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(CyanPulse)
                        .testTag("send_message_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = stringResource(R.string.send_message),
                        tint = ObsidianBase
                    )
                }
            }
        }
    }

    if (showVoiceSettings) {
        VoiceTuningDialog(
            voiceEnabled = voiceEnabled,
            initialPitch = voicePitch,
            initialRate = voiceRate,
            initialLanguage = voiceLanguage,
            initialVoiceProfile = currentVoiceProfile,
            urduVoiceAvailable = urduVoiceAvailable,
            onInstallUrduVoice = { voiceManager.openUrduVoiceInstaller(context) },
            onDismiss = { showVoiceSettings = false },
            onSave = { enabled, pitch, rate, lang, selectedVoice ->
                viewModel.updateVoiceSettings(enabled, pitch.toDouble(), rate.toDouble(), lang, selectedVoice)
                showVoiceSettings = false
            }
        )
    }
}

@Composable
private fun AnayaHeroPresenceCard(
    currentPersona: PersonaMode,
    currentVoiceProfile: GirlVoiceProfile,
    isListening: Boolean,
    isSpeaking: Boolean,
    rmsLevel: Float,
    voiceEnabled: Boolean,
    animationsEnabled: Boolean,
    ultraBrainEnabled: Boolean,
    isDarkTheme: Boolean,
    activeVoiceEngine: String,
    partialTranscript: String,
    onToggleDarkTheme: (Boolean) -> Unit,
    onToggleUltraBrain: () -> Unit,
    onToggleVoice: () -> Unit,
    onOpenVoiceSettings: () -> Unit,
    onOpenVoiceTalk: () -> Unit,
    onOpenProfilesScreen: () -> Unit,
    onOpenSettingsScreen: () -> Unit,
    onSelectPersona: (PersonaMode) -> Unit,
    onSelectGirlVoice: (GirlVoiceProfile) -> Unit,
    onClearChat: () -> Unit,
    onStartCall: () -> Unit,
    onQuickLaunchApp: (SupportedApp) -> Unit,
    onQuickPickFile: () -> Unit
) {
    val accent = Color(currentVoiceProfile.accentHex)
    val infiniteTransition = rememberInfiniteTransition(label = "orb")
    val idlePulse by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "idle_pulse"
    )
    val orbitAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "avatar_orbit"
    )

    val activeEnergy = if (!animationsEnabled) {
        0.1f
    } else when {
        isListening -> 0.45f + rmsLevel * 0.55f
        isSpeaking -> 0.35f + idlePulse * 0.55f
        else -> idlePulse * 0.2f
    }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(72.dp)
                        .clickable { onOpenProfilesScreen() }
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val r = (size.minDimension / 2f) * (0.82f + activeEnergy * 0.16f)
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(
                                    (if (isListening) RoseGold else accent).copy(alpha = 0.45f),
                                    Color.Transparent
                                )
                            ),
                            radius = r
                        )
                        val ringRadius = size.minDimension * 0.43f
                        drawCircle(
                            color = if (isListening) RoseGold else accent,
                            radius = ringRadius,
                            style = Stroke(width = 2.dp.toPx())
                        )
                        if (animationsEnabled) {
                            val dotX1 = center.x + ringRadius * cos(orbitAngle)
                            val dotY1 = center.y + ringRadius * sin(orbitAngle)
                            drawCircle(
                                color = RoseGold,
                                radius = 3.2.dp.toPx(),
                                center = Offset(dotX1, dotY1)
                            )
                            val dotX2 = center.x + ringRadius * cos(orbitAngle + PI.toFloat())
                            val dotY2 = center.y + ringRadius * sin(orbitAngle + PI.toFloat())
                            drawCircle(
                                color = CyanPulse,
                                radius = 2.6.dp.toPx(),
                                center = Offset(dotX2, dotY2)
                            )
                        }
                    }
                    CharacterPortraitVisual(
                        profile = currentVoiceProfile,
                        compact = true,
                        modifier = Modifier
                            .size(58.dp)
                            .graphicsLayer {
                                rotationY = if (animationsEnabled) sin(orbitAngle) * 8f else 0f
                                cameraDistance = 12f * density
                            }
                            .clip(CircleShape)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = currentVoiceProfile.displayName,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(EmeraldOnline)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = when {
                                isListening -> stringResource(R.string.voice_listening)
                                isSpeaking -> stringResource(R.string.voice_speaking)
                                else -> currentPersona.title
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isListening) RoseGold else CyanPulse
                        )
                        if (animationsEnabled) {
                            Spacer(modifier = Modifier.width(6.dp))
                            AnimatedSpectrumEqualizer(
                                isActive = isListening || isSpeaking,
                                energy = activeEnergy,
                                accentColor = if (isListening) RoseGold else CyanPulse
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = if (partialTranscript.isNotBlank()) {
                            "“$partialTranscript”"
                        } else {
                            "${currentVoiceProfile.originTag} • $activeVoiceEngine"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Surface(
                    onClick = onStartCall,
                    shape = RoundedCornerShape(50),
                    color = RoseGold,
                    modifier = Modifier.testTag("start_call_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Call,
                            contentDescription = stringResource(R.string.call_anaya),
                            tint = ObsidianBase,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Call",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = ObsidianBase
                        )
                    }
                }
                IconButton(onClick = onToggleVoice, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = if (voiceEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                        contentDescription = if (voiceEnabled) "Mute Anaya voice" else "Enable Anaya voice",
                        tint = if (voiceEnabled) CyanPulse else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(onClick = onOpenVoiceSettings, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = "Tune Anaya voice pitch & speed",
                        tint = RoseGold,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(
                    onClick = onOpenSettingsScreen,
                    modifier = Modifier.size(36.dp).testTag("hero_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = "Open Settings",
                        tint = ElectricViolet,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(onClick = onClearChat, modifier = Modifier.size(34.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Clear conversation",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
            ) {
                FilterChip(
                    selected = ultraBrainEnabled,
                    onClick = onToggleUltraBrain,
                    label = {
                        Text(
                            text = if (ultraBrainEnabled) "Ultra Brain ON" else "Ultra Brain OFF",
                            style = MaterialTheme.typography.labelLarge
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ElectricViolet.copy(alpha = 0.25f),
                        selectedLabelColor = ElectricViolet
                    )
                )
                PersonaMode.entries.forEach { mode ->
                    val selected = mode == currentPersona
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectPersona(mode) },
                        label = {
                            Text(
                                text = mode.title,
                                style = MaterialTheme.typography.labelLarge
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = if (mode == PersonaMode.COMPANION || mode == PersonaMode.PURE_URDU) {
                                RoseGold.copy(alpha = 0.22f)
                            } else {
                                CyanPulse.copy(alpha = 0.2f)
                            },
                            selectedLabelColor = if (mode == PersonaMode.COMPANION || mode == PersonaMode.PURE_URDU) {
                                RoseGold
                            } else {
                                CyanPulse
                            }
                        )
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
            ) {
                LiquidGlassThemeToggle(
                    isDarkTheme = isDarkTheme,
                    onToggle = onToggleDarkTheme
                )
                Text(
                    text = "Voices:",
                    style = MaterialTheme.typography.labelMedium,
                    color = RoseGold
                )
                GirlVoiceProfile.entries.forEach { voice ->
                    val selected = voice == currentVoiceProfile
                    val genderTag = if (voice.gender == VoiceGender.MALE) "♂" else "♀"
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectGirlVoice(voice) },
                        label = {
                            Text(
                                text = "$genderTag ${voice.displayName} (${voice.urduName})",
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = if (voice.gender == VoiceGender.MALE) {
                                CyanPulse.copy(alpha = 0.24f)
                            } else {
                                RoseGold.copy(alpha = 0.24f)
                            },
                            selectedLabelColor = if (voice.gender == VoiceGender.MALE) CyanPulse else RoseGold
                        )
                    )
                }
            }

            // Quick Power Action Buttons Strip
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
            ) {
                Text(
                    text = "Quick:",
                    style = MaterialTheme.typography.labelSmall,
                    color = CyanPulse
                )
                quickStripApps.forEach { app ->
                    Surface(
                        onClick = { onQuickLaunchApp(app) },
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
                        border = BorderStroke(1.dp, CyanPulse.copy(alpha = 0.25f))
                    ) {
                        Text(
                            text = app.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
                Surface(
                    onClick = onQuickPickFile,
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
                    border = BorderStroke(1.dp, ElectricViolet.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = "Files",
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricViolet,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
                Surface(
                    onClick = onOpenVoiceTalk,
                    shape = RoundedCornerShape(50),
                    color = RoseGold.copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, RoseGold.copy(alpha = 0.55f))
                ) {
                    Text(
                        text = "Voice Talk",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = RoseGold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
                Surface(
                    onClick = onOpenProfilesScreen,
                    shape = RoundedCornerShape(50),
                    color = accent.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = "3D Profiles",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
                Surface(
                    onClick = onOpenSettingsScreen,
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
                    border = BorderStroke(1.dp, RoseGold.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = "Settings",
                        style = MaterialTheme.typography.labelSmall,
                        color = RoseGold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AnimatedWelcomeStatusBanner(
    userName: String,
    activeCharacter: GirlVoiceProfile,
    animationsEnabled: Boolean,
    onOpenVoiceTalk: () -> Unit
) {
    val accent = Color(activeCharacter.accentHex)
    val transition = rememberInfiniteTransition(label = "welcome_banner")
    val shimmerSweep by transition.animateFloat(
        initialValue = -0.3f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "welcome_shimmer"
    )
    val dotScale by transition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(950, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "welcome_dot"
    )

    val greeting = remember(userName) {
        val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
        val timeGreeting = when (hour) {
            in 5..11 -> "Subah Bakhair"
            in 12..16 -> "Good Afternoon"
            in 17..20 -> "Shaam Bakhair"
            else -> "Late Night Studio"
        }
        "Assalam-o-Alaikum, $userName • $timeGreeting"
    }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, EmeraldOnline.copy(alpha = 0.4f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("companion_welcome_status")
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            if (animationsEnabled) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val x = size.width * shimmerSweep
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.Transparent,
                                accent.copy(alpha = 0.14f),
                                EmeraldOnline.copy(alpha = 0.10f),
                                Color.Transparent
                            ),
                            start = Offset(x - 50.dp.toPx(), 0f),
                            end = Offset(x + 50.dp.toPx(), size.height)
                        )
                    )
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .graphicsLayer {
                                scaleX = if (animationsEnabled) dotScale else 1f
                                scaleY = if (animationsEnabled) dotScale else 1f
                            }
                            .clip(CircleShape)
                            .background(EmeraldOnline)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = greeting,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${activeCharacter.displayName} Online • Digital & Voice Systems Ready",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldOnline,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    onClick = onOpenVoiceTalk,
                    shape = RoundedCornerShape(50),
                    color = accent.copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
                    modifier = Modifier.testTag("welcome_voice_talk_chip")
                ) {
                    Text(
                        text = "Voice Talk",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AnimatedSpectrumEqualizer(
    isActive: Boolean,
    energy: Float,
    accentColor: Color
) {
    val transition = rememberInfiniteTransition(label = "eq")
    val wave by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "eq_wave"
    )
    Canvas(modifier = Modifier.size(width = 24.dp, height = 14.dp)) {
        val barCount = 5
        val barWidth = size.width / (barCount * 1.8f)
        val gap = (size.width - barCount * barWidth) / (barCount - 1)
        for (i in 0 until barCount) {
            val factor = if (isActive) {
                (0.35f + 0.65f * ((sin(wave + i * 0.9f) + 1f) / 2f) * energy.coerceIn(0.3f, 1f))
            } else {
                0.22f + 0.22f * ((sin(wave * 0.6f + i * 1.1f) + 1f) / 2f)
            }
            val barH = (size.height * factor).coerceAtLeast(3f)
            val x = i * (barWidth + gap)
            val y = (size.height - barH) / 2f
            drawRoundRect(
                color = accentColor,
                topLeft = Offset(x, y),
                size = Size(barWidth, barH),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
            )
        }
    }
}

@Composable
private fun ChatActionBanner(
    action: ChatAction,
    onRunAction: () -> Unit,
    onUploadWithPhoto: () -> Unit,
    onSaveFile: () -> Unit,
    onSaveVault: () -> Unit,
    onDismiss: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, CyanPulse.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .testTag("chat_action_banner")
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = action.label.ifBlank { "Ready to execute" },
                    style = MaterialTheme.typography.labelLarge,
                    color = CyanPulse,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Dismiss action",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
            ) {
                Button(
                    onClick = onRunAction,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyanPulse,
                        contentColor = ObsidianBase
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("chat_action_primary_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(action.label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }

                if (action.type == ChatActionType.POST_AND_SHARE) {
                    OutlinedButton(
                        onClick = onUploadWithPhoto,
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(15.dp), tint = RoseGold)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Upload + Photo", style = MaterialTheme.typography.labelMedium, color = RoseGold)
                    }
                }

                if (action.type == ChatActionType.CODE_OR_FILE || action.type == ChatActionType.POST_AND_SHARE) {
                    OutlinedButton(
                        onClick = onSaveFile,
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Rounded.SaveAlt, contentDescription = null, modifier = Modifier.size(15.dp), tint = CyanPulse)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Save File", style = MaterialTheme.typography.labelMedium)
                    }
                    OutlinedButton(
                        onClick = onSaveVault,
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Rounded.BookmarkAdd, contentDescription = null, modifier = Modifier.size(15.dp), tint = ElectricViolet)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Vault", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyCompanionStarter(
    personaMode: PersonaMode,
    onQuickPrompt: (String) -> Unit
) {
    val prompts = remember(personaMode) {
        when (personaMode) {
            PersonaMode.PURE_URDU -> listOf(
                "تم نہیں مجھے جویریہ چاہیے",
                "جان، آج میرا موڈ بہت اچھا ہے، پیاری سی باتیں کریں!",
                "تمہیں کس نے بنایا ہے؟ سچ سچ بتاؤ!",
                "میرے واٹس ایپ اسٹیٹس کے لیے ایک پیارا سا اردو شعر لکھ دو"
            )
            PersonaMode.COMPANION -> listOf(
                "Hey jaan, miss kiya mujhe? Tum nahi mujhe Javeria chahiye!",
                "Tumhe kis ne banaya hai?",
                "Talk to me like my real GF—kaisa raha aaj ka din?",
                "Mera romantic WhatsApp status likh do"
            )
            PersonaMode.JARVIS_PRO -> listOf(
                "Give me Termux commands to clone a repo and build an APK",
                "Write a clean Jetpack Compose screen template",
                "Plan my tech workflow for today",
                "How do I set up GitHub Actions for Android APK release?"
            )
            PersonaMode.BILINGUAL_URDU -> listOf(
                "Tum nahi mujhe Javeria chahiye!",
                "Hanji jaan, kya haal hai? Roman Urdu mein baat karo!",
                "Tumhe kis ne create kiya hai?",
                "Termux mein Python aur Git kaise install karein?"
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 12.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Rounded.AutoAwesome,
            contentDescription = null,
            tint = RoseGold,
            modifier = Modifier.size(34.dp)
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "Start talking or tap a prompt",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(14.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            prompts.forEach { prompt ->
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onQuickPrompt(prompt) }
                ) {
                    Text(
                        text = prompt,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ChatBubbleItem(
    message: ChatMessage,
    activeGirl: GirlVoiceProfile,
    onSpeak: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    isStreaming: Boolean = false
) {
    val isUser = message.sender == MessageSender.USER.name
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Bottom
    ) {
        if (!isUser) {
            CharacterPortraitVisual(
                profile = activeGirl,
                compact = true,
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .border(1.dp, Color(activeGirl.accentHex), CircleShape)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }

        Surface(
            color = if (isUser) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surface
            },
            shape = RoundedCornerShape(
                topStart = 20.dp,
                topEnd = 20.dp,
                bottomStart = if (isUser) 20.dp else 6.dp,
                bottomEnd = if (isUser) 6.dp else 20.dp
            ),
            border = BorderStroke(
                1.dp,
                if (isUser) CyanPulse.copy(alpha = 0.45f) else RoseGold.copy(alpha = 0.3f)
            ),
            modifier = Modifier.widthIn(max = 310.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (!isUser && !isStreaming) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SmallBubbleAction(Icons.AutoMirrored.Rounded.VolumeUp, "Speak", onSpeak)
                        SmallBubbleAction(Icons.Rounded.ContentCopy, "Copy", onCopy)
                        SmallBubbleAction(Icons.Rounded.Share, "Share", onShare)
                    }
                }
            }
        }
    }
}

@Composable
private fun SmallBubbleAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
        shape = RoundedCornerShape(50),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = CyanPulse,
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun AnayaThinkingBubble(activeGirl: GirlVoiceProfile) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        CharacterPortraitVisual(
            profile = activeGirl,
            compact = true,
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .border(1.dp, Color(activeGirl.accentHex), CircleShape)
        )
        Spacer(modifier = Modifier.width(8.dp))
        AuroraStatusPill(
            label = "${activeGirl.displayName} is thinking…",
            mode = AuroraPillMode.THINKING
        )
    }
}

@Composable
private fun AttachmentPreviewBar(
    image: Bitmap?,
    fileName: String?,
    onClearImage: () -> Unit,
    onClearFile: () -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        if (image != null) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(6.dp)
                ) {
                    Image(
                        bitmap = image.asImageBitmap(),
                        contentDescription = "Attached photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Photo ready", style = MaterialTheme.typography.bodySmall)
                    IconButton(onClick = onClearImage, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Rounded.Close, contentDescription = "Remove photo", modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
        if (fileName != null) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Rounded.AttachFile, contentDescription = null, tint = CyanPulse, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(fileName, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    IconButton(onClick = onClearFile, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Rounded.Close, contentDescription = "Remove file", modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun VoiceTuningDialog(
    voiceEnabled: Boolean,
    initialPitch: Float,
    initialRate: Float,
    initialLanguage: String,
    initialVoiceProfile: GirlVoiceProfile,
    urduVoiceAvailable: Boolean,
    onInstallUrduVoice: () -> Unit,
    onDismiss: () -> Unit,
    onSave: (Boolean, Float, Float, String, GirlVoiceProfile) -> Unit
) {
    var enabled by remember { mutableStateOf(voiceEnabled) }
    var pitch by remember { mutableFloatStateOf(initialPitch) }
    var rate by remember { mutableFloatStateOf(initialRate) }
    var language by remember { mutableStateOf(initialLanguage) }
    var selectedVoice by remember { mutableStateOf(initialVoiceProfile) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Girls & Boys Voice Tuning", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Speak replies aloud", style = MaterialTheme.typography.bodyLarge)
                    Switch(checked = enabled, onCheckedChange = { enabled = it })
                }

                Text("Select Character Voice (ElevenLabs Hindi/Urdu)", style = MaterialTheme.typography.labelLarge, color = RoseGold)
                Text(
                    text = selectedVoice.elevenLabsVoiceLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = CyanPulse
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    GirlVoiceProfile.entries.forEach { voice ->
                        val gBadge = if (voice.gender == VoiceGender.MALE) "Boy" else "Girl"
                        FilterChip(
                            selected = selectedVoice == voice,
                            onClick = {
                                selectedVoice = voice
                                pitch = voice.defaultPitch
                                rate = voice.defaultRate
                            },
                            label = { Text("$gBadge • ${voice.displayName}") }
                        )
                    }
                }

                Text("Voice Language", style = MaterialTheme.typography.labelLarge, color = CyanPulse)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = language.startsWith("ur"),
                        onClick = { language = "ur-PK" },
                        label = { Text("Pure Urdu (اردو)") }
                    )
                    FilterChip(
                        selected = language.startsWith("en"),
                        onClick = { language = "en-US" },
                        label = { Text("English") }
                    )
                }

                if (language.startsWith("ur") && !urduVoiceAvailable) {
                    OutlinedButton(
                        onClick = onInstallUrduVoice,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Download Urdu TTS Voice Pack")
                    }
                }

                Text("Girls & Boys Tone Presets", style = MaterialTheme.typography.labelLarge, color = RoseGold)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    FilterChip(
                        selected = pitch >= 1.11f,
                        onClick = { pitch = 1.14f; rate = 1.04f },
                        label = { Text("19yo Girl") }
                    )
                    FilterChip(
                        selected = pitch in 1.00f..1.10f,
                        onClick = { pitch = 1.07f; rate = 0.98f },
                        label = { Text("Soft Urdu") }
                    )
                    FilterChip(
                        selected = pitch < 0.94f,
                        onClick = { pitch = 0.85f; rate = 0.98f },
                        label = { Text("Boy Deep") }
                    )
                }

                Text("Voice Pitch: ${"%.2f".format(pitch)}x", style = MaterialTheme.typography.labelLarge)
                Slider(
                    value = pitch,
                    onValueChange = { pitch = it },
                    valueRange = 0.72f..1.28f
                )
                Text("Speech Speed: ${"%.2f".format(rate)}x", style = MaterialTheme.typography.labelLarge)
                Slider(
                    value = rate,
                    onValueChange = { rate = it },
                    valueRange = 0.85f..1.20f
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(enabled, pitch, rate, language, selectedVoice) }) {
                Text("Save", color = CyanPulse)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
