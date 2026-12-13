package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.DashboardCustomize
import androidx.compose.material.icons.outlined.FaceRetouchingNatural
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DashboardCustomize
import androidx.compose.material.icons.rounded.FaceRetouchingNatural
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ai.AnayaAiService
import com.example.auth.attemptAutoSignIn
import com.example.auth.authStateFlow
import com.example.auth.signOut
import com.example.data.AnayaRepository
import com.example.firebase.configureAppCheck
import com.example.ui.components.PrismaticFloatingNavBar
import com.example.ui.components.PrismaticNavItem
import com.example.ui.components.PrismaticOrbIcon
import com.example.ui.screens.AnayaCallOverlay
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CompanionScreen
import com.example.ui.screens.IntroSplashScreen
import com.example.ui.screens.PlansScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StudioScreen
import com.example.ui.screens.TechHubScreen
import com.example.ui.screens.VoiceTalkScreen
import com.example.ui.screens.VoicesProfilesScreen
import com.example.ui.theme.AnayaTheme
import com.example.viewmodel.AnayaViewModel
import com.example.viewmodel.StreamUiState
import com.example.voice.VoiceManager
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

enum class AnayaTab(
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    COMPANION(R.string.tab_companion, Icons.Rounded.GraphicEq, Icons.Outlined.GraphicEq),
    VOICE_TALK(R.string.tab_voice_talk, Icons.Rounded.RecordVoiceOver, Icons.Outlined.RecordVoiceOver),
    PROFILES(R.string.tab_profiles, Icons.Rounded.FaceRetouchingNatural, Icons.Outlined.FaceRetouchingNatural),
    STUDIO(R.string.tab_studio, Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome),
    HUB(R.string.tab_hub, Icons.Rounded.DashboardCustomize, Icons.Outlined.DashboardCustomize),
    SETTINGS(R.string.tab_settings, Icons.Rounded.Settings, Icons.Outlined.Settings)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure App Check with launch intent BEFORE Compose UI, ViewModels, or Firebase operations.
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            var isDarkTheme by remember { mutableStateOf(true) }
            AnayaTheme(darkTheme = isDarkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AnayaRoot(
                        isDarkTheme = isDarkTheme,
                        onDarkThemeChanged = { isDarkTheme = it }
                    )
                }
            }
        }
    }
}

@Composable
fun AnayaRoot(
    isDarkTheme: Boolean,
    onDarkThemeChanged: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    var showIntro by remember { mutableStateOf(true) }
    val currentUser by Firebase.auth.authStateFlow()
        .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

    LaunchedEffect(showIntro) {
        if (!showIntro && Firebase.auth.currentUser == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {},
                onUnauthenticated = {},
                scope = scope
            )
        }
    }

    if (showIntro) {
        IntroSplashScreen(onFinished = { showIntro = false })
    } else if (currentUser == null) {
        AuthScreen(onAuthSuccess = {})
    } else {
        val user = currentUser!!
        val uid = user.uid
        key(uid) {
            AnayaAuthenticatedShell(
                currentUserId = uid,
                displayName = user.displayName ?: "Friend",
                email = user.email,
                isDarkTheme = isDarkTheme,
                onDarkThemeChanged = onDarkThemeChanged,
                onSignOut = {
                    signOut(credentialManager = credentialManager, scope = scope)
                }
            )
        }
    }
}

@Composable
private fun AnayaAuthenticatedShell(
    currentUserId: String,
    displayName: String,
    email: String?,
    isDarkTheme: Boolean,
    onDarkThemeChanged: (Boolean) -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val viewModel: AnayaViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                AnayaViewModel(
                    repository = AnayaRepository(db),
                    aiService = AnayaAiService(),
                    currentUserId = currentUserId,
                    initialDisplayName = displayName,
                    initialEmail = email
                )
            }
        }
    )

    val voiceManager = remember { VoiceManager(context) }
    DisposableEffect(Unit) {
        onDispose { voiceManager.shutdown() }
    }

    var selectedTab by remember { mutableStateOf(AnayaTab.COMPANION) }
    var showPlansOverlay by remember { mutableStateOf(false) }
    var isCallActive by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val darkThemeOverride by viewModel.darkThemeOverride.collectAsStateWithLifecycle()
    var pendingSnackbar by remember { mutableStateOf<String?>(null) }

    val syncedDarkTheme = darkThemeOverride
        ?: (profileState as? StreamUiState.Success)?.data?.darkTheme
        ?: isDarkTheme

    LaunchedEffect(syncedDarkTheme) {
        if (syncedDarkTheme != isDarkTheme) {
            onDarkThemeChanged(syncedDarkTheme)
        }
    }

    LaunchedEffect(statusBanner) {
        val msg = statusBanner
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusBanner()
        }
    }

    LaunchedEffect(pendingSnackbar) {
        val msg = pendingSnackbar
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            pendingSnackbar = null
        }
    }

    BackHandler(enabled = showPlansOverlay || selectedTab != AnayaTab.COMPANION) {
        if (showPlansOverlay) {
            showPlansOverlay = false
        } else {
            selectedTab = AnayaTab.COMPANION
        }
    }

    val navItems = AnayaTab.entries.map { tab ->
        PrismaticNavItem(
            key = tab,
            label = stringResource(tab.labelRes),
            selectedIcon = tab.selectedIcon,
            unselectedIcon = tab.unselectedIcon
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.statusBars,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useRail && !showPlansOverlay) {
                    PrismaticFloatingNavBar(
                        items = navItems,
                        selectedKey = selectedTab,
                        onSelect = { selectedTab = it }
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail && !showPlansOverlay) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        AnayaTab.entries.forEach { tab ->
                            val isSelected = selectedTab == tab
                            NavigationRailItem(
                                selected = isSelected,
                                onClick = { selectedTab = tab },
                                icon = {
                                    PrismaticOrbIcon(
                                        icon = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes),
                                        isSelected = isSelected,
                                        size = 34.dp
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) }
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    if (showPlansOverlay) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                IconButton(onClick = { showPlansOverlay = false }) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = "Back from Plans"
                                    )
                                }
                                Text(
                                    text = "Membership & Payments",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            PlansScreen(
                                viewModel = viewModel,
                                userEmail = email,
                                onSignOut = onSignOut
                            )
                        }
                    } else {
                        when (selectedTab) {
                            AnayaTab.COMPANION -> CompanionScreen(
                                viewModel = viewModel,
                                voiceManager = voiceManager,
                                isDarkTheme = isDarkTheme,
                                onToggleDarkTheme = {
                                    onDarkThemeChanged(it)
                                    viewModel.setDarkTheme(it)
                                },
                                onStartVoiceCall = { isCallActive = true },
                                onOpenVoiceTalk = { selectedTab = AnayaTab.VOICE_TALK },
                                onOpenProfiles = { selectedTab = AnayaTab.PROFILES },
                                onOpenSettings = { selectedTab = AnayaTab.SETTINGS },
                                onShowMessage = { pendingSnackbar = it }
                            )
                            AnayaTab.VOICE_TALK -> VoiceTalkScreen(
                                viewModel = viewModel,
                                voiceManager = voiceManager,
                                onOpenFullCall = { isCallActive = true },
                                onShowMessage = { pendingSnackbar = it }
                            )
                            AnayaTab.PROFILES -> VoicesProfilesScreen(
                                viewModel = viewModel,
                                voiceManager = voiceManager,
                                onStartVoiceCall = { isCallActive = true },
                                onOpenPlans = { showPlansOverlay = true },
                                onNavigateToChat = { selectedTab = AnayaTab.COMPANION },
                                onShowMessage = { pendingSnackbar = it }
                            )
                            AnayaTab.STUDIO -> StudioScreen(
                                viewModel = viewModel,
                                onShowMessage = { pendingSnackbar = it }
                            )
                            AnayaTab.HUB -> TechHubScreen(
                                viewModel = viewModel,
                                onNavigateToCompanion = { selectedTab = AnayaTab.COMPANION },
                                onShowMessage = { pendingSnackbar = it }
                            )
                            AnayaTab.SETTINGS -> SettingsScreen(
                                viewModel = viewModel,
                                voiceManager = voiceManager,
                                userEmail = email,
                                isDarkTheme = isDarkTheme,
                                onToggleDarkTheme = {
                                    onDarkThemeChanged(it)
                                    viewModel.setDarkTheme(it)
                                },
                                onNavigateToCompanion = { selectedTab = AnayaTab.COMPANION },
                                onOpenProfiles = { selectedTab = AnayaTab.PROFILES },
                                onOpenPlans = { showPlansOverlay = true },
                                onSignOut = onSignOut,
                                onShowMessage = { pendingSnackbar = it }
                            )
                        }
                    }
                }
            }
        }

        if (isCallActive) {
            AnayaCallOverlay(
                viewModel = viewModel,
                voiceManager = voiceManager,
                onEndCall = { isCallActive = false }
            )
        }
    }
}
