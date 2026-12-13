package com.example.ui.screens

import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.SaveAlt
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.auth.onGoogleSignInClicked
import com.example.device.DeviceBridge
import com.example.model.DraftCategory
import com.example.model.SupportedApp
import com.example.ui.components.DigitalJarvisCommandDeckCard
import com.example.ui.components.FirebaseAndBrainDiagnosticsCard
import com.example.ui.components.GitHubLiveExplorerCard
import com.example.ui.components.GmailProviderBridgeCard
import com.example.ui.components.SupabaseLiveExplorerCard
import com.example.ui.components.TermuxCommandRunnerCard
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianBase
import com.example.ui.theme.RoseGold
import com.example.viewmodel.AnayaViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

@Composable
fun TechHubScreen(
    viewModel: AnayaViewModel,
    onNavigateToCompanion: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    val firebaseHealth by viewModel.firebaseHealth.collectAsStateWithLifecycle()
    val ultraBrainEnabled by viewModel.ultraBrainEnabled.collectAsStateWithLifecycle()
    val gitHubState by viewModel.gitHubState.collectAsStateWithLifecycle()
    val supabaseHealth by viewModel.supabaseHealth.collectAsStateWithLifecycle()
    val supabaseDataState by viewModel.supabaseDataState.collectAsStateWithLifecycle()
    val currentUser = Firebase.auth.currentUser

    val apkCommand = remember {
        DeviceBridge.buildTermuxApkGoogleAuthScript()
    }

    val fileInspectorLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val pair = DeviceBridge.readDocumentSnippet(context, uri)
            if (pair != null && pair.second.isNotBlank()) {
                viewModel.attachFile(pair)
                onShowMessage("Loaded '${pair.first}' — ask Anaya about it!")
                onNavigateToCompanion()
            } else {
                onShowMessage("Could not read text from that file.")
            }
        }
    }

    val saveScriptLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
        if (uri != null) {
            val saved = DeviceBridge.writeTextToUri(context, uri, apkCommand)
            onShowMessage(if (saved) "Saved build script to device!" else "Could not save file.")
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text(
                text = "Jarvis Tech, Cloud & Dev Hub",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Live Firebase, Google Cloud, GitHub Repo Explorer, Termux Automation, and connected apps.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            DigitalJarvisCommandDeckCard(onShowMessage = onShowMessage)
        }

        item {
            FirebaseAndBrainDiagnosticsCard(
                health = firebaseHealth,
                ultraBrainEnabled = ultraBrainEnabled,
                onToggleUltraBrain = { viewModel.setUltraBrainEnabled(it) },
                onRunFirebasePing = { viewModel.runFirebaseHealthPing() },
                onShowMessage = onShowMessage
            )
        }

        item {
            GitHubLiveExplorerCard(
                gitHubState = gitHubState,
                onSearchRepos = { viewModel.searchGitHubRepos(it) },
                onFetchUserRepos = { viewModel.fetchGitHubUserRepos(it) },
                onAnalyzeRepo = { repo ->
                    viewModel.prepareGitHubRepoForAi(repo) {
                        onNavigateToCompanion()
                    }
                },
                onShowMessage = onShowMessage
            )
        }

        item {
            SupabaseLiveExplorerCard(
                health = supabaseHealth,
                dataState = supabaseDataState,
                onPingSupabase = { viewModel.pingSupabase() },
                onQueryTable = { viewModel.querySupabaseTable(it) },
                onInsertRow = { table, payload -> viewModel.insertSupabaseRow(table, payload) },
                onShowMessage = onShowMessage
            )
        }

        item {
            GmailProviderBridgeCard(
                signedInEmail = currentUser?.email,
                displayName = currentUser?.displayName ?: "Friend",
                onSwitchGoogleAccount = {
                    onGoogleSignInClicked(
                        context = context,
                        credentialManager = credentialManager,
                        onAuthSuccess = { onShowMessage("Gmail & Google Provider account switched!") },
                        onAuthError = { err -> onShowMessage(err) },
                        scope = scope
                    )
                },
                onShowMessage = onShowMessage
            )
        }

        item {
            TermuxCommandRunnerCard(onShowMessage = onShowMessage)
        }

        // Social & Dev App Launchers
        item {
            SectionTitle("Connected Apps & Developer Tools")
            Spacer(modifier = Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    HubActionTile(
                        title = "WhatsApp",
                        subtitle = "Open chats",
                        icon = Icons.AutoMirrored.Rounded.Chat,
                        accent = CyanPulse,
                        isInstalled = DeviceBridge.isAppInstalled(context, SupportedApp.WHATSAPP.packageName),
                        modifier = Modifier.weight(1f).testTag("launch_whatsapp"),
                        onClick = { DeviceBridge.launchSupportedApp(context, SupportedApp.WHATSAPP) }
                    )
                    HubActionTile(
                        title = "Instagram",
                        subtitle = "Open feed & reels",
                        icon = Icons.Rounded.CameraAlt,
                        accent = RoseGold,
                        isInstalled = DeviceBridge.isAppInstalled(context, SupportedApp.INSTAGRAM.packageName),
                        modifier = Modifier.weight(1f).testTag("launch_instagram"),
                        onClick = { DeviceBridge.launchSupportedApp(context, SupportedApp.INSTAGRAM) }
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    HubActionTile(
                        title = "Facebook",
                        subtitle = "Open posts",
                        icon = Icons.Rounded.Public,
                        accent = ElectricViolet,
                        isInstalled = DeviceBridge.isAppInstalled(context, SupportedApp.FACEBOOK.packageName),
                        modifier = Modifier.weight(1f).testTag("launch_facebook"),
                        onClick = { DeviceBridge.launchSupportedApp(context, SupportedApp.FACEBOOK) }
                    )
                    HubActionTile(
                        title = "Telegram",
                        subtitle = "Channels & DMs",
                        icon = Icons.AutoMirrored.Rounded.Chat,
                        accent = CyanPulse,
                        isInstalled = DeviceBridge.isAppInstalled(context, SupportedApp.TELEGRAM.packageName),
                        modifier = Modifier.weight(1f).testTag("launch_telegram"),
                        onClick = { DeviceBridge.launchSupportedApp(context, SupportedApp.TELEGRAM) }
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    HubActionTile(
                        title = "X / Twitter",
                        subtitle = "Post & threads",
                        icon = Icons.Rounded.Tag,
                        accent = RoseGold,
                        isInstalled = DeviceBridge.isAppInstalled(context, SupportedApp.TWITTER_X.packageName),
                        modifier = Modifier.weight(1f).testTag("launch_twitter"),
                        onClick = { DeviceBridge.launchSupportedApp(context, SupportedApp.TWITTER_X) }
                    )
                    HubActionTile(
                        title = "Termux",
                        subtitle = "Open terminal",
                        icon = Icons.Rounded.Terminal,
                        accent = CyanPulse,
                        isInstalled = DeviceBridge.isAppInstalled(context, SupportedApp.TERMUX.packageName),
                        modifier = Modifier.weight(1f).testTag("launch_termux"),
                        onClick = {
                            val opened = DeviceBridge.launchSupportedApp(context, SupportedApp.TERMUX)
                            if (!opened) onShowMessage("Termux not installed — opening Termux official page")
                        }
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    HubActionTile(
                        title = "GitHub",
                        subtitle = "Repos & commits",
                        icon = Icons.Rounded.Code,
                        accent = RoseGold,
                        isInstalled = DeviceBridge.isAppInstalled(context, SupportedApp.GITHUB.packageName),
                        modifier = Modifier.weight(1f).testTag("launch_github"),
                        onClick = { DeviceBridge.launchSupportedApp(context, SupportedApp.GITHUB) }
                    )
                    HubActionTile(
                        title = "YouTube",
                        subtitle = "Watch & creator",
                        icon = Icons.Rounded.PlayCircle,
                        accent = ElectricViolet,
                        isInstalled = DeviceBridge.isAppInstalled(context, SupportedApp.YOUTUBE.packageName),
                        modifier = Modifier.weight(1f).testTag("launch_youtube"),
                        onClick = { DeviceBridge.launchSupportedApp(context, SupportedApp.YOUTUBE) }
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    HubActionTile(
                        title = "Chrome",
                        subtitle = "Web browser",
                        icon = Icons.Rounded.Language,
                        accent = CyanPulse,
                        isInstalled = DeviceBridge.isAppInstalled(context, SupportedApp.CHROME.packageName),
                        modifier = Modifier.weight(1f).testTag("launch_chrome"),
                        onClick = { DeviceBridge.launchSupportedApp(context, SupportedApp.CHROME) }
                    )
                    HubActionTile(
                        title = "Gmail",
                        subtitle = "Emails & alerts",
                        icon = Icons.Rounded.Email,
                        accent = RoseGold,
                        isInstalled = DeviceBridge.isAppInstalled(context, SupportedApp.GMAIL.packageName),
                        modifier = Modifier.weight(1f).testTag("launch_gmail"),
                        onClick = { DeviceBridge.launchSupportedApp(context, SupportedApp.GMAIL) }
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    HubActionTile(
                        title = "Google",
                        subtitle = "Search & web",
                        icon = Icons.Rounded.Public,
                        accent = CyanPulse,
                        isInstalled = DeviceBridge.isAppInstalled(context, SupportedApp.GOOGLE_SEARCH.packageName),
                        modifier = Modifier.weight(1f).testTag("launch_google_search"),
                        onClick = { DeviceBridge.launchSupportedApp(context, SupportedApp.GOOGLE_SEARCH) }
                    )
                    HubActionTile(
                        title = "Google Drive",
                        subtitle = "Cloud files",
                        icon = Icons.Rounded.FolderOpen,
                        accent = ElectricViolet,
                        isInstalled = DeviceBridge.isAppInstalled(context, SupportedApp.GOOGLE_DRIVE.packageName),
                        modifier = Modifier.weight(1f).testTag("launch_google_drive"),
                        onClick = { DeviceBridge.launchSupportedApp(context, SupportedApp.GOOGLE_DRIVE) }
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    HubActionTile(
                        title = "Camera",
                        subtitle = "Snap for Anaya",
                        icon = Icons.Rounded.CameraAlt,
                        accent = CyanPulse,
                        isInstalled = true,
                        modifier = Modifier.weight(1f).testTag("launch_camera"),
                        onClick = { DeviceBridge.launchSupportedApp(context, SupportedApp.CAMERA) }
                    )
                    HubActionTile(
                        title = "Inspect File",
                        subtitle = "Send file to Anaya",
                        icon = Icons.Rounded.FolderOpen,
                        accent = ElectricViolet,
                        isInstalled = true,
                        modifier = Modifier.weight(1f).testTag("inspect_file_tile"),
                        onClick = {
                            fileInspectorLauncher.launch(arrayOf("text/*", "application/json", "*/*"))
                        }
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    HubActionTile(
                        title = "Supabase",
                        subtitle = "Postgres & Edge DB",
                        icon = Icons.Rounded.Build,
                        accent = EmeraldOnline,
                        isInstalled = supabaseHealth.connected,
                        modifier = Modifier.weight(1f).testTag("launch_supabase"),
                        onClick = { DeviceBridge.launchSupportedApp(context, SupportedApp.SUPABASE) }
                    )
                    HubActionTile(
                        title = "Firebase",
                        subtitle = "Console & Auth",
                        icon = Icons.Rounded.Public,
                        accent = RoseGold,
                        isInstalled = firebaseHealth.authConnected,
                        modifier = Modifier.weight(1f).testTag("launch_firebase"),
                        onClick = { DeviceBridge.launchSupportedApp(context, SupportedApp.FIREBASE_CONSOLE) }
                    )
                }
            }
        }

        // Device & Power Settings Shortcuts
        item {
            SectionTitle("Device & System Controls")
            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Android lets apps open system panels safely without root access (silent hardware power-off is restricted by Android OS).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { DeviceBridge.openSettingsScreen(context, Settings.ACTION_WIFI_SETTINGS) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Wifi, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Wi-Fi")
                        }
                        OutlinedButton(
                            onClick = { DeviceBridge.openSettingsScreen(context, Settings.ACTION_BLUETOOTH_SETTINGS) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Bluetooth, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Bluetooth")
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { DeviceBridge.openSettingsScreen(context, Settings.ACTION_BATTERY_SAVER_SETTINGS) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.BatteryChargingFull, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Power / Battery")
                        }
                        OutlinedButton(
                            onClick = { DeviceBridge.openSettingsScreen(context, Settings.ACTION_SETTINGS) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Settings, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("All Settings")
                        }
                    }
                }
            }
        }

        // APK Build & Termux Workflow Cheat Sheet
        item {
            SectionTitle("Android APK Build & Termux Commands")
            Spacer(modifier = Modifier.height(6.dp))

            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, CyanPulse.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Android, contentDescription = null, tint = CyanPulse, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Gradle APK Build Script",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        color = ObsidianBase,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = apkCommand,
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = CyanPulse,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = {
                                DeviceBridge.copyToClipboard(context, "APK Build Script", apkCommand)
                                onShowMessage("Build commands copied!")
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Copy")
                        }
                        OutlinedButton(
                            onClick = { saveScriptLauncher.launch("build_anaya_apk.sh") },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.SaveAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Save .sh")
                        }
                        Button(
                            onClick = {
                                val res = DeviceBridge.runTermuxCommand(context, apkCommand)
                                onShowMessage(DeviceBridge.termuxResultMessage(res))
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldOnline,
                                contentColor = ObsidianBase
                            ),
                            modifier = Modifier.weight(1.1f)
                        ) {
                            Icon(Icons.Rounded.Terminal, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Run", fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            viewModel.saveQuickDraft(
                                category = DraftCategory.APK_BUILD,
                                title = "Gradle Debug APK Build",
                                content = apkCommand
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CyanPulse,
                            contentColor = ObsidianBase
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Build, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save to Studio Vault", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onBackground
    )
}

@Composable
private fun HubActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    isInstalled: Boolean = false,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(26.dp)
                )
                Surface(
                    color = (if (isInstalled) EmeraldOnline else accent).copy(alpha = 0.16f),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = if (isInstalled) "App" else "Web",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isInstalled) EmeraldOnline else accent,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
