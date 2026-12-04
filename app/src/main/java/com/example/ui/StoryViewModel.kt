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
import com.example.data.PublishEpisodeDraftInput
import com.example.data.StoryCatalog
import com.example.data.StoryPreferencesStore
import com.example.data.StorySyncRepository
import com.example.model.AmbientChannel
import com.example.model.Episode
import com.example.model.EpisodeProgress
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
    val number: Int = 1,
    val title: String = "Tập 1: Đêm đầu tiên",
    val scriptText: String = "Đêm nay sương xuống lạnh buốt... Ngọn đèn hành lang nhấp nháy rồi tắt hẳn.\n\nTiếng bước chân. Chậm rãi. Dừng lại ngay trước cửa phòng...",
    val narrationEngine: TtsEngineType = TtsEngineType.DEVICE_UNLIMITED,
    val voiceSpeed: Float = 0.90f,
    val voicePitch: Float = 0.78f,
    val localAudioUri: Uri? = null,
    val localFileName: String? = null,
    val durationSeconds: Int = 60
)

data class CreatorStoryDraft(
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
    val creatorDraft: CreatorStoryDraft = CreatorStoryDraft()
)

data class StoryAppUiState(
    val allStories: List<Story> = StoryCatalog.stories,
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
    val creatorDraft: CreatorStoryDraft = CreatorStoryDraft(),
    val savedStoryIds: Set<String> = emptySet(),
    val progressByEpisode: Map<String, EpisodeProgress> = emptyMap(),
    val listeningHistory: List<ListeningHistoryEntry> = emptyList(),
    val commentsByStory: Map<String, List<StoryComment>> = emptyMap()
) {
    val featuredStory: Story
        get() = allStories.firstOrNull { it.isFeatured }
            ?: allStories.firstOrNull()
            ?: StoryCatalog.stories.first()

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
    private val ambientEngine = AmbientSoundEngine()
    private val geminiGenerator = GeminiFolkloreGenerator()
    private var geminiJob: Job? = null
    private var multiEpisodeGeminiJob: Job? = null

    private val _controls = MutableStateFlow(LocalUiControlsState())
    private val _aiScriptState = MutableStateFlow<AiScriptUiState>(AiScriptUiState.Idle)
    val aiScriptState: StateFlow<AiScriptUiState> = _aiScriptState.asStateFlow()

    private val _multiEpisodeAiState = MutableStateFlow<MultiEpisodeAiUiState>(MultiEpisodeAiUiState.Idle)
    val multiEpisodeAiState: StateFlow<MultiEpisodeAiUiState> = _multiEpisodeAiState.asStateFlow()

    private val _catalogSyncState = MutableStateFlow<CatalogSyncState>(CatalogSyncState.Loading)
    private val _storiesFlow = MutableStateFlow(StoryCatalog.stories)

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

    private val syncedCollectionsFlow = combine(
        _catalogSyncState,
        _storiesFlow,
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
            creatorDraft = controls.creatorDraft,
            savedStoryIds = synced.bookmarks,
            progressByEpisode = synced.progress,
            listeningHistory = synced.history,
            commentsByStory = synced.comments
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = StoryAppUiState()
    )

    init {
        startCloudSync()
    }

    fun retryCloudSync() {
        startCloudSync()
    }

    private var syncObserverJob: Job? = null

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
                    syncCurrentlyLoadedPlayerMetadata(syncedStories)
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
                activePreviewDraftId = if (visible) it.activePreviewDraftId else null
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
                            narrationEngine = TtsEngineType.DEVICE_UNLIMITED,
                            voiceSpeed = 0.90f,
                            voicePitch = 0.78f,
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
                narrationEngine = TtsEngineType.DEVICE_UNLIMITED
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
        if (currentPreview == draftId) {
            audioManager.stopVoicePreview()
            _controls.update { it.copy(activePreviewDraftId = null) }
            return
        }
        val ep = _controls.value.creatorDraft.episodes.find { it.draftId == draftId } ?: return
        _controls.update { it.copy(activePreviewDraftId = draftId) }
        audioManager.speakVoicePreview(
            sampleText = ep.scriptText,
            speed = ep.voiceSpeed,
            pitch = ep.voicePitch,
            onFinished = {
                _controls.update { state ->
                    if (state.activePreviewDraftId == draftId) {
                        state.copy(activePreviewDraftId = null)
                    } else state
                }
            },
            onError = { err ->
                _controls.update { state ->
                    state.copy(
                        activePreviewDraftId = null,
                        syncFeedbackBanner = err
                    )
                }
            }
        )
    }

    fun publishCreatorDraftStory() {
        val draft = _controls.value.creatorDraft
        val cleanTitle = draft.title.trim()
        if (cleanTitle.isEmpty()) {
            _controls.update { it.copy(syncFeedbackBanner = "Vui lòng nhập tiêu đề truyện trước khi xuất bản.") }
            return
        }
        val validEpisodes = draft.episodes.filter { it.scriptText.isNotBlank() }
        if (validEpisodes.isEmpty()) {
            _controls.update { it.copy(syncFeedbackBanner = "Cần ít nhất một tập có kịch bản để xuất bản.") }
            return
        }

        audioManager.stopVoicePreview()
        _controls.update { it.copy(isPublishingStory = true) }

        val tags = draft.tagsText
            .split(",", ";")
            .map { it.trim().removePrefix("#") }
            .filter { it.isNotEmpty() }

        val inputs = validEpisodes.mapIndexed { idx, ep ->
            val cleanScript = TtsProsodyParser.sanitizePureNarrationScript(ep.scriptText)
            val paragraphs = cleanScript
                .split(Regex("""\n\s*\n"""))
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .ifEmpty { listOf(cleanScript) }
            val estDur = if (ep.narrationEngine == TtsEngineType.LOCAL_FILE && ep.localAudioUri != null) {
                ep.durationSeconds.coerceAtLeast(15)
            } else {
                (paragraphs.sumOf { it.length } / 11).coerceIn(30, 1800)
            }
            val sourceLabel = when (ep.narrationEngine) {
                TtsEngineType.LOCAL_FILE -> ep.localFileName?.let { "File: $it" } ?: "Tệp thu âm"
                TtsEngineType.DEVICE_UNLIMITED -> TtsEngineType.DEVICE_UNLIMITED.label
                TtsEngineType.GEMINI_CHARON -> "Giọng Charon • Gemini TTS"
            }
            PublishEpisodeDraftInput(
                draftId = ep.draftId,
                number = idx + 1,
                title = ep.title.trim().ifEmpty { "Tập ${idx + 1}" },
                durationSeconds = estDur,
                paragraphs = paragraphs,
                audioSourceLabel = sourceLabel,
                narrationEngine = ep.narrationEngine,
                voiceSpeed = ep.voiceSpeed,
                voicePitch = ep.voicePitch
            )
        }

        viewModelScope.launch {
            val result = repository.publishGeneratedStory(
                title = cleanTitle,
                subtitle = draft.subtitle,
                category = draft.category,
                synopsis = draft.synopsis,
                tags = tags,
                badgeText = draft.badgeText,
                episodesInput = inputs
            )
            result.onSuccess { (createdStory, idMap) ->
                validEpisodes.forEach { ep ->
                    val realId = idMap[ep.draftId]
                    val localUri = ep.localAudioUri
                    if (realId != null && localUri != null) {
                        audioManager.saveUploadedEpisodeAudio(realId, localUri)
                    }
                }
                _multiEpisodeAiState.value = MultiEpisodeAiUiState.Idle
                _controls.update {
                    it.copy(
                        isPublishingStory = false,
                        showCreatorStudioOverlay = false,
                        selectedTab = MainTab.DISCOVER,
                        selectedDetailStoryId = createdStory.id,
                        creatorDraft = CreatorStoryDraft(),
                        syncFeedbackBanner = "Đã xuất bản \"${createdStory.title}\" (${createdStory.episodes.size} tập) lên Trang chủ!"
                    )
                }
            }.onFailure { err ->
                _controls.update {
                    it.copy(
                        isPublishingStory = false,
                        syncFeedbackBanner = err.localizedMessage ?: "Không thể xuất bản truyện lên Firestore."
                    )
                }
            }
        }
    }

    fun deleteStoryFromCreator(storyId: String) {
        if (!_controls.value.isCreatorMode) return
        val targetStory = uiState.value.allStories.find { it.id == storyId }
        viewModelScope.launch {
            val res = repository.deleteStoryAndEpisodes(storyId)
            res.onSuccess {
                targetStory?.episodes?.forEach { ep ->
                    audioManager.clearUploadedEpisodeAudio(ep.id)
                }
                _controls.update {
                    it.copy(
                        selectedDetailStoryId = if (it.selectedDetailStoryId == storyId) null else it.selectedDetailStoryId,
                        editingStoryId = if (it.editingStoryId == storyId) null else it.editingStoryId,
                        syncFeedbackBanner = "Đã xóa truyện khỏi trang chủ."
                    )
                }
            }.onFailure { err ->
                _controls.update {
                    it.copy(syncFeedbackBanner = err.localizedMessage ?: "Không thể xóa truyện.")
                }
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
        viewModelScope.launch {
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
                    syncFeedbackBanner = if (result.isSuccess) {
                        "Đã đồng bộ thông tin truyện lên đám mây."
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
            repository.incrementListenCount(story.id)
            repository.recordHistory(story.id, episode.id)
        }
        audioManager.playEpisode(story, episode, savedPos)
        if (openPlayer) {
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
        geminiJob?.cancel()
        multiEpisodeGeminiJob?.cancel()
        audioManager.release()
    }

    override fun onCleared() {
        super.onCleared()
        syncObserverJob?.cancel()
        geminiJob?.cancel()
        multiEpisodeGeminiJob?.cancel()
        audioManager.release()
    }
}
