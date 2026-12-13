package com.example.ui.components

import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Wifi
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import com.example.device.DeviceBridge
import com.example.device.GitHubRepoSummary
import com.example.model.SupportedApp
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianBase
import com.example.ui.theme.RoseGold
import com.example.viewmodel.FirebaseHealthStatus
import com.example.viewmodel.GitHubUiState

import com.example.auth.getAppSigningFingerprints

@Composable
fun FirebaseAndBrainDiagnosticsCard(
    health: FirebaseHealthStatus,
    ultraBrainEnabled: Boolean,
    onToggleUltraBrain: (Boolean) -> Unit,
    onRunFirebasePing: () -> Unit,
    onShowMessage: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val signingInfo = remember(context) { getAppSigningFingerprints(context) }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, ElectricViolet.copy(alpha = 0.55f)),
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
                        imageVector = Icons.Rounded.CloudDone,
                        contentDescription = null,
                        tint = EmeraldOnline,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Firebase • Google • Ultra Brain",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (health.authConnected) {
                                "Google Signed In: ${health.userEmailOrUid}"
                            } else {
                                "Auth session pending"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = CyanPulse,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                FilterChip(
                    selected = ultraBrainEnabled,
                    onClick = { onToggleUltraBrain(!ultraBrainEnabled) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Psychology,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = { Text(if (ultraBrainEnabled) "Ultra ON" else "Standard") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ElectricViolet.copy(alpha = 0.24f),
                        selectedLabelColor = ElectricViolet
                    )
                )
            }

            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = health.statusDetail,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (health.firestoreLatencyMs != null) EmeraldOnline else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f).padding(end = 8.dp)
                    )
                    OutlinedButton(
                        onClick = onRunFirebasePing,
                        enabled = !health.checking,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.height(34.dp).testTag("firebase_ping_button")
                    ) {
                        if (health.checking) {
                            CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp, color = CyanPulse)
                        } else {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Ping", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
            ) {
                val googleTargets = listOf(
                    SupportedApp.FIREBASE_CONSOLE,
                    SupportedApp.GOOGLE_CLOUD,
                    SupportedApp.GOOGLE_AI_STUDIO,
                    SupportedApp.GOOGLE_COLAB,
                    SupportedApp.GOOGLE_DRIVE
                )
                googleTargets.forEach { target ->
                    OutlinedButton(
                        onClick = { DeviceBridge.launchSupportedApp(context, target) },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp), tint = CyanPulse)
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(target.label, style = MaterialTheme.typography.labelSmall, color = CyanPulse)
                    }
                }
            }

            Surface(
                color = ObsidianBase,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, CyanPulse.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(12.dp)
                ) {
                    Text(
                        text = "Termux APK Google Sign-In SHA-1 Guard",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = CyanPulse
                    )
                    Text(
                        text = "SHA-1: ${signingInfo.sha1Colon}\nSHA-256: ${signingInfo.sha256Colon}",
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = {
                                DeviceBridge.copyToClipboard(context, "App Signing SHA-1", signingInfo.sha1Colon)
                                onShowMessage("Copied SHA-1! Paste in Firebase Console → Android App.")
                            },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.weight(1f).height(34.dp).testTag("hub_copy_sha1_button")
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Copy SHA-1", style = MaterialTheme.typography.labelSmall)
                        }
                        OutlinedButton(
                            onClick = {
                                DeviceBridge.copyToClipboard(context, "App Signing SHA-256", signingInfo.sha256Colon)
                                onShowMessage("Copied SHA-256 fingerprint!")
                            },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.weight(1f).height(34.dp)
                        ) {
                            Text("Copy SHA-256", style = MaterialTheme.typography.labelSmall, color = RoseGold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GitHubLiveExplorerCard(
    gitHubState: GitHubUiState,
    onSearchRepos: (String) -> Unit,
    onFetchUserRepos: (String) -> Unit,
    onAnalyzeRepo: (GitHubRepoSummary) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    var queryInput by remember { mutableStateOf("") }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, RoseGold.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Code, contentDescription = null, tint = RoseGold, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "GitHub Live Repo Explorer",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Search live public repos, fetch @username projects, clone to Termux, or analyze with AI",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            OutlinedTextField(
                value = queryInput,
                onValueChange = { queryInput = it },
                label = { Text("GitHub repo topic or @username") },
                placeholder = { Text("e.g. @torvalds or android jetpack compose") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("github_search_input")
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = { onSearchRepos(queryInput) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RoseGold, contentColor = ObsidianBase),
                    modifier = Modifier.weight(1f).testTag("github_search_button")
                ) {
                    Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Search Repos", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = { onFetchUserRepos(queryInput) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).testTag("github_user_button")
                ) {
                    Text("@User Repos", color = CyanPulse)
                }
            }

            when (gitHubState) {
                is GitHubUiState.Loading -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = RoseGold)
                        Text("Querying GitHub API…", style = MaterialTheme.typography.bodySmall, color = RoseGold)
                    }
                }
                is GitHubUiState.Error -> {
                    Text(gitHubState.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
                is GitHubUiState.Success -> {
                    Text(
                        text = "${gitHubState.sourceLabel} • ${gitHubState.repos.size} results",
                        style = MaterialTheme.typography.labelMedium,
                        color = EmeraldOnline
                    )
                    if (gitHubState.repos.isEmpty()) {
                        Text(
                            text = "No matching public repositories found.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        gitHubState.repos.take(4).forEach { repo ->
                            Surface(
                                color = ObsidianBase,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.padding(12.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = repo.fullName,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = CyanPulse,
                                            modifier = Modifier.weight(1f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Rounded.Star, contentDescription = null, tint = RoseGold, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(3.dp))
                                            Text(
                                                text = "${repo.stars} • ${repo.language}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = RoseGold
                                            )
                                        }
                                    }
                                    if (repo.description.isNotBlank()) {
                                        Text(
                                            text = repo.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                        OutlinedButton(
                                            onClick = {
                                                val cmd = "git clone ${repo.cloneUrl} && cd ${repo.name}"
                                                val res = DeviceBridge.runTermuxCommand(context, cmd)
                                                onShowMessage(
                                                    if (res == DeviceBridge.TermuxDispatchResult.SENT_TO_TERMUX_SERVICE) {
                                                        "Cloning ${repo.name} in Termux!"
                                                    } else {
                                                        "Clone command copied! Open Termux to paste."
                                                    }
                                                )
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                            modifier = Modifier.weight(1f).height(34.dp)
                                        ) {
                                            Icon(Icons.Rounded.Terminal, contentDescription = null, modifier = Modifier.size(13.dp))
                                            Spacer(modifier = Modifier.width(3.dp))
                                            Text("Clone", style = MaterialTheme.typography.labelSmall)
                                        }
                                        OutlinedButton(
                                            onClick = { DeviceBridge.openUrl(context, repo.htmlUrl) },
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                            modifier = Modifier.weight(1f).height(34.dp)
                                        ) {
                                            Text("Open", style = MaterialTheme.typography.labelSmall, color = CyanPulse)
                                        }
                                        Button(
                                            onClick = { onAnalyzeRepo(repo) },
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet, contentColor = ObsidianBase),
                                            modifier = Modifier.weight(1.2f).height(34.dp)
                                        ) {
                                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(13.dp))
                                            Spacer(modifier = Modifier.width(3.dp))
                                            Text("AI Inspect", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                else -> {}
            }
        }
    }
}

@Composable
fun TermuxCommandRunnerCard(
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val termuxInstalled = remember(context) { DeviceBridge.isAppInstalled(context, SupportedApp.TERMUX.packageName) }
    var hasTermuxPerm by remember { mutableStateOf(DeviceBridge.hasTermuxCommandPermission(context)) }
    val termuxPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasTermuxPerm = granted
        onShowMessage(
            if (granted) "Termux RUN_COMMAND permission granted! Ready for 1-tap builds."
            else "Permission skipped — commands copy & open Termux directly."
        )
    }

    val presets = remember {
        listOf(
            "1-Tap Setup" to DeviceBridge.buildTermuxOneClickSetupScript(),
            "APK + Google Auth" to DeviceBridge.buildTermuxApkGoogleAuthScript(),
            "Web Server :8080" to "mkdir -p ~/anaya-apps && cd ~/anaya-apps && python -m http.server 8080",
            "Firebase + GH CLI" to "pkg install -y nodejs-lts gh && npm install -g firebase-tools && firebase login --no-localhost"
        )
    }
    var commandText by remember { mutableStateOf(presets.first().second) }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, CyanPulse.copy(alpha = 0.45f)),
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
                    Icon(Icons.Rounded.Terminal, contentDescription = null, tint = CyanPulse, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Termux Automation Bridge",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = when {
                                !termuxInstalled -> "Termux not installed • Tap Run to open F-Droid / Termux install"
                                hasTermuxPerm -> "Termux Connected • Direct RUN_COMMAND ready"
                                else -> "Termux installed • Allow permission once for 1-tap auto-run"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (termuxInstalled && hasTermuxPerm) EmeraldOnline else RoseGold
                        )
                    }
                }
                if (termuxInstalled && !hasTermuxPerm) {
                    OutlinedButton(
                        onClick = { termuxPermLauncher.launch(DeviceBridge.TERMUX_RUN_COMMAND_PERMISSION) },
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.height(34.dp).testTag("grant_termux_perm_button")
                    ) {
                        Text("Allow", style = MaterialTheme.typography.labelSmall, color = CyanPulse)
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
            ) {
                presets.forEach { (label, cmd) ->
                    FilterChip(
                        selected = commandText == cmd,
                        onClick = { commandText = cmd },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyanPulse.copy(alpha = 0.2f),
                            selectedLabelColor = CyanPulse
                        )
                    )
                }
            }

            OutlinedTextField(
                value = commandText,
                onValueChange = { commandText = it },
                label = { Text("Bash command for Termux") },
                textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                minLines = 2,
                maxLines = 4,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("termux_command_input")
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = {
                        DeviceBridge.copyToClipboard(context, "Termux Command", commandText)
                        onShowMessage("Command copied to clipboard!")
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Copy")
                }
                Button(
                    onClick = {
                        val res = DeviceBridge.runTermuxCommand(context, commandText)
                        onShowMessage(DeviceBridge.termuxResultMessage(res))
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CyanPulse, contentColor = ObsidianBase),
                    modifier = Modifier.weight(1.3f).testTag("run_termux_button")
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Run in Termux", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun SupabaseLiveExplorerCard(
    health: com.example.device.SupabaseHealthInfo,
    dataState: com.example.viewmodel.SupabaseDataUiState,
    onPingSupabase: () -> Unit,
    onQueryTable: (String) -> Unit,
    onInsertRow: (String, String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    var tableInput by remember { mutableStateOf(health.discoveredTables.firstOrNull() ?: "notes") }
    var jsonInput by remember { mutableStateOf("{\"title\":\"Hello from Anaya\",\"owner\":\"Mashroof Malik\"}") }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, EmeraldOnline.copy(alpha = 0.52f)),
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Supabase Postgres & REST Access",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldOnline
                    )
                    Text(
                        text = if (health.configured) {
                            "Host: ${health.projectHost}"
                        } else {
                            "Add SUPABASE_URL & SUPABASE_ANON_KEY in AI Studio Secrets"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OutlinedButton(
                    onClick = onPingSupabase,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.height(34.dp).testTag("supabase_ping_button")
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(14.dp), tint = EmeraldOnline)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Connect", style = MaterialTheme.typography.labelSmall, color = EmeraldOnline)
                }
            }

            Text(
                text = health.statusDetail,
                style = MaterialTheme.typography.bodySmall,
                color = if (health.connected) EmeraldOnline else MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (health.discoveredTables.isNotEmpty()) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                ) {
                    health.discoveredTables.forEach { tbl ->
                        FilterChip(
                            selected = tableInput == tbl,
                            onClick = {
                                tableInput = tbl
                                onQueryTable(tbl)
                            },
                            label = { Text(tbl) }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = tableInput,
                onValueChange = { tableInput = it },
                label = { Text("Supabase Table Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("supabase_table_input")
            )

            OutlinedTextField(
                value = jsonInput,
                onValueChange = { jsonInput = it },
                label = { Text("JSON Row Payload (Insert)") },
                textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                minLines = 2,
                maxLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = { onQueryTable(tableInput) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldOnline, contentColor = ObsidianBase),
                    modifier = Modifier.weight(1f).testTag("supabase_query_button")
                ) {
                    Text("Query Table", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = { onInsertRow(tableInput, jsonInput) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).testTag("supabase_insert_button")
                ) {
                    Text("Insert Row", color = CyanPulse)
                }
            }

            when (dataState) {
                is com.example.viewmodel.SupabaseDataUiState.Loading -> {
                    AuroraStatusPill(
                        label = "Searching…",
                        mode = AuroraPillMode.SEARCHING,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                is com.example.viewmodel.SupabaseDataUiState.Error -> {
                    Text(dataState.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
                is com.example.viewmodel.SupabaseDataUiState.Success -> {
                    Surface(
                        color = ObsidianBase,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, EmeraldOnline.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "Table: ${dataState.tableName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldOnline
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = dataState.jsonResult.take(1200),
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = CyanPulse
                            )
                        }
                    }
                }
                else -> {}
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { DeviceBridge.openSupabaseDashboard(context) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Supabase Studio")
                }
                OutlinedButton(
                    onClick = {
                        val cli = "npx supabase init && npx supabase login && npx supabase start"
                        val res = DeviceBridge.runTermuxCommand(context, cli)
                        onShowMessage(DeviceBridge.termuxResultMessage(res))
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Terminal, contentDescription = null, modifier = Modifier.size(15.dp), tint = CyanPulse)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Termux CLI", color = CyanPulse)
                }
            }
        }
    }
}

@Composable
fun GmailProviderBridgeCard(
    signedInEmail: String?,
    displayName: String,
    onSwitchGoogleAccount: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    var toEmail by remember { mutableStateOf(signedInEmail.orEmpty()) }
    var subject by remember { mutableStateOf("Anaya Studio Update") }
    var body by remember { mutableStateOf("Assalam-o-Alaikum! Sent directly from Mashroof Malik's Anaya AI Studio.") }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, RoseGold.copy(alpha = 0.5f)),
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Gmail Provider & Login Access",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = RoseGold
                    )
                    Text(
                        text = if (!signedInEmail.isNullOrBlank()) {
                            "Signed in: $displayName ($signedInEmail)"
                        } else {
                            "Signed in with Google ID • Ready for Gmail"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = CyanPulse,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OutlinedButton(
                    onClick = onSwitchGoogleAccount,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.height(34.dp).testTag("hub_switch_gmail_button")
                ) {
                    Text("Switch Gmail", style = MaterialTheme.typography.labelSmall, color = RoseGold)
                }
            }

            OutlinedTextField(
                value = toEmail,
                onValueChange = { toEmail = it },
                label = { Text("Recipient Gmail / Email") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = subject,
                onValueChange = { subject = it },
                label = { Text("Email Subject") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = body,
                onValueChange = { body = it },
                label = { Text("Message Body") },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = {
                        DeviceBridge.composeGmail(context, toEmail, subject, body)
                        onShowMessage("Opening Gmail composer…")
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RoseGold, contentColor = ObsidianBase),
                    modifier = Modifier.weight(1f).testTag("compose_gmail_button")
                ) {
                    Text("Send via Gmail", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = { DeviceBridge.openGmailInbox(context) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Open Inbox", color = CyanPulse)
                }
            }
        }
    }
}

@Composable
fun DigitalJarvisCommandDeckCard(
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    var telemetry by remember { mutableStateOf(DeviceBridge.readDeviceTelemetry(context)) }
    var torchOn by remember { mutableStateOf(false) }

    var timerRunning by remember { mutableStateOf(false) }
    var elapsedTenths by remember { mutableLongStateOf(0L) }
    var urlInput by remember { mutableStateOf("https://") }

    LaunchedEffect(timerRunning) {
        while (timerRunning) {
            delay(100L)
            elapsedTenths += 1L
        }
    }

    val mins = (elapsedTenths / 600L)
    val secs = (elapsedTenths / 10L) % 60L
    val tenths = elapsedTenths % 10L
    val stopwatchDisplay = "%02d:%02d.%d".format(mins, secs, tenths)

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, CyanPulse.copy(alpha = 0.55f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("digital_command_deck")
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
                    Icon(Icons.Rounded.Speed, contentDescription = null, tint = CyanPulse, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Digital Telemetry & Controls",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Live Android hardware sensors, torch, volume & digital focus clock",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                OutlinedButton(
                    onClick = { telemetry = DeviceBridge.readDeviceTelemetry(context) },
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.height(34.dp)
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Refresh device telemetry", modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Scan", style = MaterialTheme.typography.labelSmall)
                }
            }

            // Live Battery + Network Telemetry Row
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Surface(
                    color = ObsidianBase,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, EmeraldOnline.copy(alpha = 0.35f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.BatteryChargingFull,
                            contentDescription = "Battery level",
                            tint = if (telemetry.isCharging) EmeraldOnline else CyanPulse,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "${telemetry.batteryPct}% ${if (telemetry.isCharging) "• Charging" else ""}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldOnline
                            )
                            Text(
                                text = "Temp ${"%.1f".format(telemetry.tempCelsius)}°C",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Surface(
                    color = ObsidianBase,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, CyanPulse.copy(alpha = 0.35f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(if (telemetry.isOnline) EmeraldOnline else RoseGold)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = telemetry.networkLabel,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = CyanPulse,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Network Bus",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Hardware Actions: Flashlight Torch + Volume Slider + Sound + Display
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = {
                        val next = !torchOn
                        val ok = DeviceBridge.setTorchEnabled(context, next)
                        if (ok) {
                            torchOn = next
                            onShowMessage(if (next) "Flashlight Torch ON" else "Flashlight Torch OFF")
                        } else {
                            onShowMessage("Camera flash hardware unavailable on this device.")
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (torchOn) RoseGold else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (torchOn) ObsidianBase else MaterialTheme.colorScheme.onSurface
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    modifier = Modifier.weight(1f).testTag("digital_torch_button")
                ) {
                    Icon(
                        imageVector = if (torchOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                        contentDescription = "Toggle flashlight",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(if (torchOn) "Torch ON" else "Torch OFF", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = { DeviceBridge.showSystemVolumePanel(context) },
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp), tint = CyanPulse)
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Volume UI", style = MaterialTheme.typography.labelMedium, color = CyanPulse)
                }

                OutlinedButton(
                    onClick = { DeviceBridge.openSettingsScreen(context, Settings.ACTION_DISPLAY_SETTINGS) },
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    modifier = Modifier.weight(0.9f)
                ) {
                    Text("Display", style = MaterialTheme.typography.labelMedium)
                }
            }

            // Digital Focus Timer / Stopwatch
            Surface(
                color = ObsidianBase,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, ElectricViolet.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Timer, contentDescription = null, tint = ElectricViolet, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("Digital Timer", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text = stopwatchDisplay,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = CyanPulse
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Button(
                            onClick = { timerRunning = !timerRunning },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (timerRunning) RoseGold else ElectricViolet,
                                contentColor = ObsidianBase
                            ),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Icon(
                                imageVector = if (timerRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (timerRunning) "Pause" else "Start", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = {
                                timerRunning = false
                                elapsedTenths = 0L
                            },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Text("Reset", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }

            // Quick URL / Localhost Dev Port Launcher
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = urlInput,
                    onValueChange = { urlInput = it },
                    label = { Text("Launch Web / Termux URL") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        val trimmed = urlInput.trim()
                        if (trimmed.length > 8) {
                            DeviceBridge.openUrl(context, trimmed)
                        } else {
                            onShowMessage("Enter a valid https:// or http://localhost URL.")
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CyanPulse, contentColor = ObsidianBase),
                    modifier = Modifier.height(50.dp)
                ) {
                    Icon(Icons.Rounded.Wifi, contentDescription = "Open URL", modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}


