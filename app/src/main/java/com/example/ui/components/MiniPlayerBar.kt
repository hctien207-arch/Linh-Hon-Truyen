package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Nightlight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.audio.AmbientMixerState
import com.example.audio.PlayerPlaybackState
import com.example.model.formatDuration
import com.example.ui.theme.CandleAmber
import com.example.ui.theme.CandleAmberGlow
import com.example.ui.theme.CrimsonAccent
import com.example.ui.theme.CrimsonGlow
import com.example.ui.theme.GlassOverlay
import com.example.ui.theme.MistGray
import com.example.ui.theme.MysticBorder
import com.example.ui.theme.ParchmentText

@Composable
fun MiniPlayerBar(
    playback: PlayerPlaybackState,
    ambient: AmbientMixerState,
    onExpand: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onOpenAmbientMixer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val story = playback.currentStory ?: return
    val episode = playback.currentEpisode ?: return

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(GlassOverlay)
            .border(1.dp, MysticBorder, RoundedCornerShape(18.dp))
            .clickable(onClick = onExpand)
            .testTag("mini_player_bar")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            StoryArtwork(
                story = story,
                showVignette = false,
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(10.dp))
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = episode.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = ParchmentText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val subtitleText = when {
                        !playback.audioError.isNullOrBlank() -> playback.audioError
                        playback.isSynthesizingAudio -> "Đang tạo giọng Charon... • ${story.title}"
                        else -> "${story.title} • ${formatDuration(playback.positionSeconds)}"
                    }
                    Text(
                        text = subtitleText,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (!playback.audioError.isNullOrBlank()) CrimsonGlow else MistGray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (playback.sleepTimerRemainingSeconds != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(CandleAmber.copy(alpha = 0.2f))
                                .padding(horizontal = 5.dp, vertical = 1.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Nightlight,
                                contentDescription = "Hẹn giờ tắt",
                                tint = CandleAmberGlow,
                                modifier = Modifier.size(11.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = formatDuration(playback.sleepTimerRemainingSeconds),
                                style = MaterialTheme.typography.labelSmall,
                                color = CandleAmberGlow
                            )
                        }
                    }
                }
            }

            IconButton(
                onClick = onOpenAmbientMixer,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("mini_player_ambient_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.GraphicEq,
                    contentDescription = "Âm thanh nền",
                    tint = if (ambient.anyActive) CandleAmberGlow else MistGray
                )
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(CrimsonAccent)
                    .clickable(onClick = onTogglePlayPause)
                    .testTag("mini_player_play_pause")
            ) {
                if (playback.isSynthesizingAudio) {
                    CircularProgressIndicator(
                        color = ParchmentText,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Icon(
                        imageVector = if (playback.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (playback.isPlaying) "Tạm dừng" else "Phát tiếp",
                        tint = ParchmentText,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        LinearProgressIndicator(
            progress = { playback.progressFraction },
            color = CandleAmber,
            trackColor = MysticBorder,
            modifier = Modifier
                .fillMaxWidth()
                .height(2.5.dp)
        )
    }
}
