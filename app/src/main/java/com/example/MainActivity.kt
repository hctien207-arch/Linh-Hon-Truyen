package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ai.configureAppCheck
import com.example.auth.attemptAutoSignIn
import com.example.auth.signOutFromFirebase
import com.example.data.StorySyncRepository
import com.example.ui.MainTab
import com.example.ui.StoryViewModel
import com.example.ui.components.AdminPinDialog
import com.example.ui.components.AmbientMixerBottomSheet
import com.example.ui.components.CreatorStudioOverlay
import com.example.ui.components.EpisodeEditorBottomSheet
import com.example.ui.components.MiniPlayerBar
import com.example.ui.components.NarratorStudioBottomSheet
import com.example.ui.components.SleepTimerBottomSheet
import com.example.ui.components.StoryEditorBottomSheet
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.DiscoverScreen
import com.example.ui.screens.FullPlayerOverlay
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.StoryDetailScreen
import com.example.ui.theme.CandleAmber
import com.example.ui.theme.CandleAmberGlow
import com.example.ui.theme.CharcoalCard
import com.example.ui.theme.CrimsonAccent
import com.example.ui.theme.DemLinhTheme
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.MistGray
import com.example.ui.theme.MysticBorder
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ParchmentText
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Configure Firebase App Check with launch intent before any UI or ViewModels
        configureAppCheck(this, intent)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            DemLinhTheme {
                AppAuthGate()
            }
        }
    }
}

@Composable
fun AppAuthGate() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var isCheckingAutoSignIn by remember { mutableStateOf(Firebase.auth.currentUser == null) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
            if (auth.currentUser != null) {
                isCheckingAutoSignIn = false
            }
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        if (currentUser == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {
                    currentUser = Firebase.auth.currentUser
                    isCheckingAutoSignIn = false
                },
                onUnauthenticated = {
                    isCheckingAutoSignIn = false
                },
                scope = scope
            )
        } else {
            isCheckingAutoSignIn = false
        }
    }

    val activeUser = currentUser
    if (activeUser == null) {
        AuthScreen(
            isCheckingAutoSignIn = isCheckingAutoSignIn,
            onAuthSuccess = {
                currentUser = Firebase.auth.currentUser
                isCheckingAutoSignIn = false
            }
        )
    } else {
        val uid = activeUser.uid
        key(uid) {
            val appContext = context.applicationContext
            val storyViewModel: StoryViewModel = viewModel(
                key = uid,
                factory = viewModelFactory {
                    initializer {
                        val db = FirebaseFirestore.getInstance(
                            appContext.getString(R.string.firestore_database_id)
                        )
                        StoryViewModel(
                            userId = uid,
                            appContext = appContext,
                            repository = StorySyncRepository(db)
                        )
                    }
                }
            )
            DemLinhRootApp(
                viewModel = storyViewModel,
                onSignOutClick = {
                    signOutFromFirebase(
                        credentialManager = credentialManager,
                        scope = scope,
                        onBeforeSignOut = {
                            storyViewModel.releaseForSignOut()
                        },
                        onSignOutComplete = {
                            currentUser = Firebase.auth.currentUser
                            isCheckingAutoSignIn = false
                        }
                    )
                }
            )
        }
    }
}

@Composable
fun DemLinhRootApp(
    viewModel: StoryViewModel,
    onSignOutClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val aiScriptState by viewModel.aiScriptState.collectAsStateWithLifecycle()
    val multiEpisodeAiState by viewModel.multiEpisodeAiState.collectAsStateWithLifecycle()
    val playback by viewModel.playbackState.collectAsStateWithLifecycle()
    val ambient by viewModel.ambientState.collectAsStateWithLifecycle()
    val ambientEnergy by viewModel.ambientEnergy.collectAsStateWithLifecycle()

    var pendingStudioAudioDraftId by remember { mutableStateOf<String?>(null) }

    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.onLocalAudioPicked(uri)
        }
    }

    val editorAudioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.onEditorLocalAudioPicked(uri)
        }
    }

    val studioAudioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        val draftId = pendingStudioAudioDraftId
        pendingStudioAudioDraftId = null
        if (uri != null && draftId != null) {
            viewModel.onStudioDraftAudioPicked(draftId, uri)
        }
    }

    LaunchedEffect(uiState.syncFeedbackBanner) {
        if (uiState.syncFeedbackBanner != null) {
            delay(3000L)
            viewModel.clearSyncFeedbackBanner()
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.onAppResumed()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val hasMiniPlayer = playback.currentEpisode != null && !uiState.isFullPlayerExpanded

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        val useNavigationRail = maxWidth >= 720.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (useNavigationRail) {
                NavigationRail(
                    containerColor = CharcoalCard,
                    contentColor = ParchmentText,
                    modifier = Modifier
                        .fillMaxHeight()
                        .border(1.dp, MysticBorder)
                ) {
                    MainTab.entries.forEach { tab ->
                        val selected = uiState.selectedTab == tab && uiState.selectedDetailStoryId == null
                        NavigationRailItem(
                            selected = selected,
                            onClick = { viewModel.selectMainTab(tab) },
                            icon = {
                                Icon(
                                    imageVector = when (tab) {
                                        MainTab.DISCOVER -> if (selected) Icons.Filled.Explore else Icons.Outlined.Explore
                                        MainTab.LIBRARY -> if (selected) Icons.Filled.Bookmarks else Icons.Outlined.Bookmarks
                                    },
                                    contentDescription = tab.label
                                )
                            },
                            label = { Text(tab.label, style = MaterialTheme.typography.labelMedium) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = CandleAmberGlow,
                                selectedTextColor = CandleAmberGlow,
                                indicatorColor = CrimsonAccent.copy(alpha = 0.25f),
                                unselectedIconColor = MistGray,
                                unselectedTextColor = MistGray
                            ),
                            modifier = Modifier.testTag("nav_rail_${tab.name.lowercase()}")
                        )
                    }
                }
            }

            Scaffold(
                containerColor = ObsidianBg,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                bottomBar = {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        if (hasMiniPlayer) {
                            MiniPlayerBar(
                                playback = playback,
                                ambient = ambient,
                                onExpand = { viewModel.setFullPlayerExpanded(true) },
                                onTogglePlayPause = { viewModel.audioManager.togglePlayPause() },
                                onOpenAmbientMixer = { viewModel.setAmbientMixerVisible(true) },
                                modifier = if (useNavigationRail) Modifier.windowInsetsPadding(WindowInsets.navigationBars) else Modifier
                            )
                        }
                        if (!useNavigationRail && uiState.selectedDetailStoryId == null) {
                            NavigationBar(
                                containerColor = CharcoalCard,
                                contentColor = ParchmentText,
                                windowInsets = WindowInsets.navigationBars
                            ) {
                                MainTab.entries.forEach { tab ->
                                    val selected = uiState.selectedTab == tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { viewModel.selectMainTab(tab) },
                                        icon = {
                                            Icon(
                                                imageVector = when (tab) {
                                                    MainTab.DISCOVER -> if (selected) Icons.Filled.Explore else Icons.Outlined.Explore
                                                    MainTab.LIBRARY -> if (selected) Icons.Filled.Bookmarks else Icons.Outlined.Bookmarks
                                                },
                                                contentDescription = tab.label
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = tab.label,
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = CandleAmberGlow,
                                            selectedTextColor = CandleAmberGlow,
                                            indicatorColor = CrimsonAccent.copy(alpha = 0.22f),
                                            unselectedIconColor = MistGray,
                                            unselectedTextColor = MistGray
                                        ),
                                        modifier = Modifier.testTag("bottom_nav_${tab.name.lowercase()}")
                                    )
                                }
                            }
                        }
                    }
                }
            ) { innerPadding ->
                val detailStory = uiState.detailStory
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = innerPadding.calculateBottomPadding())
                ) {
                    if (detailStory != null) {
                        StoryDetailScreen(
                            story = detailStory,
                            isBookmarked = detailStory.id in uiState.savedStoryIds,
                            progressMap = uiState.progressByEpisode,
                            currentPlayingEpisodeId = playback.currentEpisode?.id,
                            isPlaying = playback.isPlaying,
                            isCreatorMode = uiState.isCreatorMode,
                            comments = uiState.commentsByStory[detailStory.id].orEmpty(),
                            bottomPadding = if (hasMiniPlayer) 12.dp else 16.dp,
                            onBack = { viewModel.closeStoryDetail() },
                            onToggleBookmark = { viewModel.toggleBookmark(detailStory.id) },
                            onPlayStory = { viewModel.playStoryFromStartOrResume(detailStory, openPlayer = true) },
                            onPlayEpisode = { episode ->
                                viewModel.playEpisode(detailStory, episode, openPlayer = false)
                            },
                            onEditStory = { viewModel.openStoryEditor(detailStory.id) },
                            onDeleteStory = { viewModel.deleteStoryFromCreator(detailStory.id) },
                            onAddEpisode = { viewModel.openEpisodeEditor(detailStory.id, null) },
                            onEditEpisode = { episode -> viewModel.openEpisodeEditor(detailStory.id, episode) },
                            onSubmitComment = { author, content ->
                                viewModel.addComment(detailStory.id, author, content)
                            }
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .statusBarsPadding()
                        ) {
                            when (uiState.selectedTab) {
                                MainTab.DISCOVER -> {
                                    DiscoverScreen(
                                        featuredStory = uiState.featuredStory,
                                        stories = uiState.catalogStories,
                                        hasAnyStories = uiState.allStories.isNotEmpty(),
                                        selectedCategory = uiState.selectedCategory,
                                        searchQuery = uiState.searchQuery,
                                        ambientState = ambient,
                                        syncState = uiState.syncState,
                                        isCreatorMode = uiState.isCreatorMode,
                                        isRefreshingCatalog = uiState.isRefreshingCatalog,
                                        githubCatalogError = uiState.githubCatalogError,
                                        bottomPadding = if (hasMiniPlayer) 12.dp else 16.dp,
                                        onSelectCategory = { viewModel.selectCategory(it) },
                                        onSearchChange = { viewModel.updateSearchQuery(it) },
                                        onOpenStory = { viewModel.openStoryDetail(it.id) },
                                        onPlayFeatured = {
                                            uiState.featuredStory?.let { featured ->
                                                viewModel.playStoryFromStartOrResume(
                                                    featured,
                                                    openPlayer = true
                                                )
                                            }
                                        },
                                        onOpenAmbientMixer = { viewModel.setAmbientMixerVisible(true) },
                                        onOpenNarratorStudio = { viewModel.setCreatorStudioVisible(true) },
                                        onOpenAdminPinDialog = { viewModel.openAdminPinDialog() },
                                        onLockCreatorMode = { viewModel.lockCreatorMode() },
                                        onRefreshClick = { viewModel.refreshCatalogFromGitHub(userInitiated = true) },
                                        onRetrySync = { viewModel.retryCloudSync() },
                                        onSignOutClick = onSignOutClick
                                    )
                                }

                                MainTab.LIBRARY -> {
                                    LibraryScreen(
                                        allStories = uiState.allStories,
                                        savedStoryIds = uiState.savedStoryIds,
                                        progressByEpisode = uiState.progressByEpisode,
                                        listeningHistory = uiState.listeningHistory,
                                        selectedSubTab = uiState.selectedLibraryTab,
                                        bottomPadding = if (hasMiniPlayer) 12.dp else 16.dp,
                                        onSelectSubTab = { viewModel.selectLibrarySubTab(it) },
                                        onOpenStory = { viewModel.openStoryDetail(it.id) },
                                        onResumeEpisode = { story, episode ->
                                            viewModel.playEpisode(story, episode, openPlayer = true)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Sync Feedback Toast Pill
        val feedback = uiState.syncFeedbackBanner
        if (!feedback.isNullOrBlank()) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 12.dp, start = 20.dp, end = 20.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(ElevatedSurface.copy(alpha = 0.96f))
                    .border(1.dp, CandleAmber.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .testTag("sync_feedback_banner")
            ) {
                Text(
                    text = feedback,
                    style = MaterialTheme.typography.labelLarge,
                    color = CandleAmberGlow
                )
            }
        }

        // Expandable Full-Screen Player Overlay
        AnimatedVisibility(
            visible = uiState.isFullPlayerExpanded && playback.currentEpisode != null,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            FullPlayerOverlay(
                playback = playback,
                ambient = ambient,
                ambientEnergy = ambientEnergy,
                activeTab = uiState.playerSheetTab,
                showProsodyCues = uiState.showProsodyCuesInTranscript,
                isCreatorMode = uiState.isCreatorMode,
                onToggleProsodyCues = { viewModel.toggleTranscriptProsodyCues() },
                onSelectTab = { viewModel.selectPlayerSheetTab(it) },
                onCollapse = { viewModel.setFullPlayerExpanded(false) },
                onTogglePlayPause = { viewModel.audioManager.togglePlayPause() },
                onSeekToSeconds = { viewModel.audioManager.seekToSeconds(it) },
                onSkipBy = { viewModel.audioManager.skipBy(it) },
                onPrevEpisode = { viewModel.playPreviousEpisodeIfAvailable() },
                onNextEpisode = { viewModel.playNextEpisodeIfAvailable() },
                onSpeedSelect = { viewModel.audioManager.setPlaybackSpeed(it) },
                onJumpToParagraph = { viewModel.audioManager.jumpToParagraph(it) },
                onOpenAmbientMixer = { viewModel.setAmbientMixerVisible(true) },
                onOpenSleepTimer = { viewModel.setSleepTimerVisible(true) },
                onUploadLocalAudioClick = {
                    audioPickerLauncher.launch(arrayOf("audio/*"))
                },
                onSwitchBackToCharon = { viewModel.audioManager.switchBackToCharonNarration() },
                onRetrySynthesis = { viewModel.audioManager.retryCurrentParagraph() }
            )
        }

        // Creator Studio Dashboard Overlay (Only unlocked via PIN)
        AnimatedVisibility(
            visible = uiState.isCreatorMode && uiState.showCreatorStudioOverlay,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            CreatorStudioOverlay(
                draft = uiState.creatorDraft,
                githubConfig = uiState.githubConfig,
                githubPublishStatus = uiState.githubPublishStatus,
                multiEpisodeAiState = multiEpisodeAiState,
                allStories = uiState.allStories,
                isPublishing = uiState.isPublishingStory,
                activePreviewDraftId = uiState.activePreviewDraftId,
                loadingPreviewDraftId = uiState.isLoadingPreviewDraftId,
                onClose = { viewModel.setCreatorStudioVisible(false) },
                onLockCreatorMode = { viewModel.lockCreatorMode() },
                onUpdateGitHubConfig = { username, repo, branch, pat ->
                    viewModel.updateGitHubConfig(username, repo, branch, pat)
                },
                onGenerateWithAi = { topic, count ->
                    viewModel.generateMultiEpisodeStoryWithGemini(topic, count)
                },
                onUpdateDraftMeta = { title, subtitle, category, synopsis, tags, badge ->
                    viewModel.updateCreatorDraftMeta(
                        title = title,
                        subtitle = subtitle,
                        category = category,
                        synopsis = synopsis,
                        tagsText = tags,
                        badgeText = badge
                    )
                },
                onAddDraftEpisode = { viewModel.addDraftEpisode() },
                onRemoveDraftEpisode = { viewModel.removeDraftEpisode(it) },
                onUpdateDraftEpisode = { draftId, transform ->
                    viewModel.updateDraftEpisode(draftId, transform)
                },
                onPickEpisodeAudio = { draftId ->
                    pendingStudioAudioDraftId = draftId
                    studioAudioPickerLauncher.launch(arrayOf("audio/*"))
                },
                onToggleVoicePreview = { viewModel.toggleDraftVoicePreview(it) },
                onPublishStory = { viewModel.publishStoryToGitHub() },
                onLoadBuiltInStory = { story -> viewModel.loadBuiltInStoryIntoStudio(story) },
                onPublishBuiltInStory = { story -> viewModel.publishBuiltInStoryToGitHub(story) },
                onPublishAllBuiltInStories = { viewModel.publishAllBuiltInStoriesToGitHub() },
                onEditPublishedStory = { story ->
                    viewModel.setCreatorStudioVisible(false)
                    viewModel.openStoryDetail(story.id)
                    viewModel.openStoryEditor(story.id)
                },
                onOpenPublishedStoryEpisodes = { story ->
                    viewModel.setCreatorStudioVisible(false)
                    viewModel.openStoryDetail(story.id)
                },
                onDeletePublishedStory = { storyId ->
                    viewModel.deleteStoryFromCreator(storyId)
                }
            )
        }

        // Ambient Sound Mixer Bottom Sheet
        if (uiState.showAmbientMixerSheet) {
            AmbientMixerBottomSheet(
                ambientState = ambient,
                onToggleChannel = { viewModel.toggleAmbientChannel(it) },
                onVolumeChange = { channel, volume -> viewModel.setAmbientVolume(channel, volume) },
                onDismiss = { viewModel.setAmbientMixerVisible(false) }
            )
        }

        // Sleep Timer Bottom Sheet
        if (uiState.showSleepTimerSheet) {
            SleepTimerBottomSheet(
                currentOption = playback.sleepTimerOption,
                remainingSeconds = playback.sleepTimerRemainingSeconds,
                onSelectOption = { viewModel.setSleepTimer(it) },
                onDismiss = { viewModel.setSleepTimerVisible(false) }
            )
        }

        // Narrator Script Studio Bottom Sheet
        if (uiState.showNarratorStudioSheet) {
            NarratorStudioBottomSheet(
                aiScriptState = aiScriptState,
                onGenerateWithGemini = { topic ->
                    viewModel.generateFolkloreScriptWithGemini(topic)
                },
                onPlayScript = { title, script ->
                    viewModel.playCustomNarratorScript(title, script)
                },
                onDismiss = {
                    viewModel.resetAiScriptState()
                    viewModel.setNarratorStudioVisible(false)
                }
            )
        }

        // Story Editor Bottom Sheet (Creator Mode only)
        val editingStory = if (uiState.isCreatorMode) uiState.editingStory else null
        if (editingStory != null) {
            StoryEditorBottomSheet(
                story = editingStory,
                onSave = { title, subtitle, category, badge, synopsis ->
                    viewModel.saveEditedStory(
                        storyId = editingStory.id,
                        title = title,
                        subtitle = subtitle,
                        category = category,
                        badgeText = badge,
                        synopsis = synopsis
                    )
                },
                onDismiss = { viewModel.closeStoryEditor() }
            )
        }

        // Episode & Audio Editor Bottom Sheet (Creator Mode only)
        val editingTarget = if (uiState.isCreatorMode) uiState.editingEpisodeTarget else null
        if (editingTarget != null) {
            val (storyId, episodeOrNull) = editingTarget
            EpisodeEditorBottomSheet(
                episode = episodeOrNull,
                pickedAudioInfo = uiState.pendingEditorPickedAudio,
                onPickLocalAudioClick = {
                    editorAudioPickerLauncher.launch(arrayOf("audio/*"))
                },
                onDeleteEpisode = episodeOrNull?.let { ep ->
                    { viewModel.deleteEpisodeFromCreator(storyId, ep.id) }
                },
                onSave = { title, durationSeconds, rawScript, audioSourceLabel, narrationEngine, voiceSpeed, voicePitch, playAfterSave ->
                    viewModel.saveEpisodeChanges(
                        storyId = storyId,
                        existingEpisode = episodeOrNull,
                        title = title,
                        durationSeconds = durationSeconds,
                        rawScript = rawScript,
                        audioSourceLabel = audioSourceLabel,
                        narrationEngine = narrationEngine,
                        voiceSpeed = voiceSpeed,
                        voicePitch = voicePitch,
                        playAfterSave = playAfterSave
                    )
                },
                onDismiss = { viewModel.closeEpisodeEditor() }
            )
        }

        // Admin PIN Lock Dialog
        if (uiState.showAdminPinDialog) {
            AdminPinDialog(
                pinError = uiState.creatorPinError,
                onUnlock = { pin -> viewModel.unlockCreatorMode(pin) },
                onDismiss = { viewModel.dismissAdminPinDialog() }
            )
        }
    }
}
