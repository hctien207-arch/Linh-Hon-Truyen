package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.audio.AmbientMixerState
import com.example.audio.PlayerPlaybackState
import com.example.audio.TtsProsodyParser
import com.example.model.NarrationSource
import com.example.model.SleepTimerOption
import com.example.model.TtsEngineType
import com.example.model.formatDuration
import com.example.ui.PlayerSheetTab
import com.example.ui.components.AudioWaveformVisualizer
import com.example.ui.components.RotatingVinylArtwork
import com.example.ui.theme.AshMuted
import com.example.ui.theme.CandleAmber
import com.example.ui.theme.CandleAmberGlow
import com.example.ui.theme.CharcoalCard
import com.example.ui.theme.CrimsonAccent
import com.example.ui.theme.CrimsonGlow
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.MistGray
import com.example.ui.theme.MysticBorder
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ParchmentText

@Composable
fun FullPlayerOverlay(
    playback: PlayerPlaybackState,
    ambient: AmbientMixerState,
    ambientEnergy: Float,
    activeTab: PlayerSheetTab,
    showProsodyCues: Boolean,
    isCreatorMode: Boolean,
    onToggleProsodyCues: () -> Unit,
    onSelectTab: (PlayerSheetTab) -> Unit,
    onCollapse: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSeekToSeconds: (Int) -> Unit,
    onSkipBy: (Int) -> Unit,
    onPrevEpisode: () -> Unit,
    onNextEpisode: () -> Unit,
    onSpeedSelect: (Float) -> Unit,
    onJumpToParagraph: (Int) -> Unit,
    onOpenAmbientMixer: () -> Unit,
    onOpenSleepTimer: () -> Unit,
    onUploadLocalAudioClick: () -> Unit,
    onSwitchBackToCharon: () -> Unit,
    onSwitchToUnlimitedVoice: () -> Unit,
    onRetrySynthesis: () -> Unit
) {
    BackHandler(onBack = onCollapse)

    val story = playback.currentStory ?: return
    val episode = playback.currentEpisode ?: return

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        ObsidianBg,
                        CharcoalCard,
                        ObsidianBg
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 620.dp)
                .padding(horizontal = 18.dp)
        ) {
            // Top bar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            ) {
                IconButton(
                    onClick = onCollapse,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("full_player_collapse_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.KeyboardArrowDown,
                        contentDescription = "Thu nhỏ trình phát",
                        tint = ParchmentText,
                        modifier = Modifier.size(30.dp)
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = story.category.label.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = CandleAmberGlow
                    )
                    Text(
                        text = story.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = ParchmentText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = onOpenAmbientMixer,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("full_player_ambient_top_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.GraphicEq,
                        contentDescription = "Hòa âm không gian",
                        tint = if (ambient.anyActive) CandleAmberGlow else MistGray
                    )
                }
            }

            // Segmented Switch: Trình phát | Lời truyện
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(ElevatedSurface)
                    .border(1.dp, MysticBorder, RoundedCornerShape(14.dp))
                    .padding(4.dp)
            ) {
                PlayerSheetTab.entries.forEach { tab ->
                    val selected = tab == activeTab
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) CrimsonAccent else ElevatedSurface)
                            .clickable { onSelectTab(tab) }
                            .padding(vertical = 10.dp)
                            .testTag("player_tab_${tab.name.lowercase()}")
                    ) {
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) ParchmentText else MistGray
                        )
                    }
                }
            }

            if (activeTab == PlayerSheetTab.PLAYER) {
                PlayerControlsContent(
                    playback = playback,
                    ambient = ambient,
                    ambientEnergy = ambientEnergy,
                    isCreatorMode = isCreatorMode,
                    onTogglePlayPause = onTogglePlayPause,
                    onSeekToSeconds = onSeekToSeconds,
                    onSkipBy = onSkipBy,
                    onPrevEpisode = onPrevEpisode,
                    onNextEpisode = onNextEpisode,
                    onSpeedSelect = onSpeedSelect,
                    onOpenAmbientMixer = onOpenAmbientMixer,
                    onOpenSleepTimer = onOpenSleepTimer,
                    onUploadLocalAudioClick = onUploadLocalAudioClick,
                    onSwitchBackToCharon = onSwitchBackToCharon,
                    onSwitchToUnlimitedVoice = onSwitchToUnlimitedVoice,
                    onRetrySynthesis = onRetrySynthesis
                )
            } else {
                TranscriptContent(
                    paragraphs = episode.paragraphs,
                    activeParagraphIndex = playback.activeParagraphIndex,
                    activeVoiceCue = playback.activeVoiceCue,
                    showProsodyCues = showProsodyCues,
                    onToggleProsodyCues = onToggleProsodyCues,
                    onTapParagraph = onJumpToParagraph
                )
            }
        }
    }
}

@Composable
private fun PlayerControlsContent(
    playback: PlayerPlaybackState,
    ambient: AmbientMixerState,
    ambientEnergy: Float,
    isCreatorMode: Boolean,
    onTogglePlayPause: () -> Unit,
    onSeekToSeconds: (Int) -> Unit,
    onSkipBy: (Int) -> Unit,
    onPrevEpisode: () -> Unit,
    onNextEpisode: () -> Unit,
    onSpeedSelect: (Float) -> Unit,
    onOpenAmbientMixer: () -> Unit,
    onOpenSleepTimer: () -> Unit,
    onUploadLocalAudioClick: () -> Unit,
    onSwitchBackToCharon: () -> Unit,
    onSwitchToUnlimitedVoice: () -> Unit,
    onRetrySynthesis: () -> Unit
) {
    val story = playback.currentStory ?: return
    val episode = playback.currentEpisode ?: return

    var isDragging by remember { mutableStateOf(false) }
    var dragSeconds by remember { mutableFloatStateOf(0f) }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 18.dp)
    ) {
        Spacer(modifier = Modifier.height(6.dp))

        RotatingVinylArtwork(
            story = story,
            isPlaying = playback.isPlaying,
            size = 200.dp
        )

        Spacer(modifier = Modifier.height(10.dp))

        AudioWaveformVisualizer(
            isPlaying = playback.isPlaying,
            ambientEnergy = ambientEnergy,
            modifier = Modifier.padding(horizontal = 24.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = episode.title,
            style = MaterialTheme.typography.headlineSmall,
            color = ParchmentText,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = if (playback.narrationSource == NarrationSource.LOCAL_FILE) {
                "Nguồn phát: ${playback.localFileName ?: "Tệp cá nhân"}"
            } else {
                playback.voiceProfileLabel
            },
            style = MaterialTheme.typography.bodySmall,
            color = CandleAmberGlow
        )

        if (playback.narrationSource == NarrationSource.TTS_AI) {
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(CrimsonAccent.copy(alpha = 0.16f))
                    .border(1.dp, CrimsonAccent.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "Sắc thái: ${playback.activeVoiceCue}",
                    style = MaterialTheme.typography.labelSmall,
                    color = ParchmentText
                )
            }
        }

        if (!playback.statusNotice.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = playback.statusNotice,
                style = MaterialTheme.typography.bodySmall,
                color = MistGray,
                textAlign = TextAlign.Center
            )
        }

        if (!playback.audioError.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(CrimsonAccent.copy(alpha = 0.16f))
                    .border(1.dp, CrimsonAccent.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .testTag("player_audio_error_banner")
            ) {
                Text(
                    text = playback.audioError,
                    style = MaterialTheme.typography.bodySmall,
                    color = CrimsonGlow
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (playback.activeTtsEngine == TtsEngineType.GEMINI_CHARON) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(CandleAmber)
                                .clickable(onClick = onSwitchToUnlimitedVoice)
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                .testTag("player_switch_unlimited_tts_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.RecordVoiceOver,
                                contentDescription = "Chuyển giọng AI không giới hạn",
                                tint = ObsidianBg,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "AI Tiếng Việt (Miễn phí)",
                                style = MaterialTheme.typography.labelSmall,
                                color = ObsidianBg,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(CrimsonAccent)
                            .clickable(onClick = onRetrySynthesis)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                            .testTag("player_retry_synthesis_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "Thử tạo lại âm thanh",
                            tint = ParchmentText,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Thử lại",
                            style = MaterialTheme.typography.labelSmall,
                            color = ParchmentText
                        )
                    }
                }
            }
        }

        // Upload Audio / Switch TTS row (Creator mode only)
        if (isCreatorMode) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(ElevatedSurface)
                        .border(1.dp, MysticBorder, RoundedCornerShape(12.dp))
                        .clickable(onClick = onUploadLocalAudioClick)
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("upload_audio_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.AudioFile,
                        contentDescription = null,
                        tint = CandleAmberGlow,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Tải file âm thanh (.mp3/.wav)",
                        style = MaterialTheme.typography.labelMedium,
                        color = ParchmentText
                    )
                }

                if (playback.narrationSource == NarrationSource.LOCAL_FILE) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(CrimsonAccent.copy(alpha = 0.2f))
                            .border(1.dp, CrimsonAccent, RoundedCornerShape(12.dp))
                            .clickable(onClick = onSwitchBackToCharon)
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                            .testTag("switch_to_charon_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.RecordVoiceOver,
                            contentDescription = null,
                            tint = ParchmentText,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Dùng giọng AI",
                            style = MaterialTheme.typography.labelMedium,
                            color = ParchmentText
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Seek bar
        val duration = playback.durationSeconds.coerceAtLeast(1)
        val sliderValue = if (isDragging) dragSeconds else playback.positionSeconds.toFloat()

        Slider(
            value = sliderValue.coerceIn(0f, duration.toFloat()),
            onValueChange = {
                isDragging = true
                dragSeconds = it
            },
            onValueChangeFinished = {
                isDragging = false
                onSeekToSeconds(dragSeconds.toInt())
            },
            valueRange = 0f..duration.toFloat(),
            colors = SliderDefaults.colors(
                thumbColor = CandleAmberGlow,
                activeTrackColor = CrimsonAccent,
                inactiveTrackColor = MysticBorder
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("player_seek_slider")
        )

        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = formatDuration(sliderValue.toInt()),
                style = MaterialTheme.typography.labelMedium,
                color = MistGray
            )
            Text(
                text = formatDuration(duration),
                style = MaterialTheme.typography.labelMedium,
                color = MistGray
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Main transport controls (-15s, Prev, Play/Pause, Next, +15s)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(
                onClick = onPrevEpisode,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("player_prev_episode")
            ) {
                Icon(
                    imageVector = Icons.Filled.SkipPrevious,
                    contentDescription = "Tập trước",
                    tint = ParchmentText,
                    modifier = Modifier.size(30.dp)
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable { onSkipBy(-15) }
                    .padding(8.dp)
                    .testTag("player_rewind_15")
            ) {
                Icon(
                    imageVector = Icons.Filled.Replay10,
                    contentDescription = "Tua lại 15 giây",
                    tint = ParchmentText,
                    modifier = Modifier.size(28.dp)
                )
                Text("-15s", style = MaterialTheme.typography.labelSmall, color = MistGray)
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(68.dp)
                    .shadow(16.dp, CircleShape, spotColor = CrimsonAccent)
                    .clip(CircleShape)
                    .background(CrimsonAccent)
                    .clickable(onClick = onTogglePlayPause)
                    .testTag("player_play_pause_main")
            ) {
                if (playback.isSynthesizingAudio) {
                    CircularProgressIndicator(
                        color = ParchmentText,
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(30.dp)
                    )
                } else {
                    Icon(
                        imageVector = if (playback.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (playback.isPlaying) "Tạm dừng" else "Phát",
                        tint = ParchmentText,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable { onSkipBy(15) }
                    .padding(8.dp)
                    .testTag("player_forward_15")
            ) {
                Icon(
                    imageVector = Icons.Filled.Forward10,
                    contentDescription = "Tua tới 15 giây",
                    tint = ParchmentText,
                    modifier = Modifier.size(28.dp)
                )
                Text("+15s", style = MaterialTheme.typography.labelSmall, color = MistGray)
            }

            IconButton(
                onClick = onNextEpisode,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("player_next_episode")
            ) {
                Icon(
                    imageVector = Icons.Filled.SkipNext,
                    contentDescription = "Tập tiếp theo",
                    tint = ParchmentText,
                    modifier = Modifier.size(30.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Speed pills
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Tốc độ:",
                style = MaterialTheme.typography.labelMedium,
                color = MistGray
            )
            listOf(0.8f, 1.0f, 1.25f, 1.5f).forEach { speed ->
                val selected = playback.playbackSpeed == speed
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) CandleAmber.copy(alpha = 0.22f) else ElevatedSurface)
                        .border(
                            1.dp,
                            if (selected) CandleAmber else MysticBorder,
                            RoundedCornerShape(10.dp)
                        )
                        .clickable { onSpeedSelect(speed) }
                        .padding(vertical = 8.dp)
                        .testTag("speed_pill_${speed}")
                ) {
                    Text(
                        text = "${speed}x",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) CandleAmberGlow else ParchmentText,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Sleep Timer & Ambient Mixer buttons
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            val timerActive = playback.sleepTimerOption != SleepTimerOption.OFF
            val timerText = when {
                playback.sleepTimerRemainingSeconds != null ->
                    "Tắt sau ${formatDuration(playback.sleepTimerRemainingSeconds)}"
                playback.sleepTimerOption == SleepTimerOption.END_OF_EPISODE ->
                    "Tắt hết tập"
                else -> "Hẹn giờ tắt"
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (timerActive) CandleAmber.copy(alpha = 0.18f) else ElevatedSurface)
                    .border(
                        1.dp,
                        if (timerActive) CandleAmber else MysticBorder,
                        RoundedCornerShape(14.dp)
                    )
                    .clickable(onClick = onOpenSleepTimer)
                    .padding(vertical = 12.dp, horizontal = 10.dp)
                    .testTag("player_sleep_timer_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.NightsStay,
                    contentDescription = null,
                    tint = if (timerActive) CandleAmberGlow else MistGray,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = timerText,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (timerActive) CandleAmberGlow else ParchmentText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (ambient.anyActive) CrimsonAccent.copy(alpha = 0.18f) else ElevatedSurface)
                    .border(
                        1.dp,
                        if (ambient.anyActive) CrimsonAccent else MysticBorder,
                        RoundedCornerShape(14.dp)
                    )
                    .clickable(onClick = onOpenAmbientMixer)
                    .padding(vertical = 12.dp, horizontal = 10.dp)
                    .testTag("player_ambient_mixer_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.GraphicEq,
                    contentDescription = null,
                    tint = if (ambient.anyActive) CrimsonAccent else MistGray,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (ambient.anyActive) "Âm nền (${ambient.activeCount})" else "Trộn âm nền",
                    style = MaterialTheme.typography.labelLarge,
                    color = ParchmentText
                )
            }
        }
    }
}

@Composable
private fun TranscriptContent(
    paragraphs: List<String>,
    activeParagraphIndex: Int,
    activeVoiceCue: String,
    showProsodyCues: Boolean,
    onToggleProsodyCues: () -> Unit,
    onTapParagraph: (Int) -> Unit
) {
    val listState = rememberLazyListState()

    LaunchedEffect(activeParagraphIndex) {
        if (activeParagraphIndex in paragraphs.indices) {
            listState.animateScrollToItem(activeParagraphIndex)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
        ) {
            Text(
                text = "Chạm đoạn văn để nghe từ vị trí đó",
                style = MaterialTheme.typography.bodySmall,
                color = AshMuted,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (showProsodyCues) CandleAmber.copy(alpha = 0.22f) else ElevatedSurface)
                    .border(
                        1.dp,
                        if (showProsodyCues) CandleAmber else MysticBorder,
                        RoundedCornerShape(10.dp)
                    )
                    .clickable(onClick = onToggleProsodyCues)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .testTag("toggle_prosody_cues_button")
            ) {
                Text(
                    text = if (showProsodyCues) "Ẩn chỉ dẫn" else "Chỉ dẫn giọng",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (showProsodyCues) CandleAmberGlow else MistGray
                )
            }
        }

        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            itemsIndexed(paragraphs) { idx, paragraph ->
                val isActive = idx == activeParagraphIndex
                val displayText = if (showProsodyCues) {
                    TtsProsodyParser.formatVisualScript(paragraph)
                } else {
                    TtsProsodyParser.stripTags(paragraph)
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            if (isActive) CandleAmber.copy(alpha = 0.12f) else CharcoalCard
                        )
                        .border(
                            width = 1.dp,
                            color = if (isActive) CandleAmber else MysticBorder,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clickable { onTapParagraph(idx) }
                        .padding(16.dp)
                        .testTag("transcript_paragraph_$idx")
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (isActive) "ĐANG KỂ • ĐOẠN ${idx + 1}" else "ĐOẠN ${idx + 1}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isActive) CandleAmberGlow else AshMuted
                        )
                        if (isActive) {
                            Text(
                                text = activeVoiceCue,
                                style = MaterialTheme.typography.labelSmall,
                                color = CrimsonAccent
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = displayText,
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (isActive) ParchmentText else MistGray
                    )
                }
            }
        }
    }
}
