package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.SaveAlt
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Terminal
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.device.DeviceBridge
import com.example.model.DraftCategory
import com.example.model.StudioDraft
import com.example.model.SupportedApp
import com.example.model.safeEnum
import com.example.ui.components.AppArchitectSection
import com.example.ui.components.AuroraPillMode
import com.example.ui.components.AuroraStatusPill
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianBase
import com.example.ui.theme.RoseGold
import com.example.viewmodel.AiGenerationState
import com.example.viewmodel.AnayaViewModel
import com.example.viewmodel.StreamUiState

@Composable
fun StudioScreen(
    viewModel: AnayaViewModel,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val draftsState by viewModel.draftsState.collectAsStateWithLifecycle()
    val studioAiState by viewModel.studioAiState.collectAsStateWithLifecycle()
    val architectState by viewModel.appArchitectState.collectAsStateWithLifecycle()
    val ultraBrainEnabled by viewModel.ultraBrainEnabled.collectAsStateWithLifecycle()

    var showAppArchitect by remember { mutableStateOf(true) }
    var selectedCategory by remember { mutableStateOf(DraftCategory.WHATSAPP) }
    var topicInput by remember { mutableStateOf("") }
    var pendingSaveContent by remember { mutableStateOf<String?>(null) }
    var pendingPhotoDraft by remember { mutableStateOf<StudioDraft?>(null) }

    val saveFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
        val content = pendingSaveContent
        pendingSaveContent = null
        if (uri != null && content != null) {
            val saved = DeviceBridge.writeTextToUri(context, uri, content)
            onShowMessage(if (saved) "Saved file to device storage!" else "Could not write file.")
        }
    }

    val mediaUploadLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        val draft = pendingPhotoDraft
        pendingPhotoDraft = null
        if (uri != null && draft != null) {
            val category = safeEnum(draft.category, DraftCategory.WHATSAPP)
            val targetApp = when (category) {
                DraftCategory.WHATSAPP -> SupportedApp.WHATSAPP
                DraftCategory.INSTAGRAM -> SupportedApp.INSTAGRAM
                DraftCategory.FACEBOOK -> SupportedApp.FACEBOOK
                else -> null
            }
            DeviceBridge.copyToClipboard(context, draft.title, draft.content)
            DeviceBridge.sharePostWithMedia(context, draft.content, uri, targetApp)
            onShowMessage("Caption copied & uploading photo!")
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text(
                text = "Anaya Ultra App & Code Studio",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Build full multi-file apps with Live Web Runner, Termux scaffolders, GitHub pushes, or draft social posts.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                FilterChip(
                    selected = showAppArchitect,
                    onClick = { showAppArchitect = true },
                    leadingIcon = {
                        Icon(Icons.Rounded.Psychology, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    label = { Text("App Builder (Ultra)") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ElectricViolet.copy(alpha = 0.24f),
                        selectedLabelColor = ElectricViolet
                    )
                )
                FilterChip(
                    selected = !showAppArchitect,
                    onClick = { showAppArchitect = false },
                    leadingIcon = {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    label = { Text("Posts & Scripts Vault") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CyanPulse.copy(alpha = 0.22f),
                        selectedLabelColor = CyanPulse
                    )
                )
            }
        }

        if (showAppArchitect) {
            item {
                AppArchitectSection(
                    architectState = architectState,
                    ultraBrainEnabled = ultraBrainEnabled,
                    onToggleUltraBrain = { viewModel.setUltraBrainEnabled(it) },
                    onGenerateProject = { idea, stack -> viewModel.generateAppProject(idea, stack) },
                    onSaveFileToDevice = { fileName, content ->
                        pendingSaveContent = content
                        saveFileLauncher.launch(fileName)
                    },
                    onSaveBlueprintToVault = { blueprint ->
                        viewModel.saveBlueprintToVault(blueprint)
                    },
                    onShowMessage = onShowMessage
                )
            }
        } else {
            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                ) {
                    DraftCategory.entries.forEach { category ->
                        val selected = category == selectedCategory
                        FilterChip(
                            selected = selected,
                            onClick = { selectedCategory = category },
                            label = { Text(category.shortTag) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CyanPulse.copy(alpha = 0.22f),
                                selectedLabelColor = CyanPulse
                            )
                        )
                    }
                }
            }

        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = selectedCategory.label,
                        style = MaterialTheme.typography.titleMedium,
                        color = RoseGold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = topicInput,
                        onValueChange = { topicInput = it },
                        label = { Text("Describe your post or coding task") },
                        placeholder = {
                            Text(
                                when (selectedCategory) {
                                    DraftCategory.WHATSAPP -> "e.g., Wishing friends Eid Mubarak with a warm tech vibe"
                                    DraftCategory.INSTAGRAM -> "e.g., Late night coding setup reel caption"
                                    DraftCategory.FACEBOOK -> "e.g., Launching my new Android Jarvis app"
                                    DraftCategory.TERMUX -> "e.g., Install git, python, openssh and clone my repo"
                                    DraftCategory.GITHUB -> "e.g., Push local Android project to main branch"
                                    DraftCategory.APK_BUILD -> "e.g., Build signed release APK & bundle with Gradle"
                                }
                            )
                        },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("studio_topic_input")
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { viewModel.generateStudioDraft(selectedCategory, topicInput) },
                        enabled = studioAiState !is AiGenerationState.Thinking,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CyanPulse,
                            contentColor = ObsidianBase
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("generate_studio_button")
                    ) {
                        if (studioAiState is AiGenerationState.Thinking) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = ObsidianBase,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Generating…", fontWeight = FontWeight.Bold)
                        } else {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Generate & Save to Vault", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        when (val aiState = studioAiState) {
            is AiGenerationState.Thinking -> {
                item {
                    AuroraStatusPill(
                        label = "Planning…",
                        mode = AuroraPillMode.PLANNING,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            is AiGenerationState.Streaming -> {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, CyanPulse.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("Streaming live…", style = MaterialTheme.typography.labelMedium, color = CyanPulse)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(aiState.text, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
            is AiGenerationState.Error -> {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = aiState.message,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }
            else -> {}
        }

        item {
            Text(
                text = "Saved Studio Vault",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        when (val state = draftsState) {
            is StreamUiState.Loading -> {
                item {
                    CircularProgressIndicator(color = CyanPulse)
                }
            }
            is StreamUiState.Error -> {
                item {
                    Text(state.message, color = MaterialTheme.colorScheme.error)
                }
            }
            is StreamUiState.Success -> {
                if (state.data.isEmpty()) {
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Your generated WhatsApp, Insta, FB posts and Termux/GitHub scripts will sync here.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    items(state.data, key = { it.id }) { draft ->
                        StudioDraftCard(
                            draft = draft,
                            onCopy = {
                                DeviceBridge.copyToClipboard(context, draft.title, draft.content)
                                onShowMessage("Copied to clipboard")
                            },
                            onSaveFile = {
                                pendingSaveContent = draft.content
                                val safeSlug = draft.title.lowercase().replace(Regex("[^a-z0-9]+"), "_").take(24).ifBlank { "anaya_draft" }
                                saveFileLauncher.launch("${safeSlug}.txt")
                            },
                            onUploadWithPhoto = {
                                pendingPhotoDraft = draft
                                mediaUploadLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            onLaunchShare = {
                                val category = safeEnum(draft.category, DraftCategory.WHATSAPP)
                                when (category) {
                                    DraftCategory.WHATSAPP -> {
                                        DeviceBridge.shareToAppOrFallback(context, "com.whatsapp", draft.content)
                                    }
                                    DraftCategory.INSTAGRAM -> {
                                        DeviceBridge.copyToClipboard(context, "Instagram Caption", draft.content)
                                        DeviceBridge.shareToAppOrFallback(context, "com.instagram.android", draft.content)
                                    }
                                    DraftCategory.FACEBOOK -> {
                                        DeviceBridge.copyToClipboard(context, "Facebook Post", draft.content)
                                        DeviceBridge.shareToAppOrFallback(context, "com.facebook.katana", draft.content)
                                    }
                                    DraftCategory.TERMUX, DraftCategory.APK_BUILD -> {
                                        val res = DeviceBridge.runTermuxCommand(context, draft.content)
                                        onShowMessage(DeviceBridge.termuxResultMessage(res))
                                    }
                                    DraftCategory.GITHUB -> {
                                        DeviceBridge.copyToClipboard(context, draft.title, draft.content)
                                        DeviceBridge.launchAppOrUrl(context, "com.github.android", "https://github.com")
                                        onShowMessage("GitHub commands copied & opening GitHub")
                                    }
                                }
                            },
                            onDelete = { viewModel.deleteDraft(draft.id) }
                        )
                    }
                }
            }
        }
        }
    }
}

@Composable
private fun StudioDraftCard(
    draft: StudioDraft,
    onCopy: () -> Unit,
    onSaveFile: () -> Unit,
    onUploadWithPhoto: () -> Unit,
    onLaunchShare: () -> Unit,
    onDelete: () -> Unit
) {
    val category = safeEnum(draft.category, DraftCategory.WHATSAPP)
    val isCode = category == DraftCategory.TERMUX ||
        category == DraftCategory.GITHUB ||
        category == DraftCategory.APK_BUILD

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    color = if (isCode) CyanPulse.copy(alpha = 0.16f) else RoseGold.copy(alpha = 0.18f),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = category.shortTag,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isCode) CyanPulse else RoseGold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete draft",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = draft.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = draft.content,
                style = if (isCode) {
                    MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily)
                } else {
                    MaterialTheme.typography.bodyMedium
                },
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedButton(
                    onClick = onCopy,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Copy")
                }
                OutlinedButton(
                    onClick = onSaveFile,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.SaveAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Save File")
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (!isCode) {
                    OutlinedButton(
                        onClick = onUploadWithPhoto,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(16.dp), tint = RoseGold)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("+ Photo", color = RoseGold)
                    }
                }
                Button(
                    onClick = onLaunchShare,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isCode) CyanPulse else RoseGold,
                        contentColor = ObsidianBase
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (category == DraftCategory.TERMUX || category == DraftCategory.APK_BUILD) Icons.Rounded.Terminal else Icons.Rounded.Share,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = when (category) {
                            DraftCategory.WHATSAPP -> "WhatsApp"
                            DraftCategory.INSTAGRAM -> "Instagram"
                            DraftCategory.FACEBOOK -> "Facebook"
                            DraftCategory.TERMUX, DraftCategory.APK_BUILD -> "Run Termux"
                            DraftCategory.GITHUB -> "GitHub"
                        },
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
