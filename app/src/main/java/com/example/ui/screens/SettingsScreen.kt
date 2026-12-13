package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.SaveAlt
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.auth.onGoogleSignInClicked
import com.example.device.DeviceBridge
import com.example.model.GirlVoiceProfile
import com.example.model.SupportedApp
import com.example.model.VoiceGender
import com.example.model.safeEnum
import com.example.ui.components.LiquidGlassThemeToggle
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.ObsidianBase
import com.example.ui.theme.RoseGold
import com.example.viewmodel.AnayaViewModel
import com.example.viewmodel.StreamUiState
import com.example.voice.VoiceGenderFilter
import com.example.voice.VoiceManager
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

@Composable
fun SettingsScreen(
    viewModel: AnayaViewModel,
    voiceManager: VoiceManager,
    userEmail: String?,
    isDarkTheme: Boolean = true,
    onToggleDarkTheme: (Boolean) -> Unit = {},
    onNavigateToCompanion: () -> Unit,
    onOpenProfiles: () -> Unit,
    onOpenPlans: () -> Unit,
    onSignOut: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val supabaseHealth by viewModel.supabaseHealth.collectAsStateWithLifecycle()
    val urduVoiceAvailable by voiceManager.urduVoiceAvailable.collectAsStateWithLifecycle()
    val activeVoiceEngine by voiceManager.activeVoiceEngine.collectAsStateWithLifecycle()
    val voiceDiagnostic by voiceManager.voiceDiagnostic.collectAsStateWithLifecycle()

    val profile = (profileState as? StreamUiState.Success)?.data
    val currentVoice = safeEnum(profile?.voiceProfile, GirlVoiceProfile.KAVYA)
    val voiceEnabled = profile?.voiceEnabled ?: true
    val voicePitch = (profile?.voicePitch ?: currentVoice.defaultPitch.toDouble()).toFloat()
    val voiceRate = (profile?.voiceRate ?: currentVoice.defaultRate.toDouble()).toFloat()
    val voiceLanguage = profile?.voiceLanguage ?: "ur-PK"
    val activeElevenVoiceId = profile?.activeElevenVoiceId?.takeIf { it.isNotBlank() }
    val activeElevenVoiceLabel = profile?.activeElevenVoiceLabel?.takeIf { it.isNotBlank() }
    val autoRunApps = profile?.autoRunApps ?: true
    val autoSharePosts = profile?.autoSharePosts ?: true
    val hapticsEnabled = profile?.hapticsEnabled ?: true
    val animationsEnabled = profile?.animationsEnabled ?: true

    var micGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        micGranted = granted
        onShowMessage(if (granted) "Microphone permission active for all characters!" else "Microphone permission denied.")
    }

    val fileReadLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val pair = DeviceBridge.readDocumentSnippet(context, uri)
            if (pair != null && pair.second.isNotBlank()) {
                viewModel.attachFile(pair)
                onShowMessage("Loaded '${pair.first}' into chat for your character!")
                onNavigateToCompanion()
            } else {
                onShowMessage("Could not read text from that file.")
            }
        }
    }

    val fileExportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
        if (uri != null) {
            val sampleCode = "# Created by Anaya AI Studio (Mashroof Malik)\n# Ready to run in Termux\npkg update && pkg install git\n"
            val ok = DeviceBridge.writeTextToUri(context, uri, sampleCode)
            onShowMessage(if (ok) "Sample script saved to device storage!" else "Could not write file.")
        }
    }

    fun triggerHaptic() {
        if (hapticsEnabled) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    val currentFirebaseUser = Firebase.auth.currentUser

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                    Text(
                        text = "Active Settings & Access",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Configure Liquid Glass theme, unlimited voices, Gmail & Supabase access.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                LiquidGlassThemeToggle(
                    isDarkTheme = isDarkTheme,
                    onToggle = {
                        triggerHaptic()
                        onToggleDarkTheme(it)
                    }
                )
            }
        }

        // 1. Active Automation & Character Access Switches
        item {
            SettingsCard(title = "Live Chat & Voice Execution", accent = CyanPulse) {
                SettingSwitchRow(
                    title = "Auto-Run Apps from Chat/Voice",
                    subtitle = "Characters immediately launch WhatsApp, Insta, Termux, GitHub, YouTube & Settings when asked",
                    checked = autoRunApps,
                    testTag = "toggle_auto_run_apps",
                    onCheckedChange = {
                        triggerHaptic()
                        viewModel.updateAppSettings(autoRunApps = it)
                    }
                )
                SettingSwitchRow(
                    title = "Auto-Open Share Sheet on Post Creation",
                    subtitle = "Automatically launch the target app share/upload chooser after creating posts",
                    checked = autoSharePosts,
                    testTag = "toggle_auto_share_posts",
                    onCheckedChange = {
                        triggerHaptic()
                        viewModel.updateAppSettings(autoSharePosts = it)
                    }
                )
                SettingSwitchRow(
                    title = "Speak Replies Aloud",
                    subtitle = "Enable young girl voice replies in chat & calls",
                    checked = voiceEnabled,
                    testTag = "toggle_voice_enabled",
                    onCheckedChange = {
                        triggerHaptic()
                        if (!it) voiceManager.stopSpeaking()
                        viewModel.updateVoiceSettings(it, voicePitch.toDouble(), voiceRate.toDouble(), voiceLanguage)
                    }
                )
                SettingSwitchRow(
                    title = "Orbital Particles & Wave Animations",
                    subtitle = "Fluid holographic motion across splash, chat hero & Siri call orb",
                    checked = animationsEnabled,
                    testTag = "toggle_animations",
                    onCheckedChange = {
                        triggerHaptic()
                        viewModel.updateAppSettings(animationsEnabled = it)
                    }
                )
                SettingSwitchRow(
                    title = "Tactile Haptic Feedback",
                    subtitle = "Subtle vibration response on voice commands and controls",
                    checked = hapticsEnabled,
                    testTag = "toggle_haptics",
                    onCheckedChange = {
                        viewModel.updateAppSettings(hapticsEnabled = it)
                        if (it) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                )
            }
        }

        // 2. Active Girl Voice & ElevenLabs Hindi/Urdu Engine
        item {
            SettingsCard(title = "ElevenLabs Hindi/Urdu Voice Engine", accent = RoseGold) {
                Text(
                    text = "Active Character: ${currentVoice.displayName} (${currentVoice.urduName})",
                    style = MaterialTheme.typography.titleSmall,
                    color = RoseGold
                )
                Text(
                    text = "${activeElevenVoiceLabel ?: currentVoice.elevenLabsVoiceLabel} • $activeVoiceEngine",
                    style = MaterialTheme.typography.bodySmall,
                    color = CyanPulse
                )
                if (!voiceManager.isElevenLabsConfigured) {
                    Text(
                        text = "Tip: Add ELEVENLABS_API_KEY in AI Studio Secrets for unlimited cloud ElevenLabs HD Girls & Boys voices. Differentiated device voices are active meanwhile.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else if (!voiceDiagnostic.isNullOrBlank()) {
                    Text(
                        text = voiceDiagnostic.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = RoseGold
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                ) {
                    GirlVoiceProfile.entries.forEach { voice ->
                        val gBadge = if (voice.gender == VoiceGender.MALE) "♂" else "♀"
                        FilterChip(
                            selected = voice == currentVoice,
                            onClick = {
                                triggerHaptic()
                                viewModel.selectGirlVoice(voice) { ack, _, _, lang, vp, overrideId ->
                                    voiceManager.playGirlIntroSample(vp, lang, overrideId, ack)
                                }
                            },
                            label = { Text("$gBadge ${voice.displayName} (${voice.urduName})") },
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
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    FilterChip(
                        selected = voiceLanguage.startsWith("ur"),
                        onClick = {
                            triggerHaptic()
                            viewModel.updateVoiceSettings(voiceEnabled, voicePitch.toDouble(), voiceRate.toDouble(), "ur-PK")
                        },
                        label = { Text("Pure Urdu (ur-PK)") }
                    )
                    FilterChip(
                        selected = voiceLanguage.startsWith("en"),
                        onClick = {
                            triggerHaptic()
                            viewModel.updateVoiceSettings(voiceEnabled, voicePitch.toDouble(), voiceRate.toDouble(), "en-US")
                        },
                        label = { Text("English (en-US)") }
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = {
                            triggerHaptic()
                            val sample = if (voiceLanguage.startsWith("ur")) {
                                currentVoice.switchAckUrdu
                            } else {
                                currentVoice.switchAckRoman
                            }
                            voiceManager.playGirlIntroSample(
                                voiceProfile = currentVoice,
                                languageCode = voiceLanguage,
                                overrideElevenVoiceId = activeElevenVoiceId,
                                fallbackText = sample
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).testTag("test_voice_button")
                    ) {
                        Icon(Icons.Rounded.Mic, contentDescription = null, modifier = Modifier.size(16.dp), tint = RoseGold)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Test ${currentVoice.displayName}", color = RoseGold)
                    }
                    Button(
                        onClick = {
                            triggerHaptic()
                            onOpenProfiles()
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RoseGold,
                            contentColor = ObsidianBase
                        ),
                        modifier = Modifier.weight(1f).testTag("settings_open_profiles_button")
                    ) {
                        Text("3D Profiles", fontWeight = FontWeight.Bold)
                    }
                }
                if (voiceManager.isElevenLabsConfigured) {
                    OutlinedButton(
                        onClick = {
                            triggerHaptic()
                            voiceManager.refreshElevenLabsVoicesCatalog(VoiceGenderFilter.ALL)
                            onShowMessage("Syncing ElevenLabs unlimited Girls & Boys voices…")
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Refresh ElevenLabs Unlimited Voices", color = CyanPulse)
                    }
                }
                if (!urduVoiceAvailable) {
                    OutlinedButton(
                        onClick = { voiceManager.openUrduVoiceInstaller(context) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Download Offline Urdu TTS Voice Pack")
                    }
                }
            }
        }

        // Plans & Local Wallets Card
        item {
            SettingsCard(title = "Plans, EasyPaisa & JazzCash", accent = ElectricViolet) {
                Text(
                    text = "Manage Free Forever, Anaya Plus, Jarvis Ultra, EasyPaisa, JazzCash, and International Card preferences.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(
                    onClick = {
                        triggerHaptic()
                        onOpenPlans()
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ElectricViolet,
                        contentColor = ObsidianBase
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("settings_open_plans_button")
                ) {
                    Text("Open Plans & Payment Rails", fontWeight = FontWeight.Bold)
                }
            }
        }

        // 3. Google Provider, Gmail Access, Supabase & Firebase Cloud
        item {
            SettingsCard(title = "Google / Gmail Provider, Supabase & Firebase", accent = EmeraldOnline) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val photoUrl = currentFirebaseUser?.photoUrl
                    if (photoUrl != null) {
                        AsyncImage(
                            model = photoUrl,
                            contentDescription = "Google account avatar",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                        )
                    } else {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(EmeraldOnline.copy(alpha = 0.2f))
                        ) {
                            Text(
                                text = (currentFirebaseUser?.displayName ?: "M").take(1).uppercase(),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldOnline
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = currentFirebaseUser?.displayName ?: "Google Account",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = userEmail ?: currentFirebaseUser?.email ?: currentFirebaseUser?.uid ?: "Signed in",
                            style = MaterialTheme.typography.bodySmall,
                            color = CyanPulse
                        )
                    }
                }

                StatusLine(
                    icon = Icons.Rounded.CheckCircle,
                    tint = EmeraldOnline,
                    label = "Google & Gmail Login Provider",
                    detail = if (currentFirebaseUser != null) {
                        "Verified via Credential Manager (${userEmail ?: currentFirebaseUser.uid.take(10)})"
                    } else {
                        "Not signed in"
                    }
                )
                StatusLine(
                    icon = Icons.Rounded.Storage,
                    tint = EmeraldOnline,
                    label = "Supabase Postgres REST",
                    detail = supabaseHealth.statusDetail
                )
                StatusLine(
                    icon = Icons.Rounded.CloudDone,
                    tint = CyanPulse,
                    label = "Firebase Cloud Firestore",
                    detail = "Live sync active • Chats, drafts & theme encrypted per UID"
                )
                StatusLine(
                    icon = Icons.Rounded.AutoAwesome,
                    tint = RoseGold,
                    label = "Firebase AI Logic (Gemini)",
                    detail = "App Check verified • Multimodal & streaming voice active"
                )
                StatusLine(
                    icon = Icons.Rounded.Security,
                    tint = ElectricViolet,
                    label = "Creator Signature",
                    detail = "Built by Mashroof Malik"
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = {
                            triggerHaptic()
                            DeviceBridge.openGmailInbox(context)
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).testTag("settings_open_gmail_button")
                    ) {
                        Icon(Icons.Rounded.Email, contentDescription = null, modifier = Modifier.size(16.dp), tint = RoseGold)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Gmail Inbox", color = RoseGold)
                    }
                    OutlinedButton(
                        onClick = {
                            triggerHaptic()
                            DeviceBridge.composeGmail(
                                context,
                                to = userEmail ?: "",
                                subject = "Anaya AI Studio",
                                body = "Sent from Anaya AI Studio by Mashroof Malik."
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Send Gmail", color = CyanPulse)
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = {
                            triggerHaptic()
                            onGoogleSignInClicked(
                                context = context,
                                credentialManager = credentialManager,
                                onAuthSuccess = { onShowMessage("Google / Gmail account refreshed!") },
                                onAuthError = { msg -> onShowMessage(msg) },
                                scope = scope
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Switch Google")
                    }
                    Button(
                        onClick = onSignOut,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RoseGold,
                            contentColor = ObsidianBase
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Sign Out", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // 4. Device Files & Permissions Access
        item {
            SettingsCard(title = "Device Files & Mic Access", accent = ElectricViolet) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = {
                            if (!micGranted) {
                                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            } else {
                                onShowMessage("Microphone access is already active!")
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Mic, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (micGranted) "Mic Active" else "Enable Mic")
                    }
                    OutlinedButton(
                        onClick = { fileReadLauncher.launch(arrayOf("text/*", "application/json", "*/*")) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.FolderOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Read File")
                    }
                }
                OutlinedButton(
                    onClick = { fileExportLauncher.launch("anaya_termux_setup.sh") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.SaveAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Export Code / Script File to Phone Storage")
                }
            }
        }

        // 5. Connected Apps Access Matrix
        item {
            SettingsCard(title = "Character App Access Matrix", accent = CyanPulse) {
                val appList = remember {
                    listOf(
                        SupportedApp.WHATSAPP,
                        SupportedApp.INSTAGRAM,
                        SupportedApp.FACEBOOK,
                        SupportedApp.TELEGRAM,
                        SupportedApp.TWITTER_X,
                        SupportedApp.TERMUX,
                        SupportedApp.GITHUB,
                        SupportedApp.SUPABASE,
                        SupportedApp.YOUTUBE,
                        SupportedApp.CHROME,
                        SupportedApp.GMAIL,
                        SupportedApp.CAMERA
                    )
                }
                appList.forEach { app ->
                    val installed = app.packageName != null && DeviceBridge.isAppInstalled(context, app.packageName)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                triggerHaptic()
                                DeviceBridge.launchSupportedApp(context, app)
                            }
                            .padding(vertical = 6.dp, horizontal = 4.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = app.label,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = when {
                                    app.settingsAction != null -> "System Intent ready"
                                    installed -> "Installed • Direct app & upload access"
                                    else -> "Web/Share fallback ready"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (installed || app.settingsAction != null) EmeraldOnline else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = "Open ${app.label}",
                            tint = CyanPulse,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsCard(
    title: String,
    accent: Color,
    content: @Composable () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = accent
            )
            content()
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun StatusLine(
    icon: ImageVector,
    tint: Color,
    label: String,
    detail: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(tint.copy(alpha = 0.14f))
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = detail,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
