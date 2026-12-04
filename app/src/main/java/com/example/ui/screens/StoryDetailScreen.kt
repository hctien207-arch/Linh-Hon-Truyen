package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.Episode
import com.example.model.EpisodeProgress
import com.example.model.Story
import com.example.model.StoryComment
import com.example.model.formatDuration
import com.example.ui.components.StoryArtwork
import com.example.ui.theme.AshMuted
import com.example.ui.theme.CandleAmber
import com.example.ui.theme.CandleAmberGlow
import com.example.ui.theme.CharcoalCard
import com.example.ui.theme.CrimsonAccent
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.EmeraldSpirit
import com.example.ui.theme.MistGray
import com.example.ui.theme.MysticBorder
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ParchmentText

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StoryDetailScreen(
    story: Story,
    isBookmarked: Boolean,
    progressMap: Map<String, EpisodeProgress>,
    currentPlayingEpisodeId: String?,
    isPlaying: Boolean,
    isCreatorMode: Boolean,
    comments: List<StoryComment>,
    bottomPadding: Dp,
    onBack: () -> Unit,
    onToggleBookmark: () -> Unit,
    onPlayStory: () -> Unit,
    onPlayEpisode: (Episode) -> Unit,
    onEditStory: () -> Unit,
    onDeleteStory: () -> Unit,
    onAddEpisode: () -> Unit,
    onEditEpisode: (Episode) -> Unit,
    onSubmitComment: (author: String, content: String) -> Unit
) {
    BackHandler(onBack = onBack)

    var commentAuthor by remember { mutableStateOf("") }
    var commentContent by remember { mutableStateOf("") }
    var showDeleteStoryConfirm by remember { mutableStateOf(false) }

    val hasAnyProgress = story.episodes.any { ep ->
        val p = progressMap[ep.id]
        p != null && p.positionSeconds > 0 && !p.completed
    }

    LazyColumn(
        contentPadding = PaddingValues(bottom = bottomPadding + 28.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        // Hero cover header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(290.dp)
            ) {
                StoryArtwork(
                    story = story,
                    showVignette = false,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    ObsidianBg.copy(alpha = 0.5f),
                                    ObsidianBg.copy(alpha = 0.35f),
                                    ObsidianBg
                                )
                            )
                        )
                )

                // Top navigation row
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(ObsidianBg.copy(alpha = 0.65f))
                            .minimumInteractiveComponentSize()
                            .testTag("detail_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Quay lại",
                            tint = ParchmentText
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (isCreatorMode) {
                            IconButton(
                                onClick = { showDeleteStoryConfirm = true },
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(ObsidianBg.copy(alpha = 0.65f))
                                    .minimumInteractiveComponentSize()
                                    .testTag("detail_delete_story_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Delete,
                                    contentDescription = "Xóa truyện",
                                    tint = CrimsonAccent
                                )
                            }
                            IconButton(
                                onClick = onEditStory,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(ObsidianBg.copy(alpha = 0.65f))
                                    .minimumInteractiveComponentSize()
                                    .testTag("detail_edit_story_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Edit,
                                    contentDescription = "Chỉnh sửa truyện",
                                    tint = CandleAmberGlow
                                )
                            }
                        }
                        IconButton(
                            onClick = onToggleBookmark,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(ObsidianBg.copy(alpha = 0.65f))
                                .minimumInteractiveComponentSize()
                                .testTag("detail_bookmark_icon_button")
                        ) {
                            Icon(
                                imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                contentDescription = "Lưu vào tủ truyện",
                                tint = if (isBookmarked) CandleAmberGlow else ParchmentText
                            )
                        }
                    }
                }

                // Story title & narrator overlay
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 18.dp, vertical = 12.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(CandleAmber.copy(alpha = 0.25f))
                                .border(1.dp, CandleAmber.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 9.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = story.category.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = CandleAmberGlow
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(CrimsonAccent)
                                .padding(horizontal = 9.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = story.badgeText,
                                style = MaterialTheme.typography.labelSmall,
                                color = ParchmentText,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = story.title,
                        style = MaterialTheme.typography.displaySmall,
                        color = ParchmentText
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Mic,
                                contentDescription = null,
                                tint = CandleAmberGlow,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Giọng đọc: ${story.narrator}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MistGray
                            )
                        }
                        Text(
                            text = "• ${story.viewCountText}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MistGray
                        )
                    }
                }
            }
        }

        // Action Buttons (Play / Bookmark)
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 10.dp)
            ) {
                Button(
                    onClick = onPlayStory,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CrimsonAccent,
                        contentColor = ParchmentText
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("detail_play_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (hasAnyProgress) "Nghe tiếp" else "Nghe ngay",
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                OutlinedButton(
                    onClick = onToggleBookmark,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = if (isBookmarked) CandleAmberGlow else ParchmentText
                    ),
                    modifier = Modifier
                        .height(50.dp)
                        .testTag("detail_bookmark_button")
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                        contentDescription = null,
                        tint = if (isBookmarked) CandleAmberGlow else ParchmentText
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isBookmarked) "Đã lưu" else "Lưu vào tủ truyện",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }

        // Synopsis & Tags
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 8.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(CharcoalCard)
                    .border(1.dp, MysticBorder, RoundedCornerShape(18.dp))
                    .padding(16.dp)
            ) {
                Text(
                    text = "Văn án truyện",
                    style = MaterialTheme.typography.titleMedium,
                    color = CandleAmberGlow
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = story.synopsis,
                    style = MaterialTheme.typography.bodyMedium,
                    color = ParchmentText.copy(alpha = 0.92f)
                )
                Spacer(modifier = Modifier.height(12.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    story.tags.forEach { tag ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(ElevatedSurface)
                                .border(1.dp, MysticBorder, RoundedCornerShape(10.dp))
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = "#$tag",
                                style = MaterialTheme.typography.labelSmall,
                                color = MistGray
                            )
                        }
                    }
                }
            }
        }

        // Episodes header
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 10.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Danh sách tập (${story.episodes.size})",
                        style = MaterialTheme.typography.titleLarge,
                        color = ParchmentText
                    )
                    Text(
                        text = "Tổng thời lượng: ${story.totalDurationText}",
                        style = MaterialTheme.typography.labelMedium,
                        color = CandleAmberGlow
                    )
                }

                if (isCreatorMode) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(ElevatedSurface)
                            .border(1.dp, CandleAmber.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .clickable(onClick = onAddEpisode)
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .testTag("detail_add_episode_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = null,
                            tint = CandleAmberGlow,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Thêm tập",
                            style = MaterialTheme.typography.labelMedium,
                            color = ParchmentText
                        )
                    }
                }
            }
        }

        // Episode items
        items(story.episodes, key = { it.id }) { episode ->
            val progress = progressMap[episode.id]
            val isCurrent = episode.id == currentPlayingEpisodeId
            EpisodeRowCard(
                episode = episode,
                progress = progress,
                isCurrent = isCurrent,
                isPlaying = isCurrent && isPlaying,
                isCreatorMode = isCreatorMode,
                onClick = { onPlayEpisode(episode) },
                onEditClick = { onEditEpisode(episode) },
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 5.dp)
            )
        }

        // Comment Section ("Góc chia sẻ trải nghiệm tâm linh")
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(CharcoalCard)
                    .border(1.dp, MysticBorder, RoundedCornerShape(18.dp))
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Forum,
                        contentDescription = null,
                        tint = CandleAmberGlow,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Góc chia sẻ trải nghiệm tâm linh",
                        style = MaterialTheme.typography.titleMedium,
                        color = ParchmentText
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Kể lại cảm nhận hoặc trải nghiệm kỳ lạ của bạn khi nghe câu chuyện này.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MistGray
                )

                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = commentAuthor,
                    onValueChange = { commentAuthor = it },
                    placeholder = { Text("Tên hiển thị (để trống nếu ẩn danh)", color = AshMuted) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = ElevatedSurface,
                        unfocusedContainerColor = ElevatedSurface,
                        focusedBorderColor = CandleAmber,
                        unfocusedBorderColor = MysticBorder,
                        focusedTextColor = ParchmentText,
                        unfocusedTextColor = ParchmentText
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("comment_author_input")
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = commentContent,
                    onValueChange = { commentContent = it },
                    placeholder = { Text("Chia sẻ cảm nhận hoặc chuyện tâm linh của bạn...", color = AshMuted) },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = ElevatedSurface,
                        unfocusedContainerColor = ElevatedSurface,
                        focusedBorderColor = CandleAmber,
                        unfocusedBorderColor = MysticBorder,
                        focusedTextColor = ParchmentText,
                        unfocusedTextColor = ParchmentText
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("comment_content_input")
                )
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = {
                        if (commentContent.isNotBlank()) {
                            onSubmitComment(commentAuthor, commentContent)
                            commentContent = ""
                        }
                    },
                    enabled = commentContent.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CandleAmber,
                        contentColor = ObsidianBg,
                        disabledContainerColor = ElevatedSurface,
                        disabledContentColor = AshMuted
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .align(Alignment.End)
                        .testTag("comment_submit_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Gửi chia sẻ", style = MaterialTheme.typography.labelLarge)
                }

                Spacer(modifier = Modifier.height(14.dp))
                comments.forEach { item ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(ElevatedSurface)
                            .padding(12.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = item.author,
                                style = MaterialTheme.typography.labelLarge,
                                color = CandleAmberGlow
                            )
                            Text(
                                text = item.createdAtText,
                                style = MaterialTheme.typography.labelSmall,
                                color = AshMuted
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = item.content,
                            style = MaterialTheme.typography.bodySmall,
                            color = ParchmentText.copy(alpha = 0.9f)
                        )
                    }
                }
            }
        }
    }

    if (showDeleteStoryConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteStoryConfirm = false },
            containerColor = CharcoalCard,
            titleContentColor = ParchmentText,
            textContentColor = MistGray,
            title = { Text("Xóa truyện này?") },
            text = { Text("Toàn bộ nội dung và các tập của \"${story.title}\" sẽ bị xóa khỏi Trang chủ.") },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteStoryConfirm = false
                        onDeleteStory()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CrimsonAccent,
                        contentColor = ParchmentText
                    )
                ) {
                    Text("Xóa truyện")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteStoryConfirm = false }) {
                    Text("Hủy", color = MistGray)
                }
            }
        )
    }
}

@Composable
private fun EpisodeRowCard(
    episode: Episode,
    progress: EpisodeProgress?,
    isCurrent: Boolean,
    isPlaying: Boolean,
    isCreatorMode: Boolean,
    onClick: () -> Unit,
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (isCurrent) CrimsonAccent.copy(alpha = 0.14f) else CharcoalCard)
            .border(
                width = 1.dp,
                color = if (isCurrent) CrimsonAccent else MysticBorder,
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .padding(14.dp)
            .testTag("episode_card_${episode.id}")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (isCurrent) CrimsonAccent else ElevatedSurface)
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Filled.GraphicEq else Icons.Filled.PlayArrow,
                    contentDescription = "Phát ${episode.title}",
                    tint = if (isCurrent) ParchmentText else CandleAmberGlow,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = episode.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = ParchmentText
                )
                Spacer(modifier = Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Schedule,
                        contentDescription = null,
                        tint = AshMuted,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = formatDuration(episode.durationSeconds),
                        style = MaterialTheme.typography.bodySmall,
                        color = MistGray
                    )
                    if (progress != null && progress.positionSeconds > 0 && !progress.completed) {
                        Text(
                            text = " • Đã nghe ${formatDuration(progress.positionSeconds)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = CandleAmberGlow
                        )
                    }
                }
                if (!episode.audioSourceLabel.isNullOrBlank()) {
                    Text(
                        text = episode.audioSourceLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = AshMuted
                    )
                }
            }

            if (progress?.completed == true) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = "Đã nghe xong",
                    tint = EmeraldSpirit,
                    modifier = Modifier.size(20.dp)
                )
            }

            if (isCreatorMode) {
                IconButton(
                    onClick = onEditClick,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("edit_episode_${episode.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = "Chỉnh sửa ${episode.title}",
                        tint = MistGray,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        if (progress != null && progress.progressFraction > 0.02f && !progress.completed) {
            Spacer(modifier = Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { progress.progressFraction },
                color = CandleAmber,
                trackColor = MysticBorder,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(4.dp))
            )
        }
    }
}
