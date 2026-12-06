package com.example.ui

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiScriptUiState
import com.example.ai.GeminiFolkloreGenerator
import com.example.ai.MultiEpisodeAiUiState
import com.example.audio.AmbientMixerState
import com.example.audio.AmbientSoundEngine
import com.example.audio.DualChannelAudioManager
import com.example.audio.PlayerPlaybackState
import com.example.audio.TtsProsodyParser
import com.example.data.GitHubCatalogSyncService
import com.example.data.PublishEpisodeDraftInput
import com.example.data.StoryCatalog
import com.example.data.StoryPreferencesStore
import com.example.data.StorySyncRepository
import com.example.model.AmbientChannel
import com.example.model.ArtworkStyle
import com.example.model.Episode
import com.example.model.EpisodeProgress
import com.example.model.GeminiVoice
import com.example.model.GitHubPublishStatus
import com.example.model.GitHubSyncConfig
import com.example.model.ListeningHistoryEntry
import com.example.model.SleepTimerOption
import com.example.model.Story
import com.example.model.StoryCategory
import com.example.model.StoryComment
import com.example.model.TtsEngineType
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

// Mã PIN mặc định cho Chế độ Nhà sáng lập (Creator/Admin) — có thể đổi tại đây
const val CREATOR_ADMIN_PIN = "2026"
const val FRIENDLY_CATALOG_EMPTY_OR_OFFLINE =
    "Đang cập nhật kho truyện, vui lòng kiểm tra kết nối mạng và thử lại"

enum class MainTab(val label: String) {
    DISCOVER("Khám phá"),
    LIBRARY("Tủ truyện")
}

enum class LibrarySubTab(val label: String) {
    IN_PROGRESS("Đang nghe dở"),
    SAVED("Đã lưu"),
    HISTORY("Lịch sử")
}

enum class PlayerSheetTab(val label: String) {
    PLAYER("Trình phát"),
    TRANSCRIPT("Lời truyện")
}

sealed interface CatalogSyncState {
    data object Loading : CatalogSyncState
    data object Live : CatalogSyncState
    data class Error(val message: String) : CatalogSyncState
}

data class CreatorDraftEpisode(
    val draftId: String = "draft_${UUID.randomUUID().toString().take(8)}",
    val presetEpisodeId: String? = null,
    val number: Int = 1,
    val title: String = "Tập 1: Đêm đầu tiên",
    val scriptText: String = "Đêm nay sương xuống lạnh buốt... Ngọn đèn hành lang nhấp nháy rồi tắt hẳn.\n\nTiếng bước chân. Chậm rãi. Dừng lại ngay trước cửa phòng...",
    val narrationEngine: TtsEngineType = TtsEngineType.GEMINI_CHARON,
    val voiceSpeed: Float = 1.0f,
    val voicePitch: Float = 1.0f,
    val localAudioUri: Uri? = null,
    val localFileName: String? = null,
    val durationSeconds: Int = 60
)

data class CreatorStoryDraft(
    val sourceStoryId: String? = null,
    val sourceArtwork: ArtworkStyle? = null,
    val sourceCoverDrawableName: String? = null,
    val sourceIsFeatured: Boolean = false,
    val title: String = "",
    val subtitle: String = "",
    val category: StoryCategory = StoryCategory.FOLKLORE,
    val synopsis: String = "",
    val tagsText: String = "Đêm khuya, Tâm linh, Truyện ma",
    val badgeText: String = "Mới",
    val episodes: List<CreatorDraftEpisode> = listOf(CreatorDraftEpisode())
)

data class LocalUiControlsState(
    val selectedTab: MainTab = MainTab.DISCOVER,
    val selectedLibraryTab: LibrarySubTab = LibrarySubTab.IN_PROGRESS,
    val selectedCategory: StoryCategory = StoryCategory.ALL,
    val searchQuery: String = "",
    val selectedDetailStoryId: String? = null,
    val isFullPlayerExpanded: Boolean = false,
    val playerSheetTab: PlayerSheetTab = PlayerSheetTab.PLAYER,
    val showAmbientMixerSheet: Boolean = false,
    val showSleepTimerSheet: Boolean = false,
    val showNarratorStudioSheet: Boolean = false,
    val showProsodyCuesInTranscript: Boolean = false,
    val editingStoryId: String? = null,
    val editingEpisodeTarget: Pair<String, Episode?>? = null,
    val pendingEditorPickedAudio: Pair<String, Int>? = null,
    val pendingEditorPickedAudioUri: Uri? = null,
    val syncFeedbackBanner: String? = null,
    // Creator / Admin Role Separation state
    val isCreatorMode: Boolean = false,
    val showAdminPinDialog: Boolean = false,
    val creatorPinError: String? = null,
    val showCreatorStudioOverlay: Boolean = false,
    val isPublishingStory: Boolean = false,
    val activePreviewDraftId: String? = null,
    val isLoadingPreviewDraftId: String? = null,
    val creatorDraft: CreatorStoryDraft = CreatorStoryDraft(),
    // GitHub Sync & Real-time Catalog Refresh state
    val githubConfig: GitHubSyncConfig = GitHubSyncConfig(),
    val githubPublishStatus: GitHubPublishStatus = GitHubPublishStatus.Idle,
    val isRefreshingCatalog: Boolean = false,
    val githubCatalogError: String? = null
)

data class StoryAppUiState(
    val allStories: List<Story> = emptyList(),
    val syncState: CatalogSyncState = CatalogSyncState.Loading,
    val selectedTab: MainTab = MainTab.DISCOVER,
    val selectedLibraryTab: LibrarySubTab = LibrarySubTab.IN_PROGRESS,
    val selectedCategory: StoryCategory = StoryCategory.ALL,
    val searchQuery: String = "",
    val selectedDetailStoryId: String? = null,
    val isFullPlayerExpanded: Boolean = false,
    val playerSheetTab: PlayerSheetTab = PlayerSheetTab.PLAYER,
    val showAmbientMixerSheet: Boolean = false,
    val showSleepTimerSheet: Boolean = false,
    val showNarratorStudioSheet: Boolean = false,
    val showProsodyCuesInTranscript: Boolean = false,
    val editingStoryId: String? = null,
    val editingEpisodeTarget: Pair<String, Episode?>? = null,
    val pendingEditorPickedAudio: Pair<String, Int>? = null,
    val syncFeedbackBanner: String? = null,
    val isCreatorMode: Boolean = false,
    val showAdminPinDialog: Boolean = false,
    val creatorPinError: String? = null,
    val showCreatorStudioOverlay: Boolean = false,
    val isPublishingStory: Boolean = false,
    val activePreviewDraftId: String? = null,
    val isLoadingPreviewDraftId: String? = null,
    val creatorDraft: CreatorStoryDraft = CreatorStoryDraft(),
    val githubConfig: GitHubSyncConfig = GitHubSyncConfig(),
    val githubPublishStatus: GitHubPublishStatus = GitHubPublishStatus.Idle,
    val isRefreshingCatalog: Boolean = false,
    val githubCatalogError: String? = null,
    val savedStoryIds: Set<String> = emptySet(),
    val progressByEpisode: Map<String, EpisodeProgress> = emptyMap(),
    val listeningHistory: List<ListeningHistoryEntry> = emptyList(),
    val commentsByStory: Map<String, List<StoryComment>> = emptyMap()
) {
    val featuredStory: Story?
        get() = allStories.firstOrNull { it.isFeatured }
            ?: allStories.firstOrNull()

    val catalogStories: List<Story>
        get() = allStories.filter { story ->
            val matchesCategory = selectedCategory == StoryCategory.ALL || story.category == selectedCategory
            val q = searchQuery.trim().lowercase()
            val matchesQuery = q.isEmpty() ||
                story.title.lowercase().contains(q) ||
                story.narrator.lowercase().contains(q) ||
                story.tags.any { it.lowercase().contains(q) }
            matchesCategory && matchesQuery
        }

    val detailStory: Story?
        get() = selectedDetailStoryId?.let { id -> allStories.find { it.id == id } }

    val editingStory: Story?
        get() = editingStoryId?.let { id -> allStories.find { it.id == id } }
}

private data class SyncedCollectionsBundle(
    val syncState: CatalogSyncState,
    val stories: List<Story>,
    val bookmarks: Set<String>,
    val progress: Map<String, EpisodeProgress>,
    val history: List<ListeningHistoryEntry>,
    val comments: Map<String, List<StoryComment>>
)

class StoryViewModel(
    @Suppress("unused") private val userId: String,
    private val appContext: Context,
    private val repository: StorySyncRepository
) : ViewModel() {

    private val localFallbackStore = StoryPreferencesStore(appContext)
    private val githubSync = GitHubCatalogSyncService(appContext)
    private val ambientEngine = AmbientSoundEngine()
    private val geminiGenerator = GeminiFolkloreGenerator()
    private var geminiJob: Job? = null
    private var multiEpisodeGeminiJob: Job? = null
    private var githubRefreshJob: Job? = null
    private var lastAutoRefreshMs: Long = 0L

    private val _controls = MutableStateFlow(
        LocalUiControlsState(githubConfig = localFallbackStore.loadGitHubConfig())
    )
    private val _aiScriptState = MutableStateFlow<AiScriptUiState>(AiScriptUiState.Idle)
    val aiScriptState: StateFlow<AiScriptUiState> = _aiScriptState.asStateFlow()

    private val _multiEpisodeAiState = MutableStateFlow<MultiEpisodeAiUiState>(MultiEpisodeAiUiState.Idle)
    val multiEpisodeAiState: StateFlow<MultiEpisodeAiUiState> = _multiEpisodeAiState.asStateFlow()

    private val _catalogSyncState = MutableStateFlow<CatalogSyncState>(CatalogSyncState.Loading)
    private val _storiesFlow = MutableStateFlow<List<Story>>(emptyList())
    private val _githubStoriesFlow = MutableStateFlow(localFallbackStore.loadCachedGitHubStories())
    private val _deletedStoryIdsFlow = MutableStateFlow(localFallbackStore.loadDeletedStoryIds())

    val audioManager = DualChannelAudioManager(
        context = appContext,
        ambientEngine = ambientEngine,
        onProgressUpdate = { episodeId, storyId, posSec, durSec, completed ->
            persistEpisodeProgress(episodeId, storyId, posSec, durSec, completed)
        },
        onRequestNextEpisode = { currentEpisodeId ->
            playNextEpisodeIfAvailable(currentEpisodeId)
        },
        onAudioDurationResolved = { storyId, episodeId, actualDurationSec, sourceLabel ->
            syncResolvedAudioDuration(storyId, episodeId, actualDurationSec, sourceLabel)
        }
    )

    val playbackState: StateFlow<PlayerPlaybackState> = audioManager.state
    val ambientState: StateFlow<AmbientMixerState> = ambientEngine.state
    val ambientEnergy: StateFlow<Float> = ambientEngine.energy

    private val syncedBookmarksFlow: StateFlow<Set<String>> = repository.observeBookmarks()
        .catch { error ->
            val fsErr = unwrapFirestoreException(error)
            if (fsErr == null && error is CancellationException) throw error
            emit(emptySet())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptySet())

    private val syncedProgressFlow: StateFlow<Map<String, EpisodeProgress>> = repository.observeProgress()
        .catch { error ->
            val fsErr = unwrapFirestoreException(error)
            if (fsErr == null && error is CancellationException) throw error
            emit(emptyMap())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyMap())

    private val syncedHistoryFlow: StateFlow<List<ListeningHistoryEntry>> = repository.observeHistory()
        .catch { error ->
            val fsErr = unwrapFirestoreException(error)
            if (fsErr == null && error is CancellationException) throw error
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val syncedCommentsFlow: StateFlow<Map<String, List<StoryComment>>> = repository.observeComments()
        .catch { error ->
            val fsErr = unwrapFirestoreException(error)
            if (fsErr == null && error is CancellationException) throw error
            emit(emptyMap())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyMap())

    private val mergedStoriesFlow = combine(
        _storiesFlow,
        _githubStoriesFlow,
        _deletedStoryIdsFlow
    ) { firestoreStories, githubStories, deletedIds ->
        mergeCatalogSources(
            firestoreStories = firestoreStories,
            githubStories = githubStories,
            deletedStoryIds = deletedIds
        )
    }

    private val syncedCollectionsFlow = combine(
        _catalogSyncState,
        mergedStoriesFlow,
        syncedBookmarksFlow,
        syncedProgressFlow,
        syncedHistoryFlow
    ) { syncState, stories, bookmarks, progress, history ->
        SyncedCollectionsBundle(
            syncState = syncState,
            stories = stories,
            bookmarks = bookmarks,
            progress = progress,
            history = history,
            comments = emptyMap()
        )
    }.combine(syncedCommentsFlow) { bundle, comments ->
        bundle.copy(comments = comments)
    }

    val uiState: StateFlow<StoryAppUiState> = combine(
        _controls,
        syncedCollectionsFlow
    ) { controls, synced ->
        StoryAppUiState(
            allStories = synced.stories,
            syncState = synced.syncState,
            selectedTab = controls.selectedTab,
            selectedLibraryTab = controls.selectedLibraryTab,
            selectedCategory = controls.selectedCategory,
            searchQuery = controls.searchQuery,
            selectedDetailStoryId = controls.selectedDetailStoryId,
            isFullPlayerExpanded = controls.isFullPlayerExpanded,
            playerSheetTab = controls.playerSheetTab,
            showAmbientMixerSheet = controls.showAmbientMixerSheet,
            showSleepTimerSheet = controls.showSleepTimerSheet,
            showNarratorStudioSheet = controls.showNarratorStudioSheet,
            showProsodyCuesInTranscript = controls.showProsodyCuesInTranscript,
            editingStoryId = controls.editingStoryId,
            editingEpisodeTarget = controls.editingEpisodeTarget,
            pendingEditorPickedAudio = controls.pendingEditorPickedAudio,
            syncFeedbackBanner = controls.syncFeedbackBanner,
            isCreatorMode = controls.isCreatorMode,
            showAdminPinDialog = controls.showAdminPinDialog,
            creatorPinError = controls.creatorPinError,
            showCreatorStudioOverlay = controls.showCreatorStudioOverlay,
            isPublishingStory = controls.isPublishingStory,
            activePreviewDraftId = controls.activePreviewDraftId,
            isLoadingPreviewDraftId = controls.isLoadingPreviewDraftId,
            creatorDraft = controls.creatorDraft,
            githubConfig = controls.githubConfig,
            githubPublishStatus = controls.githubPublishStatus,
            isRefreshingCatalog = controls.isRefreshingCatalog,
            githubCatalogError = controls.githubCatalogError,
            savedStoryIds = synced.bookmarks,
            progressByEpisode = synced.progress,
            listeningHistory = synced.history,
            commentsByStory = synced.comments
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = StoryAppUiState(
            allStories = mergeCatalogSources(
                firestoreStories = emptyList(),
                githubStories = _githubStoriesFlow.value,
                deletedStoryIds = _deletedStoryIdsFlow.value
            ),
            githubConfig = _controls.value.githubConfig
        )
    )

    init {
        startCloudSync()
        observeSharedGitHubCatalogPointer()
        refreshCatalogFromGitHub(userInitiated = false)
    }

    fun retryCloudSync() {
        startCloudSync()
        refreshCatalogFromGitHub(userInitiated = true)
    }

    fun onAppResumed() {
        val now = System.currentTimeMillis()
        if (now - lastAutoRefreshMs < 2_500L) return
        lastAutoRefreshMs = now
        if (_controls.value.githubConfig.isReadConfigured) {
            refreshCatalogFromGitHub(userInitiated = false)
        }
    }

    fun refreshCatalogFromGitHub(userInitiated: Boolean = true) {
        val cfg = _controls.value.githubConfig
        if (!cfg.isReadConfigured) {
            if (userInitiated) {
                startCloudSync()
                _controls.update {
                    it.copy(syncFeedbackBanner = "Đã làm mới kho đồng bộ. Vào Quản trị viên để cấu hình GitHub stories.json.")
                }
            }
            return
        }

        githubRefreshJob?.cancel()
        githubRefreshJob = viewModelScope.launch {
            _controls.update { it.copy(isRefreshingCatalog = true, githubCatalogError = null) }
            val result = githubSync.fetchStories(cfg)
            result.onSuccess { fetched ->
                _githubStoriesFlow.value = fetched
                localFallbackStore.saveCachedGitHubStories(fetched)
                syncCurrentlyLoadedPlayerMetadata(
                    mergeCatalogSources(
                        firestoreStories = _storiesFlow.value,
                        githubStories = fetched,
                        deletedStoryIds = _deletedStoryIdsFlow.value
                    )
                )
                val friendlyEmptyNotice = if (fetched.isEmpty()) FRIENDLY_CATALOG_EMPTY_OR_OFFLINE else null
                _controls.update {
                    it.copy(
                        isRefreshingCatalog = false,
                        githubCatalogError = friendlyEmptyNotice,
                        syncFeedbackBanner = when {
                            userInitiated && fetched.isNotEmpty() -> "Đã tải ${fetched.size} truyện mới nhất từ GitHub."
                            userInitiated && fetched.isEmpty() -> FRIENDLY_CATALOG_EMPTY_OR_OFFLINE
                            else -> it.syncFeedbackBanner
                        }
                    )
                }
            }.onFailure {
                _controls.update {
                    it.copy(
                        isRefreshingCatalog = false,
                        githubCatalogError = FRIENDLY_CATALOG_EMPTY_OR_OFFLINE,
                        syncFeedbackBanner = if (userInitiated) {
                            FRIENDLY_CATALOG_EMPTY_OR_OFFLINE
                        } else it.syncFeedbackBanner
                    )
                }
            }
        }
    }

    private var syncObserverJob: Job? = null
    private var githubPointerJob: Job? = null

    private fun observeSharedGitHubCatalogPointer() {
        githubPointerJob?.cancel()
        githubPointerJob = viewModelScope.launch {
            repository.observePublicGitHubConfig().collect { remotePublicCfg ->
                if (remotePublicCfg == null || !remotePublicCfg.isReadConfigured) return@collect
                val local = _controls.value.githubConfig
                val merged = if (!local.isReadConfigured) {
                    remotePublicCfg.copy(personalAccessToken = local.personalAccessToken)
                } else {
                    local
                }
                if (merged != local) {
                    _controls.update { it.copy(githubConfig = merged) }
                    localFallbackStore.saveGitHubConfig(merged)
                    refreshCatalogFromGitHub(userInitiated = false)
                }
            }
        }
    }

    private fun startCloudSync() {
        syncObserverJob?.cancel()
        syncObserverJob = viewModelScope.launch {
            _catalogSyncState.value = CatalogSyncState.Loading
            repository.seedCatalogIfEmpty(localFallbackStore).onFailure { err ->
                _catalogSyncState.value = CatalogSyncState.Error(
                    err.localizedMessage ?: "Không thể khởi tạo dữ liệu đồng bộ Firestore."
                )
            }

            repository.observeStories()
                .catch { error ->
                    val firestoreError = unwrapFirestoreException(error)
                    if (firestoreError == null && error is CancellationException) throw error
                    val root = firestoreError ?: error
                    _catalogSyncState.value = CatalogSyncState.Error(
                        root.message ?: "Mất kết nối đồng bộ Firestore."
                    )
                }
                .collect { syncedStories ->
                    _storiesFlow.value = syncedStories
                    syncCurrentlyLoadedPlayerMetadata(
                        mergeCatalogSources(
                            firestoreStories = syncedStories,
                            githubStories = _githubStoriesFlow.value,
                            deletedStoryIds = _deletedStoryIdsFlow.value
                        )
                    )
                    _catalogSyncState.value = CatalogSyncState.Live
                }
        }
    }

    private fun syncCurrentlyLoadedPlayerMetadata(syncedStories: List<Story>) {
        val currentEp = audioManager.state.value.currentEpisode ?: return
        for (story in syncedStories) {
            val ep = story.episodes.find { it.id == currentEp.id }
            if (ep != null) {
                audioManager.refreshCurrentMetadata(story, ep)
                break
            }
        }
    }

    private fun unwrapFirestoreException(error: Throwable): FirebaseFirestoreException? =
        generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()

    // --- GitHub Configuration (Admin) ---

    fun updateGitHubConfig(
        username: String,
        repoName: String,
        branch: String,
        personalAccessToken: String
    ) {
        val updated = GitHubSyncConfig(
            username = username,
            repoName = repoName,
            branch = branch.ifBlank { "main" },
            personalAccessToken = personalAccessToken
        )
        _controls.update { it.copy(githubConfig = updated) }
        localFallbackStore.saveGitHubConfig(updated)
        if (updated.isReadConfigured) {
            viewModelScope.launch {
                repository.savePublicGitHubConfig(updated)
            }
        }
    }

    fun clearGitHubPublishStatus() {
        _controls.update { it.copy(githubPublishStatus = GitHubPublishStatus.Idle) }
    }

    // --- Creator / Admin PIN Gate ---

    fun openAdminPinDialog() {
        if (_controls.value.isCreatorMode) {
            _controls.update { it.copy(showCreatorStudioOverlay = true) }
        } else {
            _controls.update { it.copy(showAdminPinDialog = true, creatorPinError = null) }
        }
    }

    fun dismissAdminPinDialog() {
        _controls.update { it.copy(showAdminPinDialog = false, creatorPinError = null) }
    }

    fun unlockCreatorMode(enteredPin: String) {
        if (enteredPin.trim() == CREATOR_ADMIN_PIN) {
            _controls.update {
                it.copy(
                    isCreatorMode = true,
                    showAdminPinDialog = false,
                    creatorPinError = null,
                    showCreatorStudioOverlay = true,
                    syncFeedbackBanner = "Đã mở khóa Chế độ Nhà sáng lập."
                )
            }
        } else {
            _controls.update {
                it.copy(creatorPinError = "Mã PIN không chính xác. Vui lòng thử lại.")
            }
        }
    }

    fun lockCreatorMode() {
        audioManager.stopVoicePreview()
        _controls.update {
            it.copy(
                isCreatorMode = false,
                showCreatorStudioOverlay = false,
                showNarratorStudioSheet = false,
                editingStoryId = null,
                editingEpisodeTarget = null,
                activePreviewDraftId = null,
                isLoadingPreviewDraftId = null,
                syncFeedbackBanner = "Đã khóa chế độ Quản trị viên (quay về chế độ Người nghe)."
            )
        }
    }

    fun setCreatorStudioVisible(visible: Boolean) {
        if (visible && !_controls.value.isCreatorMode) {
            openAdminPinDialog()
            return
        }
        if (!visible) {
            audioManager.stopVoicePreview()
        }
        _controls.update {
            it.copy(
                showCreatorStudioOverlay = visible,
                activePreviewDraftId = if (visible) it.activePreviewDraftId else null,
                isLoadingPreviewDraftId = if (visible) it.isLoadingPreviewDraftId else null
            )
        }
    }

    // --- Creator Studio Multi-Episode AI & Draft Controls ---

    fun generateMultiEpisodeStoryWithGemini(topicPrompt: String, episodeCount: Int = 3) {
        val cleaned = topicPrompt.trim()
        if (cleaned.isEmpty()) return
        multiEpisodeGeminiJob?.cancel()
        multiEpisodeGeminiJob = viewModelScope.launch {
            geminiGenerator.generateMultiEpisodeStoryStream(cleaned, episodeCount).collect { status ->
                _multiEpisodeAiState.value = status
                if (status is MultiEpisodeAiUiState.Success) {
                    val draft = status.draft
                    val episodeDrafts = draft.episodes.mapIndexed { idx, ep ->
                        val estSecs = (ep.scriptText.length / 11).coerceIn(35, 900)
                        CreatorDraftEpisode(
                            number = ep.number.coerceAtLeast(idx + 1),
                            title = ep.title,
                            scriptText = ep.scriptText,
                            narrationEngine = TtsEngineType.GEMINI_CHARON,
                            voiceSpeed = 1.0f,
                            voicePitch = 1.0f,
                            durationSeconds = estSecs
                        )
                    }
                    _controls.update {
                        it.copy(
                            creatorDraft = CreatorStoryDraft(
                                title = draft.title,
                                subtitle = draft.subtitle,
                                category = draft.category,
                                synopsis = draft.synopsis,
                                tagsText = draft.tags.joinToString(", "),
                                badgeText = "Mới",
                                episodes = episodeDrafts
                            )
                        )
                    }
                }
            }
        }
    }

    fun updateCreatorDraftMeta(
        title: String = _controls.value.creatorDraft.title,
        subtitle: String = _controls.value.creatorDraft.subtitle,
        category: StoryCategory = _controls.value.creatorDraft.category,
        synopsis: String = _controls.value.creatorDraft.synopsis,
        tagsText: String = _controls.value.creatorDraft.tagsText,
        badgeText: String = _controls.value.creatorDraft.badgeText
    ) {
        _controls.update {
            it.copy(
                creatorDraft = it.creatorDraft.copy(
                    title = title,
                    subtitle = subtitle,
                    category = category,
                    synopsis = synopsis,
                    tagsText = tagsText,
                    badgeText = badgeText
                )
            )
        }
    }

    fun addDraftEpisode() {
        _controls.update { state ->
            val currentEps = state.creatorDraft.episodes
            val nextNum = currentEps.size + 1
            val newEp = CreatorDraftEpisode(
                number = nextNum,
                title = "Tập $nextNum: Chương tiếp theo",
                scriptText = "Đêm khuya thanh vắng... Mùi nhang tàn thoang thoảng qua khe cửa gỗ...",
                narrationEngine = TtsEngineType.GEMINI_CHARON
            )
            state.copy(
                creatorDraft = state.creatorDraft.copy(
                    episodes = currentEps + newEp
                )
            )
        }
    }

    fun removeDraftEpisode(draftId: String) {
        _controls.update { state ->
            val remaining = state.creatorDraft.episodes
                .filterNot { it.draftId == draftId }
                .mapIndexed { idx, ep -> ep.copy(number = idx + 1) }
                .ifEmpty { listOf(CreatorDraftEpisode()) }
            state.copy(
                creatorDraft = state.creatorDraft.copy(episodes = remaining)
            )
        }
    }

    fun updateDraftEpisode(
        draftId: String,
        transform: (CreatorDraftEpisode) -> CreatorDraftEpisode
    ) {
        _controls.update { state ->
            val updated = state.creatorDraft.episodes.map { ep ->
                if (ep.draftId == draftId) transform(ep) else ep
            }
            state.copy(creatorDraft = state.creatorDraft.copy(episodes = updated))
        }
    }

    fun onStudioDraftAudioPicked(draftId: String, uri: Uri) {
        val info = audioManager.measureLocalAudioInfo(uri)
        if (info == null) {
            _controls.update {
                it.copy(syncFeedbackBanner = "Không thể đọc tệp âm thanh này. Thử file MP3 hoặc WAV khác.")
            }
            return
        }
        val (fileName, durationSecs) = info
        updateDraftEpisode(draftId) { ep ->
            ep.copy(
                narrationEngine = TtsEngineType.LOCAL_FILE,
                localAudioUri = uri,
                localFileName = fileName,
                durationSeconds = durationSecs
            )
        }
    }

    fun toggleDraftVoicePreview(draftId: String) {
        val currentPreview = _controls.value.activePreviewDraftId
        val currentLoading = _controls.value.isLoadingPreviewDraftId
        if (currentPreview == draftId || currentLoading == draftId) {
            audioManager.stopVoicePreview()
            _controls.update {
                it.copy(activePreviewDraftId = null, isLoadingPreviewDraftId = null)
            }
            return
        }
        val ep = _controls.value.creatorDraft.episodes.find { it.draftId == draftId } ?: return
        val voice = ep.narrationEngine.geminiVoice ?: GeminiVoice.CHARON
        _controls.update {
            it.copy(isLoadingPreviewDraftId = draftId, activePreviewDraftId = null)
        }
        audioManager.speakVoicePreview(
            sampleText = ep.scriptText,
            voice = voice,
            speed = ep.voiceSpeed,
            pitch = ep.voicePitch,
            onReadyToPlay = {
                _controls.update { state ->
                    if (state.isLoadingPreviewDraftId == draftId) {
                        state.copy(isLoadingPreviewDraftId = null, activePreviewDraftId = draftId)
                    } else state
                }
            },
            onFinished = {
                _controls.update { state ->
                    if (state.activePreviewDraftId == draftId || state.isLoadingPreviewDraftId == draftId) {
                        state.copy(activePreviewDraftId = null, isLoadingPreviewDraftId = null)
                    } else state
                }
            },
            onError = { err ->
                _controls.update { state ->
                    state.copy(
                        activePreviewDraftId = null,
                        isLoadingPreviewDraftId = null,
                        syncFeedbackBanner = err
                    )
                }
            }
        )
    }

    /**
     * 1-Click Auto Publish:
     * 1. Synthesize Gemini TTS audio (or read local MP3/WAV file) for each episode.
     * 2. Upload Base64 audio to GitHub `audio/{category-slug}/{story-id}-{ep-id}.{ext}`.
     * 3. Update `stories.json` on GitHub + sync public repo config & Firestore mirror.
     */
    fun publishStoryToGitHub() {
        val stateNow = _controls.value
        val draft = stateNow.creatorDraft
        val cfg = stateNow.githubConfig

        val cleanTitle = draft.title.trim()
        if (cleanTitle.isEmpty()) {
            _controls.update {
                it.copy(
                    githubPublishStatus = GitHubPublishStatus.Error("Vui lòng nhập tiêu đề truyện trước khi xuất bản."),
                    syncFeedbackBanner = "Vui lòng nhập tiêu đề truyện trước khi xuất bản."
                )
            }
            return
        }
        val validEpisodes = draft.episodes.filter { it.scriptText.isNotBlank() }
        if (validEpisodes.isEmpty()) {
            _controls.update {
                it.copy(
                    githubPublishStatus = GitHubPublishStatus.Error("Cần ít nhất một tập có kịch bản để xuất bản."),
                    syncFeedbackBanner = "Cần ít nhất một tập có kịch bản để xuất bản."
                )
            }
            return
        }
        if (!cfg.isPublishConfigured) {
            _controls.update {
                it.copy(
                    githubPublishStatus = GitHubPublishStatus.Error(
                        "Thiếu cấu hình GitHub! Vui lòng nhập GitHub Username, Repository Name, Branch và GitHub PAT."
                    ),
                    syncFeedbackBanner = "Vui lòng điền đủ Cài đặt kết nối GitHub trước khi xuất bản."
                )
            }
            return
        }

        audioManager.stopVoicePreview()
        val safeCategory = if (draft.category == StoryCategory.ALL) StoryCategory.FOLKLORE else draft.category
        val storyId = draft.sourceStoryId?.takeIf { it.isNotBlank() }
            ?: "story_gh_${UUID.randomUUID().toString().replace("-", "").take(10)}"
        val tags = draft.tagsText
            .split(",", ";")
            .map { it.trim().removePrefix("#") }
            .filter { it.isNotEmpty() }
            .ifEmpty { listOf("Đêm khuya", "Tâm linh") }

        viewModelScope.launch {
            _controls.update {
                it.copy(
                    isPublishingStory = true,
                    githubPublishStatus = GitHubPublishStatus.Running(
                        step = 1,
                        message = "Bước 1/3: Đang tạo giọng đọc Gemini TTS cho ${validEpisodes.size} tập..."
                    )
                )
            }

            // Save public GitHub config coordinates (NO PAT) for listener APKs
            repository.savePublicGitHubConfig(cfg)

            data class PreparedEpisodeAudio(
                val draftEp: CreatorDraftEpisode,
                val epId: String,
                val number: Int,
                val title: String,
                val paragraphs: List<String>,
                val durationSeconds: Int,
                val audioBytes: ByteArray,
                val fileExt: String,
                val sourceLabel: String
            )

            val preparedList = mutableListOf<PreparedEpisodeAudio>()

            for ((idx, ep) in validEpisodes.withIndex()) {
                val epId = ep.presetEpisodeId?.takeIf { it.isNotBlank() }
                    ?: "ep_gh_${UUID.randomUUID().toString().replace("-", "").take(10)}"
                val cleanEpTitle = ep.title.trim().ifEmpty { "Tập ${idx + 1}" }.take(160)
                val cleanScript = TtsProsodyParser.sanitizePureNarrationScript(ep.scriptText)
                val paragraphs = cleanScript
                    .split(Regex("""\n\s*\n"""))
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }
                    .ifEmpty { listOf(cleanScript.ifBlank { ep.scriptText.trim() }) }

                if (ep.narrationEngine == TtsEngineType.LOCAL_FILE && ep.localAudioUri != null) {
                    _controls.update {
                        it.copy(
                            githubPublishStatus = GitHubPublishStatus.Running(
                                step = 1,
                                message = "Bước 1/3: Đang đọc tệp âm thanh tập ${idx + 1}/${validEpisodes.size}..."
                            )
                        )
                    }
                    val localRead = audioManager.readAudioBytesFromUri(ep.localAudioUri)
                    if (localRead == null) {
                        _controls.update {
                            it.copy(
                                isPublishingStory = false,
                                githubPublishStatus = GitHubPublishStatus.Error(
                                    "Không thể đọc tệp âm thanh cho tập ${idx + 1}."
                                )
                            )
                        }
                        return@launch
                    }
                    val (bytes, ext) = localRead
                    preparedList += PreparedEpisodeAudio(
                        draftEp = ep,
                        epId = epId,
                        number = idx + 1,
                        title = cleanEpTitle,
                        paragraphs = paragraphs,
                        durationSeconds = ep.durationSeconds.coerceAtLeast(1),
                        audioBytes = bytes,
                        fileExt = ext,
                        sourceLabel = ep.localFileName?.let { "File: $it" } ?: "Tệp thu âm"
                    )
                } else {
                    val voice = ep.narrationEngine.geminiVoice ?: GeminiVoice.CHARON
                    _controls.update {
                        it.copy(
                            githubPublishStatus = GitHubPublishStatus.Running(
                                step = 1,
                                message = "Bước 1/3: Đang tạo giọng ${voice.displayName} (tập ${idx + 1}/${validEpisodes.size})..."
                            )
                        )
                    }
                    val tempEp = Episode(
                        id = epId,
                        storyId = storyId,
                        number = idx + 1,
                        title = cleanEpTitle,
                        durationSeconds = ep.durationSeconds.coerceAtLeast(15),
                        paragraphs = paragraphs,
                        narrationEngine = ep.narrationEngine,
                        voiceSpeed = ep.voiceSpeed,
                        voicePitch = ep.voicePitch
                    )
                    val synthResult = audioManager.synthesizeEpisodeToFileForPublish(tempEp, voice)
                    if (synthResult.isFailure) {
                        val errMsg = synthResult.exceptionOrNull()?.localizedMessage
                            ?: "Lỗi tạo giọng ${voice.displayName} ở tập ${idx + 1}."
                        _controls.update {
                            it.copy(
                                isPublishingStory = false,
                                githubPublishStatus = GitHubPublishStatus.Error(errMsg)
                            )
                        }
                        return@launch
                    }
                    val (audioFile, measuredSec) = synthResult.getOrThrow()
                    val ext = if (audioFile.extension.equals("mp3", ignoreCase = true)) "mp3" else "wav"
                    val bytes = runCatching { audioFile.readBytes() }.getOrNull()
                    if (bytes == null || bytes.isEmpty()) {
                        _controls.update {
                            it.copy(
                                isPublishingStory = false,
                                githubPublishStatus = GitHubPublishStatus.Error("Không thể đọc dữ liệu WAV vừa tạo ở tập ${idx + 1}.")
                            )
                        }
                        return@launch
                    }
                    preparedList += PreparedEpisodeAudio(
                        draftEp = ep,
                        epId = epId,
                        number = idx + 1,
                        title = cleanEpTitle,
                        paragraphs = paragraphs,
                        durationSeconds = measuredSec.coerceAtLeast(1),
                        audioBytes = bytes,
                        fileExt = ext,
                        sourceLabel = "Giọng ${voice.displayName} • Gemini TTS"
                    )
                }
            }

            // Step 2: Upload audio files to GitHub
            val draftInputs = mutableListOf<PublishEpisodeDraftInput>()
            val createdEpisodes = mutableListOf<Episode>()
            val draftToRealId = mutableMapOf<String, String>()

            for ((idx, item) in preparedList.withIndex()) {
                _controls.update {
                    it.copy(
                        githubPublishStatus = GitHubPublishStatus.Running(
                            step = 2,
                            message = "Bước 2/3: Đang đẩy audio tập ${idx + 1}/${preparedList.size} lên GitHub..."
                        )
                    )
                }
                val uploadRes = githubSync.uploadAudioFile(
                    config = cfg,
                    categorySlug = safeCategory.slug,
                    storyId = storyId,
                    episodeId = item.epId,
                    fileExtension = item.fileExt,
                    audioBytes = item.audioBytes
                )
                if (uploadRes.isFailure) {
                    val errMsg = uploadRes.exceptionOrNull()?.localizedMessage
                        ?: "Lỗi đẩy file âm thanh tập ${idx + 1} lên GitHub."
                    _controls.update {
                        it.copy(
                            isPublishingStory = false,
                            githubPublishStatus = GitHubPublishStatus.Error(errMsg)
                        )
                    }
                    return@launch
                }
                val rawAudioUrl = uploadRes.getOrThrow()
                draftToRealId[item.draftEp.draftId] = item.epId

                draftInputs += PublishEpisodeDraftInput(
                    draftId = item.draftEp.draftId,
                    number = item.number,
                    title = item.title,
                    durationSeconds = item.durationSeconds,
                    paragraphs = item.paragraphs,
                    audioSourceLabel = item.sourceLabel,
                    narrationEngine = item.draftEp.narrationEngine,
                    voiceSpeed = item.draftEp.voiceSpeed,
                    voicePitch = item.draftEp.voicePitch,
                    audioUrl = rawAudioUrl
                )

                createdEpisodes += Episode(
                    id = item.epId,
                    storyId = storyId,
                    number = item.number,
                    title = item.title,
                    durationSeconds = item.durationSeconds,
                    paragraphs = item.paragraphs,
                    audioSourceLabel = item.sourceLabel,
                    narrationEngine = item.draftEp.narrationEngine,
                    voiceSpeed = item.draftEp.voiceSpeed,
                    voicePitch = item.draftEp.voicePitch,
                    audioUrl = rawAudioUrl
                )
            }

            // Step 3: Upsert stories.json on GitHub + sync Firestore mirror
            _controls.update {
                it.copy(
                    githubPublishStatus = GitHubPublishStatus.Running(
                        step = 3,
                        message = "Bước 3/3: Đang cập nhật stories.json & đồng bộ trang chủ..."
                    )
                )
            }

            val artworkForCategory = draft.sourceArtwork ?: when (safeCategory) {
                StoryCategory.FOLKLORE -> ArtworkStyle.WELL
                StoryCategory.TRUE_SPIRITUAL -> ArtworkStyle.HERO_BAN_MUONG
                StoryCategory.URBAN_MYSTERY -> ArtworkStyle.ROOM_404
                StoryCategory.BEDTIME_STRANGE -> ArtworkStyle.MOUNTAIN_PASS
                StoryCategory.ALL -> ArtworkStyle.RIVER_SHRINE
            }
            val primaryVoiceName = createdEpisodes.firstOrNull()?.selectedVoice?.displayName ?: "Charon"

            val newStory = Story(
                id = storyId,
                title = cleanTitle.take(140),
                subtitle = draft.subtitle.trim().ifEmpty { "Tác phẩm Studio Sáng Tạo" }.take(200),
                category = safeCategory,
                narrator = primaryVoiceName,
                listenCount = 0L,
                badgeText = draft.badgeText.trim().take(30).ifEmpty { "Mới" },
                synopsis = draft.synopsis.trim().ifEmpty { "Kịch bản tâm linh đêm khuya." }.take(1500),
                tags = tags,
                artwork = artworkForCategory,
                coverDrawableRes = null,
                episodes = createdEpisodes,
                isFeatured = draft.sourceIsFeatured,
                coverDrawableName = draft.sourceCoverDrawableName
            )

            val upsertRes = githubSync.upsertStoryInStoriesJson(cfg, newStory)
            if (upsertRes.isFailure) {
                val errMsg = upsertRes.exceptionOrNull()?.localizedMessage
                    ?: "Không thể cập nhật stories.json trên GitHub."
                _controls.update {
                    it.copy(
                        isPublishingStory = false,
                        githubPublishStatus = GitHubPublishStatus.Error(errMsg)
                    )
                }
                return@launch
            }

            val updatedGhList = upsertRes.getOrDefault(listOf(newStory))
            localFallbackStore.clearDeletedStoryId(storyId)
            _deletedStoryIdsFlow.value = _deletedStoryIdsFlow.value - storyId
            _githubStoriesFlow.value = updatedGhList
            localFallbackStore.saveCachedGitHubStories(updatedGhList)

            // Also mirror to Admin's Firestore collection for unified listenCount / edits
            repository.publishGeneratedStory(
                title = newStory.title,
                subtitle = newStory.subtitle,
                category = newStory.category,
                synopsis = newStory.synopsis,
                tags = newStory.tags,
                badgeText = newStory.badgeText,
                episodesInput = draftInputs,
                customStoryId = storyId,
                episodeIdOverrides = draftToRealId,
                narratorName = primaryVoiceName
            )

            // Save local uploaded audio copy if any so creator plays instantaneously too
            validEpisodes.forEach { ep ->
                val realId = draftToRealId[ep.draftId]
                val localUri = ep.localAudioUri
                if (realId != null && localUri != null) {
                    audioManager.saveUploadedEpisodeAudio(realId, localUri)
                }
            }

            _multiEpisodeAiState.value = MultiEpisodeAiUiState.Idle
            _controls.update {
                it.copy(
                    isPublishingStory = false,
                    githubCatalogError = null,
                    githubPublishStatus = GitHubPublishStatus.Success(
                        "Đã đẩy ${createdEpisodes.size} tập & cập nhật stories.json thành công!"
                    ),
                    showCreatorStudioOverlay = false,
                    selectedTab = MainTab.DISCOVER,
                    selectedDetailStoryId = newStory.id,
                    creatorDraft = CreatorStoryDraft(),
                    syncFeedbackBanner = "Đã xuất bản \"${newStory.title}\" lên GitHub!"
                )
            }
        }
    }

    fun loadBuiltInStoryIntoStudio(story: Story) {
        if (!_controls.value.isCreatorMode) return
        audioManager.stopVoicePreview()
        val draftEpisodes = story.episodes.mapIndexed { idx, ep ->
            val pureScript = TtsProsodyParser.sanitizePureNarrationScript(ep.paragraphs.joinToString("\n\n"))
            CreatorDraftEpisode(
                draftId = "builtin_${ep.id}",
                presetEpisodeId = ep.id,
                number = ep.number.coerceAtLeast(idx + 1),
                title = ep.title,
                scriptText = pureScript,
                narrationEngine = ep.narrationEngine,
                voiceSpeed = ep.voiceSpeed,
                voicePitch = ep.voicePitch,
                durationSeconds = ep.durationSeconds
            )
        }
        _controls.update {
            it.copy(
                creatorDraft = CreatorStoryDraft(
                    sourceStoryId = story.id,
                    sourceArtwork = story.artwork,
                    sourceCoverDrawableName = story.coverDrawableName,
                    sourceIsFeatured = story.isFeatured,
                    title = story.title,
                    subtitle = story.subtitle,
                    category = story.category,
                    synopsis = story.synopsis,
                    tagsText = story.tags.joinToString(", "),
                    badgeText = story.badgeText,
                    episodes = draftEpisodes
                ),
                githubPublishStatus = GitHubPublishStatus.Idle,
                syncFeedbackBanner = "Đã nạp \"${story.title}\" (${story.episodes.size} tập) vào Studio."
            )
        }
    }

    fun publishBuiltInStoryToGitHub(story: Story) {
        if (!_controls.value.isCreatorMode || _controls.value.isPublishingStory) return
        val cfg = _controls.value.githubConfig
        if (!cfg.isPublishConfigured) {
            _controls.update {
                it.copy(
                    githubPublishStatus = GitHubPublishStatus.Error(
                        "Thiếu GitHub Token (PAT)! Vui lòng nhập PAT ở tab Sáng tác & Xuất bản trước."
                    ),
                    syncFeedbackBanner = "Vui lòng nhập GitHub Token (PAT) trước khi đẩy kho mẫu lên GitHub."
                )
            }
            return
        }

        audioManager.stopVoicePreview()
        viewModelScope.launch {
            _controls.update { it.copy(isPublishingStory = true) }
            repository.savePublicGitHubConfig(cfg)
            val result = synthesizeAndPublishSingleStoryToGitHub(
                cfg = cfg,
                story = story,
                storyPrefixLabel = ""
            )
            result.onSuccess { publishedStory ->
                _controls.update {
                    it.copy(
                        isPublishingStory = false,
                        githubCatalogError = null,
                        githubPublishStatus = GitHubPublishStatus.Success(
                            "Đã đồng bộ \"${publishedStory.title}\" (${publishedStory.episodes.size} tập) lên GitHub!"
                        ),
                        syncFeedbackBanner = "Đã xuất bản \"${publishedStory.title}\" (10 tập) lên GitHub!"
                    )
                }
            }.onFailure { err ->
                _controls.update {
                    it.copy(
                        isPublishingStory = false,
                        githubPublishStatus = GitHubPublishStatus.Error(
                            err.localizedMessage ?: "Lỗi xuất bản \"${story.title}\" lên GitHub."
                        ),
                        syncFeedbackBanner = err.localizedMessage ?: "Lỗi xuất bản lên GitHub."
                    )
                }
            }
        }
    }

    fun publishAllBuiltInStoriesToGitHub() {
        if (!_controls.value.isCreatorMode || _controls.value.isPublishingStory) return
        val cfg = _controls.value.githubConfig
        if (!cfg.isPublishConfigured) {
            _controls.update {
                it.copy(
                    githubPublishStatus = GitHubPublishStatus.Error(
                        "Thiếu GitHub Token (PAT)! Vui lòng nhập PAT ở tab Sáng tác & Xuất bản trước."
                    ),
                    syncFeedbackBanner = "Vui lòng nhập GitHub Token (PAT) trước khi đồng bộ toàn bộ kho truyện."
                )
            }
            return
        }

        audioManager.stopVoicePreview()
        val storiesToPublish = StoryCatalog.stories
        viewModelScope.launch {
            _controls.update { it.copy(isPublishingStory = true) }
            repository.savePublicGitHubConfig(cfg)
            var syncedCount = 0
            for ((idx, story) in storiesToPublish.withIndex()) {
                val res = synthesizeAndPublishSingleStoryToGitHub(
                    cfg = cfg,
                    story = story,
                    storyPrefixLabel = "[Bộ ${idx + 1}/${storiesToPublish.size}] "
                )
                if (res.isFailure) {
                    val errMsg = res.exceptionOrNull()?.localizedMessage
                        ?: "Dừng tại bộ ${idx + 1}/${storiesToPublish.size} (${story.title})."
                    _controls.update {
                        it.copy(
                            isPublishingStory = false,
                            githubPublishStatus = GitHubPublishStatus.Error(
                                "Đã đồng bộ $syncedCount/${storiesToPublish.size} bộ. $errMsg"
                            ),
                            syncFeedbackBanner = "Đã đồng bộ $syncedCount/${storiesToPublish.size} bộ. $errMsg"
                        )
                    }
                    return@launch
                }
                syncedCount++
            }
            _controls.update {
                it.copy(
                    isPublishingStory = false,
                    githubCatalogError = null,
                    githubPublishStatus = GitHubPublishStatus.Success(
                        "Hoàn tất! Đã xuất bản đủ $syncedCount bộ truyện (mỗi bộ 10 tập) lên GitHub."
                    ),
                    syncFeedbackBanner = "Đã đồng bộ toàn bộ $syncedCount bộ (120 tập) lên GitHub!"
                )
            }
        }
    }

    private suspend fun synthesizeAndPublishSingleStoryToGitHub(
        cfg: GitHubSyncConfig,
        story: Story,
        storyPrefixLabel: String
    ): Result<Story> {
        val existingRemoteStory = _githubStoriesFlow.value.find { it.id == story.id }
        val existingRemoteEpMap = existingRemoteStory?.episodes?.associateBy { it.id }.orEmpty()
        val updatedEpisodes = mutableListOf<Episode>()
        val draftInputs = mutableListOf<PublishEpisodeDraftInput>()

        for ((epIdx, ep) in story.episodes.withIndex()) {
            val existingRemoteEp = existingRemoteEpMap[ep.id]
            val existingAudioUrl = existingRemoteEp?.audioUrl?.takeIf { it.startsWith("https://") }
            if (existingAudioUrl != null) {
                val keptEp = ep.copy(
                    audioUrl = existingAudioUrl,
                    durationSeconds = existingRemoteEp.durationSeconds.coerceAtLeast(ep.durationSeconds),
                    audioSourceLabel = existingRemoteEp.audioSourceLabel ?: ep.audioSourceLabel
                )
                updatedEpisodes += keptEp
                draftInputs += PublishEpisodeDraftInput(
                    draftId = keptEp.id,
                    number = keptEp.number,
                    title = keptEp.title,
                    durationSeconds = keptEp.durationSeconds,
                    paragraphs = keptEp.paragraphs,
                    audioSourceLabel = keptEp.audioSourceLabel,
                    narrationEngine = keptEp.narrationEngine,
                    voiceSpeed = keptEp.voiceSpeed,
                    voicePitch = keptEp.voicePitch,
                    audioUrl = existingAudioUrl
                )
                continue
            }

            val voice = ep.selectedVoice
            _controls.update {
                it.copy(
                    githubPublishStatus = GitHubPublishStatus.Running(
                        step = 1,
                        message = "${storyPrefixLabel}Bước 1/3: Tạo giọng ${voice.displayName} • ${story.title} (${epIdx + 1}/${story.episodes.size})..."
                    )
                )
            }
            val synthRes = audioManager.synthesizeEpisodeToFileForPublish(ep, voice)
            if (synthRes.isFailure) {
                return Result.failure(
                    synthRes.exceptionOrNull()
                        ?: Exception("Lỗi tạo giọng ${voice.displayName} cho ${story.title} tập ${ep.number}.")
                )
            }
            val (audioFile, measuredSec) = synthRes.getOrThrow()
            val ext = if (audioFile.extension.equals("mp3", ignoreCase = true)) "mp3" else "wav"
            val bytes = runCatching { audioFile.readBytes() }.getOrNull()
            if (bytes == null || bytes.isEmpty()) {
                return Result.failure(
                    Exception("Dữ liệu âm thanh rỗng ở ${story.title} tập ${ep.number}.")
                )
            }

            _controls.update {
                it.copy(
                    githubPublishStatus = GitHubPublishStatus.Running(
                        step = 2,
                        message = "${storyPrefixLabel}Bước 2/3: Đẩy audio ${story.title} tập ${epIdx + 1}/${story.episodes.size}..."
                    )
                )
            }
            val uploadRes = githubSync.uploadAudioFile(
                config = cfg,
                categorySlug = story.category.slug,
                storyId = story.id,
                episodeId = ep.id,
                fileExtension = ext,
                audioBytes = bytes
            )
            if (uploadRes.isFailure) {
                return Result.failure(
                    uploadRes.exceptionOrNull()
                        ?: Exception("Lỗi đẩy audio ${story.title} tập ${ep.number} lên GitHub.")
                )
            }
            val rawUrl = uploadRes.getOrThrow()
            val label = "Giọng ${voice.displayName} • Gemini TTS"
            val finalEp = ep.copy(
                durationSeconds = measuredSec.coerceAtLeast(1),
                audioSourceLabel = label,
                audioUrl = rawUrl
            )
            updatedEpisodes += finalEp
            draftInputs += PublishEpisodeDraftInput(
                draftId = finalEp.id,
                number = finalEp.number,
                title = finalEp.title,
                durationSeconds = finalEp.durationSeconds,
                paragraphs = finalEp.paragraphs,
                audioSourceLabel = label,
                narrationEngine = finalEp.narrationEngine,
                voiceSpeed = finalEp.voiceSpeed,
                voicePitch = finalEp.voicePitch,
                audioUrl = rawUrl
            )
        }

        _controls.update {
            it.copy(
                githubPublishStatus = GitHubPublishStatus.Running(
                    step = 3,
                    message = "${storyPrefixLabel}Bước 3/3: Cập nhật stories.json cho ${story.title}..."
                )
            )
        }
        val finalStory = story.copy(episodes = updatedEpisodes)
        val upsertRes = githubSync.upsertStoryInStoriesJson(cfg, finalStory)
        if (upsertRes.isFailure) {
            return Result.failure(
                upsertRes.exceptionOrNull() ?: Exception("Không thể cập nhật stories.json cho ${story.title}.")
            )
        }
        val updatedGhList = upsertRes.getOrDefault(listOf(finalStory))
        localFallbackStore.clearDeletedStoryId(finalStory.id)
        _deletedStoryIdsFlow.value = _deletedStoryIdsFlow.value - finalStory.id
        _githubStoriesFlow.value = updatedGhList
        localFallbackStore.saveCachedGitHubStories(updatedGhList)

        repository.publishGeneratedStory(
            title = finalStory.title,
            subtitle = finalStory.subtitle,
            category = finalStory.category,
            synopsis = finalStory.synopsis,
            tags = finalStory.tags,
            badgeText = finalStory.badgeText,
            episodesInput = draftInputs,
            customStoryId = finalStory.id,
            episodeIdOverrides = updatedEpisodes.associate { it.id to it.id },
            narratorName = finalStory.narrator
        )
        return Result.success(finalStory)
    }

    fun deleteStoryFromCreator(storyId: String) {
        if (!_controls.value.isCreatorMode) return
        val targetStory = uiState.value.allStories.find { it.id == storyId }
        val cfg = _controls.value.githubConfig
        viewModelScope.launch {
            localFallbackStore.addDeletedStoryId(storyId)
            _deletedStoryIdsFlow.value = _deletedStoryIdsFlow.value + storyId
            val res = repository.deleteStoryAndEpisodes(storyId)
            if (cfg.isPublishConfigured) {
                githubSync.deleteStoryFromStoriesJson(cfg, storyId).onSuccess { remaining ->
                    _githubStoriesFlow.value = remaining
                    localFallbackStore.saveCachedGitHubStories(remaining)
                }
            } else {
                val filtered = _githubStoriesFlow.value.filterNot { it.id == storyId }
                _githubStoriesFlow.value = filtered
                localFallbackStore.saveCachedGitHubStories(filtered)
            }
            targetStory?.episodes?.forEach { ep ->
                audioManager.clearUploadedEpisodeAudio(ep.id)
            }
            _controls.update {
                it.copy(
                    selectedDetailStoryId = if (it.selectedDetailStoryId == storyId) null else it.selectedDetailStoryId,
                    editingStoryId = if (it.editingStoryId == storyId) null else it.editingStoryId,
                    syncFeedbackBanner = if (res.isSuccess || cfg.isPublishConfigured) {
                        "Đã xóa truyện khỏi trang chủ."
                    } else {
                        res.exceptionOrNull()?.localizedMessage ?: "Không thể xóa truyện."
                    }
                )
            }
        }
    }

    fun deleteEpisodeFromCreator(storyId: String, episodeId: String) {
        if (!_controls.value.isCreatorMode) return
        val currentEpisodes = uiState.value.allStories
            .find { it.id == storyId }
            ?.episodes
            .orEmpty()
        viewModelScope.launch {
            val res = repository.deleteEpisode(storyId, episodeId, currentEpisodes)
            res.onSuccess {
                audioManager.clearUploadedEpisodeAudio(episodeId)
                _controls.update {
                    it.copy(
                        editingEpisodeTarget = null,
                        syncFeedbackBanner = "Đã xóa tập truyện & cập nhật tổng thời lượng."
                    )
                }
            }.onFailure { err ->
                _controls.update {
                    it.copy(syncFeedbackBanner = err.localizedMessage ?: "Không thể xóa tập truyện.")
                }
            }
        }
    }

    // --- Navigation & Playback Actions ---

    fun selectMainTab(tab: MainTab) {
        _controls.update {
            it.copy(
                selectedTab = tab,
                selectedDetailStoryId = null
            )
        }
    }

    fun selectLibrarySubTab(tab: LibrarySubTab) {
        _controls.update { it.copy(selectedLibraryTab = tab) }
    }

    fun selectCategory(category: StoryCategory) {
        _controls.update { it.copy(selectedCategory = category) }
    }

    fun updateSearchQuery(query: String) {
        _controls.update { it.copy(searchQuery = query) }
    }

    fun openStoryDetail(storyId: String) {
        _controls.update {
            it.copy(
                selectedDetailStoryId = storyId,
                isFullPlayerExpanded = false
            )
        }
    }

    fun closeStoryDetail() {
        _controls.update { it.copy(selectedDetailStoryId = null) }
    }

    fun setFullPlayerExpanded(expanded: Boolean) {
        _controls.update { it.copy(isFullPlayerExpanded = expanded) }
    }

    fun selectPlayerSheetTab(tab: PlayerSheetTab) {
        _controls.update { it.copy(playerSheetTab = tab) }
    }

    fun setAmbientMixerVisible(visible: Boolean) {
        _controls.update { it.copy(showAmbientMixerSheet = visible) }
    }

    fun setSleepTimerVisible(visible: Boolean) {
        _controls.update { it.copy(showSleepTimerSheet = visible) }
    }

    fun setNarratorStudioVisible(visible: Boolean) {
        if (visible && !_controls.value.isCreatorMode) {
            openAdminPinDialog()
            return
        }
        _controls.update { it.copy(showNarratorStudioSheet = visible) }
    }

    fun toggleTranscriptProsodyCues() {
        _controls.update { it.copy(showProsodyCuesInTranscript = !it.showProsodyCuesInTranscript) }
    }

    fun clearSyncFeedbackBanner() {
        _controls.update { it.copy(syncFeedbackBanner = null) }
    }

    fun openStoryEditor(storyId: String) {
        if (!_controls.value.isCreatorMode) return
        _controls.update { it.copy(editingStoryId = storyId) }
    }

    fun closeStoryEditor() {
        _controls.update { it.copy(editingStoryId = null) }
    }

    fun openEpisodeEditor(storyId: String, episode: Episode?) {
        if (!_controls.value.isCreatorMode) return
        _controls.update {
            it.copy(
                editingEpisodeTarget = storyId to episode,
                pendingEditorPickedAudio = null,
                pendingEditorPickedAudioUri = null
            )
        }
    }

    fun closeEpisodeEditor() {
        _controls.update {
            it.copy(
                editingEpisodeTarget = null,
                pendingEditorPickedAudio = null,
                pendingEditorPickedAudioUri = null
            )
        }
    }

    fun onEditorLocalAudioPicked(uri: Uri) {
        val info = audioManager.measureLocalAudioInfo(uri)
        if (info == null) {
            _controls.update {
                it.copy(syncFeedbackBanner = "Không thể đọc thời lượng tệp âm thanh này. Thử MP3 hoặc WAV khác.")
            }
            return
        }
        _controls.update {
            it.copy(
                pendingEditorPickedAudio = info,
                pendingEditorPickedAudioUri = uri
            )
        }
    }

    fun saveEditedStory(
        storyId: String,
        title: String,
        subtitle: String,
        category: StoryCategory,
        badgeText: String,
        synopsis: String
    ) {
        if (!_controls.value.isCreatorMode) return
        val cfg = _controls.value.githubConfig
        viewModelScope.launch {
            val existingGhStory = _githubStoriesFlow.value.find { it.id == storyId }
            var ghSynced = false
            if (existingGhStory != null) {
                val updatedGhStory = existingGhStory.copy(
                    title = title.trim().ifEmpty { existingGhStory.title }.take(140),
                    subtitle = subtitle.trim().take(200),
                    category = if (category == StoryCategory.ALL) StoryCategory.FOLKLORE else category,
                    badgeText = badgeText.trim().ifEmpty { "Full" }.take(30),
                    synopsis = synopsis.trim().take(1500)
                )
                if (cfg.isPublishConfigured) {
                    githubSync.upsertStoryInStoriesJson(cfg, updatedGhStory).onSuccess { list ->
                        _githubStoriesFlow.value = list
                        localFallbackStore.saveCachedGitHubStories(list)
                        ghSynced = true
                    }
                } else {
                    val localUpdated = _githubStoriesFlow.value.map { if (it.id == storyId) updatedGhStory else it }
                    _githubStoriesFlow.value = localUpdated
                    localFallbackStore.saveCachedGitHubStories(localUpdated)
                }
            }
            val result = repository.updateStoryDetails(
                storyId = storyId,
                title = title,
                subtitle = subtitle,
                category = category,
                badgeText = badgeText,
                synopsis = synopsis
            )
            _controls.update {
                it.copy(
                    editingStoryId = null,
                    syncFeedbackBanner = if (ghSynced || result.isSuccess) {
                        "Đã đồng bộ thông tin truyện lên kho dữ liệu."
                    } else {
                        result.exceptionOrNull()?.localizedMessage ?: "Không thể lưu thay đổi truyện."
                    }
                )
            }
        }
    }

    fun saveEpisodeChanges(
        storyId: String,
        existingEpisode: Episode?,
        title: String,
        durationSeconds: Int,
        rawScript: String,
        audioSourceLabel: String?,
        narrationEngine: TtsEngineType,
        voiceSpeed: Float,
        voicePitch: Float,
        playAfterSave: Boolean
    ) {
        if (!_controls.value.isCreatorMode) return
        val sanitized = TtsProsodyParser.sanitizePureNarrationScript(rawScript)
        val paragraphs = sanitized
            .split(Regex("""\n\s*\n"""))
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .ifEmpty { listOf(sanitized.ifBlank { rawScript.trim() }) }
        val pickedUri = _controls.value.pendingEditorPickedAudioUri
        val currentEpisodes = uiState.value.allStories
            .find { it.id == storyId }
            ?.episodes
            .orEmpty()

        val effectiveEngine = if (pickedUri != null) TtsEngineType.LOCAL_FILE else narrationEngine
        val effectiveLabel = if (pickedUri != null) {
            audioSourceLabel?.takeIf { it.isNotBlank() } ?: "Tệp thu âm cá nhân"
        } else {
            audioSourceLabel?.takeIf { it.isNotBlank() && !it.startsWith("File:") }
                ?: effectiveEngine.label
        }

        viewModelScope.launch {
            if (existingEpisode != null) {
                audioManager.invalidateEpisodeTtsCache(existingEpisode)
                if (pickedUri != null) {
                    audioManager.saveUploadedEpisodeAudio(existingEpisode.id, pickedUri)
                } else if (effectiveEngine != TtsEngineType.LOCAL_FILE) {
                    audioManager.clearUploadedEpisodeAudio(existingEpisode.id)
                }
                val res = repository.updateEpisodeAudioAndDetails(
                    storyId = storyId,
                    episodeId = existingEpisode.id,
                    title = title,
                    durationSeconds = durationSeconds,
                    paragraphs = paragraphs,
                    audioSourceLabel = effectiveLabel,
                    currentStoryEpisodes = currentEpisodes,
                    narrationEngine = effectiveEngine,
                    voiceSpeed = voiceSpeed,
                    voicePitch = voicePitch
                )
                val updatedEp = existingEpisode.copy(
                    title = title.trim(),
                    durationSeconds = durationSeconds.coerceIn(1, 43200),
                    paragraphs = paragraphs,
                    audioSourceLabel = effectiveLabel,
                    narrationEngine = effectiveEngine,
                    voiceSpeed = voiceSpeed,
                    voicePitch = voicePitch
                )
                val parentStory = uiState.value.allStories.find { it.id == storyId }
                _controls.update {
                    it.copy(
                        editingEpisodeTarget = null,
                        pendingEditorPickedAudio = null,
                        pendingEditorPickedAudioUri = null,
                        syncFeedbackBanner = if (res.isSuccess) {
                            "Đã cập nhật tập & tổng thời lượng trực tiếp."
                        } else {
                            res.exceptionOrNull()?.localizedMessage ?: "Lỗi cập nhật tập truyện."
                        }
                    )
                }
                if (res.isSuccess && parentStory != null) {
                    if (pickedUri != null) {
                        audioManager.playEpisode(parentStory, updatedEp, 0)
                        if (playAfterSave) {
                            _controls.update { it.copy(isFullPlayerExpanded = true) }
                        }
                    } else if (playAfterSave) {
                        playEpisode(parentStory, updatedEp, overrideStartSec = 0, openPlayer = true)
                    } else if (playbackState.value.currentEpisode?.id == updatedEp.id) {
                        audioManager.refreshCurrentMetadata(parentStory, updatedEp)
                    }
                }
            } else {
                val res = repository.createEpisodeForStory(
                    storyId = storyId,
                    title = title,
                    durationSeconds = durationSeconds,
                    paragraphs = paragraphs,
                    audioSourceLabel = effectiveLabel,
                    currentStoryEpisodes = currentEpisodes,
                    narrationEngine = effectiveEngine,
                    voiceSpeed = voiceSpeed,
                    voicePitch = voicePitch
                )
                val createdEp = res.getOrNull()
                if (createdEp != null && pickedUri != null) {
                    audioManager.saveUploadedEpisodeAudio(createdEp.id, pickedUri)
                }
                _controls.update {
                    it.copy(
                        editingEpisodeTarget = null,
                        pendingEditorPickedAudio = null,
                        pendingEditorPickedAudioUri = null,
                        syncFeedbackBanner = if (res.isSuccess) {
                            "Đã thêm tập mới & cộng dồn tổng thời gian."
                        } else {
                            res.exceptionOrNull()?.localizedMessage ?: "Không thể thêm tập mới."
                        }
                    )
                }
                val parentStory = uiState.value.allStories.find { it.id == storyId }
                if (createdEp != null && parentStory != null) {
                    if (pickedUri != null || playAfterSave) {
                        playEpisode(parentStory, createdEp, overrideStartSec = 0, openPlayer = playAfterSave)
                    }
                }
            }
        }
    }

    fun generateFolkloreScriptWithGemini(topicPrompt: String) {
        val cleaned = topicPrompt.trim()
        if (cleaned.isEmpty()) return
        geminiJob?.cancel()
        geminiJob = viewModelScope.launch {
            geminiGenerator.streamFolkloreScript(cleaned).collect { status ->
                _aiScriptState.value = status
            }
        }
    }

    fun resetAiScriptState() {
        geminiJob?.cancel()
        _aiScriptState.value = AiScriptUiState.Idle
    }

    fun playCustomNarratorScript(title: String, rawScript: String) {
        val sanitized = TtsProsodyParser.sanitizePureNarrationScript(rawScript)
        val paragraphs = sanitized
            .split(Regex("""\n\s*\n"""))
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .ifEmpty { listOf(sanitized.ifBlank { rawScript.trim() }) }
        val estDurationSec = (paragraphs.sumOf { it.length } / 11).coerceIn(30, 600)

        viewModelScope.launch {
            val result = repository.createCustomStudioStory(
                title = title,
                paragraphs = paragraphs,
                estimatedDurationSeconds = estDurationSec
            )
            result.onSuccess { (story, episode) ->
                _controls.update {
                    it.copy(
                        showNarratorStudioSheet = false,
                        isFullPlayerExpanded = true,
                        playerSheetTab = PlayerSheetTab.TRANSCRIPT,
                        syncFeedbackBanner = "Đã lưu tác phẩm mới vào kho đồng bộ."
                    )
                }
                playEpisode(story, episode, overrideStartSec = 0, openPlayer = true)
            }.onFailure { err ->
                _controls.update {
                    it.copy(
                        syncFeedbackBanner = err.localizedMessage ?: "Không thể lưu tác phẩm phòng thu."
                    )
                }
            }
        }
    }

    fun toggleBookmark(storyId: String) {
        val currentlySaved = storyId in uiState.value.savedStoryIds
        viewModelScope.launch {
            repository.toggleBookmark(storyId, currentlySaved).onFailure { err ->
                _controls.update {
                    it.copy(syncFeedbackBanner = err.localizedMessage ?: "Không thể cập nhật tủ truyện.")
                }
            }
        }
    }

    fun playStoryFromStartOrResume(story: Story, openPlayer: Boolean = true) {
        if (story.episodes.isEmpty()) return
        val progressMap = uiState.value.progressByEpisode
        val latestInProgress = story.episodes
            .mapNotNull { ep -> progressMap[ep.id]?.let { ep to it } }
            .maxByOrNull { it.second.lastPlayedAt }

        val targetEp = when {
            latestInProgress != null && !latestInProgress.second.completed -> latestInProgress.first
            latestInProgress != null && latestInProgress.second.completed -> {
                val nextIdx = story.episodes.indexOfFirst { it.id == latestInProgress.first.id } + 1
                story.episodes.getOrElse(nextIdx) { story.episodes.first() }
            }
            else -> story.episodes.first()
        }
        val startSec = if (latestInProgress?.first?.id == targetEp.id && !latestInProgress.second.completed) {
            latestInProgress.second.positionSeconds
        } else 0

        playEpisode(story, targetEp, startSec, openPlayer)
    }

    fun playEpisode(
        story: Story,
        episode: Episode,
        overrideStartSec: Int? = null,
        openPlayer: Boolean = false
    ) {
        val savedPos = overrideStartSec ?: uiState.value.progressByEpisode[episode.id]
            ?.takeIf { !it.completed }
            ?.positionSeconds ?: 0

        viewModelScope.launch {
            repository.incrementListenCount(story.id, story)
            repository.recordHistory(story.id, episode.id)
        }
        audioManager.playEpisode(story, episode, savedPos)
        if (openPlayer || audioManager.state.value.audioError != null) {
            _controls.update { it.copy(isFullPlayerExpanded = true) }
        }
    }

    fun playNextEpisodeIfAvailable(currentEpisodeId: String? = playbackState.value.currentEpisode?.id) {
        val epId = currentEpisodeId ?: return
        val stories = uiState.value.allStories
        for (story in stories) {
            val idx = story.episodes.indexOfFirst { it.id == epId }
            if (idx >= 0) {
                val next = story.episodes.getOrNull(idx + 1) ?: return
                playEpisode(story, next, overrideStartSec = 0, openPlayer = _controls.value.isFullPlayerExpanded)
                return
            }
        }
    }

    fun playPreviousEpisodeIfAvailable() {
        val ep = playbackState.value.currentEpisode ?: return
        val story = uiState.value.allStories.find { it.id == ep.storyId }
            ?: playbackState.value.currentStory ?: return
        val idx = story.episodes.indexOfFirst { it.id == ep.id }
        if (playbackState.value.positionSeconds > 10 || idx <= 0) {
            audioManager.seekToSeconds(0)
        } else {
            val prev = story.episodes[idx - 1]
            playEpisode(story, prev, overrideStartSec = 0, openPlayer = _controls.value.isFullPlayerExpanded)
        }
    }

    fun toggleAmbientChannel(channel: AmbientChannel) {
        ambientEngine.toggleChannel(channel)
    }

    fun setAmbientVolume(channel: AmbientChannel, volume: Float) {
        ambientEngine.setChannelVolume(channel, volume)
    }

    fun setSleepTimer(option: SleepTimerOption) {
        audioManager.setSleepTimer(option)
        _controls.update { it.copy(showSleepTimerSheet = false) }
    }

    fun onLocalAudioPicked(uri: Uri) {
        audioManager.loadLocalAudioFile(uri)
    }

    fun addComment(storyId: String, authorName: String, content: String) {
        val trimmedContent = content.trim()
        if (trimmedContent.isEmpty()) return
        viewModelScope.launch {
            repository.addComment(storyId, authorName, trimmedContent).onFailure { err ->
                _controls.update {
                    it.copy(syncFeedbackBanner = err.localizedMessage ?: "Không thể gửi bình luận.")
                }
            }
        }
    }

    private fun syncResolvedAudioDuration(
        storyId: String,
        episodeId: String,
        actualDurationSec: Int,
        sourceLabel: String
    ) {
        val story = _storiesFlow.value.find { it.id == storyId } ?: return
        val ep = story.episodes.find { it.id == episodeId } ?: return
        if (ep.durationSeconds == actualDurationSec && ep.audioSourceLabel == sourceLabel) {
            return
        }
        viewModelScope.launch {
            repository.syncResolvedAudioDuration(
                storyId = storyId,
                episodeId = episodeId,
                actualDurationSeconds = actualDurationSec,
                audioSourceLabel = sourceLabel,
                currentStoryEpisodes = story.episodes
            )
        }
    }

    private fun persistEpisodeProgress(
        episodeId: String,
        storyId: String,
        positionSec: Int,
        durationSec: Int,
        completed: Boolean
    ) {
        val entry = EpisodeProgress(
            episodeId = episodeId,
            storyId = storyId,
            positionSeconds = positionSec,
            durationSeconds = durationSec,
            completed = completed,
            lastPlayedAt = System.currentTimeMillis()
        )
        viewModelScope.launch {
            repository.upsertProgress(entry)
        }
    }

    fun releaseForSignOut() {
        syncObserverJob?.cancel()
        githubPointerJob?.cancel()
        githubRefreshJob?.cancel()
        geminiJob?.cancel()
        multiEpisodeGeminiJob?.cancel()
        audioManager.release()
    }

    override fun onCleared() {
        super.onCleared()
        syncObserverJob?.cancel()
        githubPointerJob?.cancel()
        githubRefreshJob?.cancel()
        geminiJob?.cancel()
        multiEpisodeGeminiJob?.cancel()
        audioManager.release()
    }
}

/**
 * Merges the 12x10 built-in catalog, Firestore user/synced catalog, and remote GitHub catalog
 * so listeners always see all 12 ten-episode stories immediately while receiving live audio URLs
 * and remote updates whenever available.
 */
internal fun mergeCatalogSources(
    firestoreStories: List<Story>,
    githubStories: List<Story>,
    deletedStoryIds: Set<String> = emptySet(),
    builtInStories: List<Story> = StoryCatalog.stories
): List<Story> {
    val mergedById = linkedMapOf<String, Story>()

    // 1. Seed with full built-in catalog (excluding stories explicitly deleted by Admin)
    builtInStories.forEach { story ->
        if (story.id !in deletedStoryIds) {
            mergedById[story.id] = story
        }
    }

    // 2. Overlay Firestore stories (live listenCount, edits, newly created stories)
    firestoreStories.forEach { fs ->
        if (fs.id in deletedStoryIds) return@forEach
        val base = mergedById[fs.id]
        mergedById[fs.id] = if (base == null) {
            fs
        } else {
            val fsIds = fs.episodes.map { it.id }.toSet()
            val combinedEpisodes = (fs.episodes + base.episodes.filterNot { it.id in fsIds })
                .sortedBy { it.number }
            fs.copy(
                coverDrawableRes = fs.coverDrawableRes ?: base.coverDrawableRes,
                coverDrawableName = fs.coverDrawableName ?: base.coverDrawableName,
                episodes = combinedEpisodes,
                isFeatured = fs.isFeatured || base.isFeatured
            )
        }
    }

    // 3. Overlay remote GitHub catalog (live audioUrl links, new remote-only stories)
    githubStories.forEach { gh ->
        if (gh.id in deletedStoryIds) return@forEach
        val base = mergedById[gh.id]
        mergedById[gh.id] = if (base == null) {
            gh
        } else {
            val ghIds = gh.episodes.map { it.id }.toSet()
            val ghNumbers = gh.episodes.map { it.number }.toSet()
            val combinedEpisodes = (gh.episodes + base.episodes.filterNot { ep ->
                ep.id in ghIds || ep.number in ghNumbers
            }).sortedBy { it.number }
            gh.copy(
                coverDrawableRes = gh.coverDrawableRes ?: base.coverDrawableRes,
                coverDrawableName = gh.coverDrawableName ?: base.coverDrawableName,
                listenCount = maxOf(gh.listenCount, base.listenCount),
                isFeatured = gh.isFeatured || base.isFeatured,
                episodes = combinedEpisodes
            )
        }
    }

    val builtInOrder = builtInStories.mapIndexed { idx, s -> s.id to idx }.toMap()
    return mergedById.values.sortedWith(
        compareBy<Story> { !it.isFeatured }
            .thenBy { builtInOrder[it.id] ?: -1 }
            .thenByDescending { it.listenCount }
    )
}
