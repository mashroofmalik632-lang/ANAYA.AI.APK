package com.example.ui.components

import android.annotation.SuppressLint
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.SaveAlt
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Visibility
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.device.DeviceBridge
import com.example.model.AppStack
import com.example.model.GeneratedAppBlueprint
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianBase
import com.example.ui.theme.RoseGold
import com.example.viewmodel.AppArchitectUiState

@Composable
fun AppArchitectSection(
    architectState: AppArchitectUiState,
    ultraBrainEnabled: Boolean,
    onToggleUltraBrain: (Boolean) -> Unit,
    onGenerateProject: (String, AppStack) -> Unit,
    onSaveFileToDevice: (fileName: String, content: String) -> Unit,
    onSaveBlueprintToVault: (GeneratedAppBlueprint) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    var selectedStack by remember { mutableStateOf(AppStack.WEB_LIVE) }
    var ideaInput by remember { mutableStateOf("") }
    var hasTermuxPerm by remember { mutableStateOf(DeviceBridge.hasTermuxCommandPermission(context)) }
    val termuxInstalled = remember(context) { DeviceBridge.isAppInstalled(context, com.example.model.SupportedApp.TERMUX.packageName) }
    val termuxPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasTermuxPerm = granted
        onShowMessage(
            if (granted) "Termux 1-tap build permission granted!"
            else "Grant denied — scripts still copy to clipboard & open Termux."
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Ultra Brain Status & Mode Header Card
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(
                1.dp,
                if (ultraBrainEnabled) ElectricViolet.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outline
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = Icons.Rounded.Psychology,
                            contentDescription = "Ultra Brain Architect",
                            tint = ElectricViolet,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Ultra Brain App Architect",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Multi-file apps • Live Web Runner • Termux • GitHub • Firebase",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyanPulse
                            )
                        }
                    }
                    FilterChip(
                        selected = ultraBrainEnabled,
                        onClick = { onToggleUltraBrain(!ultraBrainEnabled) },
                        label = {
                            Text(if (ultraBrainEnabled) "Ultra ON" else "Fast")
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricViolet.copy(alpha = 0.24f),
                            selectedLabelColor = ElectricViolet
                        )
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Target Stack Chips
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                ) {
                    AppStack.entries.forEach { stack ->
                        val selected = stack == selectedStack
                        FilterChip(
                            selected = selected,
                            onClick = { selectedStack = stack },
                            label = { Text(stack.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CyanPulse.copy(alpha = 0.22f),
                                selectedLabelColor = CyanPulse
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Quick Preset Idea Pills
                val quickIdeas = remember(selectedStack) {
                    when (selectedStack) {
                        AppStack.WEB_LIVE -> listOf(
                            "Neon Jarvis Dashboard + Scientific Calculator",
                            "Modern Animated Developer Portfolio",
                            "Interactive Snake / Space Arcade Game"
                        )
                        AppStack.ANDROID_KOTLIN -> listOf(
                            "Jetpack Compose Crypto & Expense Tracker",
                            "Material 3 Voice Notes App with Room",
                            "Firebase Auth + Real-Time Chat Screen"
                        )
                        AppStack.PYTHON_TERMUX -> listOf(
                            "Termux GitHub Repo Auto-Backup & Monitor",
                            "Python Telegram AI Bot using Asyncio",
                            "Termux Network & API Health Scanner"
                        )
                        AppStack.FIREBASE_FULLSTACK -> listOf(
                            "Firebase Cloud Todo & Team Sync Web App",
                            "Live Auth + Firestore Real-Time Poll App"
                        )
                        AppStack.SUPABASE_FULLSTACK -> listOf(
                            "Supabase Postgres Notes & Auth Web App",
                            "Realtime Supabase Inventory & Team Table"
                        )
                        AppStack.NODE_API -> listOf(
                            "Express REST API with JWT & Termux Runner",
                            "Webhook Automation Server for GitHub"
                        )
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                ) {
                    quickIdeas.forEach { sample ->
                        OutlinedButton(
                            onClick = { ideaInput = sample },
                            shape = RoundedCornerShape(50),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.height(32.dp)
                        ) {
                            Text(sample, style = MaterialTheme.typography.labelSmall, color = RoseGold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = ideaInput,
                    onValueChange = { ideaInput = it },
                    label = { Text("What app or software should Anaya build?") },
                    placeholder = { Text(selectedStack.samplePrompt) },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("architect_idea_input")
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        val prompt = ideaInput.trim().ifEmpty { selectedStack.samplePrompt }
                        if (ideaInput.isBlank()) ideaInput = prompt
                        onGenerateProject(prompt, selectedStack)
                    },
                    enabled = architectState !is AppArchitectUiState.Generating,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ElectricViolet,
                        contentColor = ObsidianBase
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("architect_build_button")
                ) {
                    if (architectState is AppArchitectUiState.Generating) {
                        Text("Architecting Multi-File Project…", fontWeight = FontWeight.Bold)
                    } else {
                        Icon(Icons.Rounded.RocketLaunch, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Build Complete App with Ultra Brain", fontWeight = FontWeight.Bold)
                    }
                }
                if (architectState is AppArchitectUiState.Generating) {
                    Spacer(modifier = Modifier.height(10.dp))
                    AuroraStatusPill(
                        label = "Planning…",
                        mode = AuroraPillMode.PLANNING,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Architect Output Display
        when (architectState) {
            is AppArchitectUiState.Error -> {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = architectState.message,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            is AppArchitectUiState.Success -> {
                val blueprint = architectState.blueprint
                var selectedFileIdx by remember(blueprint) { mutableIntStateOf(0) }
                var showLiveRunner by remember(blueprint) { mutableStateOf(blueprint.liveWebPreviewHtml.isNotBlank()) }

                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, CyanPulse.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = blueprint.appName,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = CyanPulse
                                )
                                Text(
                                    text = "${blueprint.stack.label} • ${blueprint.files.size} files generated",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = EmeraldOnline
                                )
                            }
                            if (blueprint.liveWebPreviewHtml.isNotBlank()) {
                                OutlinedButton(
                                    onClick = { showLiveRunner = !showLiveRunner },
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (showLiveRunner) "Hide Preview" else "Live Run")
                                }
                            }
                        }

                        if (blueprint.architectureSummary.isNotBlank()) {
                            Text(
                                text = blueprint.architectureSummary,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // Live Interactive HTML5/JS App Sandbox
                        AnimatedVisibility(visible = showLiveRunner && blueprint.liveWebPreviewHtml.isNotBlank()) {
                            LiveWebAppRunnerBox(
                                htmlContent = blueprint.liveWebPreviewHtml,
                                onSaveHtml = {
                                    val slug = blueprint.appName.lowercase().replace(Regex("[^a-z0-9]+"), "_").ifBlank { "anaya_app" }
                                    onSaveFileToDevice("${slug}_preview.html", blueprint.liveWebPreviewHtml)
                                }
                            )
                        }

                        // Multi-File Source Code Explorer
                        if (blueprint.files.isNotEmpty()) {
                            val safeIndex = selectedFileIdx.coerceIn(0, blueprint.files.lastIndex)
                            val activeFile = blueprint.files[safeIndex]

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Rounded.Code, contentDescription = null, tint = RoseGold, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Generated Project Files",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = RoseGold
                                )
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                            ) {
                                blueprint.files.forEachIndexed { idx, file ->
                                    FilterChip(
                                        selected = idx == safeIndex,
                                        onClick = { selectedFileIdx = idx },
                                        label = { Text(file.path.substringAfterLast("/")) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = RoseGold.copy(alpha = 0.22f),
                                            selectedLabelColor = RoseGold
                                        )
                                    )
                                }
                            }

                            Surface(
                                color = ObsidianBase,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, CyanPulse.copy(alpha = 0.28f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "${activeFile.path} (${activeFile.language})",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = RoseGold
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = activeFile.code.take(3500),
                                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                        color = CyanPulse,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(220.dp)
                                            .verticalScroll(rememberScrollState())
                                    )
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                OutlinedButton(
                                    onClick = {
                                        DeviceBridge.copyToClipboard(context, activeFile.path, activeFile.code)
                                        onShowMessage("Copied ${activeFile.path}")
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Copy File")
                                }
                                OutlinedButton(
                                    onClick = {
                                        onSaveFileToDevice(activeFile.path.substringAfterLast("/"), activeFile.code)
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.SaveAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Save File")
                                }
                            }
                        }

                        // Firebase Setup Notes
                        if (blueprint.firebaseNotes.isNotBlank()) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "Firebase & Cloud Wiring",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = EmeraldOnline
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = blueprint.firebaseNotes,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        val fullTermuxScript = remember(blueprint) {
                            DeviceBridge.buildBulletproofTermuxScript(blueprint)
                        }

                        if (termuxInstalled && !hasTermuxPerm) {
                            OutlinedButton(
                                onClick = { termuxPermLauncher.launch(DeviceBridge.TERMUX_RUN_COMMAND_PERMISSION) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Enable 1-Tap Termux Auto-Run Permission", color = CyanPulse)
                            }
                        }

                        // 1-Tap Termux Build & GitHub Actions Bar
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = {
                                    val result = DeviceBridge.runTermuxCommand(context, fullTermuxScript)
                                    onShowMessage(DeviceBridge.termuxResultMessage(result))
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CyanPulse,
                                    contentColor = ObsidianBase
                                ),
                                modifier = Modifier.weight(1.1f)
                            ) {
                                Icon(Icons.Rounded.Terminal, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Build in Termux", fontWeight = FontWeight.Bold)
                            }

                            OutlinedButton(
                                onClick = {
                                    val slug = blueprint.appName.lowercase().replace(Regex("[^a-z0-9]+"), "_").ifBlank { "anaya_app" }
                                    onSaveFileToDevice("build_${slug}.sh", fullTermuxScript)
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(0.8f)
                            ) {
                                Icon(Icons.Rounded.SaveAlt, contentDescription = null, modifier = Modifier.size(15.dp), tint = CyanPulse)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(".sh", color = CyanPulse)
                            }

                            OutlinedButton(
                                onClick = {
                                    DeviceBridge.copyToClipboard(context, "GitHub Push Script", blueprint.githubWorkflowCommands)
                                    val slug = blueprint.appName.lowercase().replace(Regex("[^a-z0-9-]+"), "-")
                                    DeviceBridge.openGitHubNewRepo(context, slug, blueprint.architectureSummary.take(100))
                                    onShowMessage("Git commands copied! Create repo on GitHub & push.")
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(0.95f)
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(15.dp), tint = RoseGold)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("GitHub", color = RoseGold)
                            }
                        }

                        Button(
                            onClick = { onSaveBlueprintToVault(blueprint) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = RoseGold,
                                contentColor = ObsidianBase
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.BookmarkAdd, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Save Project Blueprint to Cloud Vault", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            else -> {}
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun LiveWebAppRunnerBox(
    htmlContent: String,
    onSaveHtml: () -> Unit
) {
    Surface(
        color = ObsidianBase,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, EmeraldOnline.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = EmeraldOnline, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Interactive Live App Runner",
                        style = MaterialTheme.typography.labelLarge,
                        color = EmeraldOnline
                    )
                }
                OutlinedButton(
                    onClick = onSaveHtml,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                    modifier = Modifier.height(30.dp)
                ) {
                    Text("Export HTML", style = MaterialTheme.typography.labelSmall, color = CyanPulse)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            AndroidView(
                factory = { ctx ->
                    WebView(ctx).apply {
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.useWideViewPort = true
                        settings.loadWithOverviewMode = true
                        settings.allowFileAccess = false
                        settings.cacheMode = WebSettings.LOAD_NO_CACHE
                        webViewClient = WebViewClient()
                        tag = htmlContent
                        loadDataWithBaseURL("https://anaya.local/", htmlContent, "text/html", "UTF-8", null)
                    }
                },
                update = { webView ->
                    if (webView.tag != htmlContent) {
                        webView.tag = htmlContent
                        webView.loadDataWithBaseURL("https://anaya.local/", htmlContent, "text/html", "UTF-8", null)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(320.dp)
            )
        }
    }
}
