package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.Episode
import com.example.model.EpisodeProgress
import com.example.model.ListeningHistoryEntry
import com.example.model.Story
import com.example.model.formatDuration
import com.example.ui.LibrarySubTab
import com.example.ui.components.StoryArtwork
import com.example.ui.theme.CandleAmber
import com.example.ui.theme.CandleAmberGlow
import com.example.ui.theme.CharcoalCard
import com.example.ui.theme.CrimsonAccent
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.MistGray
import com.example.ui.theme.MysticBorder
import com.example.ui.theme.ParchmentText

@Composable
fun LibraryScreen(
    allStories: List<Story>,
    savedStoryIds: Set<String>,
    progressByEpisode: Map<String, EpisodeProgress>,
    listeningHistory: List<ListeningHistoryEntry>,
    selectedSubTab: LibrarySubTab,
    bottomPadding: Dp,
    onSelectSubTab: (LibrarySubTab) -> Unit,
    onOpenStory: (Story) -> Unit,
    onResumeEpisode: (Story, Episode) -> Unit
) {
    val episodeLookup: Map<String, Pair<Story, Episode>> = allStories
        .flatMap { s -> s.episodes.map { ep -> ep.id to (s to ep) } }
        .toMap()

    val inProgressItems = progressByEpisode.values
        .filter { it.positionSeconds > 0 && !it.completed }
        .sortedByDescending { it.lastPlayedAt }
        .mapNotNull { prog ->
            episodeLookup[prog.episodeId]?.let { (story, ep) ->
                Triple(story, ep, prog)
            }
        }

    val savedStories = allStories.filter { it.id in savedStoryIds }

    val historyItems = listeningHistory.mapNotNull { entry ->
        episodeLookup[entry.episodeId]
    }

    LazyColumn(
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 14.dp,
            bottom = bottomPadding + 20.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Column {
                Text(
                    text = "KHO LƯU TRỮ CÁ NHÂN",
                    style = MaterialTheme.typography.labelMedium,
                    color = CandleAmberGlow
                )
                Text(
                    text = "Tủ truyện của bạn",
                    style = MaterialTheme.typography.headlineMedium,
                    color = ParchmentText
                )
            }
        }

        // Sub-tabs
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                LibrarySubTab.entries.forEach { tab ->
                    val selected = tab == selectedSubTab
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) CrimsonAccent else CharcoalCard)
                            .border(
                                1.dp,
                                if (selected) CrimsonAccent else MysticBorder,
                                RoundedCornerShape(14.dp)
                            )
                            .clickable { onSelectSubTab(tab) }
                            .padding(vertical = 11.dp, horizontal = 6.dp)
                            .testTag("library_tab_${tab.name.lowercase()}")
                    ) {
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) ParchmentText else MistGray,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        when (selectedSubTab) {
            LibrarySubTab.IN_PROGRESS -> {
                if (inProgressItems.isEmpty()) {
                    item {
                        LibraryEmptyState(
                            icon = Icons.Filled.Headphones,
                            title = "Chưa có truyện đang nghe dở",
                            subtitle = "Hãy chọn một câu chuyện ma dân gian ở mục Khám phá để bắt đầu nghe đêm nay."
                        )
                    }
                } else {
                    items(inProgressItems, key = { it.second.id }) { (story, episode, prog) ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(CharcoalCard)
                                .border(1.dp, MysticBorder, RoundedCornerShape(16.dp))
                                .clickable { onResumeEpisode(story, episode) }
                                .padding(12.dp)
                                .testTag("library_progress_item_${episode.id}")
                        ) {
                            StoryArtwork(
                                story = story,
                                showVignette = false,
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = story.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ParchmentText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = episode.title,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CandleAmberGlow,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                LinearProgressIndicator(
                                    progress = { prog.progressFraction },
                                    color = CandleAmber,
                                    trackColor = MysticBorder,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${formatDuration(prog.positionSeconds)} / ${formatDuration(prog.durationSeconds)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MistGray
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(CrimsonAccent)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = "Nghe tiếp",
                                    tint = ParchmentText
                                )
                            }
                        }
                    }
                }
            }

            LibrarySubTab.SAVED -> {
                if (savedStories.isEmpty()) {
                    item {
                        LibraryEmptyState(
                            icon = Icons.Filled.Bookmark,
                            title = "Tủ truyện lưu trữ còn trống",
                            subtitle = "Nhấn \"Lưu vào tủ truyện\" ở bất kỳ truyện nào để giữ lại nghe dần."
                        )
                    }
                } else {
                    items(savedStories, key = { it.id }) { story ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(CharcoalCard)
                                .border(1.dp, MysticBorder, RoundedCornerShape(16.dp))
                                .clickable { onOpenStory(story) }
                                .padding(12.dp)
                                .testTag("library_saved_item_${story.id}")
                        ) {
                            StoryArtwork(
                                story = story,
                                showVignette = false,
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = story.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ParchmentText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Giọng đọc: ${story.narrator}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MistGray
                                )
                                Text(
                                    text = "${story.episodes.size} tập • ${story.totalDurationText}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CandleAmberGlow
                                )
                            }
                        }
                    }
                }
            }

            LibrarySubTab.HISTORY -> {
                if (historyItems.isEmpty()) {
                    item {
                        LibraryEmptyState(
                            icon = Icons.Filled.History,
                            title = "Chưa có lịch sử nghe",
                            subtitle = "Các tập truyện bạn đã mở nghe sẽ được lưu lại tại đây."
                        )
                    }
                } else {
                    items(historyItems, key = { it.second.id }) { (story, episode) ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(CharcoalCard)
                                .border(1.dp, MysticBorder, RoundedCornerShape(16.dp))
                                .clickable { onResumeEpisode(story, episode) }
                                .padding(12.dp)
                                .testTag("library_history_item_${episode.id}")
                        ) {
                            StoryArtwork(
                                story = story,
                                showVignette = false,
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(12.dp))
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
                                Text(
                                    text = story.title,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MistGray,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(ElevatedSurface)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = "Phát lại",
                                    tint = CandleAmberGlow
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LibraryEmptyState(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 20.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(CharcoalCard)
            .border(1.dp, MysticBorder, RoundedCornerShape(18.dp))
            .padding(28.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = CandleAmberGlow,
            modifier = Modifier.size(38.dp)
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = ParchmentText
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MistGray
        )
    }
}
