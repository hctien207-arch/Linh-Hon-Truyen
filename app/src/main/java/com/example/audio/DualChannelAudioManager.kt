package com.example.audio

import android.content.Context
import android.media.MediaMetadataRetriever
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import com.example.ai.GeminiCharonTtsService
import com.example.data.GitHubCatalogSyncService
import com.example.data.UploadedAudioStore
import com.example.model.Episode
import com.example.model.GeminiVoice
import com.example.model.NarrationSource
import com.example.model.SleepTimerOption
import com.example.model.Story
import com.example.model.TtsEngineType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.roundToInt

data class PlayerPlaybackState(
    val currentStory: Story? = null,
    val currentEpisode: Episode? = null,
    val isPlaying: Boolean = false,
    val isSynthesizingAudio: Boolean = false,
    val audioError: String? = null,
    val positionSeconds: Int = 0,
    val durationSeconds: Int = 0,
    val activeParagraphIndex: Int = 0,
    val activeVoiceCue: String = "Giọng Charon",
    val voiceProfileLabel: String = "Gemini • Charon",
    val activeTtsEngine: TtsEngineType = TtsEngineType.GEMINI_CHARON,
    val playbackSpeed: Float = 1.0f,
    val narrationSource: NarrationSource = NarrationSource.TTS_AI,
    val localFileName: String? = null,
    val statusNotice: String? = null,
    val sleepTimerOption: SleepTimerOption = SleepTimerOption.OFF,
    val sleepTimerRemainingSeconds: Int? = null
) {
    val progressFraction: Float
        get() = if (durationSeconds <= 0) 0f
        else (positionSeconds.toFloat() / durationSeconds.toFloat()).coerceIn(0f, 1f)
}

class DualChannelAudioManager(
    private val context: Context,
    val ambientEngine: AmbientSoundEngine,
    private val onProgressUpdate: (episodeId: String, storyId: String, positionSec: Int, durationSec: Int, completed: Boolean) -> Unit,
    private val onRequestNextEpisode: (currentEpisodeId: String) -> Unit,
    private val onAudioDurationResolved: (storyId: String, episodeId: String, actualDurationSec: Int, sourceLabel: String) -> Unit = { _, _, _, _ -> }
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val charonTts = GeminiCharonTtsService(context.applicationContext)
    private val githubSync = GitHubCatalogSyncService(context.applicationContext)
    private val uploadedAudioStore = UploadedAudioStore(context.applicationContext)

    private val _state = MutableStateFlow(PlayerPlaybackState())
    val state: StateFlow<PlayerPlaybackState> = _state.asStateFlow()

    private var mediaPlayer: MediaPlayer? = null
    private var previewPlayer: MediaPlayer? = null
    private var localAudioUri: Uri? = null

    private var synthesisJob: Job? = null
    private var previewJob: Job? = null
    private var tickerJob: Job? = null
    private var sleepTimerJob: Job? = null
    private var playbackToken: Long = 0L
    private var lastReportedProgressSec: Int = -1

    private var episodeVoiceSpeedMultiplier: Float = 1.0f
    private var episodeVoicePitchMultiplier: Float = 1.0f

    fun playEpisode(story: Story, episode: Episode, startPositionSec: Int = 0) {
        cancelPlaybackJobs()
        releaseMediaPlayer()
        stopVoicePreview()
        lastReportedProgressSec = -1

        val clampedStart = startPositionSec.coerceIn(0, (episode.durationSeconds - 3).coerceAtLeast(0))
        val initialPara = estimateParagraphForSeconds(episode, clampedStart, episode.durationSeconds)

        // Priority 1: Uploaded local file saved on device
        val savedLocalFile = uploadedAudioStore.getUploadedFile(episode.id)
        if (savedLocalFile != null) {
            playPersistedLocalFile(story, episode, savedLocalFile, clampedStart)
            return
        }

        val voice = episode.selectedVoice
        val effectiveEngine = if (episode.narrationEngine == TtsEngineType.LOCAL_FILE) {
            TtsEngineType.GEMINI_CHARON
        } else {
            episode.narrationEngine
        }

        // Priority 2: Remote GitHub Raw audio URL (stream/cache directly, NEVER auto-call Gemini TTS)
        val remoteAudioUrl = episode.audioUrl?.trim()?.takeIf { it.isNotEmpty() }
        if (remoteAudioUrl != null) {
            playRemoteGitHubAudio(
                story = story,
                episode = episode,
                audioUrl = remoteAudioUrl,
                startPositionSec = clampedStart,
                voice = voice,
                effectiveEngine = effectiveEngine
            )
            return
        }

        // Priority 3: No audioUrl available — inform listener cleanly without calling Gemini TTS
        _state.value = _state.value.copy(
            currentStory = story,
            currentEpisode = episode,
            isPlaying = false,
            isSynthesizingAudio = false,
            audioError = "Tập truyện này chưa có đường dẫn âm thanh (audioUrl). Vui lòng tải lại kho truyện hoặc thử lại sau.",
            positionSeconds = clampedStart,
            durationSeconds = episode.durationSeconds,
            activeParagraphIndex = initialPara,
            activeVoiceCue = "Chưa có tệp âm thanh",
            voiceProfileLabel = episode.audioSourceLabel ?: "GitHub Audio",
            activeTtsEngine = effectiveEngine,
            narrationSource = NarrationSource.TTS_AI,
            localFileName = null,
            statusNotice = null
        )
    }

    private fun playRemoteGitHubAudio(
        story: Story,
        episode: Episode,
        audioUrl: String,
        startPositionSec: Int,
        voice: GeminiVoice,
        effectiveEngine: TtsEngineType,
        forceRefresh: Boolean = false
    ) {
        playbackToken += 1L
        val activeToken = playbackToken
        val initialPara = estimateParagraphForSeconds(episode, startPositionSec, episode.durationSeconds)
        val sourceLabel = episode.audioSourceLabel?.takeIf { it.isNotBlank() }
            ?: "GitHub • ${voice.displayName}"

        _state.value = _state.value.copy(
            currentStory = story,
            currentEpisode = episode,
            isPlaying = false,
            isSynthesizingAudio = true,
            audioError = null,
            positionSeconds = startPositionSec,
            durationSeconds = episode.durationSeconds,
            activeParagraphIndex = initialPara,
            activeVoiceCue = "Đang tải audio từ GitHub...",
            voiceProfileLabel = sourceLabel,
            activeTtsEngine = effectiveEngine,
            narrationSource = NarrationSource.TTS_AI,
            localFileName = null,
            statusNotice = null
        )

        synthesisJob = scope.launch {
            val downloadResult = githubSync.downloadAudioToCache(audioUrl, forceRefresh = forceRefresh)
            if (!isActive || activeToken != playbackToken) return@launch

            downloadResult.onSuccess { cachedFile ->
                val player = runCatching {
                    MediaPlayer().apply {
                        setDataSource(cachedFile.absolutePath)
                        prepare()
                        setOnCompletionListener {
                            scope.launch {
                                if (activeToken == playbackToken) {
                                    handleEpisodeCompleted()
                                }
                            }
                        }
                    }
                }.getOrNull()

                if (player == null) {
                    runCatching { cachedFile.delete() }
                    _state.value = _state.value.copy(
                        isSynthesizingAudio = false,
                        isPlaying = false,
                        activeVoiceCue = "Lỗi phát tệp âm thanh",
                        audioError = "Không thể phát tệp âm thanh từ audioUrl. Vui lòng kiểm tra kết nối mạng và thử lại."
                    )
                    return@onSuccess
                }

                mediaPlayer = player
                episodeVoiceSpeedMultiplier = if (episode.isGeminiEngine) {
                    episode.voiceSpeed.coerceIn(0.6f, 1.5f)
                } else 1.0f
                episodeVoicePitchMultiplier = if (episode.isGeminiEngine) {
                    episode.voicePitch.coerceIn(0.5f, 1.3f)
                } else 1.0f

                val actualDurSec = (player.duration / 1000).coerceAtLeast(1)
                val targetStart = startPositionSec.coerceIn(0, (actualDurSec - 2).coerceAtLeast(0))
                if (targetStart > 0) {
                    runCatching { player.seekTo(targetStart * 1000) }
                }
                applyMediaPlayerSpeed(_state.value.playbackSpeed)
                player.start()

                val pIdx = estimateParagraphForSeconds(episode, targetStart, actualDurSec)
                val moodCue = episode.paragraphs.getOrNull(pIdx)?.let(::detectPrimaryMoodLabel) ?: "Trầm ấm"
                val prefix = if (episode.isGeminiEngine) voice.displayName else "GitHub Audio"

                _state.value = _state.value.copy(
                    isSynthesizingAudio = false,
                    isPlaying = true,
                    audioError = null,
                    durationSeconds = actualDurSec,
                    positionSeconds = targetStart,
                    activeParagraphIndex = pIdx,
                    activeVoiceCue = "$prefix • $moodCue",
                    voiceProfileLabel = sourceLabel
                )
                startTicker()
                onProgressUpdate(episode.id, story.id, targetStart, actualDurSec, false)
            }.onFailure { err ->
                _state.value = _state.value.copy(
                    isSynthesizingAudio = false,
                    isPlaying = false,
                    activeVoiceCue = "Lỗi tải audio GitHub",
                    audioError = err.message ?: "Không thể tải tệp âm thanh từ GitHub."
                )
            }
        }
    }

    private fun playPersistedLocalFile(
        story: Story,
        episode: Episode,
        file: File,
        startPositionSec: Int
    ) {
        playbackToken += 1L
        val activeToken = playbackToken

        val player = runCatching {
            MediaPlayer().apply {
                setDataSource(file.absolutePath)
                prepare()
                setOnCompletionListener {
                    scope.launch {
                        if (activeToken == playbackToken) {
                            handleEpisodeCompleted()
                        }
                    }
                }
            }
        }.getOrNull()

        if (player == null) {
            val remoteUrl = episode.audioUrl?.trim()?.takeIf { it.isNotEmpty() }
            if (remoteUrl != null) {
                playRemoteGitHubAudio(
                    story = story,
                    episode = episode,
                    audioUrl = remoteUrl,
                    startPositionSec = startPositionSec,
                    voice = episode.selectedVoice,
                    effectiveEngine = episode.narrationEngine
                )
            } else {
                _state.value = _state.value.copy(
                    currentStory = story,
                    currentEpisode = episode,
                    isPlaying = false,
                    isSynthesizingAudio = false,
                    audioError = "Không thể phát tệp âm thanh đã lưu trên thiết bị."
                )
            }
            return
        }

        mediaPlayer = player
        episodeVoiceSpeedMultiplier = 1.0f
        episodeVoicePitchMultiplier = 1.0f
        val durSec = (player.duration / 1000).coerceAtLeast(1)
        val targetStart = startPositionSec.coerceIn(0, (durSec - 2).coerceAtLeast(0))
        if (targetStart > 0) {
            runCatching { player.seekTo(targetStart * 1000) }
        }
        applyMediaPlayerSpeed(_state.value.playbackSpeed)
        player.start()

        val displayLabel = episode.audioSourceLabel?.removePrefix("File:")?.trim()
            ?.ifBlank { file.name } ?: file.name

        _state.value = _state.value.copy(
            currentStory = story,
            currentEpisode = episode,
            narrationSource = NarrationSource.LOCAL_FILE,
            activeTtsEngine = TtsEngineType.LOCAL_FILE,
            localFileName = displayLabel,
            voiceProfileLabel = "File: $displayLabel",
            durationSeconds = durSec,
            positionSeconds = targetStart,
            isPlaying = true,
            isSynthesizingAudio = false,
            audioError = null,
            activeVoiceCue = "Bản thu đính kèm",
            statusNotice = null
        )
        startTicker()
        onProgressUpdate(episode.id, story.id, targetStart, durSec, false)
        onAudioDurationResolved(story.id, episode.id, durSec, "File: $displayLabel")
    }

    fun retryCurrentParagraph() {
        val cur = _state.value
        val story = cur.currentStory ?: return
        val episode = cur.currentEpisode ?: return
        val remoteUrl = episode.audioUrl?.trim()?.takeIf { it.isNotEmpty() }
        if (remoteUrl != null) {
            playRemoteGitHubAudio(
                story = story,
                episode = episode,
                audioUrl = remoteUrl,
                startPositionSec = cur.positionSeconds,
                voice = episode.selectedVoice,
                effectiveEngine = cur.activeTtsEngine,
                forceRefresh = true
            )
        } else {
            _state.value = cur.copy(
                isSynthesizingAudio = false,
                isPlaying = false,
                audioError = "Tập truyện này chưa có đường dẫn âm thanh (audioUrl). Vui lòng tải lại kho truyện."
            )
        }
    }

    suspend fun synthesizeEpisodeToFileForPublish(
        episode: Episode,
        voice: GeminiVoice
    ): Result<Pair<File, Int>> {
        val res = charonTts.synthesizeEpisodeToFile(episode, voice)
        return res.map { file ->
            val measuredSec = measureFileDurationSeconds(file) ?: episode.durationSeconds.coerceAtLeast(15)
            file to measuredSec
        }
    }

    suspend fun readAudioBytesFromUri(uri: Uri): Pair<ByteArray, String>? = withContext(Dispatchers.IO) {
        val fileName = resolveFileName(uri)?.lowercase().orEmpty()
        val mime = context.contentResolver.getType(uri)?.lowercase().orEmpty()
        val ext = when {
            fileName.endsWith(".mp3") || mime.contains("mpeg") || mime.contains("mp3") -> "mp3"
            else -> "wav"
        }
        val bytes = runCatching {
            context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
        }.getOrNull() ?: return@withContext null
        if (bytes.isEmpty()) return@withContext null
        bytes to ext
    }

    private suspend fun measureFileDurationSeconds(file: File): Int? = withContext(Dispatchers.IO) {
        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(file.absolutePath)
            val durMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull() ?: return@withContext null
            (durMs / 1000L).toInt().coerceAtLeast(1)
        } catch (_: Exception) {
            null
        } finally {
            runCatching { retriever.release() }
        }
    }

    fun loadLocalAudioFile(uri: Uri) {
        val current = _state.value
        val story = current.currentStory ?: return
        val episode = current.currentEpisode ?: return

        val savedFile = uploadedAudioStore.saveUploadedAudio(episode.id, uri)
        val displayName = resolveFileName(uri) ?: "Tệp âm thanh cá nhân"
        cancelPlaybackJobs()
        releaseMediaPlayer()
        playbackToken += 1L
        val activeToken = playbackToken

        val player = runCatching {
            MediaPlayer().apply {
                if (savedFile != null) {
                    setDataSource(savedFile.absolutePath)
                } else {
                    setDataSource(context, uri)
                }
                prepare()
                setOnCompletionListener {
                    scope.launch {
                        if (activeToken == playbackToken) {
                            handleEpisodeCompleted()
                        }
                    }
                }
            }
        }.getOrNull()

        if (player == null) {
            _state.value = _state.value.copy(
                statusNotice = "Không thể đọc tệp âm thanh này. Vui lòng thử file MP3 hoặc WAV khác."
            )
            return
        }

        localAudioUri = uri
        mediaPlayer = player
        episodeVoiceSpeedMultiplier = 1.0f
        episodeVoicePitchMultiplier = 1.0f
        applyMediaPlayerSpeed(_state.value.playbackSpeed)
        val durationSec = (player.duration / 1000).coerceAtLeast(1)
        player.start()

        _state.value = _state.value.copy(
            narrationSource = NarrationSource.LOCAL_FILE,
            activeTtsEngine = TtsEngineType.LOCAL_FILE,
            localFileName = displayName,
            voiceProfileLabel = "File: $displayName",
            durationSeconds = durationSec,
            positionSeconds = 0,
            isPlaying = true,
            isSynthesizingAudio = false,
            audioError = null,
            activeVoiceCue = "Âm thanh tải lên",
            statusNotice = "Đang phát tệp: $displayName"
        )
        startTicker()
        onProgressUpdate(episode.id, story.id, 0, durationSec, false)
        onAudioDurationResolved(story.id, episode.id, durationSec, "File: $displayName")
    }

    fun saveUploadedEpisodeAudio(episodeId: String, uri: Uri): File? {
        return uploadedAudioStore.saveUploadedAudio(episodeId, uri)
    }

    fun clearUploadedEpisodeAudio(episodeId: String) {
        uploadedAudioStore.removeUploadedAudio(episodeId)
    }

    fun speakVoicePreview(
        sampleText: String,
        voice: GeminiVoice,
        speed: Float,
        pitch: Float,
        onReadyToPlay: () -> Unit,
        onFinished: () -> Unit,
        onError: (String) -> Unit
    ) {
        pauseNarrationOnly()
        stopVoicePreview()

        previewJob = scope.launch {
            val synthRes = charonTts.synthesizePreviewToFile(sampleText, voice)
            if (!isActive) return@launch
            synthRes.onSuccess { audioFile ->
                val player = runCatching {
                    MediaPlayer().apply {
                        setDataSource(audioFile.absolutePath)
                        prepare()
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            runCatching {
                                val params = playbackParams
                                params.speed = speed.coerceIn(0.6f, 1.5f)
                                params.pitch = pitch.coerceIn(0.5f, 1.3f)
                                playbackParams = params
                            }
                        }
                        setOnCompletionListener {
                            stopVoicePreview()
                            onFinished()
                        }
                    }
                }.getOrNull()

                if (player == null) {
                    onError("Không thể phát bản nghe thử giọng ${voice.displayName}.")
                    return@onSuccess
                }
                previewPlayer = player
                onReadyToPlay()
                player.start()
            }.onFailure { err ->
                onError(err.message ?: "Không thể tạo nghe thử giọng ${voice.displayName}.")
            }
        }
    }

    fun stopVoicePreview() {
        previewJob?.cancel()
        previewJob = null
        runCatching {
            previewPlayer?.stop()
            previewPlayer?.release()
        }
        previewPlayer = null
    }

    fun refreshCurrentMetadata(updatedStory: Story, updatedEpisode: Episode) {
        val cur = _state.value
        if (cur.currentEpisode?.id != updatedEpisode.id) return
        val newDur = if (mediaPlayer != null) cur.durationSeconds else updatedEpisode.durationSeconds
        if (cur.narrationSource == NarrationSource.TTS_AI && updatedEpisode.isGeminiEngine) {
            episodeVoiceSpeedMultiplier = updatedEpisode.voiceSpeed.coerceIn(0.6f, 1.5f)
            episodeVoicePitchMultiplier = updatedEpisode.voicePitch.coerceIn(0.5f, 1.3f)
            if (mediaPlayer?.isPlaying == true) {
                applyMediaPlayerSpeed(cur.playbackSpeed)
            }
        }
        _state.value = cur.copy(
            currentStory = updatedStory,
            currentEpisode = updatedEpisode,
            durationSeconds = newDur.coerceAtLeast(1)
        )
    }

    fun invalidateEpisodeTtsCache(episode: Episode) {
        charonTts.invalidateCacheForEpisode(episode)
    }

    fun measureLocalAudioInfo(uri: Uri): Pair<String, Int>? {
        runCatching {
            context.contentResolver.takePersistableUriPermission(
                uri,
                android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        }
        val displayName = resolveFileName(uri) ?: "Tệp âm thanh cá nhân"
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(context, uri)
            val durMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
            val durSec = (durMs / 1000L).toInt().coerceAtLeast(1)
            displayName to durSec
        } catch (_: Exception) {
            null
        } finally {
            runCatching { retriever.release() }
        }
    }

    fun switchBackToCharonNarration() {
        val cur = _state.value
        val story = cur.currentStory ?: return
        val episode = cur.currentEpisode ?: return
        localAudioUri = null
        val resumeSec = cur.positionSeconds.coerceIn(0, episode.durationSeconds)
        val pIdx = estimateParagraphForSeconds(episode, resumeSec, episode.durationSeconds)
        val targetEngine = if (episode.isGeminiEngine) episode.narrationEngine else TtsEngineType.GEMINI_CHARON
        val remoteUrl = episode.audioUrl?.trim()?.takeIf { it.isNotEmpty() }

        _state.value = cur.copy(
            narrationSource = NarrationSource.TTS_AI,
            activeTtsEngine = targetEngine,
            localFileName = null,
            durationSeconds = episode.durationSeconds,
            positionSeconds = resumeSec,
            activeParagraphIndex = pIdx,
            statusNotice = null,
            audioError = null
        )
        if (remoteUrl != null) {
            playRemoteGitHubAudio(
                story = story,
                episode = episode,
                audioUrl = remoteUrl,
                startPositionSec = resumeSec,
                voice = episode.selectedVoice,
                effectiveEngine = targetEngine
            )
        } else {
            _state.value = _state.value.copy(
                isPlaying = false,
                isSynthesizingAudio = false,
                audioError = "Tập này chưa có tệp âm thanh trên GitHub (audioUrl)."
            )
        }
    }

    fun togglePlayPause() {
        val cur = _state.value
        val ep = cur.currentEpisode ?: return
        val story = cur.currentStory ?: return

        if (cur.isSynthesizingAudio) return

        if (cur.audioError != null && cur.narrationSource == NarrationSource.TTS_AI) {
            retryCurrentParagraph()
            return
        }

        if (cur.isPlaying) {
            pauseNarrationOnly()
        } else {
            val player = mediaPlayer
            if (player != null) {
                runCatching {
                    applyMediaPlayerSpeed(cur.playbackSpeed)
                    player.start()
                }
                _state.value = cur.copy(isPlaying = true)
                startTicker()
            } else if (cur.narrationSource == NarrationSource.TTS_AI) {
                val restartFromBeginning = cur.positionSeconds >= cur.durationSeconds - 1
                val startSec = if (restartFromBeginning) 0 else cur.positionSeconds
                val remoteUrl = ep.audioUrl?.trim()?.takeIf { it.isNotEmpty() }
                if (remoteUrl != null) {
                    playRemoteGitHubAudio(
                        story = story,
                        episode = ep,
                        audioUrl = remoteUrl,
                        startPositionSec = startSec,
                        voice = ep.selectedVoice,
                        effectiveEngine = cur.activeTtsEngine
                    )
                } else {
                    _state.value = cur.copy(
                        isPlaying = false,
                        isSynthesizingAudio = false,
                        audioError = "Tập truyện này chưa có đường dẫn âm thanh (audioUrl)."
                    )
                }
            }
            onProgressUpdate(ep.id, story.id, _state.value.positionSeconds, _state.value.durationSeconds, false)
        }
    }

    fun pauseAllForSleepTimer() {
        pauseNarrationOnly()
        ambientEngine.pauseAll()
        _state.value = _state.value.copy(
            sleepTimerOption = SleepTimerOption.OFF,
            sleepTimerRemainingSeconds = null,
            statusNotice = "Đã tạm dừng phát theo hẹn giờ ngủ."
        )
        sleepTimerJob?.cancel()
    }

    private fun pauseNarrationOnly() {
        runCatching { mediaPlayer?.pause() }
        tickerJob?.cancel()
        val cur = _state.value
        _state.value = cur.copy(isPlaying = false)
        val ep = cur.currentEpisode
        val story = cur.currentStory
        if (ep != null && story != null) {
            onProgressUpdate(ep.id, story.id, cur.positionSeconds, cur.durationSeconds, false)
        }
    }

    fun seekToSeconds(targetSeconds: Int) {
        val cur = _state.value
        val ep = cur.currentEpisode ?: return
        val story = cur.currentStory ?: return
        val durSec = cur.durationSeconds.coerceAtLeast(1)
        val clamped = targetSeconds.coerceIn(0, durSec)

        val player = mediaPlayer
        if (player != null) {
            runCatching { player.seekTo(clamped * 1000) }
            val newParagraph = estimateParagraphForSeconds(ep, clamped, durSec)
            val moodCue = ep.paragraphs.getOrNull(newParagraph)?.let(::detectPrimaryMoodLabel) ?: "Trầm ấm"
            val voicePrefix = ep.selectedVoice.displayName
            _state.value = cur.copy(
                positionSeconds = clamped,
                activeParagraphIndex = newParagraph,
                activeVoiceCue = if (cur.narrationSource == NarrationSource.TTS_AI) "$voicePrefix • $moodCue" else cur.activeVoiceCue
            )
        } else if (cur.narrationSource == NarrationSource.TTS_AI) {
            val newParagraph = estimateParagraphForSeconds(ep, clamped, durSec)
            _state.value = cur.copy(
                positionSeconds = clamped,
                activeParagraphIndex = newParagraph
            )
            val remoteUrl = ep.audioUrl?.trim()?.takeIf { it.isNotEmpty() }
            if (remoteUrl != null) {
                playRemoteGitHubAudio(
                    story = story,
                    episode = ep,
                    audioUrl = remoteUrl,
                    startPositionSec = clamped,
                    voice = ep.selectedVoice,
                    effectiveEngine = cur.activeTtsEngine
                )
            } else {
                _state.value = _state.value.copy(
                    audioError = "Tập truyện này chưa có đường dẫn âm thanh (audioUrl)."
                )
            }
        }
        onProgressUpdate(ep.id, story.id, clamped, durSec, false)
    }

    fun skipBy(deltaSeconds: Int) {
        seekToSeconds(_state.value.positionSeconds + deltaSeconds)
    }

    fun jumpToParagraph(paragraphIndex: Int) {
        val cur = _state.value
        val ep = cur.currentEpisode ?: return
        if (cur.narrationSource != NarrationSource.TTS_AI) return
        val clampedIndex = paragraphIndex.coerceIn(0, (ep.paragraphs.size - 1).coerceAtLeast(0))
        val durSec = cur.durationSeconds.coerceAtLeast(1)
        val targetSec = estimateSecondsForParagraph(ep, clampedIndex, durSec)
        seekToSeconds(targetSec)
    }

    fun setPlaybackSpeed(speed: Float) {
        val cur = _state.value
        _state.value = cur.copy(playbackSpeed = speed)
        applyMediaPlayerSpeed(speed)
    }

    fun setSleepTimer(option: SleepTimerOption) {
        sleepTimerJob?.cancel()
        if (option == SleepTimerOption.OFF) {
            _state.value = _state.value.copy(
                sleepTimerOption = SleepTimerOption.OFF,
                sleepTimerRemainingSeconds = null
            )
            return
        }
        if (option == SleepTimerOption.END_OF_EPISODE) {
            _state.value = _state.value.copy(
                sleepTimerOption = SleepTimerOption.END_OF_EPISODE,
                sleepTimerRemainingSeconds = null
            )
            return
        }

        val totalSecs = (option.minutes ?: 15) * 60
        _state.value = _state.value.copy(
            sleepTimerOption = option,
            sleepTimerRemainingSeconds = totalSecs
        )
        sleepTimerJob = scope.launch {
            var remaining = totalSecs
            while (isActive && remaining > 0) {
                delay(1000L)
                remaining -= 1
                _state.value = _state.value.copy(sleepTimerRemainingSeconds = remaining)
            }
            if (isActive && remaining <= 0) {
                pauseAllForSleepTimer()
            }
        }
    }

    fun clearNotice() {
        _state.value = _state.value.copy(statusNotice = null)
    }

    private fun cancelPlaybackJobs() {
        playbackToken += 1L
        synthesisJob?.cancel()
        synthesisJob = null
        tickerJob?.cancel()
        tickerJob = null
    }

    private fun releaseMediaPlayer() {
        runCatching {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        }
        mediaPlayer = null
    }

    private fun applyMediaPlayerSpeed(speed: Float) {
        val player = mediaPlayer ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            runCatching {
                val params = player.playbackParams
                params.speed = (speed * episodeVoiceSpeedMultiplier).coerceIn(0.5f, 2.0f)
                params.pitch = episodeVoicePitchMultiplier.coerceIn(0.5f, 1.4f)
                player.playbackParams = params
            }
        }
    }

    private fun startTicker() {
        tickerJob?.cancel()
        tickerJob = scope.launch {
            while (isActive && _state.value.isPlaying) {
                delay(300L)
                val cur = _state.value
                val ep = cur.currentEpisode ?: continue
                val story = cur.currentStory ?: continue
                val player = mediaPlayer ?: continue

                val posSec = runCatching { player.currentPosition / 1000 }.getOrDefault(cur.positionSeconds)
                val durSec = cur.durationSeconds.coerceAtLeast(1)
                val clampedPos = posSec.coerceIn(0, durSec)
                val estPara = estimateParagraphForSeconds(ep, clampedPos, durSec)
                val voiceCue = if (cur.narrationSource == NarrationSource.TTS_AI) {
                    val mood = ep.paragraphs.getOrNull(estPara)?.let(::detectPrimaryMoodLabel) ?: "Trầm ấm"
                    "${ep.selectedVoice.displayName} • $mood"
                } else {
                    cur.activeVoiceCue
                }

                _state.value = cur.copy(
                    positionSeconds = clampedPos,
                    activeParagraphIndex = estPara,
                    activeVoiceCue = voiceCue
                )
                if (clampedPos != lastReportedProgressSec && clampedPos % 3 == 0) {
                    lastReportedProgressSec = clampedPos
                    onProgressUpdate(ep.id, story.id, clampedPos, durSec, false)
                }
            }
        }
    }

    private fun handleEpisodeCompleted() {
        val cur = _state.value
        val ep = cur.currentEpisode ?: return
        onProgressUpdate(ep.id, ep.storyId, cur.durationSeconds, cur.durationSeconds, true)

        if (cur.sleepTimerOption == SleepTimerOption.END_OF_EPISODE) {
            pauseAllForSleepTimer()
            return
        }

        tickerJob?.cancel()
        _state.value = cur.copy(
            isPlaying = false,
            positionSeconds = cur.durationSeconds
        )
        onRequestNextEpisode(ep.id)
    }

    private fun detectPrimaryMoodLabel(raw: String): String {
        return when {
            raw.contains("[whispering]") -> "Thì thầm"
            raw.contains("[eerie]") -> "Rờn rợn"
            raw.contains("[serious]") -> "Nghiêm trang"
            raw.contains("[slow]") -> "Chậm rãi"
            "..." in raw -> "Ngắt nhịp chậm"
            "—" in raw -> "Cao trào"
            else -> "Trầm ấm"
        }
    }

    private fun estimateParagraphForSeconds(episode: Episode, seconds: Int, totalDurationSec: Int): Int {
        if (episode.paragraphs.isEmpty() || totalDurationSec <= 0) return 0
        val lengths = episode.paragraphs.map { TtsProsodyParser.stripTags(it).length.coerceAtLeast(1) }
        val totalLen = lengths.sum().coerceAtLeast(1)
        val targetChars = ((seconds.toFloat() / totalDurationSec.toFloat()).coerceIn(0f, 0.999f) * totalLen).toInt()
        var acc = 0
        lengths.forEachIndexed { idx, len ->
            acc += len
            if (targetChars < acc) return idx
        }
        return (episode.paragraphs.size - 1).coerceAtLeast(0)
    }

    private fun estimateSecondsForParagraph(episode: Episode, paragraphIndex: Int, totalDurationSec: Int): Int {
        if (episode.paragraphs.isEmpty() || totalDurationSec <= 0) return 0
        val clamped = paragraphIndex.coerceIn(0, episode.paragraphs.size - 1)
        val lengths = episode.paragraphs.map { TtsProsodyParser.stripTags(it).length.coerceAtLeast(1) }
        val totalLen = lengths.sum().coerceAtLeast(1)
        val charsBefore = lengths.take(clamped).sum()
        return ((charsBefore.toFloat() / totalLen.toFloat()) * totalDurationSec).roundToInt()
            .coerceIn(0, totalDurationSec)
    }

    private fun resolveFileName(uri: Uri): String? {
        return runCatching {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (nameIndex >= 0 && cursor.moveToFirst()) {
                    cursor.getString(nameIndex)
                } else null
            }
        }.getOrNull()
    }

    fun release() {
        cancelPlaybackJobs()
        stopVoicePreview()
        sleepTimerJob?.cancel()
        releaseMediaPlayer()
        ambientEngine.release()
        scope.cancel()
    }
}
